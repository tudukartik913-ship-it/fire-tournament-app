package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TournamentEntity::class,
        PlayerProfileEntity::class,
        PlayerAccountEntity::class,
        TournamentRegistrationEntity::class,
        LeaderboardEntryEntity::class,
        MatchResultEntity::class,
        CoinTransactionEntity::class,
        EsportsNotificationEntity::class,
        SupportRequestEntity::class,
        DepositRequestEntity::class,
        WithdrawalRequestEntity::class,
        AppConfigEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class SanjayEsportsDatabase : RoomDatabase() {
    abstract fun esportsDao(): EsportsDao

    companion object {
        @Volatile
        private var INSTANCE: SanjayEsportsDatabase? = null

        private val MIGRATION_4_5 = object : androidx.room.migration.Migration(4, 5) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE registrations ADD COLUMN isFirstMatch INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE registrations ADD COLUMN killsCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE registrations ADD COLUMN killRewardCoins INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE registrations ADD COLUMN placementRank INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_config ADD COLUMN appInstallCount INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE app_config ADD COLUMN installTracked INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): SanjayEsportsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SanjayEsportsDatabase::class.java,
                    "sanjay_esports_db"
                )
                    .addMigrations(MIGRATION_4_5)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
