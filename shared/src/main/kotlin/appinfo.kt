package com.trust.shield

data class AppInfo(
    var appName: String,
    val packageName: String,
    var permissions: List<String>,
    var riskScore: Int = 0,
    var cpuUsage: Double = 0.0,
    var ramUsage: Double = 0.0, // in MB
    var networkUsage: Double = 0.0, // in KB/s
    var batteryConsumption: Double = 0.0, // in %
    var isActive: Boolean = false,
    var isRecordingScreen: Boolean = false,
    var isSendingSms: Boolean = false,
    var isUsingAccessibility: Boolean = false,
    var isBackgroundChatbot: Boolean = false,
    var sensorActive: String = "NONE", // CAMERA, MICROPHONE, BOTH, NONE
    var status: String = "Safe", // Safe, Suspicious, High Risk
    var suspiciousReason: String = "",
    var isWhitelisted: Boolean = false
)

fun getFriendlyAppName(packageName: String, defaultName: String? = null): String {
    val lowerPkg = packageName.lowercase()
    
    // Explicit system/package name overrides
    if (lowerPkg.contains("federatedcompute")) return "Federated Compute Service"
    if (lowerPkg.contains("lppe")) return "LPPe Service"
    if (lowerPkg.contains("sharedlibrary") || lowerPkg.contains("shared_library") || lowerPkg.contains("shared.library")) return "Android Shared Library"
    if (lowerPkg.contains("oplus")) {
        val parts = packageName.split(".")
        var name = parts.lastOrNull() ?: "Service"
        if (name.lowercase() == "engine" || name.lowercase() == "oplus") {
            name = "System Service"
        }
        val cleanName = name.split(Regex("[-_ ]+"))
            .joinToString(" ") { word ->
                word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
        return "OPlus $cleanName"
    }

    val mapping = mapOf(
        "com.whatsapp" to "WhatsApp",
        "com.instagram.android" to "Instagram",
        "com.android.chrome" to "Google Chrome",
        "com.crypto.miner" to "Crypto Miner Pro",
        "com.xyz.assistant" to "XYZ Assistant",
        "com.smart.camera" to "Smart Camera Security",
        "com.audio.recorder" to "Audio Recorder Sync",
        "com.system.overlay" to "Overlay Keyboard Pro",
        "com.android.settings" to "Settings",
        "com.android.systemui" to "System UI Service",
        "com.mock.installed" to "Mock Assistant",
        "com.whatsapp.w4b" to "WhatsApp Business",
        "com.facebook.katana" to "Facebook",
        "com.facebook.orca" to "Messenger",
        "com.twitter.android" to "Twitter",
        "com.zhiliaoapp.musically" to "TikTok",
        "com.spotify.music" to "Spotify",
        "com.netflix.mediaclient" to "Netflix"
    )
    mapping[lowerPkg]?.let { return it }
    
    for ((key, value) in mapping) {
        if (lowerPkg.contains(key) || key.contains(lowerPkg)) {
            return value
        }
    }
    
    if (defaultName != null && !defaultName.contains(".") && !defaultName.contains("/")) {
        val lowerDefault = defaultName.lowercase()
        if (lowerDefault.contains("federatedcompute")) return "Federated Compute Service"
        if (lowerDefault.contains("lppe")) return "LPPe Service"
        if (lowerDefault.contains("sharedlibrary") || lowerDefault.contains("shared_library") || lowerDefault.contains("shared.library")) return "Android Shared Library"
        if (lowerDefault.contains("oplus")) {
            return defaultName.split(Regex("[-_ ]+"))
                .joinToString(" ") { word ->
                    word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                }
        }
        return defaultName
    }
    
    val parts = packageName.split(".").filter { it.isNotEmpty() }
    if (parts.isNotEmpty()) {
        var name = parts.last()
        if ((name == "android" || name == "overlay" || name == "resources" || name == "app") && parts.size > 1) {
            name = parts[parts.size - 2]
        }
        return name.split(Regex("[-_ ]+"))
            .joinToString(" ") { word ->
                word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
    }
    return defaultName ?: packageName
}

