package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

enum class TournamentCategory(val label: String) {
    ALL("ALL"),
    SOLO("SOLO"),
    DUO("DUO"),
    SQUAD("SQUAD"),
    LONE_WOLF("LONE WOLF"),
    CUSTOM("CUSTOM"),
    ONE_VS_ONE("1V1");

    val isSinglePlayerMode: Boolean
        get() = this == SOLO || this == ONE_VS_ONE
}

enum class MatchLifecycle(val label: String) {
    UPCOMING("UPCOMING"),
    ONGOING("ONGOING"),
    COMPLETED("COMPLETED")
}

enum class TournamentStatus(val label: String) {
    OPEN("OPEN"),
    FILLING_FAST("FILLING FAST"),
    LIVE("LIVE NOW"),
    COMPLETED("COMPLETED")
}

enum class GameMap(val displayName: String) {
    BERMUDA("Bermuda"),
    PURGATORY("Purgatory"),
    KALAHARI("Kalahari"),
    NEXERRA("Nexerra"),
    CLASH_DOCK("Clash Squad"),
    IRON_CAGE("Iron Cage (Lone Wolf)"),
    CUSTOM_ROOM("Custom Room")
}

enum class AccountStatus(val label: String) {
    ACTIVE("ACTIVE"),
    SUSPENDED("SUSPENDED"),
    BANNED("BANNED")
}

enum class RegistrationStatus(val label: String) {
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED")
}

enum class WithdrawalStatus(val label: String) {
    PENDING("PENDING REVIEW"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED")
}

enum class DepositStatus(val label: String) {
    PENDING("PENDING UTR CHECK"),
    APPROVED("CREDITED"),
    REJECTED("REJECTED")
}

enum class SupportStatus(val label: String) {
    OPEN("OPEN"),
    IN_PROGRESS("IN PROGRESS"),
    RESOLVED("RESOLVED")
}

enum class AdminTab(val label: String) {
    OVERVIEW("Overview"),
    TOURNAMENTS("Tournaments"),
    LEADERBOARD("Leaderboard"),
    PLAYERS("Players & Ban"),
    PAYOUTS_UPI("Payouts & UPI"),
    ALERTS_SUPPORT("Alerts & Support")
}

@Immutable
data class Tournament(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: TournamentCategory,
    val map: GameMap,
    val perspective: String,
    val entryCoins: Int,
    val prizeCoins: Int,
    val perKillCoins: Int,
    val filledSlots: Int,
    val maxSlots: Int,
    val startTimeLabel: String,
    val countdownLabel: String,
    val status: TournamentStatus,
    val lifecycle: MatchLifecycle = MatchLifecycle.UPCOMING,
    val isFeatured: Boolean = false,
    val isJoined: Boolean = false,
    val roomId: String = "",
    val roomPassword: String = "",
    val isRoomPublished: Boolean = false,
    val winnerTag: String = "",
    val runnerUpTag: String = "",
    val topFraggerTag: String = "",
    @DrawableRes val artworkRes: Int,
    val rules: List<String> = emptyList()
) {
    val fillProgress: Float
        get() = if (maxSlots > 0) (filledSlots.toFloat() / maxSlots.toFloat()).coerceIn(0f, 1f) else 0f

    val spotsLeft: Int
        get() = (maxSlots - filledSlots).coerceAtLeast(0)
}

@Immutable
data class PlayerProfile(
    val id: String = "",
    val gamerTag: String = "",
    val freeFireUid: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val rankTier: String = "Unranked",
    val level: Int = 1,
    val coinBalance: Int = 0,
    val totalKills: Int = 0,
    val booyahs: Int = 0,
    val matchesPlayed: Int = 0,
    val kdRatio: String = "0.00",
    val clanName: String = "",
    val referralCode: String = "",
    val referredByCode: String = "",
    val referralCount: Int = 0,
    val referralEarningsCoins: Int = 0
)

@Immutable
data class PlayerAccount(
    val id: String,
    val gamerTag: String,
    val freeFireUid: String,
    val email: String,
    val phoneNumber: String = "",
    val clanName: String = "",
    val kdRatio: String = "0.00",
    val rankTier: String,
    val level: Int,
    val coinBalance: Int,
    val totalKills: Int,
    val booyahs: Int,
    val matchesPlayed: Int,
    val status: AccountStatus = AccountStatus.ACTIVE,
    val banReason: String = "",
    val isVerified: Boolean = true,
    val referralCode: String = "",
    val referredByCode: String = "",
    val referralCount: Int = 0,
    val referralEarningsCoins: Int = 0
)

@Immutable
data class PlayerSessionState(
    val isAuthenticated: Boolean = false,
    val activePlayerId: String = "",
    val authError: String? = null,
    val otpChallengeActive: Boolean = false,
    val otpIsRegisterMode: Boolean = false,
    val pendingEmail: String = "",
    val pendingPhoneNumber: String = "",
    val otpExpiresAtMillis: Long = 0L,
    val otpAttemptsRemaining: Int = 5,
    val resendAvailableAtMillis: Long = 0L,
    val isSendingOtp: Boolean = false
)

@Immutable
data class TournamentRegistration(
    val id: String,
    val tournamentId: String,
    val tournamentTitle: String,
    val playerId: String,
    val gamerTag: String,
    val freeFireUid: String,
    val teamName: String,
    val teamDetails: String = "",
    val category: TournamentCategory,
    val slotNumber: Int,
    val status: RegistrationStatus,
    val registeredAtLabel: String,
    val isFirstMatch: Boolean = false,
    val killsCount: Int = 0,
    val killRewardCoins: Int = 0,
    val placementRank: Int = 0
)

@Immutable
data class PlayerKillResultInput(
    val registrationId: String,
    val kills: Int,
    val placementRank: Int = 0
)

@Immutable
data class LeaderboardEntry(
    val id: String,
    val playerId: String,
    val gamerTag: String,
    val freeFireUid: String,
    val clanName: String,
    val matchesPlayed: Int,
    val booyahs: Int,
    val totalKills: Int,
    val points: Int
)

@Immutable
data class MatchResultRecord(
    val id: String,
    val tournamentId: String,
    val tournamentTitle: String,
    val category: TournamentCategory,
    val winnerTag: String,
    val runnerUpTag: String,
    val topFraggerTag: String,
    val topFraggerKills: Int,
    val prizeCoinsAwarded: Int,
    val publishedAtLabel: String
)

@Immutable
data class EsportsNotification(
    val id: String,
    val title: String,
    val message: String,
    val audienceLabel: String,
    val timestampLabel: String,
    val isImportant: Boolean = false
)

@Immutable
data class SupportRequest(
    val id: String,
    val playerId: String,
    val gamerTag: String,
    val freeFireUid: String,
    val category: String,
    val subject: String,
    val message: String,
    val status: SupportStatus = SupportStatus.OPEN,
    val adminReply: String = "",
    val createdAtLabel: String
)

@Immutable
data class CoinTransaction(
    val id: String,
    val playerId: String = "",
    val title: String,
    val timestamp: String,
    val coins: Int,
    val isCredit: Boolean
)

@Immutable
data class UpiSettings(
    val adminUpiId: String = "9732066695@ibl",
    val displayName: String = "SANJAY MANDI",
    val showOnWalletScreen: Boolean = true,
    val complianceNotice: String = "Official PhonePe UPI: 9732066695@ibl (SANJAY MANDI). Add Money & Withdraw: ₹10 – ₹10,000 (₹1 = ₹1). All UTR payments & payouts are verified by Admin."
)

@Immutable
data class WithdrawalLimitSettings(
    val minCoins: Int = 10,
    val maxCoins: Int = 10000,
    val minDepositCoins: Int = 10,
    val maxDepositCoins: Int = 10000,
    val dailyRequestLimit: Int = 5,
    val referralBonusCoins: Int = 10,
    val realMoneyPayoutsEnabled: Boolean = false
)

@Immutable
data class DepositRequest(
    val id: String,
    val playerId: String,
    val gamerTag: String,
    val freeFireUid: String,
    val coinsRequested: Int,
    val utrNumber: String,
    val upiIdPaidTo: String,
    val status: DepositStatus = DepositStatus.PENDING,
    val adminNote: String = "",
    val requestedAtLabel: String
)

@Immutable
data class WithdrawalRequest(
    val id: String,
    val playerId: String,
    val gamerTag: String,
    val freeFireUid: String,
    val destinationUpiId: String,
    val coinsRequested: Int,
    val status: WithdrawalStatus = WithdrawalStatus.PENDING,
    val adminNote: String = "",
    val requestedAtLabel: String
)

@Immutable
data class AdminSessionState(
    val isConfigured: Boolean = false,
    val authorizedAdminEmail: String = "",
    val isAuthenticated: Boolean = false,
    val failedAttempts: Int = 0,
    val lockoutUntilMillis: Long = 0L,
    val authError: String? = null
)

@Immutable
data class EsportsUiState(
    val player: PlayerProfile = PlayerProfile(),
    val playerSession: PlayerSessionState = PlayerSessionState(),
    val selectedCategory: TournamentCategory = TournamentCategory.ALL,
    val selectedMapFilter: GameMap? = null,
    val searchQuery: String = "",
    val tournaments: List<Tournament> = emptyList(),
    val coinTransactions: List<CoinTransaction> = emptyList(),
    val playerAccounts: List<PlayerAccount> = emptyList(),
    val registrations: List<TournamentRegistration> = emptyList(),
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val matchResults: List<MatchResultRecord> = emptyList(),
    val notifications: List<EsportsNotification> = emptyList(),
    val supportRequests: List<SupportRequest> = emptyList(),
    val upiSettings: UpiSettings = UpiSettings(),
    val withdrawalLimits: WithdrawalLimitSettings = WithdrawalLimitSettings(),
    val depositRequests: List<DepositRequest> = emptyList(),
    val withdrawalRequests: List<WithdrawalRequest> = emptyList(),
    val adminSession: AdminSessionState = AdminSessionState(),
    val selectedAdminTab: AdminTab = AdminTab.OVERVIEW,
    val selectedTournamentForSheet: Tournament? = null,
    val pendingRegistrationTournament: Tournament? = null,
    val showNotificationsSheet: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val appInstallCount: Int = 1,
    val snackbarMessage: String? = null
) {
    val featuredTournament: Tournament?
        get() = tournaments.firstOrNull { it.isFeatured && it.lifecycle != MatchLifecycle.COMPLETED }
            ?: tournaments.firstOrNull { it.isFeatured }

    val filteredUpcomingTournaments: List<Tournament>
        get() = tournaments.filter { tournament ->
            val matchesCategory =
                selectedCategory == TournamentCategory.ALL || tournament.category == selectedCategory
            val matchesMap = selectedMapFilter == null || tournament.map == selectedMapFilter
            val matchesQuery = searchQuery.isBlank() ||
                tournament.title.contains(searchQuery, ignoreCase = true) ||
                tournament.map.displayName.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesMap && matchesQuery
        }

    val joinedTournaments: List<Tournament>
        get() = tournaments.filter { it.isJoined }

    val totalPlayersCount: Int
        get() = playerAccounts.size

    val upcomingMatchesCount: Int
        get() = tournaments.count { it.lifecycle == MatchLifecycle.UPCOMING }

    val ongoingMatchesCount: Int
        get() = tournaments.count { it.lifecycle == MatchLifecycle.ONGOING }

    val completedMatchesCount: Int
        get() = tournaments.count { it.lifecycle == MatchLifecycle.COMPLETED }

    val pendingWithdrawalsCount: Int
        get() = withdrawalRequests.count { it.status == WithdrawalStatus.PENDING }

    val pendingDepositsCount: Int
        get() = depositRequests.count { it.status == DepositStatus.PENDING }

    val totalJoinedPlayersCount: Int
        get() = tournaments.sumOf { it.filledSlots }

    val totalDownloadsCount: Int
        get() = maxOf(appInstallCount, playerAccounts.size)

    val totalWalletMoneyHeld: Int
        get() = playerAccounts.sumOf { it.coinBalance }

    val firstMatchRegistrations: List<TournamentRegistration>
        get() = registrations.filter { it.isFirstMatch && it.status != RegistrationStatus.REJECTED }

    val firstMatchPlayersCount: Int
        get() = firstMatchRegistrations.map { it.playerId }.distinct().size

    val totalKillsRecorded: Int
        get() = maxOf(
            playerAccounts.sumOf { it.totalKills },
            registrations.sumOf { it.killsCount }
        )

    val playersSortedByBalance: List<PlayerAccount>
        get() = playerAccounts.sortedByDescending { it.coinBalance }

    val isOwnerAccount: Boolean
        get() {
            val cleanEmail = player.email.trim().lowercase()
            val cleanPhone = player.phoneNumber.filter(Char::isDigit)
            val configuredAdmin = adminSession.authorizedAdminEmail.trim().lowercase()
            return adminSession.isAuthenticated ||
                cleanEmail in OWNER_EMAILS ||
                cleanPhone == OWNER_PHONE ||
                (configuredAdmin.isNotBlank() && cleanEmail == configuredAdmin)
        }

    companion object {
        val OWNER_EMAILS = setOf("sanjaymandi290@gmail.com", "tudukartik913@gmail.com")
        const val OWNER_PHONE = "9732066695"
    }
}
