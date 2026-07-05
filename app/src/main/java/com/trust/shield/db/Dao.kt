package com.trust.shield.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TrustShieldDao {

    // App Info Operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppInfos(apps: List<AppInfoEntity>)

    @Query("SELECT * FROM app_info")
    suspend fun getAllAppInfos(): List<AppInfoEntity>

    @Query("SELECT * FROM app_info WHERE packageName = :packageName")
    suspend fun getAppInfo(packageName: String): AppInfoEntity?

    @Query("DELETE FROM app_info WHERE packageName = :packageName")
    suspend fun deleteAppInfo(packageName: String)

    @Query("DELETE FROM app_info")
    suspend fun clearAppInfos()

    // Security Alert Operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: SecurityAlertEntity)

    @Query("SELECT * FROM security_alert ORDER BY timestamp DESC")
    suspend fun getAllAlerts(): List<SecurityAlertEntity>

    @Query("DELETE FROM security_alert WHERE packageName = :packageName")
    suspend fun deleteAlertsForPackage(packageName: String)

    @Query("DELETE FROM security_alert")
    suspend fun clearAlerts()

    // Scan History Operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScanHistory(scan: ScanHistoryEntity)

    @Query("SELECT * FROM scan_history ORDER BY scanTime DESC")
    suspend fun getScanHistory(): List<ScanHistoryEntity>

    // Whitelist Operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWhitelist(whitelist: WhitelistEntity)

    @Query("SELECT * FROM whitelist ORDER BY timestamp DESC")
    suspend fun getWhitelist(): List<WhitelistEntity>

    @Query("DELETE FROM whitelist WHERE packageName = :packageName")
    suspend fun deleteFromWhitelist(packageName: String)

    @Query("SELECT EXISTS(SELECT 1 FROM whitelist WHERE packageName = :packageName LIMIT 1)")
    suspend fun isWhitelisted(packageName: String): Boolean
}

