package com.example.data

import com.example.data.local.AppConfigEntity
import com.example.data.local.EsportsDao
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.model.AccountStatus
import com.example.model.CoinTransaction
import com.example.model.DepositRequest
import com.example.model.EsportsNotification
import com.example.model.LeaderboardEntry
import com.example.model.MatchResultRecord
import com.example.model.PlayerAccount
import com.example.model.PlayerProfile
import com.example.model.SupportRequest
import com.example.model.Tournament
import com.example.model.TournamentRegistration
import com.example.model.WithdrawalRequest
import com.example.util.PasswordSecurityHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

interface EsportsRepository {
    val tournaments: Flow<List<Tournament>>
    val playerProfile: Flow<PlayerProfile>
    val playerAccounts: Flow<List<PlayerAccount>>
    val registrations: Flow<List<TournamentRegistration>>
    val leaderboard: Flow<List<LeaderboardEntry>>
    val matchResults: Flow<List<MatchResultRecord>>
    val coinTransactions: Flow<List<CoinTransaction>>
    val notifications: Flow<List<EsportsNotification>>
    val supportRequests: Flow<List<SupportRequest>>
    val depositRequests: Flow<List<DepositRequest>>
    val withdrawalRequests: Flow<List<WithdrawalRequest>>
    val appConfig: Flow<AppConfigEntity>

    suspend fun getAppConfig(): AppConfigEntity
    suspend fun checkRegistrationEligibility(
        email: String,
        phoneNumber: String,
        referralCodeUsed: String = ""
    ): Result<String>
    suspend fun registerPlayerAccount(
        email: String,
        phoneNumber: String,
        password: String,
        referralCodeUsed: String = "",
        referralBonusInr: Int = 10
    ): Result<PlayerAccount>
    suspend fun authenticatePlayerAccount(email: String, phoneNumber: String, password: String): Result<PlayerAccount>
    suspend fun upsertTournament(tournament: Tournament)
    suspend fun upsertTournaments(tournaments: List<Tournament>)
    suspend fun deleteTournament(tournamentId: String)
    suspend fun upsertPlayerProfile(profile: PlayerProfile)
    suspend fun upsertPlayerAccount(account: PlayerAccount)
    suspend fun upsertRegistration(registration: TournamentRegistration)
    suspend fun upsertLeaderboardEntry(entry: LeaderboardEntry)
    suspend fun deleteLeaderboardEntry(entryId: String)
    suspend fun upsertMatchResult(result: MatchResultRecord)
    suspend fun insertCoinTransaction(transaction: CoinTransaction)
    suspend fun insertNotification(notification: EsportsNotification)
    suspend fun upsertSupportRequest(request: SupportRequest)
    suspend fun upsertDepositRequest(request: DepositRequest)
    suspend fun isUtrAlreadyUsed(utrNumber: String): Boolean
    suspend fun upsertWithdrawalRequest(request: WithdrawalRequest)
    suspend fun upsertAppConfig(config: AppConfigEntity)
}

class RoomEsportsRepository(
    private val dao: EsportsDao
) : EsportsRepository {

    override val tournaments: Flow<List<Tournament>> =
        dao.observeTournaments().map { list -> list.map { it.toDomain() } }

    override val playerProfile: Flow<PlayerProfile> =
        dao.observePlayerProfile().map { it?.toDomain() ?: PlayerProfile() }

    override val playerAccounts: Flow<List<PlayerAccount>> =
        dao.observePlayerAccounts().map { list -> list.map { it.toDomain() } }

    override val registrations: Flow<List<TournamentRegistration>> =
        dao.observeRegistrations().map { list -> list.map { it.toDomain() } }

    override val leaderboard: Flow<List<LeaderboardEntry>> =
        dao.observeLeaderboard().map { list -> list.map { it.toDomain() } }

    override val matchResults: Flow<List<MatchResultRecord>> =
        dao.observeMatchResults().map { list -> list.map { it.toDomain() } }

    override val coinTransactions: Flow<List<CoinTransaction>> =
        dao.observeCoinTransactions().map { list -> list.map { it.toDomain() } }

    override val notifications: Flow<List<EsportsNotification>> =
        dao.observeNotifications().map { list -> list.map { it.toDomain() } }

    override val supportRequests: Flow<List<SupportRequest>> =
        dao.observeSupportRequests().map { list -> list.map { it.toDomain() } }

    override val depositRequests: Flow<List<DepositRequest>> =
        dao.observeDepositRequests().map { list -> list.map { it.toDomain() } }

    override val withdrawalRequests: Flow<List<WithdrawalRequest>> =
        dao.observeWithdrawalRequests().map { list -> list.map { it.toDomain() } }

    override val appConfig: Flow<AppConfigEntity> =
        dao.observeAppConfig().map { it ?: AppConfigEntity() }

    override suspend fun getAppConfig(): AppConfigEntity =
        dao.getAppConfigOnce() ?: AppConfigEntity()

    override suspend fun checkRegistrationEligibility(
        email: String,
        phoneNumber: String,
        referralCodeUsed: String
    ): Result<String> {
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = phoneNumber.filter(Char::isDigit)
        if (dao.getPlayerAccountByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email is already registered."))
        }
        if (dao.getPlayerAccountByPhone(cleanPhone) != null) {
            return Result.failure(IllegalStateException("An account with this phone number is already registered."))
        }
        val cleanRef = referralCodeUsed.trim().uppercase()
        if (cleanRef.isNotBlank()) {
            val referrer = dao.getPlayerAccountByReferralCode(cleanRef)
                ?: return Result.failure(IllegalArgumentException("Referral code '$cleanRef' was not found."))
            if (referrer.email.equals(cleanEmail, ignoreCase = true) || referrer.phoneNumber == cleanPhone) {
                return Result.failure(IllegalArgumentException("Self-referral is not allowed."))
            }
        }
        return Result.success(cleanRef)
    }

    override suspend fun registerPlayerAccount(
        email: String,
        phoneNumber: String,
        password: String,
        referralCodeUsed: String,
        referralBonusInr: Int
    ): Result<PlayerAccount> {
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = phoneNumber.filter(Char::isDigit)
        if (dao.getPlayerAccountByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email is already registered."))
        }
        if (dao.getPlayerAccountByPhone(cleanPhone) != null) {
            return Result.failure(IllegalStateException("An account with this phone number is already registered."))
        }

        val cleanRef = referralCodeUsed.trim().uppercase()
        val referrerEntity = if (cleanRef.isNotBlank()) {
            val found = dao.getPlayerAccountByReferralCode(cleanRef)
                ?: return Result.failure(IllegalArgumentException("Referral code '$cleanRef' was not found."))
            if (found.email.equals(cleanEmail, ignoreCase = true) || found.phoneNumber == cleanPhone) {
                return Result.failure(IllegalArgumentException("Self-referral is not allowed."))
            }
            found
        } else {
            null
        }

        var ownCode = PasswordSecurityHelper.generateReferralCode()
        while (ownCode == cleanRef || dao.getPlayerAccountByReferralCode(ownCode) != null) {
            ownCode = PasswordSecurityHelper.generateReferralCode()
        }

        val salt = PasswordSecurityHelper.generateSaltHex()
        val hash = PasswordSecurityHelper.hashPasswordHex(password, salt)
        val account = PlayerAccount(
            id = "player_${System.currentTimeMillis()}",
            gamerTag = "",
            freeFireUid = "",
            email = cleanEmail,
            phoneNumber = cleanPhone,
            clanName = "",
            kdRatio = "0.00",
            rankTier = "Unranked",
            level = 1,
            coinBalance = 0,
            totalKills = 0,
            booyahs = 0,
            matchesPlayed = 0,
            status = AccountStatus.ACTIVE,
            banReason = "",
            isVerified = true,
            referralCode = ownCode,
            referredByCode = referrerEntity?.referralCode.orEmpty(),
            referralCount = 0,
            referralEarningsCoins = 0
        )
        dao.upsertPlayerAccount(account.toEntity(passwordSalt = salt, passwordHash = hash))

        if (referrerEntity != null && referralBonusInr > 0) {
            val updatedReferrer = referrerEntity.copy(
                coinBalance = referrerEntity.coinBalance + referralBonusInr,
                referralCount = referrerEntity.referralCount + 1,
                referralEarningsCoins = referrerEntity.referralEarningsCoins + referralBonusInr
            )
            dao.upsertPlayerAccount(updatedReferrer)
            val maskedPhone = "******${cleanPhone.takeLast(4)}"
            dao.insertCoinTransaction(
                CoinTransaction(
                    id = "tx_ref_${System.currentTimeMillis()}",
                    playerId = referrerEntity.id,
                    title = "Referral Bonus • Friend Joined ($maskedPhone)",
                    timestamp = "Just now",
                    coins = referralBonusInr,
                    isCredit = true
                ).toEntity()
            )
        }
        return Result.success(account)
    }

    override suspend fun authenticatePlayerAccount(
        email: String,
        phoneNumber: String,
        password: String
    ): Result<PlayerAccount> {
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = phoneNumber.filter(Char::isDigit)
        val entity = dao.getPlayerAccountByEmail(cleanEmail)
            ?: return Result.failure(SecurityException("No registered account found for this email."))
        if (entity.phoneNumber != cleanPhone) {
            return Result.failure(SecurityException("Phone number does not match this registered account."))
        }
        if (!PasswordSecurityHelper.verifyPassword(password, entity.passwordSalt, entity.passwordHash)) {
            return Result.failure(SecurityException("Incorrect password."))
        }
        return Result.success(entity.toDomain())
    }

    override suspend fun upsertTournament(tournament: Tournament) {
        dao.upsertTournament(tournament.toEntity())
    }

    override suspend fun upsertTournaments(tournaments: List<Tournament>) {
        dao.upsertTournaments(tournaments.map { it.toEntity() })
    }

    override suspend fun deleteTournament(tournamentId: String) {
        dao.deleteTournamentById(tournamentId)
        dao.deleteRegistrationsByTournamentId(tournamentId)
    }

    override suspend fun upsertPlayerProfile(profile: PlayerProfile) {
        dao.upsertPlayerProfile(profile.toEntity())
    }

    override suspend fun upsertPlayerAccount(account: PlayerAccount) {
        val existing = dao.getPlayerAccountById(account.id)
        dao.upsertPlayerAccount(
            account.toEntity(
                passwordSalt = existing?.passwordSalt.orEmpty(),
                passwordHash = existing?.passwordHash.orEmpty()
            )
        )
    }

    override suspend fun upsertRegistration(registration: TournamentRegistration) {
        dao.upsertRegistration(registration.toEntity())
    }

    override suspend fun upsertLeaderboardEntry(entry: LeaderboardEntry) {
        dao.upsertLeaderboardEntry(entry.toEntity())
    }

    override suspend fun deleteLeaderboardEntry(entryId: String) {
        dao.deleteLeaderboardEntryById(entryId)
    }

    override suspend fun upsertMatchResult(result: MatchResultRecord) {
        dao.upsertMatchResult(result.toEntity())
    }

    override suspend fun insertCoinTransaction(transaction: CoinTransaction) {
        dao.insertCoinTransaction(transaction.toEntity())
    }

    override suspend fun insertNotification(notification: EsportsNotification) {
        dao.insertNotification(notification.toEntity())
    }

    override suspend fun upsertSupportRequest(request: SupportRequest) {
        dao.upsertSupportRequest(request.toEntity())
    }

    override suspend fun upsertDepositRequest(request: DepositRequest) {
        dao.upsertDepositRequest(request.toEntity())
    }

    override suspend fun isUtrAlreadyUsed(utrNumber: String): Boolean =
        dao.existsDepositByUtr(utrNumber.trim())

    override suspend fun upsertWithdrawalRequest(request: WithdrawalRequest) {
        dao.upsertWithdrawalRequest(request.toEntity())
    }

    override suspend fun upsertAppConfig(config: AppConfigEntity) {
        dao.upsertAppConfig(config)
    }
}

class InMemoryEsportsRepository : EsportsRepository {
    private val _tournaments = MutableStateFlow<List<Tournament>>(emptyList())
    private val _playerProfile = MutableStateFlow(PlayerProfile())
    private val _playerAccounts = MutableStateFlow<List<PlayerAccount>>(emptyList())
    private val _playerCredentials = mutableMapOf<String, Pair<String, String>>()
    private val _registrations = MutableStateFlow<List<TournamentRegistration>>(emptyList())
    private val _leaderboard = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    private val _matchResults = MutableStateFlow<List<MatchResultRecord>>(emptyList())
    private val _coinTransactions = MutableStateFlow<List<CoinTransaction>>(emptyList())
    private val _notifications = MutableStateFlow<List<EsportsNotification>>(emptyList())
    private val _supportRequests = MutableStateFlow<List<SupportRequest>>(emptyList())
    private val _depositRequests = MutableStateFlow<List<DepositRequest>>(emptyList())
    private val _withdrawalRequests = MutableStateFlow<List<WithdrawalRequest>>(emptyList())
    private val _appConfig = MutableStateFlow(AppConfigEntity())

    override val tournaments: Flow<List<Tournament>> = _tournaments.asStateFlow()
    override val playerProfile: Flow<PlayerProfile> = _playerProfile.asStateFlow()
    override val playerAccounts: Flow<List<PlayerAccount>> = _playerAccounts.asStateFlow()
    override val registrations: Flow<List<TournamentRegistration>> = _registrations.asStateFlow()
    override val leaderboard: Flow<List<LeaderboardEntry>> = _leaderboard.asStateFlow()
    override val matchResults: Flow<List<MatchResultRecord>> = _matchResults.asStateFlow()
    override val coinTransactions: Flow<List<CoinTransaction>> = _coinTransactions.asStateFlow()
    override val notifications: Flow<List<EsportsNotification>> = _notifications.asStateFlow()
    override val supportRequests: Flow<List<SupportRequest>> = _supportRequests.asStateFlow()
    override val depositRequests: Flow<List<DepositRequest>> = _depositRequests.asStateFlow()
    override val withdrawalRequests: Flow<List<WithdrawalRequest>> = _withdrawalRequests.asStateFlow()
    override val appConfig: Flow<AppConfigEntity> = _appConfig.asStateFlow()

    override suspend fun getAppConfig(): AppConfigEntity = _appConfig.value

    override suspend fun checkRegistrationEligibility(
        email: String,
        phoneNumber: String,
        referralCodeUsed: String
    ): Result<String> {
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = phoneNumber.filter(Char::isDigit)
        if (_playerAccounts.value.any { it.email.equals(cleanEmail, ignoreCase = true) }) {
            return Result.failure(IllegalStateException("An account with this email is already registered."))
        }
        if (_playerAccounts.value.any { it.phoneNumber == cleanPhone }) {
            return Result.failure(IllegalStateException("An account with this phone number is already registered."))
        }
        val cleanRef = referralCodeUsed.trim().uppercase()
        if (cleanRef.isNotBlank()) {
            val referrer = _playerAccounts.value.firstOrNull { it.referralCode.equals(cleanRef, ignoreCase = true) }
                ?: return Result.failure(IllegalArgumentException("Referral code '$cleanRef' was not found."))
            if (referrer.email.equals(cleanEmail, ignoreCase = true) || referrer.phoneNumber == cleanPhone) {
                return Result.failure(IllegalArgumentException("Self-referral is not allowed."))
            }
        }
        return Result.success(cleanRef)
    }

    override suspend fun registerPlayerAccount(
        email: String,
        phoneNumber: String,
        password: String,
        referralCodeUsed: String,
        referralBonusInr: Int
    ): Result<PlayerAccount> {
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = phoneNumber.filter(Char::isDigit)
        if (_playerAccounts.value.any { it.email.equals(cleanEmail, ignoreCase = true) }) {
            return Result.failure(IllegalStateException("An account with this email is already registered."))
        }
        if (_playerAccounts.value.any { it.phoneNumber == cleanPhone }) {
            return Result.failure(IllegalStateException("An account with this phone number is already registered."))
        }
        val cleanRef = referralCodeUsed.trim().uppercase()
        val referrer = if (cleanRef.isNotBlank()) {
            val found = _playerAccounts.value.firstOrNull { it.referralCode.equals(cleanRef, ignoreCase = true) }
                ?: return Result.failure(IllegalArgumentException("Referral code '$cleanRef' was not found."))
            if (found.email.equals(cleanEmail, ignoreCase = true) || found.phoneNumber == cleanPhone) {
                return Result.failure(IllegalArgumentException("Self-referral is not allowed."))
            }
            found
        } else {
            null
        }

        var ownCode = PasswordSecurityHelper.generateReferralCode()
        while (ownCode == cleanRef || _playerAccounts.value.any { it.referralCode == ownCode }) {
            ownCode = PasswordSecurityHelper.generateReferralCode()
        }

        val salt = PasswordSecurityHelper.generateSaltHex()
        val hash = PasswordSecurityHelper.hashPasswordHex(password, salt)
        val account = PlayerAccount(
            id = "player_${System.currentTimeMillis()}_${_playerAccounts.value.size}",
            gamerTag = "",
            freeFireUid = "",
            email = cleanEmail,
            phoneNumber = cleanPhone,
            clanName = "",
            kdRatio = "0.00",
            rankTier = "Unranked",
            level = 1,
            coinBalance = 0,
            totalKills = 0,
            booyahs = 0,
            matchesPlayed = 0,
            status = AccountStatus.ACTIVE,
            banReason = "",
            isVerified = true,
            referralCode = ownCode,
            referredByCode = referrer?.referralCode.orEmpty(),
            referralCount = 0,
            referralEarningsCoins = 0
        )
        _playerCredentials[account.id] = salt to hash
        upsertPlayerAccount(account)

        if (referrer != null && referralBonusInr > 0) {
            upsertPlayerAccount(
                referrer.copy(
                    coinBalance = referrer.coinBalance + referralBonusInr,
                    referralCount = referrer.referralCount + 1,
                    referralEarningsCoins = referrer.referralEarningsCoins + referralBonusInr
                )
            )
            val maskedPhone = "******${cleanPhone.takeLast(4)}"
            insertCoinTransaction(
                CoinTransaction(
                    id = "tx_ref_${System.currentTimeMillis()}",
                    playerId = referrer.id,
                    title = "Referral Bonus • Friend Joined ($maskedPhone)",
                    timestamp = "Just now",
                    coins = referralBonusInr,
                    isCredit = true
                )
            )
        }
        return Result.success(account)
    }

    override suspend fun authenticatePlayerAccount(
        email: String,
        phoneNumber: String,
        password: String
    ): Result<PlayerAccount> {
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = phoneNumber.filter(Char::isDigit)
        val account = _playerAccounts.value.firstOrNull { it.email.equals(cleanEmail, ignoreCase = true) }
            ?: return Result.failure(SecurityException("No registered account found for this email."))
        if (account.phoneNumber != cleanPhone) {
            return Result.failure(SecurityException("Phone number does not match this registered account."))
        }
        val creds = _playerCredentials[account.id]
            ?: return Result.failure(SecurityException("Account credentials missing."))
        if (!PasswordSecurityHelper.verifyPassword(password, creds.first, creds.second)) {
            return Result.failure(SecurityException("Incorrect password."))
        }
        return Result.success(account)
    }

    override suspend fun upsertTournament(tournament: Tournament) {
        _tournaments.update { list ->
            val without = list.filterNot { it.id == tournament.id }
            listOf(tournament) + without
        }
    }

    override suspend fun upsertTournaments(tournaments: List<Tournament>) {
        _tournaments.update { current ->
            val updatedIds = tournaments.map { it.id }.toSet()
            tournaments + current.filterNot { it.id in updatedIds }
        }
    }

    override suspend fun deleteTournament(tournamentId: String) {
        _tournaments.update { list -> list.filterNot { it.id == tournamentId } }
        _registrations.update { list -> list.filterNot { it.tournamentId == tournamentId } }
    }

    override suspend fun upsertPlayerProfile(profile: PlayerProfile) {
        _playerProfile.value = profile
    }

    override suspend fun upsertPlayerAccount(account: PlayerAccount) {
        _playerAccounts.update { list ->
            val without = list.filterNot { it.id == account.id }
            (listOf(account) + without).sortedByDescending { it.coinBalance }
        }
    }

    override suspend fun upsertRegistration(registration: TournamentRegistration) {
        _registrations.update { list ->
            val without = list.filterNot { it.id == registration.id }
            listOf(registration) + without
        }
    }

    override suspend fun upsertLeaderboardEntry(entry: LeaderboardEntry) {
        _leaderboard.update { list ->
            val without = list.filterNot { it.id == entry.id }
            (listOf(entry) + without).sortedByDescending { it.points }
        }
    }

    override suspend fun deleteLeaderboardEntry(entryId: String) {
        _leaderboard.update { list -> list.filterNot { it.id == entryId } }
    }

    override suspend fun upsertMatchResult(result: MatchResultRecord) {
        _matchResults.update { list ->
            val without = list.filterNot { it.id == result.id }
            listOf(result) + without
        }
    }

    override suspend fun insertCoinTransaction(transaction: CoinTransaction) {
        _coinTransactions.update { list -> listOf(transaction) + list }
    }

    override suspend fun insertNotification(notification: EsportsNotification) {
        _notifications.update { list -> listOf(notification) + list }
    }

    override suspend fun upsertSupportRequest(request: SupportRequest) {
        _supportRequests.update { list ->
            val without = list.filterNot { it.id == request.id }
            listOf(request) + without
        }
    }

    override suspend fun upsertDepositRequest(request: DepositRequest) {
        _depositRequests.update { list ->
            val without = list.filterNot { it.id == request.id }
            listOf(request) + without
        }
    }

    override suspend fun isUtrAlreadyUsed(utrNumber: String): Boolean {
        val clean = utrNumber.trim()
        return _depositRequests.value.any { it.utrNumber == clean }
    }

    override suspend fun upsertWithdrawalRequest(request: WithdrawalRequest) {
        _withdrawalRequests.update { list ->
            val without = list.filterNot { it.id == request.id }
            listOf(request) + without
        }
    }

    override suspend fun upsertAppConfig(config: AppConfigEntity) {
        _appConfig.value = config
    }
}
