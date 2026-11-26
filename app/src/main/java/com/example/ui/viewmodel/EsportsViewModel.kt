package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.AdminAuthRepository
import com.example.data.EsportsRepository
import com.example.data.Fast2SmsOtpService
import com.example.data.LocalSecureAdminAuthRepository
import com.example.data.RoomEsportsRepository
import com.example.data.SmsOtpService
import com.example.data.local.AppConfigEntity
import com.example.data.local.SanjayEsportsDatabase
import com.example.data.local.toProfile
import com.example.data.local.toUpiSettings
import com.example.data.local.toWithdrawalLimits
import com.example.model.AccountStatus
import com.example.model.AdminSessionState
import com.example.model.AdminTab
import com.example.model.CoinTransaction
import com.example.model.DepositRequest
import com.example.model.DepositStatus
import com.example.model.EsportsNotification
import com.example.model.EsportsUiState
import com.example.model.GameMap
import com.example.model.LeaderboardEntry
import com.example.model.MatchLifecycle
import com.example.model.MatchResultRecord
import com.example.model.PlayerAccount
import com.example.model.PlayerKillResultInput
import com.example.model.PlayerProfile
import com.example.model.PlayerSessionState
import com.example.model.RegistrationStatus
import com.example.model.SupportRequest
import com.example.model.SupportStatus
import com.example.model.Tournament
import com.example.model.TournamentCategory
import com.example.model.TournamentRegistration
import com.example.model.TournamentStatus
import com.example.model.WithdrawalRequest
import com.example.model.WithdrawalStatus
import com.example.util.PasswordSecurityHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

private data class PendingOtpChallenge(
    val isRegisterMode: Boolean,
    val email: String,
    val phoneNumber: String,
    val password: String,
    val referralCodeUsed: String,
    val otpSalt: String,
    val otpHash: String,
    val expiresAtMillis: Long,
    val resendAvailableAtMillis: Long,
    val attemptsRemaining: Int
)

private data class TransientUiState(
    val selectedCategory: TournamentCategory = TournamentCategory.ALL,
    val selectedMapFilter: GameMap? = null,
    val searchQuery: String = "",
    val playerAuthError: String? = null,
    val isSendingOtp: Boolean = false,
    val pendingOtpChallenge: PendingOtpChallenge? = null,
    val adminSession: AdminSessionState = AdminSessionState(),
    val selectedAdminTab: AdminTab = AdminTab.OVERVIEW,
    val selectedTournamentIdForSheet: String? = null,
    val pendingRegistrationTournamentId: String? = null,
    val showNotificationsSheet: Boolean = false,
    val snackbarMessage: String? = null
)

private data class PrimaryDbSnapshot(
    val player: PlayerProfile,
    val tournaments: List<Tournament>,
    val accounts: List<PlayerAccount>,
    val registrations: List<TournamentRegistration>,
    val leaderboard: List<LeaderboardEntry>
)

private data class SecondaryDbSnapshot(
    val matchResults: List<MatchResultRecord>,
    val coinTransactions: List<CoinTransaction>,
    val notifications: List<EsportsNotification>,
    val supportRequests: List<SupportRequest>,
    val depositRequests: List<DepositRequest>,
    val withdrawalRequests: List<WithdrawalRequest>
)

class EsportsViewModel(
    private val adminAuthRepository: AdminAuthRepository,
    private val repository: EsportsRepository,
    private val smsOtpService: SmsOtpService = Fast2SmsOtpService()
) : ViewModel() {

    private val transientState = MutableStateFlow(
        TransientUiState(
            adminSession = AdminSessionState(
                isConfigured = adminAuthRepository.isAdminConfigured(),
                authorizedAdminEmail = adminAuthRepository.getAuthorizedAdminEmail(),
                isAuthenticated = false
            )
        )
    )

    init {
        viewModelScope.launch {
            val current = repository.getAppConfig()
            if (!current.installTracked) {
                repository.upsertAppConfig(
                    current.copy(
                        installTracked = true,
                        appInstallCount = current.appInstallCount.coerceAtLeast(1)
                    )
                )
            }
        }
    }

    private val primaryFlow = combine(
        repository.playerProfile,
        repository.tournaments,
        repository.playerAccounts,
        repository.registrations,
        repository.leaderboard
    ) { player, tournaments, accounts, registrations, leaderboard ->
        PrimaryDbSnapshot(player, tournaments, accounts, registrations, leaderboard)
    }

    private val requestsPairFlow = combine(
        repository.depositRequests,
        repository.withdrawalRequests
    ) { deposits, withdrawals ->
        deposits to withdrawals
    }

    private val secondaryFlow = combine(
        repository.matchResults,
        repository.coinTransactions,
        repository.notifications,
        repository.supportRequests,
        requestsPairFlow
    ) { matchResults, coinTransactions, notifications, supportRequests, requestsPair ->
        SecondaryDbSnapshot(
            matchResults = matchResults,
            coinTransactions = coinTransactions,
            notifications = notifications,
            supportRequests = supportRequests,
            depositRequests = requestsPair.first,
            withdrawalRequests = requestsPair.second
        )
    }

    val uiState: StateFlow<EsportsUiState> = combine(
        primaryFlow,
        secondaryFlow,
        repository.appConfig,
        transientState
    ) { primary: PrimaryDbSnapshot, secondary: SecondaryDbSnapshot, config: AppConfigEntity, ui: TransientUiState ->
        val activePlayerId = config.loggedInPlayerId
        val activeAccount = primary.accounts.firstOrNull { it.id == activePlayerId }
        val resolvedPlayer = activeAccount?.toProfile() ?: PlayerProfile(id = "")
        val joinedIds = if (activeAccount == null) {
            emptySet()
        } else {
            primary.registrations
                .filter { it.playerId == activeAccount.id && it.status != RegistrationStatus.REJECTED }
                .map { it.tournamentId }
                .toSet()
        }
        val scopedTournaments = primary.tournaments.map { t ->
            t.copy(isJoined = activeAccount != null && t.id in joinedIds)
        }
        val scopedTransactions = if (activeAccount == null) {
            emptyList()
        } else {
            secondary.coinTransactions.filter { it.playerId == activeAccount.id || it.playerId.isBlank() }
        }

        EsportsUiState(
            player = resolvedPlayer,
            playerSession = PlayerSessionState(
                isAuthenticated = activeAccount != null,
                activePlayerId = activeAccount?.id.orEmpty(),
                authError = ui.playerAuthError,
                otpChallengeActive = ui.pendingOtpChallenge != null,
                otpIsRegisterMode = ui.pendingOtpChallenge?.isRegisterMode == true,
                pendingEmail = ui.pendingOtpChallenge?.email.orEmpty(),
                pendingPhoneNumber = ui.pendingOtpChallenge?.phoneNumber.orEmpty(),
                otpExpiresAtMillis = ui.pendingOtpChallenge?.expiresAtMillis ?: 0L,
                otpAttemptsRemaining = ui.pendingOtpChallenge?.attemptsRemaining ?: MAX_OTP_ATTEMPTS,
                resendAvailableAtMillis = ui.pendingOtpChallenge?.resendAvailableAtMillis ?: 0L,
                isSendingOtp = ui.isSendingOtp
            ),
            selectedCategory = ui.selectedCategory,
            selectedMapFilter = ui.selectedMapFilter,
            searchQuery = ui.searchQuery,
            tournaments = scopedTournaments,
            coinTransactions = scopedTransactions,
            playerAccounts = primary.accounts,
            registrations = primary.registrations,
            leaderboard = primary.leaderboard,
            matchResults = secondary.matchResults,
            notifications = secondary.notifications,
            supportRequests = secondary.supportRequests,
            upiSettings = config.toUpiSettings(),
            withdrawalLimits = config.toWithdrawalLimits(),
            depositRequests = secondary.depositRequests,
            withdrawalRequests = secondary.withdrawalRequests,
            adminSession = ui.adminSession,
            selectedAdminTab = ui.selectedAdminTab,
            selectedTournamentForSheet = ui.selectedTournamentIdForSheet?.let { id ->
                scopedTournaments.firstOrNull { it.id == id }
            },
            pendingRegistrationTournament = ui.pendingRegistrationTournamentId?.let { id ->
                scopedTournaments.firstOrNull { it.id == id }
            },
            showNotificationsSheet = ui.showNotificationsSheet,
            notificationsEnabled = config.notificationsEnabled,
            appInstallCount = config.appInstallCount,
            snackbarMessage = ui.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = EsportsUiState(
            adminSession = AdminSessionState(
                isConfigured = adminAuthRepository.isAdminConfigured(),
                authorizedAdminEmail = adminAuthRepository.getAuthorizedAdminEmail(),
                isAuthenticated = false
            )
        )
    )

    // --- Player Authentication (Email + Phone Number + Password + Phone OTP) ---

    fun requestRegisterOtp(
        email: String,
        phoneNumber: String,
        password: String,
        confirmPassword: String,
        referralCode: String = ""
    ) {
        if (transientState.value.isSendingOtp) return
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = phoneNumber.filter(Char::isDigit)
        val cleanRef = referralCode.trim().uppercase()
        if (!EMAIL_REGEX.matches(cleanEmail)) {
            transientState.update { it.copy(playerAuthError = "Enter a valid email address.") }
            return
        }
        if (cleanPhone.length != 10) {
            transientState.update { it.copy(playerAuthError = "Enter a valid 10-digit mobile number.") }
            return
        }
        if (password.length < 6) {
            transientState.update { it.copy(playerAuthError = "Password must be at least 6 characters.") }
            return
        }
        if (password != confirmPassword) {
            transientState.update { it.copy(playerAuthError = "Passwords do not match.") }
            return
        }

        viewModelScope.launch {
            val eligibility = repository.checkRegistrationEligibility(cleanEmail, cleanPhone, cleanRef)
            eligibility.fold(
                onSuccess = { verifiedRef ->
                    issueOtpChallenge(
                        isRegisterMode = true,
                        email = cleanEmail,
                        phoneNumber = cleanPhone,
                        password = password,
                        referralCodeUsed = verifiedRef
                    )
                },
                onFailure = { err ->
                    transientState.update {
                        it.copy(playerAuthError = err.message ?: "Unable to verify registration details.")
                    }
                }
            )
        }
    }

    fun requestLoginOtp(
        email: String,
        phoneNumber: String,
        password: String
    ) {
        if (transientState.value.isSendingOtp) return
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = phoneNumber.filter(Char::isDigit)
        if (!EMAIL_REGEX.matches(cleanEmail)) {
            transientState.update { it.copy(playerAuthError = "Enter your registered email address.") }
            return
        }
        if (cleanPhone.length != 10) {
            transientState.update { it.copy(playerAuthError = "Enter your 10-digit registered mobile number.") }
            return
        }
        if (password.isBlank()) {
            transientState.update { it.copy(playerAuthError = "Enter your password.") }
            return
        }

        viewModelScope.launch {
            val res = repository.authenticatePlayerAccount(cleanEmail, cleanPhone, password)
            res.fold(
                onSuccess = {
                    issueOtpChallenge(
                        isRegisterMode = false,
                        email = cleanEmail,
                        phoneNumber = cleanPhone,
                        password = password,
                        referralCodeUsed = ""
                    )
                },
                onFailure = { err ->
                    transientState.update {
                        it.copy(playerAuthError = err.message ?: "Invalid email, phone number, or password.")
                    }
                }
            )
        }
    }

    fun verifyOtpAndCompleteAuth(otpInput: String) {
        val challenge = transientState.value.pendingOtpChallenge
        if (challenge == null) {
            transientState.update { it.copy(playerAuthError = "Request a phone OTP first.") }
            return
        }
        val cleanOtp = otpInput.filter(Char::isDigit)
        if (cleanOtp.length != 6) {
            transientState.update { it.copy(playerAuthError = "Enter the 6-digit phone OTP.") }
            return
        }
        val now = System.currentTimeMillis()
        if (now > challenge.expiresAtMillis) {
            transientState.update {
                it.copy(
                    pendingOtpChallenge = null,
                    playerAuthError = "OTP expired. Please request a new 6-digit OTP."
                )
            }
            return
        }

        val matches = PasswordSecurityHelper.verifyPassword(
            password = cleanOtp,
            saltHex = challenge.otpSalt,
            expectedHashHex = challenge.otpHash
        )
        if (!matches) {
            val remaining = (challenge.attemptsRemaining - 1).coerceAtLeast(0)
            if (remaining <= 0) {
                transientState.update {
                    it.copy(
                        pendingOtpChallenge = null,
                        playerAuthError = "Too many invalid OTP attempts. Request a fresh OTP."
                    )
                }
            } else {
                transientState.update {
                    it.copy(
                        pendingOtpChallenge = challenge.copy(attemptsRemaining = remaining),
                        playerAuthError = "Incorrect OTP. $remaining attempts left."
                    )
                }
            }
            return
        }

        // Single-use OTP consumption before completing auth
        transientState.update { it.copy(pendingOtpChallenge = null, playerAuthError = null) }

        viewModelScope.launch {
            if (challenge.isRegisterMode) {
                val bonusInr = uiState.value.withdrawalLimits.referralBonusCoins
                val res = repository.registerPlayerAccount(
                    email = challenge.email,
                    phoneNumber = challenge.phoneNumber,
                    password = challenge.password,
                    referralCodeUsed = challenge.referralCodeUsed,
                    referralBonusInr = bonusInr
                )
                res.fold(
                    onSuccess = { account ->
                        val currentConfig = repository.getAppConfig()
                        val nextInstallCount = maxOf(
                            currentConfig.appInstallCount,
                            uiState.value.playerAccounts.size + 1
                        )
                        repository.upsertAppConfig(
                            currentConfig.copy(
                                loggedInPlayerId = account.id,
                                installTracked = true,
                                appInstallCount = nextInstallCount
                            )
                        )
                        val refNote = if (account.referredByCode.isNotBlank() && bonusInr > 0) {
                            " • Referrer credited ₹$bonusInr!"
                        } else {
                            ""
                        }
                        transientState.update {
                            it.copy(
                                playerAuthError = null,
                                pendingOtpChallenge = null,
                                snackbarMessage = "Phone OTP verified! Your Referral Code: ${account.referralCode}$refNote"
                            )
                        }
                    },
                    onFailure = { err ->
                        transientState.update {
                            it.copy(playerAuthError = err.message ?: "Registration failed.")
                        }
                    }
                )
            } else {
                val res = repository.authenticatePlayerAccount(
                    email = challenge.email,
                    phoneNumber = challenge.phoneNumber,
                    password = challenge.password
                )
                res.fold(
                    onSuccess = { account ->
                        val currentConfig = repository.getAppConfig()
                        repository.upsertAppConfig(currentConfig.copy(loggedInPlayerId = account.id))
                        transientState.update {
                            it.copy(
                                playerAuthError = null,
                                pendingOtpChallenge = null,
                                snackbarMessage = "OTP verified! Welcome back${if (account.gamerTag.isNotBlank()) ", ${account.gamerTag}" else ""}!"
                            )
                        }
                    },
                    onFailure = { err ->
                        transientState.update {
                            it.copy(playerAuthError = err.message ?: "Login verification failed.")
                        }
                    }
                )
            }
        }
    }

    fun resendOtp() {
        if (transientState.value.isSendingOtp) return
        val challenge = transientState.value.pendingOtpChallenge ?: return
        val now = System.currentTimeMillis()
        if (now < challenge.resendAvailableAtMillis) {
            val waitSec = ((challenge.resendAvailableAtMillis - now) / 1000L).coerceAtLeast(1L)
            transientState.update {
                it.copy(playerAuthError = "Wait ${waitSec}s before requesting a new OTP.")
            }
            return
        }
        viewModelScope.launch {
            issueOtpChallenge(
                isRegisterMode = challenge.isRegisterMode,
                email = challenge.email,
                phoneNumber = challenge.phoneNumber,
                password = challenge.password,
                referralCodeUsed = challenge.referralCodeUsed
            )
        }
    }

    fun cancelOtpChallenge() {
        transientState.update {
            it.copy(
                pendingOtpChallenge = null,
                playerAuthError = null,
                isSendingOtp = false
            )
        }
    }

    private suspend fun issueOtpChallenge(
        isRegisterMode: Boolean,
        email: String,
        phoneNumber: String,
        password: String,
        referralCodeUsed: String
    ) {
        transientState.update { it.copy(isSendingOtp = true, playerAuthError = null) }
        val otp = PasswordSecurityHelper.generateSixDigitOtp()
        val salt = PasswordSecurityHelper.generateSaltHex()
        val hash = PasswordSecurityHelper.hashPasswordHex(otp, salt)
        val smsResult = smsOtpService.sendOtpSms(phoneNumber, otp)
        smsResult.fold(
            onSuccess = {
                val now = System.currentTimeMillis()
                val challenge = PendingOtpChallenge(
                    isRegisterMode = isRegisterMode,
                    email = email,
                    phoneNumber = phoneNumber,
                    password = password,
                    referralCodeUsed = referralCodeUsed,
                    otpSalt = salt,
                    otpHash = hash,
                    expiresAtMillis = now + OTP_EXPIRY_MS,
                    resendAvailableAtMillis = now + OTP_RESEND_COOLDOWN_MS,
                    attemptsRemaining = MAX_OTP_ATTEMPTS
                )
                transientState.update {
                    it.copy(
                        isSendingOtp = false,
                        pendingOtpChallenge = challenge,
                        playerAuthError = null,
                        snackbarMessage = "6-digit OTP sent via SMS to +91 $phoneNumber"
                    )
                }
            },
            onFailure = { err ->
                transientState.update {
                    it.copy(
                        isSendingOtp = false,
                        playerAuthError = err.message ?: "Unable to send SMS OTP. Please try again."
                    )
                }
            }
        )
    }

    fun logoutPlayer() {
        viewModelScope.launch {
            val currentConfig = repository.getAppConfig()
            repository.upsertAppConfig(currentConfig.copy(loggedInPlayerId = ""))
            transientState.update {
                it.copy(
                    playerAuthError = null,
                    pendingOtpChallenge = null,
                    selectedTournamentIdForSheet = null,
                    pendingRegistrationTournamentId = null,
                    showNotificationsSheet = false,
                    snackbarMessage = "Logged out successfully."
                )
            }
        }
    }

    fun clearPlayerAuthError() {
        transientState.update { it.copy(playerAuthError = null) }
    }

    // --- Player & Home Actions ---

    fun selectCategory(category: TournamentCategory) {
        transientState.update { it.copy(selectedCategory = category) }
    }

    fun selectMapFilter(map: GameMap?) {
        transientState.update { current ->
            val next = if (current.selectedMapFilter == map) null else map
            current.copy(selectedMapFilter = next)
        }
    }

    fun updateSearchQuery(query: String) {
        transientState.update { it.copy(searchQuery = query) }
    }

    fun openTournamentDetails(tournament: Tournament) {
        transientState.update { it.copy(selectedTournamentIdForSheet = tournament.id) }
    }

    fun dismissTournamentDetails() {
        transientState.update { it.copy(selectedTournamentIdForSheet = null) }
    }

    fun openNotificationsSheet() {
        transientState.update { it.copy(showNotificationsSheet = true) }
    }

    fun dismissNotificationsSheet() {
        transientState.update { it.copy(showNotificationsSheet = false) }
    }

    fun startTournamentRegistration(tournamentId: String) {
        val state = uiState.value
        if (!state.playerSession.isAuthenticated) {
            postSnackbar("Please login to join tournaments.")
            return
        }
        val target = state.tournaments.firstOrNull { it.id == tournamentId } ?: return
        val playerAccount = state.playerAccounts.firstOrNull { it.id == state.player.id }
        if (playerAccount?.status == AccountStatus.BANNED) {
            postSnackbar("Account banned: ${playerAccount.banReason.ifBlank { "Contact Support" }}")
            return
        }
        if (playerAccount?.status == AccountStatus.SUSPENDED) {
            postSnackbar("Account temporarily suspended.")
            return
        }
        if (target.isJoined) {
            postSnackbar("Already registered for ${target.title}")
            return
        }
        if (target.lifecycle == MatchLifecycle.COMPLETED) {
            postSnackbar("${target.title} has already finished.")
            return
        }
        if (target.spotsLeft <= 0) {
            postSnackbar("Lobby is full for ${target.title}")
            return
        }
        transientState.update {
            it.copy(
                pendingRegistrationTournamentId = target.id,
                selectedTournamentIdForSheet = null
            )
        }
    }

    fun dismissTournamentRegistration() {
        transientState.update { it.copy(pendingRegistrationTournamentId = null) }
    }

    fun confirmTournamentRegistration(
        tournamentId: String,
        gamerTag: String,
        freeFireUid: String,
        teamName: String,
        teamDetails: String = ""
    ) {
        val cleanIgn = gamerTag.trim().uppercase()
        val cleanUid = freeFireUid.trim()
        if (cleanIgn.length < 2 || cleanUid.length < 6) {
            postSnackbar("Enter a valid Game Name (IGN) and Free Fire UID (min 6 digits).")
            return
        }

        val state = uiState.value
        if (!state.playerSession.isAuthenticated) {
            transientState.update { it.copy(pendingRegistrationTournamentId = null) }
            postSnackbar("Please login first.")
            return
        }
        val target = state.tournaments.firstOrNull { it.id == tournamentId } ?: return
        val playerAccount = state.playerAccounts.firstOrNull { it.id == state.player.id } ?: return
        if (playerAccount.status == AccountStatus.BANNED || playerAccount.status == AccountStatus.SUSPENDED) {
            transientState.update { it.copy(pendingRegistrationTournamentId = null) }
            postSnackbar("Your account is restricted from joining tournaments.")
            return
        }
        if (target.isJoined) {
            transientState.update { it.copy(pendingRegistrationTournamentId = null) }
            postSnackbar("Already registered for ${target.title}")
            return
        }
        if (target.spotsLeft <= 0) {
            transientState.update { it.copy(pendingRegistrationTournamentId = null) }
            postSnackbar("Lobby is full for ${target.title}")
            return
        }
        if (state.player.coinBalance < target.entryCoins) {
            transientState.update { it.copy(pendingRegistrationTournamentId = null) }
            postSnackbar("Need ₹${target.entryCoins - state.player.coinBalance} more in wallet to enter.")
            return
        }

        val nextSlot = (target.filledSlots + 1).coerceAtMost(target.maxSlots)
        val updatedTournament = target.copy(
            filledSlots = nextSlot,
            isJoined = true,
            status = if (nextSlot >= target.maxSlots || target.spotsLeft <= 6) {
                if (target.lifecycle == MatchLifecycle.ONGOING) TournamentStatus.LIVE else TournamentStatus.FILLING_FAST
            } else {
                target.status
            }
        )
        val updatedBalance = state.player.coinBalance - target.entryCoins
        val resolvedTeam = if (target.category.isSinglePlayerMode) {
            target.category.label
        } else {
            teamName.trim().ifBlank { state.player.clanName.ifBlank { cleanIgn } }
        }
        val cleanTeamDetails = teamDetails.trim()

        val updatedClan = if (!target.category.isSinglePlayerMode && state.player.clanName.isBlank()) {
            resolvedTeam
        } else {
            state.player.clanName
        }

        val updatedAccount = playerAccount.copy(
            gamerTag = cleanIgn,
            freeFireUid = cleanUid,
            coinBalance = updatedBalance,
            clanName = updatedClan
        )

        val isFirstMatch = playerAccount.matchesPlayed == 0 &&
            state.registrations.none {
                it.playerId == playerAccount.id && it.status != RegistrationStatus.REJECTED
            }

        val newRegistration = TournamentRegistration(
            id = nextUniqueId("reg"),
            tournamentId = target.id,
            tournamentTitle = target.title,
            playerId = playerAccount.id,
            gamerTag = cleanIgn,
            freeFireUid = cleanUid,
            teamName = resolvedTeam,
            teamDetails = cleanTeamDetails,
            category = target.category,
            slotNumber = nextSlot,
            status = RegistrationStatus.APPROVED,
            registeredAtLabel = "Just now",
            isFirstMatch = isFirstMatch
        )

        viewModelScope.launch {
            repository.upsertTournament(updatedTournament)
            repository.upsertPlayerAccount(updatedAccount)
            repository.upsertRegistration(newRegistration)
            if (target.entryCoins > 0) {
                repository.insertCoinTransaction(
                    CoinTransaction(
                        id = nextUniqueId("tx"),
                        playerId = playerAccount.id,
                        title = "Match Entry • ${target.title}",
                        timestamp = "Just now",
                        coins = target.entryCoins,
                        isCredit = false
                    )
                )
            }
            transientState.update {
                it.copy(
                    pendingRegistrationTournamentId = null,
                    snackbarMessage = "Registered Slot #$nextSlot for ${target.title}!"
                )
            }
        }
    }

    fun updatePlayerProfileDetails(gamerTag: String, freeFireUid: String, clanName: String) {
        val state = uiState.value
        val existingAccount = state.playerAccounts.firstOrNull { it.id == state.player.id }
        if (!state.playerSession.isAuthenticated || existingAccount == null) {
            postSnackbar("Please login first.")
            return
        }
        val cleanTag = gamerTag.trim().uppercase()
        val cleanUid = freeFireUid.trim()
        if (cleanTag.length < 2 || cleanUid.length < 6) {
            postSnackbar("Enter valid Game Name (IGN) and Free Fire UID (min 6 digits).")
            return
        }
        val updatedAccount = existingAccount.copy(
            gamerTag = cleanTag,
            freeFireUid = cleanUid,
            clanName = clanName.trim().uppercase()
        )

        viewModelScope.launch {
            repository.upsertPlayerAccount(updatedAccount)
            postSnackbar("Player IGN & UID saved.")
        }
    }

    fun submitDepositRequest(coinsRequested: Int, utrNumber: String) {
        val state = uiState.value
        val existingAccount = state.playerAccounts.firstOrNull { it.id == state.player.id }
        if (!state.playerSession.isAuthenticated || existingAccount == null) {
            postSnackbar("Please login before adding money.")
            return
        }
        val cleanUtr = utrNumber.trim().filter(Char::isDigit)
        val limits = state.withdrawalLimits
        if (coinsRequested < limits.minDepositCoins || coinsRequested > limits.maxDepositCoins) {
            postSnackbar("Add money must be between ₹${limits.minDepositCoins} and ₹${limits.maxDepositCoins}.")
            return
        }
        if (!UTR_REGEX.matches(cleanUtr)) {
            postSnackbar("Enter a valid 12-digit PhonePe / UPI UTR number.")
            return
        }
        if (state.depositRequests.any { it.utrNumber == cleanUtr }) {
            postSnackbar("This UTR number ($cleanUtr) has already been submitted.")
            return
        }

        val targetUpi = state.upiSettings.adminUpiId.ifBlank { "9732066695@ibl" }
        val displayTag = existingAccount.gamerTag.ifBlank { existingAccount.email.substringBefore("@").uppercase() }

        val depositReq = DepositRequest(
            id = nextUniqueId("dep"),
            playerId = existingAccount.id,
            gamerTag = displayTag,
            freeFireUid = existingAccount.freeFireUid.ifBlank { existingAccount.phoneNumber },
            coinsRequested = coinsRequested,
            utrNumber = cleanUtr,
            upiIdPaidTo = targetUpi,
            status = DepositStatus.PENDING,
            adminNote = "Pending Admin PhonePe UTR verification",
            requestedAtLabel = "Just now"
        )

        viewModelScope.launch {
            if (repository.isUtrAlreadyUsed(cleanUtr)) {
                postSnackbar("This UTR number ($cleanUtr) has already been submitted.")
                return@launch
            }
            repository.upsertDepositRequest(depositReq)
            postSnackbar("UTR $cleanUtr submitted for ₹$coinsRequested. Pending verification.")
        }
    }

    fun submitWithdrawalRequest(coinsRequested: Int, destinationUpiId: String) {
        val state = uiState.value
        val existingAccount = state.playerAccounts.firstOrNull { it.id == state.player.id }
        if (!state.playerSession.isAuthenticated || existingAccount == null) {
            postSnackbar("Please login to withdraw.")
            return
        }
        val cleanUpi = destinationUpiId.trim().lowercase()
        if (!isValidUpiId(cleanUpi)) {
            postSnackbar("Enter a valid UPI ID (e.g. name@ibl / name@ybl).")
            return
        }

        val limits = state.withdrawalLimits
        if (coinsRequested < limits.minCoins || coinsRequested > limits.maxCoins) {
            postSnackbar("Withdrawal must be between ₹${limits.minCoins} and ₹${limits.maxCoins}.")
            return
        }
        val pendingForPlayer = state.withdrawalRequests.count {
            it.playerId == existingAccount.id && it.status == WithdrawalStatus.PENDING
        }
        if (pendingForPlayer >= limits.dailyRequestLimit) {
            postSnackbar("Daily pending request limit (${limits.dailyRequestLimit}) reached.")
            return
        }
        if (existingAccount.coinBalance < coinsRequested) {
            postSnackbar("Insufficient balance (₹${existingAccount.coinBalance} available).")
            return
        }

        val nextBalance = existingAccount.coinBalance - coinsRequested
        val updatedAccount = existingAccount.copy(coinBalance = nextBalance)
        val displayTag = existingAccount.gamerTag.ifBlank { existingAccount.email.substringBefore("@").uppercase() }

        val newReq = WithdrawalRequest(
            id = nextUniqueId("wd"),
            playerId = existingAccount.id,
            gamerTag = displayTag,
            freeFireUid = existingAccount.freeFireUid.ifBlank { existingAccount.phoneNumber },
            destinationUpiId = cleanUpi,
            coinsRequested = coinsRequested,
            status = WithdrawalStatus.PENDING,
            adminNote = "Queued for Admin UPI payout",
            requestedAtLabel = "Just now"
        )
        val newTx = CoinTransaction(
            id = nextUniqueId("tx"),
            playerId = existingAccount.id,
            title = "Withdraw Request ($cleanUpi)",
            timestamp = "Just now",
            coins = coinsRequested,
            isCredit = false
        )

        viewModelScope.launch {
            repository.upsertPlayerAccount(updatedAccount)
            repository.upsertWithdrawalRequest(newReq)
            repository.insertCoinTransaction(newTx)
            postSnackbar("Withdrawal request for ₹$coinsRequested submitted to Admin queue.")
        }
    }

    fun submitSupportRequest(category: String, subject: String, message: String) {
        val cleanSubject = subject.trim()
        val cleanMessage = message.trim()
        if (cleanSubject.length < 3 || cleanMessage.length < 6) {
            postSnackbar("Please enter a valid subject and message.")
            return
        }
        val state = uiState.value
        val request = SupportRequest(
            id = nextUniqueId("sup"),
            playerId = state.player.id,
            gamerTag = state.player.gamerTag.ifBlank { "PLAYER" },
            freeFireUid = state.player.freeFireUid.ifBlank { "Unset" },
            category = category,
            subject = cleanSubject,
            message = cleanMessage,
            status = SupportStatus.OPEN,
            createdAtLabel = "Just now"
        )
        viewModelScope.launch {
            repository.upsertSupportRequest(request)
            postSnackbar("Support ticket submitted to SANJAY ESPORTS Admins.")
        }
    }

    fun toggleNotifications() {
        viewModelScope.launch {
            val current = repository.getAppConfig()
            val next = !current.notificationsEnabled
            repository.upsertAppConfig(current.copy(notificationsEnabled = next))
            postSnackbar(if (next) "Match alerts enabled" else "Match alerts muted")
        }
    }

    fun clearSnackbarMessage() {
        transientState.update { it.copy(snackbarMessage = null) }
    }

    // --- Secure Admin Authentication ---

    fun setupInitialAdmin(email: String, passcode: String, confirmPasscode: String) {
        if (passcode != confirmPasscode) {
            transientState.update {
                it.copy(adminSession = it.adminSession.copy(authError = "Passcodes do not match."))
            }
            return
        }
        val result = adminAuthRepository.configureInitialAdmin(email, passcode)
        result.fold(
            onSuccess = { configuredEmail ->
                transientState.update {
                    it.copy(
                        adminSession = AdminSessionState(
                            isConfigured = true,
                            authorizedAdminEmail = configuredEmail,
                            isAuthenticated = true,
                            failedAttempts = 0,
                            lockoutUntilMillis = 0L,
                            authError = null
                        ),
                        snackbarMessage = "Admin security vault initialized for $configuredEmail"
                    )
                }
            },
            onFailure = { error ->
                transientState.update {
                    it.copy(
                        adminSession = it.adminSession.copy(
                            authError = error.message ?: "Unable to configure admin security."
                        )
                    )
                }
            }
        )
    }

    fun authenticateAdmin(email: String, passcode: String) {
        val now = System.currentTimeMillis()
        val session = transientState.value.adminSession
        if (session.lockoutUntilMillis > now) {
            val secondsLeft = ((session.lockoutUntilMillis - now) / 1000L).coerceAtLeast(1L)
            transientState.update {
                it.copy(
                    adminSession = it.adminSession.copy(
                        authError = "Too many failed attempts. Retry in ${secondsLeft}s."
                    )
                )
            }
            return
        }

        val result = adminAuthRepository.verifyAdminCredentials(email, passcode)
        result.fold(
            onSuccess = { authorizedEmail ->
                transientState.update {
                    it.copy(
                        adminSession = it.adminSession.copy(
                            isConfigured = true,
                            authorizedAdminEmail = authorizedEmail,
                            isAuthenticated = true,
                            failedAttempts = 0,
                            lockoutUntilMillis = 0L,
                            authError = null
                        ),
                        snackbarMessage = "Admin session authenticated."
                    )
                }
            },
            onFailure = { error ->
                val nextAttempts = session.failedAttempts + 1
                val lockoutUntil = if (nextAttempts >= MAX_FAILED_ATTEMPTS) {
                    now + LOCKOUT_DURATION_MS
                } else {
                    0L
                }
                val errorText = if (lockoutUntil > 0L) {
                    "Access locked for 30s after $MAX_FAILED_ATTEMPTS failed attempts."
                } else {
                    "${error.message ?: "Unauthorized credentials."} (${MAX_FAILED_ATTEMPTS - nextAttempts} attempts left)"
                }
                transientState.update {
                    it.copy(
                        adminSession = it.adminSession.copy(
                            isAuthenticated = false,
                            failedAttempts = if (lockoutUntil > 0L) 0 else nextAttempts,
                            lockoutUntilMillis = lockoutUntil,
                            authError = errorText
                        )
                    )
                }
            }
        )
    }

    fun clearAdminAuthError() {
        transientState.update { it.copy(adminSession = it.adminSession.copy(authError = null)) }
    }

    fun signOutAdmin() {
        transientState.update {
            it.copy(
                adminSession = it.adminSession.copy(isAuthenticated = false, authError = null),
                selectedAdminTab = AdminTab.OVERVIEW,
                snackbarMessage = "Admin session locked."
            )
        }
    }

    fun selectAdminTab(tab: AdminTab) {
        if (!requireAdminAuthorized()) return
        transientState.update { it.copy(selectedAdminTab = tab) }
    }

    fun rotateAdminPasscode(currentPasscode: String, newPasscode: String, confirmPasscode: String) {
        if (!requireAdminAuthorized()) return
        if (newPasscode != confirmPasscode) {
            postSnackbar("New passcodes do not match.")
            return
        }
        val res = adminAuthRepository.updateAdminPasscode(currentPasscode, newPasscode)
        res.fold(
            onSuccess = { postSnackbar("Admin passcode rotated securely.") },
            onFailure = { err -> postSnackbar(err.message ?: "Passcode update failed.") }
        )
    }

    // --- Admin Tournament Management ---

    fun adminSaveTournament(
        editingId: String?,
        title: String,
        subtitle: String,
        category: TournamentCategory,
        map: GameMap,
        entryCoins: Int,
        prizeCoins: Int,
        perKillCoins: Int,
        maxSlots: Int,
        startTimeLabel: String,
        lifecycle: MatchLifecycle,
        isFeatured: Boolean
    ) {
        if (!requireAdminAuthorized()) return
        if (category == TournamentCategory.ALL) return
        val cleanTitle = title.trim().uppercase()
        if (cleanTitle.length < 3 || maxSlots < 2) {
            postSnackbar("Enter a valid tournament title and slot count.")
            return
        }

        val artwork = when (map) {
            GameMap.CLASH_DOCK, GameMap.NEXERRA, GameMap.IRON_CAGE, GameMap.CUSTOM_ROOM -> R.drawable.img_clash_arena
            else -> if (isFeatured) R.drawable.img_featured_banner else R.drawable.img_bermuda_arena
        }
        val status = when (lifecycle) {
            MatchLifecycle.ONGOING -> TournamentStatus.LIVE
            MatchLifecycle.COMPLETED -> TournamentStatus.COMPLETED
            MatchLifecycle.UPCOMING -> TournamentStatus.OPEN
        }
        val countdown = when (lifecycle) {
            MatchLifecycle.ONGOING -> "LIVE NOW"
            MatchLifecycle.COMPLETED -> "FINISHED"
            MatchLifecycle.UPCOMING -> "OPEN"
        }

        val currentTournaments = uiState.value.tournaments
        val clearedFeatured = if (isFeatured) {
            currentTournaments.filter { it.isFeatured && it.id != editingId }.map { it.copy(isFeatured = false) }
        } else {
            emptyList()
        }

        val targetTournament = if (editingId == null) {
            Tournament(
                id = nextUniqueId("ff_${category.name.lowercase()}"),
                title = cleanTitle,
                subtitle = subtitle.trim().ifBlank { "${category.label} Arena • $maxSlots Slots" },
                category = category,
                map = map,
                perspective = "TPP",
                entryCoins = entryCoins.coerceAtLeast(0),
                prizeCoins = prizeCoins.coerceAtLeast(0),
                perKillCoins = perKillCoins.coerceAtLeast(0),
                filledSlots = 0,
                maxSlots = maxSlots.coerceIn(2, 100),
                startTimeLabel = startTimeLabel.trim().ifBlank { "Tonight, 9:00 PM" },
                countdownLabel = countdown,
                status = status,
                lifecycle = lifecycle,
                isFeatured = isFeatured,
                artworkRes = artwork,
                rules = listOf(
                    "Mode: ${category.label} ($maxSlots Slots) • 1:1 Rupees (₹1 = ₹1).",
                    "Room ID & Password appear in Matches once published by Admin.",
                    "Fair play anti-cheat policy strictly enforced."
                )
            )
        } else {
            val existing = currentTournaments.firstOrNull { it.id == editingId } ?: return
            existing.copy(
                title = cleanTitle,
                subtitle = subtitle.trim().ifBlank { existing.subtitle },
                category = category,
                map = map,
                entryCoins = entryCoins.coerceAtLeast(0),
                prizeCoins = prizeCoins.coerceAtLeast(0),
                perKillCoins = perKillCoins.coerceAtLeast(0),
                maxSlots = maxSlots.coerceIn(existing.filledSlots.coerceAtLeast(2), 100),
                startTimeLabel = startTimeLabel.trim().ifBlank { existing.startTimeLabel },
                status = status,
                lifecycle = lifecycle,
                countdownLabel = countdown,
                isFeatured = isFeatured,
                artworkRes = artwork
            )
        }

        viewModelScope.launch {
            if (clearedFeatured.isNotEmpty()) {
                repository.upsertTournaments(clearedFeatured)
            }
            repository.upsertTournament(targetTournament)
            postSnackbar(
                if (editingId == null) "Created $cleanTitle (${category.label})" else "Updated $cleanTitle"
            )
        }
    }

    fun adminDeleteTournament(tournamentId: String) {
        if (!requireAdminAuthorized()) return
        val removed = uiState.value.tournaments.firstOrNull { it.id == tournamentId }
        viewModelScope.launch {
            repository.deleteTournament(tournamentId)
            postSnackbar(removed?.let { "Deleted ${it.title}" } ?: "Tournament deleted")
        }
    }

    fun adminSetRoomCredentials(
        tournamentId: String,
        roomId: String,
        roomPassword: String,
        publishNow: Boolean
    ) {
        if (!requireAdminAuthorized()) return
        val cleanRoomId = roomId.trim()
        val cleanPassword = roomPassword.trim()
        if (cleanRoomId.length < 4 || cleanPassword.length < 3) {
            postSnackbar("Enter a valid Room ID and Password.")
            return
        }

        val target = uiState.value.tournaments.firstOrNull { it.id == tournamentId } ?: return
        val updated = target.copy(
            roomId = cleanRoomId,
            roomPassword = cleanPassword,
            isRoomPublished = publishNow,
            lifecycle = if (publishNow && target.lifecycle == MatchLifecycle.UPCOMING) {
                MatchLifecycle.ONGOING
            } else {
                target.lifecycle
            },
            status = if (publishNow) TournamentStatus.LIVE else target.status,
            countdownLabel = if (publishNow) "ROOM LIVE" else target.countdownLabel
        )

        viewModelScope.launch {
            repository.upsertTournament(updated)
            if (publishNow) {
                repository.insertNotification(
                    EsportsNotification(
                        id = nextUniqueId("notif_room"),
                        title = "${target.title} Room Published!",
                        message = "Room ID & Password are now unlocked in the Matches tab for registered players.",
                        audienceLabel = "Lobby Players",
                        timestampLabel = "Just now",
                        isImportant = true
                    )
                )
            }
            postSnackbar(
                if (publishNow) "Room credentials published for ${target.title}"
                else "Room credentials saved as draft"
            )
        }
    }

    // --- Admin Registrations ---

    fun adminUpdateRegistrationStatus(registrationId: String, newStatus: RegistrationStatus) {
        if (!requireAdminAuthorized()) return
        val state = uiState.value
        val target = state.registrations.firstOrNull { it.id == registrationId } ?: return
        val updatedReg = target.copy(status = newStatus)
        val tournament = state.tournaments.firstOrNull { it.id == target.tournamentId }

        viewModelScope.launch {
            repository.upsertRegistration(updatedReg)
            if (tournament != null) {
                if (newStatus == RegistrationStatus.REJECTED && target.status != RegistrationStatus.REJECTED) {
                    repository.upsertTournament(
                        tournament.copy(
                            filledSlots = (tournament.filledSlots - 1).coerceAtLeast(0),
                            isJoined = if (target.playerId == state.player.id) false else tournament.isJoined
                        )
                    )
                } else if (newStatus == RegistrationStatus.APPROVED && target.status == RegistrationStatus.REJECTED) {
                    repository.upsertTournament(
                        tournament.copy(
                            filledSlots = (tournament.filledSlots + 1).coerceAtMost(tournament.maxSlots),
                            isJoined = if (target.playerId == state.player.id) true else tournament.isJoined
                        )
                    )
                }
            }
            postSnackbar("${target.gamerTag} registration marked ${newStatus.label}")
        }
    }

    // --- Admin Match Results, Automated Kills & Leaderboard ---

    fun adminRecordRegistrationKills(
        tournamentId: String,
        registrationId: String,
        kills: Int
    ) {
        if (!requireAdminAuthorized()) return
        val state = uiState.value
        val reg = state.registrations.firstOrNull {
            it.id == registrationId && it.tournamentId == tournamentId
        } ?: return
        val tournament = state.tournaments.firstOrNull { it.id == tournamentId }
        val cleanKills = kills.coerceAtLeast(0)
        val estimatedKillReward = cleanKills * (tournament?.perKillCoins ?: 0)
        viewModelScope.launch {
            repository.upsertRegistration(
                reg.copy(
                    killsCount = cleanKills,
                    killRewardCoins = estimatedKillReward
                )
            )
            postSnackbar("Saved $cleanKills kills for ${reg.gamerTag} (Est. ₹$estimatedKillReward)")
        }
    }

    fun adminPublishMatchResult(
        tournamentId: String,
        winnerTag: String,
        runnerUpTag: String,
        topFraggerTag: String,
        topFraggerKills: Int,
        participantInputs: List<PlayerKillResultInput> = emptyList()
    ) {
        if (!requireAdminAuthorized()) return
        val state = uiState.value
        val target = state.tournaments.firstOrNull { it.id == tournamentId } ?: return
        val lobbyRegs = state.registrations.filter {
            it.tournamentId == target.id && it.status != RegistrationStatus.REJECTED
        }

        // Auto-derive Winner, Runner-Up, and Top Fragger from participant inputs when provided
        val inputByRegId = participantInputs.associateBy { it.registrationId }
        val autoWinnerReg = participantInputs
            .firstOrNull { it.placementRank == 1 }
            ?.let { input -> lobbyRegs.firstOrNull { it.id == input.registrationId } }
        val autoRunnerUpReg = participantInputs
            .firstOrNull { it.placementRank == 2 }
            ?.let { input -> lobbyRegs.firstOrNull { it.id == input.registrationId } }
        val autoFraggerInput = participantInputs.maxByOrNull { it.kills }
        val autoFraggerReg = autoFraggerInput
            ?.takeIf { it.kills > 0 }
            ?.let { input -> lobbyRegs.firstOrNull { it.id == input.registrationId } }

        val cleanWinner = winnerTag.trim().uppercase()
            .ifBlank { autoWinnerReg?.gamerTag.orEmpty() }
        val cleanRunnerUp = runnerUpTag.trim().uppercase()
            .ifBlank { autoRunnerUpReg?.gamerTag.orEmpty() }
        val cleanFragger = topFraggerTag.trim().uppercase()
            .ifBlank { autoFraggerReg?.gamerTag ?: cleanWinner }
        val killsCount = maxOf(
            topFraggerKills.coerceAtLeast(0),
            autoFraggerInput?.kills?.coerceAtLeast(0) ?: 0
        )
        if (cleanWinner.isBlank()) {
            postSnackbar("Winner Gamer Tag is required.")
            return
        }

        val winnerBonusCoins = if (target.prizeCoins > 0) {
            if (cleanRunnerUp.isNotBlank()) (target.prizeCoins * 0.7).toInt().coerceAtLeast(1)
            else target.prizeCoins
        } else {
            0
        }
        val runnerUpBonusCoins = if (target.prizeCoins > 0 && cleanRunnerUp.isNotBlank()) {
            (target.prizeCoins - winnerBonusCoins).coerceAtLeast(0)
        } else {
            0
        }

        val updatedTournament = target.copy(
            lifecycle = MatchLifecycle.COMPLETED,
            status = TournamentStatus.COMPLETED,
            countdownLabel = "FINISHED",
            winnerTag = cleanWinner,
            runnerUpTag = cleanRunnerUp,
            topFraggerTag = cleanFragger
        )

        val resultRecord = MatchResultRecord(
            id = nextUniqueId("res"),
            tournamentId = target.id,
            tournamentTitle = target.title,
            category = target.category,
            winnerTag = cleanWinner,
            runnerUpTag = cleanRunnerUp.ifBlank { "—" },
            topFraggerTag = cleanFragger,
            topFraggerKills = killsCount,
            prizeCoinsAwarded = target.prizeCoins,
            publishedAtLabel = "Just now"
        )

        val accountUpdates = state.playerAccounts.associateBy { it.id }.toMutableMap()
        val leaderboardUpdates = mutableListOf<LeaderboardEntry>()
        val existingLeaderboardByTag = state.leaderboard.associateBy { it.gamerTag.uppercase() }
        val transactionsToInsert = mutableListOf<CoinTransaction>()
        val registrationUpdates = mutableListOf<TournamentRegistration>()
        var totalAutoCreditedCoins = 0

        if (participantInputs.isNotEmpty()) {
            lobbyRegs.forEach { reg ->
                val input = inputByRegId[reg.id]
                val playerKills = (input?.kills ?: reg.killsCount).coerceAtLeast(0)
                val isWinner = input?.placementRank == 1 ||
                    reg.gamerTag.equals(cleanWinner, ignoreCase = true) ||
                    (reg.teamName.isNotBlank() && reg.teamName.equals(cleanWinner, ignoreCase = true))
                val isRunnerUp = !isWinner && (
                    input?.placementRank == 2 ||
                        (cleanRunnerUp.isNotBlank() && (
                            reg.gamerTag.equals(cleanRunnerUp, ignoreCase = true) ||
                                (reg.teamName.isNotBlank() && reg.teamName.equals(cleanRunnerUp, ignoreCase = true))
                            ))
                    )
                val placementRank = when {
                    isWinner -> 1
                    isRunnerUp -> 2
                    else -> input?.placementRank ?: 0
                }
                val killReward = playerKills * target.perKillCoins
                val placementReward = when (placementRank) {
                    1 -> winnerBonusCoins
                    2 -> runnerUpBonusCoins
                    else -> 0
                }
                val totalPlayerReward = killReward + placementReward
                totalAutoCreditedCoins += totalPlayerReward

                registrationUpdates += reg.copy(
                    killsCount = playerKills,
                    killRewardCoins = totalPlayerReward,
                    placementRank = placementRank
                )

                val account = accountUpdates[reg.playerId]
                if (account != null) {
                    val nextMatches = account.matchesPlayed + 1
                    val nextKills = account.totalKills + playerKills
                    accountUpdates[account.id] = account.copy(
                        coinBalance = account.coinBalance + totalPlayerReward,
                        booyahs = account.booyahs + if (isWinner) 1 else 0,
                        totalKills = nextKills,
                        matchesPlayed = nextMatches,
                        kdRatio = formatKd(nextKills, nextMatches)
                    )
                    if (totalPlayerReward > 0) {
                        val parts = buildList {
                            if (placementRank == 1 && placementReward > 0) add("Booyah ₹$placementReward")
                            if (placementRank == 2 && placementReward > 0) add("Runner-up ₹$placementReward")
                            if (killReward > 0) add("$playerKills Kills ₹$killReward")
                        }.joinToString(" + ")
                        transactionsToInsert += CoinTransaction(
                            id = nextUniqueId("tx_auto"),
                            playerId = account.id,
                            title = "$parts • ${target.title}",
                            timestamp = "Just now",
                            coins = totalPlayerReward,
                            isCredit = true
                        )
                    }
                }

                val existingLb = existingLeaderboardByTag[reg.gamerTag.uppercase()]
                val earnedPoints = (playerKills * 10) + when (placementRank) {
                    1 -> 150
                    2 -> 75
                    else -> 20
                }
                leaderboardUpdates += if (existingLb != null) {
                    existingLb.copy(
                        matchesPlayed = existingLb.matchesPlayed + 1,
                        booyahs = existingLb.booyahs + if (isWinner) 1 else 0,
                        totalKills = existingLb.totalKills + playerKills,
                        points = existingLb.points + earnedPoints
                    )
                } else {
                    LeaderboardEntry(
                        id = nextUniqueId("lb"),
                        playerId = reg.playerId,
                        gamerTag = reg.gamerTag,
                        freeFireUid = reg.freeFireUid.ifBlank { "—" },
                        clanName = reg.teamName.ifBlank { "SNJ" },
                        matchesPlayed = 1,
                        booyahs = if (isWinner) 1 else 0,
                        totalKills = playerKills,
                        points = earnedPoints
                    )
                }
            }
        } else {
            val winnerAccount = state.playerAccounts.firstOrNull {
                it.gamerTag.equals(cleanWinner, ignoreCase = true)
            }
            val winnerRegistration = lobbyRegs.firstOrNull {
                it.gamerTag.equals(cleanWinner, ignoreCase = true) ||
                    it.teamName.equals(cleanWinner, ignoreCase = true)
            }
            val winnerKillsBonus = if (cleanFragger.equals(cleanWinner, ignoreCase = true)) killsCount else 0
            val legacyWinnerBonus = winnerBonusCoins + (winnerKillsBonus * target.perKillCoins)
            totalAutoCreditedCoins += legacyWinnerBonus

            val existingLb = existingLeaderboardByTag[cleanWinner.uppercase()]
            leaderboardUpdates += if (existingLb != null) {
                existingLb.copy(
                    matchesPlayed = existingLb.matchesPlayed + 1,
                    booyahs = existingLb.booyahs + 1,
                    totalKills = existingLb.totalKills + winnerKillsBonus,
                    points = existingLb.points + 150 + (winnerKillsBonus * 10)
                )
            } else {
                LeaderboardEntry(
                    id = nextUniqueId("lb"),
                    playerId = winnerAccount?.id ?: winnerRegistration?.playerId ?: "winner_${cleanWinner.lowercase()}",
                    gamerTag = cleanWinner,
                    freeFireUid = winnerAccount?.freeFireUid ?: winnerRegistration?.freeFireUid ?: "—",
                    clanName = winnerRegistration?.teamName?.ifBlank { "SNJ" } ?: state.player.clanName.ifBlank { "SNJ" },
                    matchesPlayed = 1,
                    booyahs = 1,
                    totalKills = winnerKillsBonus,
                    points = 150 + (winnerKillsBonus * 10)
                )
            }
            if (winnerAccount != null) {
                val nextMatches = winnerAccount.matchesPlayed + 1
                val nextKills = winnerAccount.totalKills + winnerKillsBonus
                accountUpdates[winnerAccount.id] = winnerAccount.copy(
                    coinBalance = winnerAccount.coinBalance + legacyWinnerBonus,
                    booyahs = winnerAccount.booyahs + 1,
                    totalKills = nextKills,
                    matchesPlayed = nextMatches,
                    kdRatio = formatKd(nextKills, nextMatches)
                )
                if (legacyWinnerBonus > 0) {
                    transactionsToInsert += CoinTransaction(
                        id = nextUniqueId("tx_win"),
                        playerId = winnerAccount.id,
                        title = "Booyah Reward • ${target.title}",
                        timestamp = "Just now",
                        coins = legacyWinnerBonus,
                        isCredit = true
                    )
                }
            }
        }

        val resultNotification = EsportsNotification(
            id = nextUniqueId("notif_res"),
            title = "Winner Announced • ${target.title}",
            message = "Booyah: $cleanWinner! Top Fragger: $cleanFragger ($killsCount kills) • Auto ₹$totalAutoCreditedCoins credited.",
            audienceLabel = "All Players",
            timestampLabel = "Just now",
            isImportant = true
        )

        viewModelScope.launch {
            repository.upsertTournament(updatedTournament)
            repository.upsertMatchResult(resultRecord)
            registrationUpdates.forEach { repository.upsertRegistration(it) }
            leaderboardUpdates.forEach { repository.upsertLeaderboardEntry(it) }
            accountUpdates.values.forEach { updatedAcc ->
                val original = state.playerAccounts.firstOrNull { it.id == updatedAcc.id }
                if (original != updatedAcc) {
                    repository.upsertPlayerAccount(updatedAcc)
                }
            }
            transactionsToInsert.forEach { repository.insertCoinTransaction(it) }
            repository.insertNotification(resultNotification)
            postSnackbar("Results published & ₹$totalAutoCreditedCoins auto-credited for ${target.title}!")
        }
    }

    fun adminSaveLeaderboardEntry(
        entryId: String?,
        gamerTag: String,
        freeFireUid: String,
        clanName: String,
        booyahs: Int,
        totalKills: Int,
        points: Int
    ) {
        if (!requireAdminAuthorized()) return
        val cleanTag = gamerTag.trim().uppercase()
        if (cleanTag.length < 2) {
            postSnackbar("Enter a valid Gamer Tag.")
            return
        }
        val existing = entryId?.let { id -> uiState.value.leaderboard.firstOrNull { it.id == id } }
        val entry = if (existing == null) {
            LeaderboardEntry(
                id = nextUniqueId("lb"),
                playerId = nextUniqueId("custom"),
                gamerTag = cleanTag,
                freeFireUid = freeFireUid.trim().ifBlank { "—" },
                clanName = clanName.trim().ifBlank { "SNJ" },
                matchesPlayed = 1,
                booyahs = booyahs.coerceAtLeast(0),
                totalKills = totalKills.coerceAtLeast(0),
                points = points.coerceAtLeast(0)
            )
        } else {
            existing.copy(
                gamerTag = cleanTag,
                freeFireUid = freeFireUid.trim().ifBlank { existing.freeFireUid },
                clanName = clanName.trim().ifBlank { existing.clanName },
                booyahs = booyahs.coerceAtLeast(0),
                totalKills = totalKills.coerceAtLeast(0),
                points = points.coerceAtLeast(0)
            )
        }
        viewModelScope.launch {
            repository.upsertLeaderboardEntry(entry)
            postSnackbar("Leaderboard updated for $cleanTag")
        }
    }

    fun adminDeleteLeaderboardEntry(entryId: String) {
        if (!requireAdminAuthorized()) return
        viewModelScope.launch {
            repository.deleteLeaderboardEntry(entryId)
            postSnackbar("Leaderboard entry removed.")
        }
    }

    // --- Admin Player Ban/Unban & Virtual Coins ---

    fun adminBanPlayer(playerId: String, reason: String) {
        if (!requireAdminAuthorized()) return
        val cleanReason = reason.trim().ifBlank { "Violation of tournament fair-play policy." }
        val target = uiState.value.playerAccounts.firstOrNull { it.id == playerId } ?: return
        viewModelScope.launch {
            repository.upsertPlayerAccount(
                target.copy(status = AccountStatus.BANNED, banReason = cleanReason)
            )
            postSnackbar("${target.gamerTag} banned from tournaments.")
        }
    }

    fun adminUnbanPlayer(playerId: String) {
        if (!requireAdminAuthorized()) return
        val target = uiState.value.playerAccounts.firstOrNull { it.id == playerId } ?: return
        viewModelScope.launch {
            repository.upsertPlayerAccount(
                target.copy(status = AccountStatus.ACTIVE, banReason = "")
            )
            postSnackbar("${target.gamerTag} unbanned and restored to ACTIVE.")
        }
    }

    fun adminTogglePlayerVerified(playerId: String) {
        if (!requireAdminAuthorized()) return
        val target = uiState.value.playerAccounts.firstOrNull { it.id == playerId } ?: return
        viewModelScope.launch {
            repository.upsertPlayerAccount(target.copy(isVerified = !target.isVerified))
            postSnackbar("Player verification badge updated.")
        }
    }

    fun adminAdjustVirtualCoins(playerId: String, deltaCoins: Int, reason: String) {
        if (!requireAdminAuthorized()) return
        if (deltaCoins == 0) {
            postSnackbar("Enter a non-zero ₹ amount.")
            return
        }
        val state = uiState.value
        val target = state.playerAccounts.firstOrNull { it.id == playerId } ?: return
        val nextBalance = (target.coinBalance + deltaCoins).coerceAtLeast(0)
        val cleanReason = reason.trim().ifBlank {
            if (deltaCoins > 0) "Admin Wallet Credit" else "Admin Wallet Adjustment"
        }

        viewModelScope.launch {
            repository.upsertPlayerAccount(target.copy(coinBalance = nextBalance))
            repository.insertCoinTransaction(
                CoinTransaction(
                    id = nextUniqueId("tx"),
                    playerId = target.id,
                    title = cleanReason,
                    timestamp = "Just now",
                    coins = kotlin.math.abs(deltaCoins),
                    isCredit = deltaCoins > 0
                )
            )
            postSnackbar("${if (deltaCoins > 0) "+" else "-"}₹${kotlin.math.abs(deltaCoins)} updated for ${target.gamerTag.ifBlank { target.email }}")
        }
    }

    // --- Admin UPI Settings, Withdrawal Limits & Withdrawal Requests ---

    fun adminSaveUpiSettings(upiId: String, displayName: String, showOnWallet: Boolean) {
        if (!requireAdminAuthorized()) return
        val cleanUpi = upiId.trim().lowercase()
        if (!isValidUpiId(cleanUpi)) {
            postSnackbar("Enter a valid UPI ID (e.g. sanjayesports@upi).")
            return
        }
        val cleanDisplay = displayName.trim().ifBlank { "SANJAY ESPORTS ARENA" }
        viewModelScope.launch {
            val current = repository.getAppConfig()
            repository.upsertAppConfig(
                current.copy(
                    adminUpiId = cleanUpi,
                    upiDisplayName = cleanDisplay,
                    showUpiOnWalletScreen = showOnWallet
                )
            )
            postSnackbar("Admin UPI ID saved ($cleanUpi).")
        }
    }

    fun adminSaveWithdrawalLimits(
        minCoins: Int,
        maxCoins: Int,
        dailyLimit: Int,
        minDepositCoins: Int = uiState.value.withdrawalLimits.minDepositCoins,
        maxDepositCoins: Int = uiState.value.withdrawalLimits.maxDepositCoins,
        referralBonusCoins: Int = uiState.value.withdrawalLimits.referralBonusCoins
    ) {
        if (!requireAdminAuthorized()) return
        if (minCoins < 10 || maxCoins < minCoins || minDepositCoins < 10 || maxDepositCoins < minDepositCoins || dailyLimit < 1 || referralBonusCoins < 0) {
            postSnackbar("Invalid limits: ensure Min >= 10, Max >= Min, Referral >= 0, and Daily >= 1.")
            return
        }
        viewModelScope.launch {
            val current = repository.getAppConfig()
            repository.upsertAppConfig(
                current.copy(
                    minCoins = minCoins,
                    maxCoins = maxCoins,
                    minDepositCoins = minDepositCoins,
                    maxDepositCoins = maxDepositCoins,
                    dailyRequestLimit = dailyLimit,
                    referralBonusCoins = referralBonusCoins
                )
            )
            postSnackbar("Settings updated: Deposit ₹$minDepositCoins–₹$maxDepositCoins • Withdraw ₹$minCoins–₹$maxCoins • Referral ₹$referralBonusCoins.")
        }
    }

    fun adminProcessDepositRequest(requestId: String, approve: Boolean, adminNote: String) {
        if (!requireAdminAuthorized()) return
        val state = uiState.value
        val target = state.depositRequests.firstOrNull { it.id == requestId } ?: return
        if (target.status != DepositStatus.PENDING) {
            postSnackbar("Deposit request already processed.")
            return
        }

        val nextStatus = if (approve) DepositStatus.APPROVED else DepositStatus.REJECTED
        val note = adminNote.trim().ifBlank {
            if (approve) "UTR verified on PhonePe (${target.upiIdPaidTo}) • ₹ Credited"
            else "UTR not found or invalid"
        }

        viewModelScope.launch {
            repository.upsertDepositRequest(target.copy(status = nextStatus, adminNote = note))
            if (approve) {
                val existingAccount = state.playerAccounts.firstOrNull { it.id == target.playerId }
                val baseAccount = existingAccount ?: defaultAccountFor(
                    state.player.copy(
                        id = target.playerId,
                        gamerTag = target.gamerTag.ifBlank { "PLAYER" },
                        freeFireUid = target.freeFireUid
                    )
                )
                repository.upsertPlayerAccount(
                    baseAccount.copy(coinBalance = baseAccount.coinBalance + target.coinsRequested)
                )
                repository.insertCoinTransaction(
                    CoinTransaction(
                        id = nextUniqueId("tx_dep"),
                        playerId = target.playerId,
                        title = "PhonePe Deposit • UTR ${target.utrNumber}",
                        timestamp = "Just now",
                        coins = target.coinsRequested,
                        isCredit = true
                    )
                )
                repository.insertNotification(
                    EsportsNotification(
                        id = nextUniqueId("notif_dep"),
                        title = "+₹${target.coinsRequested} Credited",
                        message = "UTR ${target.utrNumber} verified. ₹${target.coinsRequested} added to ${target.gamerTag}.",
                        audienceLabel = target.gamerTag,
                        timestampLabel = "Just now",
                        isImportant = true
                    )
                )
            }
            postSnackbar(
                if (approve) "UTR verified & +₹${target.coinsRequested} credited to ${target.gamerTag}."
                else "Deposit UTR ${target.utrNumber} rejected."
            )
        }
    }

    fun adminProcessWithdrawalRequest(requestId: String, approve: Boolean, adminNote: String) {
        if (!requireAdminAuthorized()) return
        val state = uiState.value
        val target = state.withdrawalRequests.firstOrNull { it.id == requestId } ?: return
        if (target.status != WithdrawalStatus.PENDING) {
            postSnackbar("Request already processed.")
            return
        }

        val nextStatus = if (approve) WithdrawalStatus.APPROVED else WithdrawalStatus.REJECTED
        val note = adminNote.trim().ifBlank {
            if (approve) "Paid via UPI (${target.destinationUpiId})"
            else "Rejected by Admin • ₹ Refunded"
        }

        viewModelScope.launch {
            repository.upsertWithdrawalRequest(target.copy(status = nextStatus, adminNote = note))
            if (!approve) {
                state.playerAccounts.firstOrNull { it.id == target.playerId }?.let { account ->
                    repository.upsertPlayerAccount(
                        account.copy(coinBalance = account.coinBalance + target.coinsRequested)
                    )
                }
                repository.insertCoinTransaction(
                    CoinTransaction(
                        id = nextUniqueId("tx"),
                        playerId = target.playerId,
                        title = "Refund • Withdrawal Request Rejected",
                        timestamp = "Just now",
                        coins = target.coinsRequested,
                        isCredit = true
                    )
                )
            }
            postSnackbar(
                if (approve) "Withdrawal approved for ${target.gamerTag} (₹${target.coinsRequested})."
                else "Withdrawal rejected and ₹${target.coinsRequested} refunded."
            )
        }
    }

    // --- Admin Notifications & Support ---

    fun adminSendNotification(title: String, message: String, audience: String, isImportant: Boolean) {
        if (!requireAdminAuthorized()) return
        val cleanTitle = title.trim()
        val cleanMessage = message.trim()
        if (cleanTitle.length < 3 || cleanMessage.length < 5) {
            postSnackbar("Enter notification title and message.")
            return
        }
        val newNotif = EsportsNotification(
            id = nextUniqueId("notif"),
            title = cleanTitle,
            message = cleanMessage,
            audienceLabel = audience,
            timestampLabel = "Just now",
            isImportant = isImportant
        )
        viewModelScope.launch {
            repository.insertNotification(newNotif)
            postSnackbar("Notification sent to $audience")
        }
    }

    fun adminReplySupportRequest(requestId: String, reply: String, newStatus: SupportStatus) {
        if (!requireAdminAuthorized()) return
        val target = uiState.value.supportRequests.firstOrNull { it.id == requestId } ?: return
        viewModelScope.launch {
            repository.upsertSupportRequest(
                target.copy(
                    adminReply = reply.trim().ifBlank { target.adminReply },
                    status = newStatus
                )
            )
            postSnackbar("Support ticket updated to ${newStatus.label}")
        }
    }

    private fun defaultAccountFor(profile: PlayerProfile): PlayerAccount = PlayerAccount(
        id = profile.id,
        gamerTag = profile.gamerTag,
        freeFireUid = profile.freeFireUid,
        email = "",
        rankTier = profile.rankTier,
        level = profile.level,
        coinBalance = profile.coinBalance,
        totalKills = profile.totalKills,
        booyahs = profile.booyahs,
        matchesPlayed = profile.matchesPlayed,
        status = AccountStatus.ACTIVE,
        isVerified = true
    )

    private fun formatKd(kills: Int, matches: Int): String {
        if (matches <= 0) return "0.00"
        val kd = kills.toDouble() / matches.toDouble()
        val rounded = kotlin.math.round(kd * 100.0) / 100.0
        return rounded.toString()
    }

    private fun postSnackbar(message: String) {
        transientState.update { it.copy(snackbarMessage = message) }
    }

    private fun requireAdminAuthorized(): Boolean {
        val authorized = transientState.value.adminSession.isAuthenticated
        if (!authorized) {
            postSnackbar("Unauthorized: Admin login required.")
        }
        return authorized
    }

    private fun isValidUpiId(upiId: String): Boolean = UPI_REGEX.matches(upiId)

    private fun nextUniqueId(prefix: String): String =
        "${prefix}_${System.currentTimeMillis()}_${idSequence.incrementAndGet()}"

    companion object {
        private val idSequence = AtomicLong(0L)
        private const val MAX_FAILED_ATTEMPTS = 5
        private const val LOCKOUT_DURATION_MS = 30_000L
        private const val MAX_OTP_ATTEMPTS = 5
        private const val OTP_EXPIRY_MS = 5 * 60_000L
        private const val OTP_RESEND_COOLDOWN_MS = 30_000L
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        private val UPI_REGEX = Regex("^[a-zA-Z0-9._\\-]{2,64}@[a-zA-Z0-9]{2,32}$")
        private val UTR_REGEX = Regex("^\\d{12}$")

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dao = SanjayEsportsDatabase.getInstance(app.applicationContext).esportsDao()
                EsportsViewModel(
                    adminAuthRepository = LocalSecureAdminAuthRepository(app.applicationContext),
                    repository = RoomEsportsRepository(dao),
                    smsOtpService = Fast2SmsOtpService()
                )
            }
        }
    }
}
