package com.trust.shield

class AppScanner {

    fun scanApps(): List<AppInfo> {
        return listOf(
            AppInfo(
                appName = "System UI Service",
                packageName = "com.android.systemui",
                permissions = listOf("android.permission.INTERNET", "android.permission.ACCESS_NETWORK_STATE"),
                cpuUsage = 1.2,
                ramUsage = 72.0,
                networkUsage = 0.5,
                batteryConsumption = 0.4,
                isActive = true
            ),
            AppInfo(
                appName = "XYZ Assistant",
                packageName = "com.xyz.assistant",
                permissions = listOf("android.permission.INTERNET", "android.permission.RECORD_AUDIO", "android.permission.RECEIVE_BOOT_COMPLETED"),
                cpuUsage = 8.5,
                ramUsage = 310.0,
                networkUsage = 42.0,
                batteryConsumption = 3.5,
                isActive = true,
                isBackgroundChatbot = true,
                sensorActive = "MICROPHONE"
            ),
            AppInfo(
                appName = "Crypto Miner Pro",
                packageName = "com.crypto.miner",
                permissions = listOf("android.permission.INTERNET", "android.permission.SYSTEM_ALERT_WINDOW"),
                cpuUsage = 92.0,
                ramUsage = 420.0,
                networkUsage = 340.0,
                batteryConsumption = 22.0,
                isActive = true,
                isRecordingScreen = false
            ),
            AppInfo(
                appName = "Smart Camera Security",
                packageName = "com.smart.camera",
                permissions = listOf("android.permission.INTERNET", "android.permission.CAMERA"),
                cpuUsage = 4.0,
                ramUsage = 110.0,
                networkUsage = 18.0,
                batteryConsumption = 1.8,
                isActive = true,
                sensorActive = "CAMERA"
            ),
            AppInfo(
                appName = "Audio Recorder Sync",
                packageName = "com.audio.recorder",
                permissions = listOf("android.permission.INTERNET", "android.permission.RECORD_AUDIO"),
                cpuUsage = 3.5,
                ramUsage = 85.0,
                networkUsage = 12.0,
                batteryConsumption = 1.5,
                isActive = true,
                sensorActive = "MICROPHONE"
            ),
            AppInfo(
                appName = "Chrome Browser",
                packageName = "com.android.chrome",
                permissions = listOf("android.permission.INTERNET", "android.permission.ACCESS_FINE_LOCATION"),
                cpuUsage = 2.0,
                ramUsage = 190.0,
                networkUsage = 35.0,
                batteryConsumption = 1.2,
                isActive = true
            ),
            AppInfo(
                appName = "Overlay Keyboard Pro",
                packageName = "com.system.overlay",
                permissions = listOf("android.permission.SYSTEM_ALERT_WINDOW", "android.permission.BIND_ACCESSIBILITY_SERVICE"),
                cpuUsage = 0.5,
                ramUsage = 45.0,
                networkUsage = 0.0,
                batteryConsumption = 0.2,
                isActive = true,
                isUsingAccessibility = true
            ),
            AppInfo(
                appName = "Settings",
                packageName = "com.android.settings",
                permissions = emptyList(),
                cpuUsage = 0.0,
                ramUsage = 15.0,
                networkUsage = 0.0,
                batteryConsumption = 0.0,
                isActive = false
            )
        )
    }
}

