package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EsportsDao {
    // --- Queries ---
    @Query("SELECT * FROM tournaments ORDER BY createdAtMillis DESC")
    fun observeTournaments(): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM player_profile WHERE id = 'player_local' LIMIT 1")
    fun observePlayerProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_accounts ORDER BY coinBalance DESC")
    fun observePlayerAccounts(): Flow<List<PlayerAccountEntity>>

    @Query("SELECT * FROM player_accounts WHERE id = :id LIMIT 1")
    suspend fun getPlayerAccountById(id: String): PlayerAccountEntity?

    @Query("SELECT * FROM player_accounts WHERE email = :email LIMIT 1")
    suspend fun getPlayerAccountByEmail(email: String): PlayerAccountEntity?

    @Query("SELECT * FROM player_accounts WHERE phoneNumber = :phoneNumber LIMIT 1")
    suspend fun getPlayerAccountByPhone(phoneNumber: String): PlayerAccountEntity?

    @Query("SELECT * FROM player_accounts WHERE referralCode = :referralCode LIMIT 1")
    suspend fun getPlayerAccountByReferralCode(referralCode: String): PlayerAccountEntity?

    @Query("SELECT * FROM registrations ORDER BY createdAtMillis DESC")
    fun observeRegistrations(): Flow<List<TournamentRegistrationEntity>>

    @Query("SELECT * FROM leaderboard ORDER BY points DESC")
    fun observeLeaderboard(): Flow<List<LeaderboardEntryEntity>>

    @Query("SELECT * FROM match_results ORDER BY createdAtMillis DESC")
    fun observeMatchResults(): Flow<List<MatchResultEntity>>

    @Query("SELECT * FROM coin_transactions ORDER BY createdAtMillis DESC")
    fun observeCoinTransactions(): Flow<List<CoinTransactionEntity>>

    @Query("SELECT * FROM notifications ORDER BY createdAtMillis DESC")
    fun observeNotifications(): Flow<List<EsportsNotificationEntity>>

    @Query("SELECT * FROM support_requests ORDER BY createdAtMillis DESC")
    fun observeSupportRequests(): Flow<List<SupportRequestEntity>>

    @Query("SELECT * FROM deposit_requests ORDER BY createdAtMillis DESC")
    fun observeDepositRequests(): Flow<List<DepositRequestEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM deposit_requests WHERE utrNumber = :utr)")
    suspend fun existsDepositByUtr(utr: String): Boolean

    @Query("SELECT * FROM withdrawal_requests ORDER BY createdAtMillis DESC")
    fun observeWithdrawalRequests(): Flow<List<WithdrawalRequestEntity>>

    @Query("SELECT * FROM app_config WHERE id = 1 LIMIT 1")
    fun observeAppConfig(): Flow<AppConfigEntity?>

    @Query("SELECT * FROM app_config WHERE id = 1 LIMIT 1")
    suspend fun getAppConfigOnce(): AppConfigEntity?

    // --- Mutations ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTournament(tournament: TournamentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTournaments(tournaments: List<TournamentEntity>)

    @Query("DELETE FROM tournaments WHERE id = :tournamentId")
    suspend fun deleteTournamentById(tournamentId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayerProfile(profile: PlayerProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayerAccount(account: PlayerAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRegistration(registration: TournamentRegistrationEntity)

    @Query("DELETE FROM registrations WHERE tournamentId = :tournamentId")
    suspend fun deleteRegistrationsByTournamentId(tournamentId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeaderboardEntry(entry: LeaderboardEntryEntity)

    @Query("DELETE FROM leaderboard WHERE id = :entryId")
    suspend fun deleteLeaderboardEntryById(entryId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMatchResult(result: MatchResultEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoinTransaction(transaction: CoinTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: EsportsNotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSupportRequest(request: SupportRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDepositRequest(request: DepositRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWithdrawalRequest(request: WithdrawalRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppConfig(config: AppConfigEntity)
}
