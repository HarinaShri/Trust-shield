package com.trust.shield.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.trust.shield.AppInfo
import com.trust.shield.SecurityAlert

@Entity(tableName = "app_info")
data class AppInfoEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val permissions: String, // Comma separated permissions
    val riskScore: Int,
    val cpuUsage: Double,
    val ramUsage: Double,
    val networkUsage: Double,
    val batteryConsumption: Double,
    val isActive: Boolean,
    val isRecordingScreen: Boolean,
    val isSendingSms: Boolean,
    val isUsingAccessibility: Boolean,
    val isBackgroundChatbot: Boolean,
    val sensorActive: String,
    val status: String,
    val suspiciousReason: String,
    val isWhitelisted: Boolean
) {
    fun toAppInfo(): AppInfo {
        return AppInfo(
            appName = appName,
            packageName = packageName,
            permissions = if (permissions.isEmpty()) emptyList() else permissions.split(","),
            riskScore = riskScore,
            cpuUsage = cpuUsage,
            ramUsage = ramUsage,
            networkUsage = networkUsage,
            batteryConsumption = batteryConsumption,
            isActive = isActive,
            isRecordingScreen = isRecordingScreen,
            isSendingSms = isSendingSms,
            isUsingAccessibility = isUsingAccessibility,
            isBackgroundChatbot = isBackgroundChatbot,
            sensorActive = sensorActive,
            status = status,
            suspiciousReason = suspiciousReason,
            isWhitelisted = isWhitelisted
        )
    }

    companion object {
        fun fromAppInfo(app: AppInfo): AppInfoEntity {
            return AppInfoEntity(
                packageName = app.packageName,
                appName = app.appName,
                permissions = app.permissions.joinToString(","),
                riskScore = app.riskScore,
                cpuUsage = app.cpuUsage,
                ramUsage = app.ramUsage,
                networkUsage = app.networkUsage,
                batteryConsumption = app.batteryConsumption,
                isActive = app.isActive,
                isRecordingScreen = app.isRecordingScreen,
                isSendingSms = app.isSendingSms,
                isUsingAccessibility = app.isUsingAccessibility,
                isBackgroundChatbot = app.isBackgroundChatbot,
                sensorActive = app.sensorActive,
                status = app.status,
                suspiciousReason = app.suspiciousReason,
                isWhitelisted = app.isWhitelisted
            )
        }
    }
}

@Entity(tableName = "security_alert")
data class SecurityAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val appName: String,
    val packageName: String,
    val title: String,
    val description: String,
    val level: String, // Critical, Warning, Info
    val timestamp: Long = System.currentTimeMillis()
) {
    fun toSecurityAlert(): SecurityAlert {
        return SecurityAlert(
            appName = appName,
            packageName = packageName,
            title = title,
            description = description,
            level = level
        )
    }

    companion object {
        fun fromSecurityAlert(alert: SecurityAlert): SecurityAlertEntity {
            return SecurityAlertEntity(
                appName = alert.appName,
                packageName = alert.packageName,
                title = alert.title,
                description = alert.description,
                level = alert.level
            )
        }
    }
}

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val scanTime: Long = System.currentTimeMillis(),
    val scanType: String, // Quick, Deep
    val overallScore: Int,
    val threatLevel: String,
    val safeCount: Int,
    val suspiciousCount: Int,
    val highRiskCount: Int,
    val criticalCount: Int
)

@Entity(tableName = "whitelist")
data class WhitelistEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val timestamp: Long = System.currentTimeMillis()
)

