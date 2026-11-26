package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.R
import com.example.model.AccountStatus
import com.example.model.CoinTransaction
import com.example.model.DepositRequest
import com.example.model.DepositStatus
import com.example.model.EsportsNotification
import com.example.model.GameMap
import com.example.model.LeaderboardEntry
import com.example.model.MatchLifecycle
import com.example.model.MatchResultRecord
import com.example.model.PlayerAccount
import com.example.model.PlayerProfile
import com.example.model.RegistrationStatus
import com.example.model.SupportRequest
import com.example.model.SupportStatus
import com.example.model.Tournament
import com.example.model.TournamentCategory
import com.example.model.TournamentRegistration
import com.example.model.TournamentStatus
import com.example.model.UpiSettings
import com.example.model.WithdrawalLimitSettings
import com.example.model.WithdrawalRequest
import com.example.model.WithdrawalStatus

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val categoryName: String,
    val mapName: String,
    val perspective: String,
    val entryCoins: Int,
    val prizeCoins: Int,
    val perKillCoins: Int,
    val filledSlots: Int,
    val maxSlots: Int,
    val startTimeLabel: String,
    val countdownLabel: String,
    val statusName: String,
    val lifecycleName: String,
    val isFeatured: Boolean,
    val isJoined: Boolean,
    val roomId: String,
    val roomPassword: String,
    val isRoomPublished: Boolean,
    val winnerTag: String,
    val runnerUpTag: String,
    val topFraggerTag: String,
    val artworkRes: Int,
    val rulesJoined: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: String = "player_local",
    val gamerTag: String,
    val freeFireUid: String,
    val rankTier: String,
    val level: Int,
    val coinBalance: Int,
    val totalKills: Int,
    val booyahs: Int,
    val matchesPlayed: Int,
    val kdRatio: String,
    val clanName: String
)

@Entity(tableName = "player_accounts")
data class PlayerAccountEntity(
    @PrimaryKey val id: String,
    val gamerTag: String,
    val freeFireUid: String,
    val email: String,
    val phoneNumber: String = "",
    val clanName: String = "",
    val kdRatio: String = "0.00",
    val passwordSalt: String = "",
    val passwordHash: String = "",
    val rankTier: String,
    val level: Int,
    val coinBalance: Int,
    val totalKills: Int,
    val booyahs: Int,
    val matchesPlayed: Int,
    val statusName: String,
    val banReason: String,
    val isVerified: Boolean,
    val referralCode: String = "",
    val referredByCode: String = "",
    val referralCount: Int = 0,
    val referralEarningsCoins: Int = 0
)

@Entity(tableName = "registrations")
data class TournamentRegistrationEntity(
    @PrimaryKey val id: String,
    val tournamentId: String,
    val tournamentTitle: String,
    val playerId: String,
    val gamerTag: String,
    val freeFireUid: String,
    val teamName: String,
    val teamDetails: String,
    val categoryName: String,
    val slotNumber: Int,
    val statusName: String,
    val registeredAtLabel: String,
    val isFirstMatch: Boolean = false,
    val killsCount: Int = 0,
    val killRewardCoins: Int = 0,
    val placementRank: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "leaderboard")
data class LeaderboardEntryEntity(
    @PrimaryKey val id: String,
    val playerId: String,
    val gamerTag: String,
    val freeFireUid: String,
    val clanName: String,
    val matchesPlayed: Int,
    val booyahs: Int,
    val totalKills: Int,
    val points: Int
)

@Entity(tableName = "match_results")
data class MatchResultEntity(
    @PrimaryKey val id: String,
    val tournamentId: String,
    val tournamentTitle: String,
    val categoryName: String,
    val winnerTag: String,
    val runnerUpTag: String,
    val topFraggerTag: String,
    val topFraggerKills: Int,
    val prizeCoinsAwarded: Int,
    val publishedAtLabel: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "coin_transactions")
data class CoinTransactionEntity(
    @PrimaryKey val id: String,
    val playerId: String = "",
    val title: String,
    val timestamp: String,
    val coins: Int,
    val isCredit: Boolean,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class EsportsNotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val audienceLabel: String,
    val timestampLabel: String,
    val isImportant: Boolean,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "support_requests")
data class SupportRequestEntity(
    @PrimaryKey val id: String,
    val playerId: String,
    val gamerTag: String,
    val freeFireUid: String,
    val category: String,
    val subject: String,
    val message: String,
    val statusName: String,
    val adminReply: String,
    val createdAtLabel: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "deposit_requests")
data class DepositRequestEntity(
    @PrimaryKey val id: String,
    val playerId: String,
    val gamerTag: String,
    val freeFireUid: String,
    val coinsRequested: Int,
    val utrNumber: String,
    val upiIdPaidTo: String,
    val statusName: String,
    val adminNote: String,
    val requestedAtLabel: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "withdrawal_requests")
data class WithdrawalRequestEntity(
    @PrimaryKey val id: String,
    val playerId: String,
    val gamerTag: String,
    val freeFireUid: String,
    val destinationUpiId: String,
    val coinsRequested: Int,
    val statusName: String,
    val adminNote: String,
    val requestedAtLabel: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_config")
data class AppConfigEntity(
    @PrimaryKey val id: Int = 1,
    val adminUpiId: String = "9732066695@ibl",
    val upiDisplayName: String = "SANJAY MANDI",
    val showUpiOnWalletScreen: Boolean = true,
    val complianceNotice: String = "Official PhonePe UPI: 9732066695@ibl (SANJAY MANDI). Add Money & Withdraw: ₹10 – ₹10,000 (₹1 = ₹1). All UTR payments & payouts are verified by Admin.",
    val minCoins: Int = 10,
    val maxCoins: Int = 10000,
    val minDepositCoins: Int = 10,
    val maxDepositCoins: Int = 10000,
    val dailyRequestLimit: Int = 5,
    val referralBonusCoins: Int = 10,
    val realMoneyPayoutsEnabled: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val loggedInPlayerId: String = "",
    val appInstallCount: Int = 1,
    val installTracked: Boolean = false
)

// --- Domain <-> Entity Mappers ---

fun TournamentEntity.toDomain(): Tournament {
    val safeMap = GameMap.entries.firstOrNull { it.name == mapName } ?: GameMap.BERMUDA
    val safeCategory = TournamentCategory.entries.firstOrNull { it.name == categoryName } ?: TournamentCategory.SQUAD
    val safeStatus = TournamentStatus.entries.firstOrNull { it.name == statusName } ?: TournamentStatus.OPEN
    val safeLifecycle = MatchLifecycle.entries.firstOrNull { it.name == lifecycleName } ?: MatchLifecycle.UPCOMING
    val safeArtwork = if (artworkRes != 0) artworkRes else R.drawable.img_bermuda_arena
    return Tournament(
        id = id,
        title = title,
        subtitle = subtitle,
        category = safeCategory,
        map = safeMap,
        perspective = perspective,
        entryCoins = entryCoins,
        prizeCoins = prizeCoins,
        perKillCoins = perKillCoins,
        filledSlots = filledSlots,
        maxSlots = maxSlots,
        startTimeLabel = startTimeLabel,
        countdownLabel = countdownLabel,
        status = safeStatus,
        lifecycle = safeLifecycle,
        isFeatured = isFeatured,
        isJoined = isJoined,
        roomId = roomId,
        roomPassword = roomPassword,
        isRoomPublished = isRoomPublished,
        winnerTag = winnerTag,
        runnerUpTag = runnerUpTag,
        topFraggerTag = topFraggerTag,
        artworkRes = safeArtwork,
        rules = rulesJoined.split("\n").filter { it.isNotBlank() }
    )
}

fun Tournament.toEntity(createdAtMillis: Long = System.currentTimeMillis()): TournamentEntity = TournamentEntity(
    id = id,
    title = title,
    subtitle = subtitle,
    categoryName = category.name,
    mapName = map.name,
    perspective = perspective,
    entryCoins = entryCoins,
    prizeCoins = prizeCoins,
    perKillCoins = perKillCoins,
    filledSlots = filledSlots,
    maxSlots = maxSlots,
    startTimeLabel = startTimeLabel,
    countdownLabel = countdownLabel,
    statusName = status.name,
    lifecycleName = lifecycle.name,
    isFeatured = isFeatured,
    isJoined = isJoined,
    roomId = roomId,
    roomPassword = roomPassword,
    isRoomPublished = isRoomPublished,
    winnerTag = winnerTag,
    runnerUpTag = runnerUpTag,
    topFraggerTag = topFraggerTag,
    artworkRes = artworkRes,
    rulesJoined = rules.joinToString("\n"),
    createdAtMillis = createdAtMillis
)

fun PlayerProfileEntity.toDomain(): PlayerProfile = PlayerProfile(
    id = id,
    gamerTag = gamerTag,
    freeFireUid = freeFireUid,
    rankTier = rankTier,
    level = level,
    coinBalance = coinBalance,
    totalKills = totalKills,
    booyahs = booyahs,
    matchesPlayed = matchesPlayed,
    kdRatio = kdRatio,
    clanName = clanName
)

fun PlayerProfile.toEntity(): PlayerProfileEntity = PlayerProfileEntity(
    id = id,
    gamerTag = gamerTag,
    freeFireUid = freeFireUid,
    rankTier = rankTier,
    level = level,
    coinBalance = coinBalance,
    totalKills = totalKills,
    booyahs = booyahs,
    matchesPlayed = matchesPlayed,
    kdRatio = kdRatio,
    clanName = clanName
)

fun PlayerAccountEntity.toDomain(): PlayerAccount = PlayerAccount(
    id = id,
    gamerTag = gamerTag,
    freeFireUid = freeFireUid,
    email = email,
    phoneNumber = phoneNumber,
    clanName = clanName,
    kdRatio = kdRatio,
    rankTier = rankTier,
    level = level,
    coinBalance = coinBalance,
    totalKills = totalKills,
    booyahs = booyahs,
    matchesPlayed = matchesPlayed,
    status = AccountStatus.entries.firstOrNull { it.name == statusName } ?: AccountStatus.ACTIVE,
    banReason = banReason,
    isVerified = isVerified,
    referralCode = referralCode,
    referredByCode = referredByCode,
    referralCount = referralCount,
    referralEarningsCoins = referralEarningsCoins
)

fun PlayerAccount.toEntity(
    passwordSalt: String = "",
    passwordHash: String = ""
): PlayerAccountEntity = PlayerAccountEntity(
    id = id,
    gamerTag = gamerTag,
    freeFireUid = freeFireUid,
    email = email,
    phoneNumber = phoneNumber,
    clanName = clanName,
    kdRatio = kdRatio,
    passwordSalt = passwordSalt,
    passwordHash = passwordHash,
    rankTier = rankTier,
    level = level,
    coinBalance = coinBalance,
    totalKills = totalKills,
    booyahs = booyahs,
    matchesPlayed = matchesPlayed,
    statusName = status.name,
    banReason = banReason,
    isVerified = isVerified,
    referralCode = referralCode,
    referredByCode = referredByCode,
    referralCount = referralCount,
    referralEarningsCoins = referralEarningsCoins
)

fun PlayerAccount.toProfile(): PlayerProfile = PlayerProfile(
    id = id,
    gamerTag = gamerTag,
    freeFireUid = freeFireUid,
    email = email,
    phoneNumber = phoneNumber,
    rankTier = rankTier,
    level = level,
    coinBalance = coinBalance,
    totalKills = totalKills,
    booyahs = booyahs,
    matchesPlayed = matchesPlayed,
    kdRatio = kdRatio,
    clanName = clanName,
    referralCode = referralCode,
    referredByCode = referredByCode,
    referralCount = referralCount,
    referralEarningsCoins = referralEarningsCoins
)

fun TournamentRegistrationEntity.toDomain(): TournamentRegistration = TournamentRegistration(
    id = id,
    tournamentId = tournamentId,
    tournamentTitle = tournamentTitle,
    playerId = playerId,
    gamerTag = gamerTag,
    freeFireUid = freeFireUid,
    teamName = teamName,
    teamDetails = teamDetails,
    category = TournamentCategory.entries.firstOrNull { it.name == categoryName } ?: TournamentCategory.SQUAD,
    slotNumber = slotNumber,
    status = RegistrationStatus.entries.firstOrNull { it.name == statusName } ?: RegistrationStatus.APPROVED,
    registeredAtLabel = registeredAtLabel,
    isFirstMatch = isFirstMatch,
    killsCount = killsCount,
    killRewardCoins = killRewardCoins,
    placementRank = placementRank
)

fun TournamentRegistration.toEntity(createdAtMillis: Long = System.currentTimeMillis()): TournamentRegistrationEntity =
    TournamentRegistrationEntity(
        id = id,
        tournamentId = tournamentId,
        tournamentTitle = tournamentTitle,
        playerId = playerId,
        gamerTag = gamerTag,
        freeFireUid = freeFireUid,
        teamName = teamName,
        teamDetails = teamDetails,
        categoryName = category.name,
        slotNumber = slotNumber,
        statusName = status.name,
        registeredAtLabel = registeredAtLabel,
        isFirstMatch = isFirstMatch,
        killsCount = killsCount,
        killRewardCoins = killRewardCoins,
        placementRank = placementRank,
        createdAtMillis = createdAtMillis
    )

fun LeaderboardEntryEntity.toDomain(): LeaderboardEntry = LeaderboardEntry(
    id = id,
    playerId = playerId,
    gamerTag = gamerTag,
    freeFireUid = freeFireUid,
    clanName = clanName,
    matchesPlayed = matchesPlayed,
    booyahs = booyahs,
    totalKills = totalKills,
    points = points
)

fun LeaderboardEntry.toEntity(): LeaderboardEntryEntity = LeaderboardEntryEntity(
    id = id,
    playerId = playerId,
    gamerTag = gamerTag,
    freeFireUid = freeFireUid,
    clanName = clanName,
    matchesPlayed = matchesPlayed,
    booyahs = booyahs,
    totalKills = totalKills,
    points = points
)

fun MatchResultEntity.toDomain(): MatchResultRecord = MatchResultRecord(
    id = id,
    tournamentId = tournamentId,
    tournamentTitle = tournamentTitle,
    category = TournamentCategory.entries.firstOrNull { it.name == categoryName } ?: TournamentCategory.SQUAD,
    winnerTag = winnerTag,
    runnerUpTag = runnerUpTag,
    topFraggerTag = topFraggerTag,
    topFraggerKills = topFraggerKills,
    prizeCoinsAwarded = prizeCoinsAwarded,
    publishedAtLabel = publishedAtLabel
)

fun MatchResultRecord.toEntity(createdAtMillis: Long = System.currentTimeMillis()): MatchResultEntity = MatchResultEntity(
    id = id,
    tournamentId = tournamentId,
    tournamentTitle = tournamentTitle,
    categoryName = category.name,
    winnerTag = winnerTag,
    runnerUpTag = runnerUpTag,
    topFraggerTag = topFraggerTag,
    topFraggerKills = topFraggerKills,
    prizeCoinsAwarded = prizeCoinsAwarded,
    publishedAtLabel = publishedAtLabel,
    createdAtMillis = createdAtMillis
)

fun CoinTransactionEntity.toDomain(): CoinTransaction = CoinTransaction(
    id = id,
    playerId = playerId,
    title = title,
    timestamp = timestamp,
    coins = coins,
    isCredit = isCredit
)

fun CoinTransaction.toEntity(createdAtMillis: Long = System.currentTimeMillis()): CoinTransactionEntity =
    CoinTransactionEntity(
        id = id,
        playerId = playerId,
        title = title,
        timestamp = timestamp,
        coins = coins,
        isCredit = isCredit,
        createdAtMillis = createdAtMillis
    )

fun EsportsNotificationEntity.toDomain(): EsportsNotification = EsportsNotification(
    id = id,
    title = title,
    message = message,
    audienceLabel = audienceLabel,
    timestampLabel = timestampLabel,
    isImportant = isImportant
)

fun EsportsNotification.toEntity(createdAtMillis: Long = System.currentTimeMillis()): EsportsNotificationEntity =
    EsportsNotificationEntity(
        id = id,
        title = title,
        message = message,
        audienceLabel = audienceLabel,
        timestampLabel = timestampLabel,
        isImportant = isImportant,
        createdAtMillis = createdAtMillis
    )

fun SupportRequestEntity.toDomain(): SupportRequest = SupportRequest(
    id = id,
    playerId = playerId,
    gamerTag = gamerTag,
    freeFireUid = freeFireUid,
    category = category,
    subject = subject,
    message = message,
    status = SupportStatus.entries.firstOrNull { it.name == statusName } ?: SupportStatus.OPEN,
    adminReply = adminReply,
    createdAtLabel = createdAtLabel
)

fun SupportRequest.toEntity(createdAtMillis: Long = System.currentTimeMillis()): SupportRequestEntity =
    SupportRequestEntity(
        id = id,
        playerId = playerId,
        gamerTag = gamerTag,
        freeFireUid = freeFireUid,
        category = category,
        subject = subject,
        message = message,
        statusName = status.name,
        adminReply = adminReply,
        createdAtLabel = createdAtLabel,
        createdAtMillis = createdAtMillis
    )

fun DepositRequestEntity.toDomain(): DepositRequest = DepositRequest(
    id = id,
    playerId = playerId,
    gamerTag = gamerTag,
    freeFireUid = freeFireUid,
    coinsRequested = coinsRequested,
    utrNumber = utrNumber,
    upiIdPaidTo = upiIdPaidTo,
    status = DepositStatus.entries.firstOrNull { it.name == statusName } ?: DepositStatus.PENDING,
    adminNote = adminNote,
    requestedAtLabel = requestedAtLabel
)

fun DepositRequest.toEntity(createdAtMillis: Long = System.currentTimeMillis()): DepositRequestEntity =
    DepositRequestEntity(
        id = id,
        playerId = playerId,
        gamerTag = gamerTag,
        freeFireUid = freeFireUid,
        coinsRequested = coinsRequested,
        utrNumber = utrNumber,
        upiIdPaidTo = upiIdPaidTo,
        statusName = status.name,
        adminNote = adminNote,
        requestedAtLabel = requestedAtLabel,
        createdAtMillis = createdAtMillis
    )

fun WithdrawalRequestEntity.toDomain(): WithdrawalRequest = WithdrawalRequest(
    id = id,
    playerId = playerId,
    gamerTag = gamerTag,
    freeFireUid = freeFireUid,
    destinationUpiId = destinationUpiId,
    coinsRequested = coinsRequested,
    status = WithdrawalStatus.entries.firstOrNull { it.name == statusName } ?: WithdrawalStatus.PENDING,
    adminNote = adminNote,
    requestedAtLabel = requestedAtLabel
)

fun WithdrawalRequest.toEntity(createdAtMillis: Long = System.currentTimeMillis()): WithdrawalRequestEntity =
    WithdrawalRequestEntity(
        id = id,
        playerId = playerId,
        gamerTag = gamerTag,
        freeFireUid = freeFireUid,
        destinationUpiId = destinationUpiId,
        coinsRequested = coinsRequested,
        statusName = status.name,
        adminNote = adminNote,
        requestedAtLabel = requestedAtLabel,
        createdAtMillis = createdAtMillis
    )

fun AppConfigEntity.toUpiSettings(): UpiSettings = UpiSettings(
    adminUpiId = adminUpiId,
    displayName = upiDisplayName,
    showOnWalletScreen = showUpiOnWalletScreen,
    complianceNotice = complianceNotice
)

fun AppConfigEntity.toWithdrawalLimits(): WithdrawalLimitSettings = WithdrawalLimitSettings(
    minCoins = minCoins,
    maxCoins = maxCoins,
    minDepositCoins = minDepositCoins,
    maxDepositCoins = maxDepositCoins,
    dailyRequestLimit = dailyRequestLimit,
    referralBonusCoins = referralBonusCoins,
    realMoneyPayoutsEnabled = realMoneyPayoutsEnabled
)
