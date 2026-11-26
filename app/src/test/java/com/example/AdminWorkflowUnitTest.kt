package com.example

import com.example.data.AdminAuthRepository
import com.example.data.InMemoryEsportsRepository
import com.example.data.SmsOtpService
import com.example.model.AccountStatus
import com.example.model.DepositStatus
import com.example.model.GameMap
import com.example.model.MatchLifecycle
import com.example.model.PlayerKillResultInput
import com.example.model.SupportStatus
import com.example.model.TournamentCategory
import com.example.model.WithdrawalStatus
import com.example.ui.viewmodel.EsportsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class InMemoryAdminAuthRepository : AdminAuthRepository {
    private var configuredEmail: String = ""
    private var configuredPasscode: String = ""

    override fun isAdminConfigured(): Boolean = configuredEmail.isNotBlank() && configuredPasscode.isNotBlank()

    override fun getAuthorizedAdminEmail(): String = configuredEmail

    override fun configureInitialAdmin(email: String, passcode: String): Result<String> {
        val clean = email.trim().lowercase()
        if (!clean.contains("@") || passcode.length < 8) {
            return Result.failure(IllegalArgumentException("Invalid setup"))
        }
        configuredEmail = clean
        configuredPasscode = passcode
        return Result.success(clean)
    }

    override fun verifyAdminCredentials(email: String, passcode: String): Result<String> {
        return if (email.trim().lowercase() == configuredEmail && passcode == configuredPasscode) {
            Result.success(configuredEmail)
        } else {
            Result.failure(SecurityException("Invalid credentials"))
        }
    }

    override fun updateAdminPasscode(currentPasscode: String, newPasscode: String): Result<Unit> {
        if (currentPasscode != configuredPasscode) return Result.failure(SecurityException("Wrong passcode"))
        if (newPasscode.length < 8) return Result.failure(IllegalArgumentException("Too short"))
        configuredPasscode = newPasscode
        return Result.success(Unit)
    }
}

private class FakeSmsOtpService : SmsOtpService {
    var lastPhone: String? = null
    var lastOtp: String? = null
    var dispatchCount: Int = 0
    var shouldFail: Boolean = false
    var failureMessage: String = "SMS gateway error"

    override suspend fun sendOtpSms(phoneNumber10Digits: String, otpCode: String): Result<Unit> {
        return if (shouldFail) {
            Result.failure(IllegalStateException(failureMessage))
        } else {
            lastPhone = phoneNumber10Digits
            lastOtp = otpCode
            dispatchCount += 1
            Result.success(Unit)
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AdminWorkflowUnitTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun completeOtpRegister(
        vm: EsportsViewModel,
        smsService: FakeSmsOtpService,
        email: String,
        phone: String,
        password: String,
        referralCode: String = ""
    ) {
        vm.requestRegisterOtp(email, phone, password, password, referralCode)
        val otp = smsService.lastOtp
        if (otp != null) {
            vm.verifyOtpAndCompleteAuth(otp)
        }
    }

    private fun completeOtpLogin(
        vm: EsportsViewModel,
        smsService: FakeSmsOtpService,
        email: String,
        phone: String,
        password: String
    ) {
        vm.requestLoginOtp(email, phone, password)
        val otp = smsService.lastOtp
        if (otp != null) {
            vm.verifyOtpAndCompleteAuth(otp)
        }
    }

    @Test
    fun `initial state starts clean with zero fake data`() = runTest(testDispatcher) {
        val vm = EsportsViewModel(
            adminAuthRepository = InMemoryAdminAuthRepository(),
            repository = InMemoryEsportsRepository(),
            smsOtpService = FakeSmsOtpService()
        )
        backgroundScope.launch(testDispatcher) { vm.uiState.collect {} }

        assertTrue(vm.uiState.value.tournaments.isEmpty())
        assertTrue(vm.uiState.value.playerAccounts.isEmpty())
        assertTrue(vm.uiState.value.leaderboard.isEmpty())
        assertTrue(vm.uiState.value.matchResults.isEmpty())
        assertTrue(vm.uiState.value.notifications.isEmpty())
        assertFalse(vm.uiState.value.playerSession.isAuthenticated)
        assertEquals("", vm.uiState.value.player.gamerTag)
        assertEquals(10, vm.uiState.value.withdrawalLimits.referralBonusCoins)
    }

    @Test
    fun `phone otp verification referral 10 rupees bonus and multi player isolation work securely`() = runTest(testDispatcher) {
        val smsService = FakeSmsOtpService()
        val vm = EsportsViewModel(
            adminAuthRepository = InMemoryAdminAuthRepository(),
            repository = InMemoryEsportsRepository(),
            smsOtpService = smsService
        )
        backgroundScope.launch(testDispatcher) { vm.uiState.collect {} }

        // Invalid inputs rejected before OTP
        vm.requestRegisterOtp("invalid-email", "9732066695", "Pass@123", "Pass@123")
        assertFalse(vm.uiState.value.playerSession.otpChallengeActive)
        assertEquals("Enter a valid email address.", vm.uiState.value.playerSession.authError)

        vm.requestRegisterOtp("player1@esports.gg", "12345", "Pass@123", "Pass@123")
        assertFalse(vm.uiState.value.playerSession.otpChallengeActive)
        assertEquals("Enter a valid 10-digit mobile number.", vm.uiState.value.playerSession.authError)

        // Unknown referral code rejected before OTP
        vm.requestRegisterOtp("player1@esports.gg", "9876543210", "Pass@123", "Pass@123", "INVALID99")
        assertFalse(vm.uiState.value.playerSession.otpChallengeActive)
        assertTrue(vm.uiState.value.playerSession.authError?.contains("not found") == true)

        // SMS gateway failure prevents OTP challenge activation and surfaces error
        smsService.shouldFail = true
        smsService.failureMessage = "SMS gateway unavailable"
        vm.requestRegisterOtp("player1@esports.gg", "9876543210", "Pass@123", "Pass@123")
        assertFalse(vm.uiState.value.playerSession.otpChallengeActive)
        assertEquals("SMS gateway unavailable", vm.uiState.value.playerSession.authError)
        assertEquals(0, smsService.dispatchCount)
        smsService.shouldFail = false

        // Request OTP for Player 1 registration -> SMS dispatched, account NOT created until OTP is verified
        vm.requestRegisterOtp("player1@esports.gg", "9876543210", "Pass@123", "Pass@123")
        assertTrue(vm.uiState.value.playerSession.otpChallengeActive)
        assertFalse(vm.uiState.value.playerSession.isAuthenticated)
        assertTrue(vm.uiState.value.playerAccounts.isEmpty())
        assertEquals("9876543210", smsService.lastPhone)
        assertEquals(1, smsService.dispatchCount)

        // Wrong OTP decrements attemptsRemaining and locks challenge after 5 failures
        val issuedOtp = smsService.lastOtp!!
        val wrongOtp = if (issuedOtp == "111111") "222222" else "111111"
        vm.verifyOtpAndCompleteAuth(wrongOtp)
        assertEquals(4, vm.uiState.value.playerSession.otpAttemptsRemaining)
        assertFalse(vm.uiState.value.playerSession.isAuthenticated)

        // Verify correct OTP completes registration & assigns unique referral code
        vm.verifyOtpAndCompleteAuth(issuedOtp)
        assertFalse(vm.uiState.value.playerSession.otpChallengeActive)
        assertTrue(vm.uiState.value.playerSession.isAuthenticated)
        assertEquals("player1@esports.gg", vm.uiState.value.player.email)
        assertEquals("9876543210", vm.uiState.value.player.phoneNumber)
        val player1ReferralCode = vm.uiState.value.player.referralCode
        assertTrue(player1ReferralCode.startsWith("SNJ") && player1ReferralCode.length == 8)

        val player1Id = vm.uiState.value.player.id
        vm.updatePlayerProfileDetails("ALPHA_FF", "5566778899", "ALPHA CLAN")

        // Admin grants ₹200 to Player 1 and creates a ₹50 tournament
        vm.setupInitialAdmin("admin@sanjayesports.gg", "Sanjay#2026", "Sanjay#2026")
        vm.adminAdjustVirtualCoins(player1Id, 200, "Bonus Grant")
        vm.adminSaveTournament(
            editingId = null,
            title = "SOLO RUSH CUP",
            subtitle = "Solo Cash Match",
            category = TournamentCategory.SOLO,
            map = GameMap.BERMUDA,
            entryCoins = 50,
            prizeCoins = 1000,
            perKillCoins = 20,
            maxSlots = 48,
            startTimeLabel = "Tonight",
            lifecycle = MatchLifecycle.UPCOMING,
            isFeatured = false
        )
        val matchId = vm.uiState.value.tournaments.first().id

        // Player 1 joins match with IGN & UID
        vm.confirmTournamentRegistration(matchId, "ALPHA_FF", "5566778899", "SOLO")
        assertEquals(150, vm.uiState.value.player.coinBalance)
        assertTrue(vm.uiState.value.tournaments.first { it.id == matchId }.isJoined)
        assertEquals(2, vm.uiState.value.coinTransactions.size)

        // Logout & duplicate registration guard
        vm.logoutPlayer()
        assertFalse(vm.uiState.value.playerSession.isAuthenticated)

        vm.requestRegisterOtp("player1@esports.gg", "9999988888", "Other@123", "Other@123")
        assertFalse(vm.uiState.value.playerSession.otpChallengeActive)

        // Wrong phone or password fails before OTP
        vm.requestLoginOtp("player1@esports.gg", "9999988888", "Pass@123")
        assertFalse(vm.uiState.value.playerSession.otpChallengeActive)
        vm.requestLoginOtp("player1@esports.gg", "9876543210", "WrongPass")
        assertFalse(vm.uiState.value.playerSession.otpChallengeActive)

        // Player 2 registers with Player 1's referral code + Phone OTP -> Player 1 gets +₹10 Referral Bonus!
        completeOtpRegister(vm, smsService, "player2@esports.gg", "9123456789", "Second@123", referralCode = player1ReferralCode)
        assertTrue(vm.uiState.value.playerSession.isAuthenticated)
        assertEquals(0, vm.uiState.value.player.coinBalance)
        assertEquals(player1ReferralCode, vm.uiState.value.player.referredByCode)
        assertTrue(vm.uiState.value.coinTransactions.isEmpty())
        assertFalse(vm.uiState.value.tournaments.first { it.id == matchId }.isJoined)

        // Verify 5 wrong OTP attempts invalidate OTP challenge on Login
        vm.logoutPlayer()
        vm.requestLoginOtp("player1@esports.gg", "9876543210", "Pass@123")
        assertTrue(vm.uiState.value.playerSession.otpChallengeActive)
        val loginOtp = smsService.lastOtp!!
        val badLoginOtp = if (loginOtp == "000000") "999999" else "000000"
        repeat(5) { vm.verifyOtpAndCompleteAuth(badLoginOtp) }
        assertFalse(vm.uiState.value.playerSession.otpChallengeActive)
        assertFalse(vm.uiState.value.playerSession.isAuthenticated)

        // Player 1 completes valid Phone OTP Login and sees +₹10 Referral Bonus credited (150 -> 160)
        completeOtpLogin(vm, smsService, "player1@esports.gg", "9876543210", "Pass@123")
        assertTrue(vm.uiState.value.playerSession.isAuthenticated)
        assertEquals(160, vm.uiState.value.player.coinBalance)
        assertEquals(1, vm.uiState.value.player.referralCount)
        assertEquals(10, vm.uiState.value.player.referralEarningsCoins)
        assertTrue(vm.uiState.value.coinTransactions.any { it.title.contains("Referral Bonus") && it.coins == 10 && it.isCredit })
        assertTrue(vm.uiState.value.tournaments.first { it.id == matchId }.isJoined)
        assertEquals(3, vm.uiState.value.coinTransactions.size)
    }

    @Test
    fun `admin mutations are blocked when unauthenticated`() = runTest(testDispatcher) {
        val vm = EsportsViewModel(
            adminAuthRepository = InMemoryAdminAuthRepository(),
            repository = InMemoryEsportsRepository(),
            smsOtpService = FakeSmsOtpService()
        )
        backgroundScope.launch(testDispatcher) { vm.uiState.collect {} }

        vm.adminSaveTournament(
            editingId = null,
            title = "UNAUTHORIZED CUP",
            subtitle = "Should fail",
            category = TournamentCategory.SQUAD,
            map = GameMap.BERMUDA,
            entryCoins = 0,
            prizeCoins = 5000,
            perKillCoins = 25,
            maxSlots = 48,
            startTimeLabel = "Tonight",
            lifecycle = MatchLifecycle.UPCOMING,
            isFeatured = false
        )

        assertFalse(vm.uiState.value.adminSession.isAuthenticated)
        assertTrue(vm.uiState.value.tournaments.isEmpty())
        assertEquals("Unauthorized: Admin login required.", vm.uiState.value.snackbarMessage)
    }

    @Test
    fun `admin setup login and full end to end tournament workflow succeed`() = runTest(testDispatcher) {
        val smsService = FakeSmsOtpService()
        val vm = EsportsViewModel(
            adminAuthRepository = InMemoryAdminAuthRepository(),
            repository = InMemoryEsportsRepository(),
            smsOtpService = smsService
        )
        backgroundScope.launch(testDispatcher) { vm.uiState.collect {} }

        vm.setupInitialAdmin("admin@sanjayesports.gg", "Sanjay#2026", "Sanjay#2026")
        assertTrue(vm.uiState.value.adminSession.isAuthenticated)

        vm.signOutAdmin()
        assertFalse(vm.uiState.value.adminSession.isAuthenticated)

        vm.authenticateAdmin("admin@sanjayesports.gg", "WrongPass")
        assertFalse(vm.uiState.value.adminSession.isAuthenticated)

        vm.authenticateAdmin("admin@sanjayesports.gg", "Sanjay#2026")
        assertTrue(vm.uiState.value.adminSession.isAuthenticated)

        // Create Squad tournament
        vm.adminSaveTournament(
            editingId = null,
            title = "BERMUDA PRO SCRIM",
            subtitle = "Squad Custom",
            category = TournamentCategory.SQUAD,
            map = GameMap.BERMUDA,
            entryCoins = 0,
            prizeCoins = 8000,
            perKillCoins = 30,
            maxSlots = 48,
            startTimeLabel = "Tonight, 10:00 PM",
            lifecycle = MatchLifecycle.UPCOMING,
            isFeatured = true
        )
        assertEquals(1, vm.uiState.value.tournaments.size)
        val createdId = vm.uiState.value.tournaments.first().id

        // Admin publishes Room ID & Password
        vm.adminSetRoomCredentials(createdId, "99887766", "FF2026", publishNow = true)
        val updated = vm.uiState.value.tournaments.first { it.id == createdId }
        assertTrue(updated.isRoomPublished)
        assertEquals("99887766", updated.roomId)

        // Player registers with Email + Phone + Password + OTP, then updates IGN & UID
        completeOtpRegister(vm, smsService, "sanjay@player.gg", "9732066695", "Player#2026")
        assertTrue(vm.uiState.value.playerSession.isAuthenticated)
        vm.updatePlayerProfileDetails("SANJAY_PRO", "5482910437", "TEAM SANJAY")
        assertEquals(1, vm.uiState.value.playerAccounts.size)
        val localId = vm.uiState.value.player.id

        // Admin credits ₹400 to wallet (no daily bonus exists) and tests Ban / Unban enforcement
        vm.adminAdjustVirtualCoins(localId, 400, "Admin Reward")
        assertEquals(400, vm.uiState.value.player.coinBalance)

        vm.adminBanPlayer(localId, "Teaming suspicion")
        assertEquals(
            AccountStatus.BANNED,
            vm.uiState.value.playerAccounts.first { it.id == localId }.status
        )
        vm.startTournamentRegistration(createdId)
        assertEquals(null, vm.uiState.value.pendingRegistrationTournament)

        vm.adminUnbanPlayer(localId)
        assertEquals(
            AccountStatus.ACTIVE,
            vm.uiState.value.playerAccounts.first { it.id == localId }.status
        )

        // Free-entry player registration with IGN, UID, team name, and teamDetails
        vm.startTournamentRegistration(createdId)
        assertEquals(createdId, vm.uiState.value.pendingRegistrationTournament?.id)
        vm.confirmTournamentRegistration(
            tournamentId = createdId,
            gamerTag = "SANJAY_PRO",
            freeFireUid = "5482910437",
            teamName = "TEAM SANJAY",
            teamDetails = "P2: ARJUN (11223344), P3: RAVI (55667788)"
        )
        assertTrue(vm.uiState.value.tournaments.first { it.id == createdId }.isJoined)
        assertEquals(
            "P2: ARJUN (11223344), P3: RAVI (55667788)",
            vm.uiState.value.registrations.first().teamDetails
        )

        // UPI settings, withdrawal limits, and withdrawal request refund flow
        vm.adminSaveUpiSettings("sanjayarena@okaxis", "SANJAY ESPORTS", showOnWallet = true)
        assertEquals("sanjayarena@okaxis", vm.uiState.value.upiSettings.adminUpiId)
        assertTrue(vm.uiState.value.upiSettings.showOnWalletScreen)
        assertFalse(vm.uiState.value.withdrawalLimits.realMoneyPayoutsEnabled)

        vm.adminSaveWithdrawalLimits(minCoins = 200, maxCoins = 3000, dailyLimit = 2, referralBonusCoins = 10)
        assertEquals(200, vm.uiState.value.withdrawalLimits.minCoins)
        assertEquals(10, vm.uiState.value.withdrawalLimits.referralBonusCoins)

        val balanceBeforeWithdraw = vm.uiState.value.player.coinBalance
        vm.submitWithdrawalRequest(coinsRequested = 300, destinationUpiId = "player@upi")
        assertEquals(balanceBeforeWithdraw - 300, vm.uiState.value.player.coinBalance)
        val latestReqId = vm.uiState.value.withdrawalRequests.first().id
        vm.adminProcessWithdrawalRequest(latestReqId, approve = false, adminNote = "Hold refunded")
        assertEquals(balanceBeforeWithdraw, vm.uiState.value.player.coinBalance)
        assertEquals(
            WithdrawalStatus.REJECTED,
            vm.uiState.value.withdrawalRequests.first { it.id == latestReqId }.status
        )

        // Match result auto-creates real leaderboard entry & awards prize ₹
        vm.adminPublishMatchResult(createdId, "SANJAY_PRO", "TEAM NOVA", "SANJAY_PRO", 12)
        assertEquals(
            MatchLifecycle.COMPLETED,
            vm.uiState.value.tournaments.first { it.id == createdId }.lifecycle
        )
        assertEquals(1, vm.uiState.value.matchResults.size)
        assertEquals("SANJAY_PRO", vm.uiState.value.leaderboard.first().gamerTag)

        // Support request flow
        vm.submitSupportRequest("Room Access", "Verify Slot", "Please check our squad slot.")
        val ticketId = vm.uiState.value.supportRequests.first().id
        vm.adminReplySupportRequest(ticketId, "Slot confirmed!", SupportStatus.RESOLVED)
        assertEquals(
            SupportStatus.RESOLVED,
            vm.uiState.value.supportRequests.first { it.id == ticketId }.status
        )
    }

    @Test
    fun `phonepe rupee utr flow and 10 to 10000 limits work securely`() = runTest(testDispatcher) {
        val smsService = FakeSmsOtpService()
        val vm = EsportsViewModel(
            adminAuthRepository = InMemoryAdminAuthRepository(),
            repository = InMemoryEsportsRepository(),
            smsOtpService = smsService
        )
        backgroundScope.launch(testDispatcher) { vm.uiState.collect {} }

        // Default official UPI and ₹10..₹10000 deposit/withdraw limits (₹1 = ₹1)
        assertEquals("9732066695@ibl", vm.uiState.value.upiSettings.adminUpiId)
        assertEquals("SANJAY MANDI", vm.uiState.value.upiSettings.displayName)
        assertTrue(vm.uiState.value.upiSettings.showOnWalletScreen)
        assertEquals(10, vm.uiState.value.withdrawalLimits.minDepositCoins)
        assertEquals(10000, vm.uiState.value.withdrawalLimits.maxDepositCoins)
        assertEquals(10, vm.uiState.value.withdrawalLimits.minCoins)
        assertEquals(10000, vm.uiState.value.withdrawalLimits.maxCoins)

        completeOtpRegister(vm, smsService, "sanjay@player.gg", "9732066695", "Player#2026")
        vm.updatePlayerProfileDetails("SANJAY_PRO", "5482910437", "TEAM SANJAY")
        vm.setupInitialAdmin("admin@sanjayesports.gg", "Sanjay#2026", "Sanjay#2026")

        // Out-of-range deposits rejected
        vm.submitDepositRequest(5, "123456789012")
        assertTrue(vm.uiState.value.depositRequests.isEmpty())
        vm.submitDepositRequest(10500, "123456789012")
        assertTrue(vm.uiState.value.depositRequests.isEmpty())

        // Invalid UTR rejected
        vm.submitDepositRequest(100, "12345")
        assertTrue(vm.uiState.value.depositRequests.isEmpty())

        // Valid ₹10 and ₹500 UTR deposits enter PENDING queue without unverified auto-credit
        vm.submitDepositRequest(10, "412345678901")
        vm.submitDepositRequest(500, "412345678902")
        assertEquals(2, vm.uiState.value.depositRequests.size)
        assertEquals(0, vm.uiState.value.player.coinBalance)

        // Duplicate UTR blocked
        vm.submitDepositRequest(500, "412345678902")
        assertEquals(2, vm.uiState.value.depositRequests.size)

        val validDepositId = vm.uiState.value.depositRequests.first { it.utrNumber == "412345678902" }.id
        val rejectedDepositId = vm.uiState.value.depositRequests.first { it.utrNumber == "412345678901" }.id

        // Admin verifies UTR and credits ₹500 (1:1)
        vm.adminProcessDepositRequest(validDepositId, approve = true, adminNote = "PhonePe credit confirmed")
        assertEquals(500, vm.uiState.value.player.coinBalance)
        assertEquals(
            DepositStatus.APPROVED,
            vm.uiState.value.depositRequests.first { it.id == validDepositId }.status
        )
        assertTrue(vm.uiState.value.coinTransactions.any { it.title.contains("412345678902") && it.isCredit && it.coins == 500 })

        // Admin rejects bogus UTR without crediting
        vm.adminProcessDepositRequest(rejectedDepositId, approve = false, adminNote = "UTR not received")
        assertEquals(500, vm.uiState.value.player.coinBalance)
        assertEquals(
            DepositStatus.REJECTED,
            vm.uiState.value.depositRequests.first { it.id == rejectedDepositId }.status
        )

        // ₹10 minimum withdrawal allowed and ₹10,000 max limit respected
        vm.submitWithdrawalRequest(10, "player@ibl")
        assertEquals(490, vm.uiState.value.player.coinBalance)
        assertEquals(1, vm.uiState.value.withdrawalRequests.size)
    }

    @Test
    fun `solo 48 and 16 slots lone wolf custom 1v1 live joining count and owner only admin access work`() = runTest(testDispatcher) {
        val smsService = FakeSmsOtpService()
        val vm = EsportsViewModel(
            adminAuthRepository = InMemoryAdminAuthRepository(),
            repository = InMemoryEsportsRepository(),
            smsOtpService = smsService
        )
        backgroundScope.launch(testDispatcher) { vm.uiState.collect {} }

        // Regular player does NOT see owner-only Admin Console entry
        completeOtpRegister(vm, smsService, "regular@player.gg", "9876543211", "Player@123")
        assertFalse(vm.uiState.value.isOwnerAccount)

        // Owner authenticates Admin & creates 48-slot Solo, 16-slot Solo, Lone Wolf, Custom, and 1v1 lobbies
        vm.setupInitialAdmin("sanjaymandi290@gmail.com", "Sanjay#2026", "Sanjay#2026")
        assertTrue(vm.uiState.value.adminSession.isAuthenticated)

        vm.adminSaveTournament(
            editingId = null,
            title = "SOLO 48 SINGLE",
            subtitle = "48 Players Single-Single",
            category = TournamentCategory.SOLO,
            map = GameMap.BERMUDA,
            entryCoins = 0,
            prizeCoins = 2000,
            perKillCoins = 20,
            maxSlots = 48,
            startTimeLabel = "8:00 PM",
            lifecycle = MatchLifecycle.UPCOMING,
            isFeatured = false
        )
        vm.adminSaveTournament(
            editingId = null,
            title = "SOLO 16 MINI",
            subtitle = "16 Players Single-Single",
            category = TournamentCategory.SOLO,
            map = GameMap.KALAHARI,
            entryCoins = 0,
            prizeCoins = 800,
            perKillCoins = 15,
            maxSlots = 16,
            startTimeLabel = "8:30 PM",
            lifecycle = MatchLifecycle.UPCOMING,
            isFeatured = false
        )
        vm.adminSaveTournament(
            editingId = null,
            title = "LONE WOLF CLASH",
            subtitle = "Iron Cage",
            category = TournamentCategory.LONE_WOLF,
            map = GameMap.IRON_CAGE,
            entryCoins = 0,
            prizeCoins = 300,
            perKillCoins = 10,
            maxSlots = 2,
            startTimeLabel = "9:00 PM",
            lifecycle = MatchLifecycle.UPCOMING,
            isFeatured = false
        )
        vm.adminSaveTournament(
            editingId = null,
            title = "CUSTOM ROOM PRO",
            subtitle = "Custom Room",
            category = TournamentCategory.CUSTOM,
            map = GameMap.CUSTOM_ROOM,
            entryCoins = 0,
            prizeCoins = 1500,
            perKillCoins = 25,
            maxSlots = 16,
            startTimeLabel = "9:30 PM",
            lifecycle = MatchLifecycle.UPCOMING,
            isFeatured = false
        )
        vm.adminSaveTournament(
            editingId = null,
            title = "1V1 KING DUEL",
            subtitle = "One vs One",
            category = TournamentCategory.ONE_VS_ONE,
            map = GameMap.CUSTOM_ROOM,
            entryCoins = 0,
            prizeCoins = 500,
            perKillCoins = 0,
            maxSlots = 2,
            startTimeLabel = "10:00 PM",
            lifecycle = MatchLifecycle.UPCOMING,
            isFeatured = true
        )

        assertEquals(5, vm.uiState.value.tournaments.size)
        val solo48Id = vm.uiState.value.tournaments.first { it.title == "SOLO 48 SINGLE" }.id
        val oneVsOneId = vm.uiState.value.tournaments.first { it.title == "1V1 KING DUEL" }.id

        // Regular player joins 48-slot Solo and 1v1 -> live joining counter updates
        vm.signOutAdmin()
        assertFalse(vm.uiState.value.isOwnerAccount)
        vm.confirmTournamentRegistration(solo48Id, "REG_ONE", "11223344", "IGNORED_TEAM")
        vm.confirmTournamentRegistration(oneVsOneId, "REG_ONE", "11223344", "IGNORED_TEAM")

        val solo48 = vm.uiState.value.tournaments.first { it.id == solo48Id }
        val oneVsOne = vm.uiState.value.tournaments.first { it.id == oneVsOneId }
        assertEquals(1, solo48.filledSlots)
        assertEquals(47, solo48.spotsLeft)
        assertEquals(1, oneVsOne.filledSlots)
        assertEquals(1, oneVsOne.spotsLeft)
        assertEquals(2, vm.uiState.value.totalJoinedPlayersCount)
        assertEquals("SOLO", vm.uiState.value.registrations.first { it.tournamentId == solo48Id }.teamName)
        assertEquals("1V1", vm.uiState.value.registrations.first { it.tournamentId == oneVsOneId }.teamName)

        // Owner account sees Admin access
        vm.logoutPlayer()
        completeOtpRegister(vm, smsService, "sanjaymandi290@gmail.com", "9732066695", "Owner@123")
        assertTrue(vm.uiState.value.isOwnerAccount)
    }

    @Test
    fun `telemetry downloads count first match tracking wallet totals and automated kill payouts work`() = runTest(testDispatcher) {
        val smsService = FakeSmsOtpService()
        val vm = EsportsViewModel(
            adminAuthRepository = InMemoryAdminAuthRepository(),
            repository = InMemoryEsportsRepository(),
            smsOtpService = smsService
        )
        backgroundScope.launch(testDispatcher) { vm.uiState.collect {} }

        // Install tracked on startup -> at least 1 download
        assertTrue(vm.uiState.value.totalDownloadsCount >= 1)

        // Register Player 1 (First-time player) and Player 2
        completeOtpRegister(vm, smsService, "p1@sanjay.gg", "9800000001", "Pass@1234")
        val p1Id = vm.uiState.value.player.id
        vm.logoutPlayer()
        completeOtpRegister(vm, smsService, "p2@sanjay.gg", "9800000002", "Pass@1234")
        val p2Id = vm.uiState.value.player.id
        assertTrue(vm.uiState.value.totalDownloadsCount >= 2)

        // Owner sets up Admin & creates a Solo match with ₹1000 prize and ₹25 per kill
        vm.setupInitialAdmin("sanjaymandi290@gmail.com", "Sanjay#2026", "Sanjay#2026")
        vm.adminSaveTournament(
            editingId = null,
            title = "AUTO KILL ARENA",
            subtitle = "Bermuda Auto Payout",
            category = TournamentCategory.SOLO,
            map = GameMap.BERMUDA,
            entryCoins = 0,
            prizeCoins = 1000,
            perKillCoins = 25,
            maxSlots = 16,
            startTimeLabel = "9:00 PM",
            lifecycle = MatchLifecycle.UPCOMING,
            isFeatured = false
        )
        val tourneyId = vm.uiState.value.tournaments.first { it.title == "AUTO KILL ARENA" }.id

        // Give P1 ₹200 manually via admin adjust so wallet holdings are verifiable
        vm.adminAdjustVirtualCoins(p1Id, 200, "Promo Credit")
        assertEquals(200, vm.uiState.value.totalWalletMoneyHeld)

        // P2 joins -> marked as FIRST MATCH
        vm.confirmTournamentRegistration(tourneyId, "ROOKIE_TWO", "22223333", "SOLO")
        val p2Reg = vm.uiState.value.registrations.first { it.playerId == p2Id && it.tournamentId == tourneyId }
        assertTrue(p2Reg.isFirstMatch)
        assertTrue(vm.uiState.value.firstMatchRegistrations.any { it.id == p2Reg.id })

        // P1 logs in and joins -> also FIRST MATCH since matchesPlayed == 0
        vm.logoutPlayer()
        completeOtpLogin(vm, smsService, "p1@sanjay.gg", "9800000001", "Pass@1234")
        vm.confirmTournamentRegistration(tourneyId, "ALPHA_ONE", "11112222", "SOLO")
        val p1Reg = vm.uiState.value.registrations.first { it.playerId == p1Id && it.tournamentId == tourneyId }
        assertTrue(p1Reg.isFirstMatch)

        // Admin records live kills for P1 first
        vm.adminRecordRegistrationKills(tourneyId, p1Reg.id, 4)
        val p1RegUpdated = vm.uiState.value.registrations.first { it.id == p1Reg.id }
        assertEquals(4, p1RegUpdated.killsCount)
        assertEquals(100, p1RegUpdated.killRewardCoins)
        assertEquals(4, vm.uiState.value.totalKillsRecorded)

        // Admin publishes detailed results: P1 = #1 Booyah with 5 kills (₹700 + ₹125 = ₹825), P2 = #2 Runner-up with 2 kills (₹300 + ₹50 = ₹350)
        vm.adminPublishMatchResult(
            tournamentId = tourneyId,
            winnerTag = "",
            runnerUpTag = "",
            topFraggerTag = "",
            topFraggerKills = 0,
            participantInputs = listOf(
                PlayerKillResultInput(registrationId = p1Reg.id, kills = 5, placementRank = 1),
                PlayerKillResultInput(registrationId = p2Reg.id, kills = 2, placementRank = 2)
            )
        )

        val p1After = vm.uiState.value.playerAccounts.first { it.id == p1Id }
        val p2After = vm.uiState.value.playerAccounts.first { it.id == p2Id }
        // P1: 200 initial + 700 Booyah + 125 (5*25) = 1025
        assertEquals(1025, p1After.coinBalance)
        assertEquals(5, p1After.totalKills)
        assertEquals(1, p1After.booyahs)
        assertEquals(1, p1After.matchesPlayed)

        // P2: 0 initial + 300 Runner-up + 50 (2*25) = 350
        assertEquals(350, p2After.coinBalance)
        assertEquals(2, p2After.totalKills)
        assertEquals(0, p2After.booyahs)
        assertEquals(1, p2After.matchesPlayed)

        // Total money held across all players = 1025 + 350 = 1375
        assertEquals(1375, vm.uiState.value.totalWalletMoneyHeld)
        assertEquals(7, vm.uiState.value.totalKillsRecorded)
        assertTrue(vm.uiState.value.leaderboard.any { it.gamerTag == "ALPHA_ONE" && it.totalKills == 5 && it.booyahs == 1 })
        assertTrue(vm.uiState.value.leaderboard.any { it.gamerTag == "ROOKIE_TWO" && it.totalKills == 2 })
    }
}
