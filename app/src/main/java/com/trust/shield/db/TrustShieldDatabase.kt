package com.trust.shield.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AppInfoEntity::class, SecurityAlertEntity::class, ScanHistoryEntity::class, WhitelistEntity::class],
    version = 2,
    exportSchema = false
)
abstract class TrustShieldDatabase : RoomDatabase() {

    abstract fun trustShieldDao(): TrustShieldDao

    companion object {
        @Volatile
        private var INSTANCE: TrustShieldDatabase? = null

        fun getDatabase(context: Context): TrustShieldDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TrustShieldDatabase::class.java,
                    "trust_shield_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
