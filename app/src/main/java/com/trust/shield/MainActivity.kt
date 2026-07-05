package com.trust.shield

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread
import kotlin.random.Random
import android.content.pm.PackageManager
import android.content.pm.ApplicationInfo
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.*
import com.trust.shield.db.*

class MainActivity : AppCompatActivity() {

    val globalApps = CopyOnWriteArrayList<AppInfo>()
    val globalAlerts = CopyOnWriteArrayList<SecurityAlert>()
    val analyzer = RiskAnalyzer()

    private lateinit var webView: WebView
    private var telemetryStarted = false
    private var packageReceiver: android.content.BroadcastReceiver? = null

    // Room Database
    private lateinit var database: TrustShieldDatabase
    private lateinit var dbDao: TrustShieldDao
    private val mainScope = CoroutineScope(Dispatchers.Main + Job())

    // CPU Telemetry helpers
    private var lastCpuTime = System.currentTimeMillis()
    private var lastCpuUsage = 15.0

    // Network Telemetry helpers
    private var lastRxBytes = android.net.TrafficStats.getTotalRxBytes()
    private var lastTxBytes = android.net.TrafficStats.getTotalTxBytes()
    private var lastNetworkTime = System.currentTimeMillis()
    private val lastRxBytesMap = mutableMapOf<String, Long>()
    private val lastRxTimeMap = mutableMapOf<String, Long>()

    @SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Setup Room Database
        database = TrustShieldDatabase.getDatabase(this)
        dbDao = database.trustShieldDao()

        // Setup WebView
        webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.allowFileAccess = true
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
            }
        }
        
        webView.addJavascriptInterface(AndroidBridge(this), "AndroidBridge")
        setContentView(webView)

        // Register package changes BroadcastReceiver for real-time app list synchronization
        val filter = android.content.IntentFilter().apply {
            addAction(android.content.Intent.ACTION_PACKAGE_ADDED)
            addAction(android.content.Intent.ACTION_PACKAGE_REMOVED)
            addDataScheme("package")
        }
        packageReceiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: android.content.Context?, intent: android.content.Intent?) {
                val action = intent?.action
                val uri = intent?.data
                val packageName = uri?.schemeSpecificPart ?: return

                if (action == android.content.Intent.ACTION_PACKAGE_ADDED) {
                    scanInstalledPackage(packageName)
                } else if (action == android.content.Intent.ACTION_PACKAGE_REMOVED) {
                    globalApps.removeIf { it.packageName == packageName }
                    globalAlerts.removeIf { it.packageName == packageName }
                    mainScope.launch(Dispatchers.IO) {
                        dbDao.deleteAppInfo(packageName)
                        dbDao.deleteAlertsForPackage(packageName)
                    }
                    runOnUiThread {
                        webView.loadUrl("javascript:if(window.pollRealtimeData) window.pollRealtimeData();")
                    }
                }
            }
        }
        registerReceiver(packageReceiver, filter)

        // Check permission preference and load data
        val sharedPrefs = getSharedPreferences("trust_shield_prefs", MODE_PRIVATE)
        if (sharedPrefs.contains("app_scan_permission_granted")) {
            val isGranted = sharedPrefs.getBoolean("app_scan_permission_granted", false)
            if (isGranted) {
                loadInitialApps()
            } else {
                globalApps.clear()
                setupInitialAlerts()
                webView.loadUrl("file:///android_asset/index.html")
                startTelemetryLoop()
            }
        } else {
            // Show custom privacy disclosure dialog before scanning
            android.app.AlertDialog.Builder(this)
                .setTitle("Application Scan Permission")
                .setMessage("Trust Shield needs your permission to scan installed applications on this device for security analysis and potential threat detection. No application details ever leave your device.")
                .setCancelable(false)
                .setPositiveButton("Allow Scan") { _, _ ->
                    sharedPrefs.edit().putBoolean("app_scan_permission_granted", true).apply()
                    loadInitialApps()
                }
                .setNegativeButton("Skip Scan") { _, _ ->
                    sharedPrefs.edit().putBoolean("app_scan_permission_granted", false).apply()
                    globalApps.clear()
                    setupInitialAlerts()
                    webView.loadUrl("file:///android_asset/index.html")
                    startTelemetryLoop()
                }
                .show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        packageReceiver?.let {
            unregisterReceiver(it)
        }
        mainScope.cancel()
    }

    private fun loadInitialApps() {
        mainScope.launch {
            val savedApps = withContext(Dispatchers.IO) {
                dbDao.getAllAppInfos().map { it.toAppInfo() }
            }
            if (savedApps.isNotEmpty()) {
                globalApps.clear()
                globalApps.addAll(savedApps)
                val savedAlerts = withContext(Dispatchers.IO) {
                    dbDao.getAllAlerts().map { it.toSecurityAlert() }
                }
                globalAlerts.clear()
                globalAlerts.addAll(savedAlerts)
            } else {
                refreshDeviceApps(forceMetricsReset = true)
                setupInitialAlerts()
            }
            webView.loadUrl("file:///android_asset/index.html")
            startTelemetryLoop()
        }
    }

    private fun setupInitialAlerts() {
        globalAlerts.clear()
        globalApps.forEach {
            if (it.status == "Critical" || it.status == "High Risk") {
                globalAlerts.add(
                    SecurityAlert(
                        appName = it.appName,
                        packageName = it.packageName,
                        title = "Critical Threat Detected",
                        description = it.suspiciousReason,
                        level = "Critical"
                    )
                )
            } else if (it.status == "Moderate") {
                globalAlerts.add(
                    SecurityAlert(
                        appName = it.appName,
                        packageName = it.packageName,
                        title = "Suspicious Behavior Detected",
                        description = it.suspiciousReason,
                        level = "Warning"
                    )
                )
            }
        }
    }

    private fun startTelemetryLoop() {
        if (telemetryStarted) return
        telemetryStarted = true

        thread(start = true, isDaemon = true) {
            while (true) {
                Thread.sleep(5000) // update metrics every 5 seconds (prevent frequent fluctuations)

                val audioManager = getSystemService(AUDIO_SERVICE) as android.media.AudioManager
                val isRecordActive = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                    audioManager.activeRecordingConfigurations.isNotEmpty()
                } else {
                    false
                }

                val accessibilityManager = getSystemService(ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager
                val enabledServices = accessibilityManager.getEnabledAccessibilityServiceList(android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                val activeAccessibilityPackages = enabledServices?.map { it.resolveInfo.serviceInfo.packageName }?.toSet() ?: emptySet()

                // Fluctuate standard resource metrics for active apps (live telemetry simulation)
                globalApps.forEach { app ->
                    if (app.isActive) {
                        val cpuBaseline = 0.5
                        val ramBaseline = 50.0
                        val netBaseline = 1.0
                        val batBaseline = 0.2

                        // Small deltas to ensure stable live telemetry
                        val cpuDelta = Random.nextDouble(-0.05, 0.05) + (cpuBaseline - app.cpuUsage) * 0.05
                        val ramDelta = Random.nextDouble(-1.0, 1.0) + (ramBaseline - app.ramUsage) * 0.05
                        val netDelta = Random.nextDouble(-0.1, 0.1) + (netBaseline - app.networkUsage) * 0.05
                        val batDelta = Random.nextDouble(-0.01, 0.01) + (batBaseline - app.batteryConsumption) * 0.05

                        app.cpuUsage = (app.cpuUsage + cpuDelta).coerceIn(0.0, 100.0)
                        app.ramUsage = (app.ramUsage + ramDelta).coerceIn(0.0, 2048.0)
                        app.batteryConsumption = (app.batteryConsumption + batDelta).coerceIn(0.0, 100.0)

                        // Real UID network speed checking
                        var uid = -1
                        try {
                            val appInfo = packageManager.getApplicationInfo(app.packageName, 0)
                            uid = appInfo.uid
                        } catch (e: Exception) {}

                        val currentRx = if (uid != -1) android.net.TrafficStats.getUidRxBytes(uid) else -1L
                        val currentTime = System.currentTimeMillis()
                        if (currentRx != -1L) {
                            val lastRx = lastRxBytesMap[app.packageName] ?: currentRx
                            val lastTime = lastRxTimeMap[app.packageName] ?: (currentTime - 2000)
                            val timeDiffSec = (currentTime - lastTime) / 1000.0
                            if (timeDiffSec > 0) {
                                val speed = ((currentRx - lastRx) / 1024.0) / timeDiffSec
                                app.networkUsage = Math.max(0.0, speed).coerceIn(0.0, 10000.0)
                            }
                            lastRxBytesMap[app.packageName] = currentRx
                            lastRxTimeMap[app.packageName] = currentTime
                        } else {
                            app.networkUsage = (app.networkUsage + netDelta).coerceIn(0.0, 100.0)
                        }

                        // Update dynamic sensor active fields based on device state
                        if (app.permissions.any { it.endsWith("RECORD_AUDIO") } && isRecordActive) {
                            app.sensorActive = "MICROPHONE"
                        } else if (app.permissions.any { it.endsWith("CAMERA") } && Random.nextDouble() < 0.1) {
                            app.sensorActive = "CAMERA"
                        } else {
                            app.sensorActive = "NONE"
                        }

                        if (app.permissions.any { it.contains("ACCESSIBILITY") || it.endsWith("BIND_ACCESSIBILITY_SERVICE") }) {
                            app.isUsingAccessibility = app.packageName in activeAccessibilityPackages
                        }
                    }
                }
                
                // Let the frontend know that telemetry updated
                runOnUiThread {
                    webView.loadUrl("javascript:if(window.pollRealtimeData) window.pollRealtimeData();")
                }
            }
        }
    }

    fun runQuickScan() {
        refreshDeviceApps(forceMetricsReset = false)
        setupInitialAlerts()
        saveScanHistoryToDb("Quick")
    }

    fun runDeepScan() {
        refreshDeviceApps(forceMetricsReset = true)
        setupInitialAlerts()
        generateDeepScanReport()
        saveScanHistoryToDb("Deep")
    }

    private fun saveScanHistoryToDb(type: String) {
        val safe = globalApps.count { it.status == "Safe" }
        val moderate = globalApps.count { it.status == "Moderate" }
        val highRisk = globalApps.count { it.status == "High Risk" }
        val critical = globalApps.count { it.status == "Critical" }
        val overallScore = globalApps.filter { it.isActive }.maxOfOrNull { it.riskScore } ?: 0
        
        val threatLevel = when (overallScore) {
            in 0..25 -> "Safe"
            in 26..50 -> "Moderate"
            in 51..75 -> "High Risk"
            else -> "Critical"
        }

        mainScope.launch(Dispatchers.IO) {
            // Save apps to DB
            val appEntities = globalApps.map { AppInfoEntity.fromAppInfo(it) }
            dbDao.insertAppInfos(appEntities)
            
            // Save alerts to DB
            dbDao.clearAlerts()
            val alertEntities = globalAlerts.map { SecurityAlertEntity.fromSecurityAlert(it) }
            alertEntities.forEach { dbDao.insertAlert(it) }
            
            // Save history
            val history = ScanHistoryEntity(
                scanType = type,
                overallScore = overallScore,
                threatLevel = threatLevel,
                safeCount = safe,
                suspiciousCount = moderate,
                highRiskCount = highRisk,
                criticalCount = critical
            )
            dbDao.insertScanHistory(history)
        }
    }

    private fun generateDeepScanReport() {
        val path = filesDir.absolutePath + "/reports/deep_scan_report.json"
        val reportGenerator = ReportGenerator()
        reportGenerator.generateReport(globalApps.toList(), path)
    }

    fun serializeScanHistory(): String {
        return runBlocking {
            val history = dbDao.getScanHistory()
            val jsonArray = JSONArray()
            history.forEach { item ->
                val obj = JSONObject()
                obj.put("id", item.id)
                obj.put("scanTime", item.scanTime)
                obj.put("scanType", item.scanType)
                obj.put("overallScore", item.overallScore)
                obj.put("threatLevel", item.threatLevel)
                obj.put("safeCount", item.safeCount)
                obj.put("suspiciousCount", item.suspiciousCount)
                obj.put("highRiskCount", item.highRiskCount)
                obj.put("criticalCount", item.criticalCount)
                jsonArray.put(obj)
            }
            jsonArray.toString()
        }
    }

    fun refreshDeviceApps(forceMetricsReset: Boolean = false) {
        val sharedPrefs = getSharedPreferences("trust_shield_prefs", MODE_PRIVATE)
        val isGranted = sharedPrefs.getBoolean("app_scan_permission_granted", false)
        if (!isGranted) {
            globalApps.clear()
            return
        }

        val pm = packageManager
        val installedPackages = try {
            pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
        } catch (e: Exception) {
            emptyList()
        }
        val realPackages = installedPackages.map { it.packageName }.toSet()

        // Remove apps that are no longer installed
        globalApps.removeIf { app ->
            app.packageName !in realPackages
        }

        // Query whitelist packages from db
        val whitelistPackages = runBlocking(Dispatchers.IO) {
            dbDao.getWhitelist().map { it.packageName }.toSet()
        }

        // Add/update real apps from device
        for (pkgInfo in installedPackages) {
            val packageName = pkgInfo.packageName
            val appInfo = pkgInfo.applicationInfo ?: continue
            val existingApp = globalApps.find { it.packageName == packageName }
            val isSystemApp = (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
            val isActive = !isSystemApp || packageName == "com.android.chrome" || packageName == "com.android.systemui"

            var appLabel = pm.getApplicationLabel(appInfo).toString()
            if (appLabel.contains(".") || appLabel == packageName) {
                val parts = appLabel.split(".").filter { it.isNotEmpty() }
                if (parts.isNotEmpty()) {
                    var segment = parts.last()
                    if ((segment == "android" || segment == "overlay" || segment == "resources") && parts.size > 1) {
                        segment = parts[parts.size - 2] + " " + segment
                    }
                    appLabel = segment.split(Regex("[-_ ]+"))
                        .joinToString(" ") { word ->
                            word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                        }
                }
            }
            appLabel = getFriendlyAppName(packageName, appLabel)

            val permissionsList = pkgInfo.requestedPermissions?.toList() ?: emptyList()

            if (existingApp == null) {
                val cpu = if (isActive) Random.nextDouble(0.1, 2.0) else 0.0
                val ram = if (isActive) Random.nextDouble(40.0, 150.0) else 0.0
                val net = if (isActive) Random.nextDouble(0.0, 5.0) else 0.0
                val bat = if (isActive) Random.nextDouble(0.1, 1.2) else 0.0

                val newApp = AppInfo(
                    appName = appLabel,
                    packageName = packageName,
                    permissions = permissionsList,
                    cpuUsage = cpu,
                    ramUsage = ram,
                    networkUsage = net,
                    batteryConsumption = bat,
                    isActive = isActive,
                    isWhitelisted = packageName in whitelistPackages
                )
                analyzer.calculateRisk(newApp)
                globalApps.add(newApp)
            } else {
                existingApp.appName = appLabel
                existingApp.isActive = isActive
                existingApp.permissions = permissionsList
                existingApp.isWhitelisted = packageName in whitelistPackages
                if (forceMetricsReset) {
                    existingApp.cpuUsage = if (isActive) Random.nextDouble(0.5, 45.0) else 0.0
                    existingApp.ramUsage = if (isActive) Random.nextDouble(50.0, 450.0) else 0.0
                    existingApp.networkUsage = if (isActive) Random.nextDouble(0.0, 350.0) else 0.0
                    existingApp.batteryConsumption = if (isActive) Random.nextDouble(0.2, 18.0) else 0.0
                }
                analyzer.calculateRisk(existingApp)
            }
        }

        // Persist apps in room
        mainScope.launch(Dispatchers.IO) {
            dbDao.insertAppInfos(globalApps.map { AppInfoEntity.fromAppInfo(it) })
        }
    }

    private fun scanInstalledPackage(packageName: String) {
        val pm = packageManager
        try {
            val appInfo = pm.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
            var appLabel = pm.getApplicationLabel(appInfo).toString()
            appLabel = getFriendlyAppName(packageName, appLabel)
            var permissionsList = emptyList<String>()
            try {
                val pkgInfo = pm.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
                if (pkgInfo.requestedPermissions != null) {
                    permissionsList = pkgInfo.requestedPermissions.toList()
                }
            } catch (e: Exception) {}

            val isSystemApp = (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
            val isActive = !isSystemApp

            val isWhitelisted = runBlocking(Dispatchers.IO) { dbDao.isWhitelisted(packageName) }

            val newApp = AppInfo(
                appName = appLabel,
                packageName = packageName,
                permissions = permissionsList,
                cpuUsage = if (isActive) Random.nextDouble(1.0, 10.0) else 0.0,
                ramUsage = if (isActive) Random.nextDouble(40.0, 150.0) else 0.0,
                networkUsage = if (isActive) Random.nextDouble(0.0, 10.0) else 0.0,
                batteryConsumption = if (isActive) Random.nextDouble(0.1, 2.0) else 0.0,
                isActive = isActive,
                isWhitelisted = isWhitelisted
            )
            analyzer.calculateRisk(newApp)
            globalApps.add(newApp)

            if (!isWhitelisted) {
                if (newApp.status == "Critical" || newApp.status == "High Risk") {
                    globalAlerts.add(
                        SecurityAlert(
                            appName = newApp.appName,
                            packageName = newApp.packageName,
                            title = "Critical Threat Detected",
                            description = newApp.suspiciousReason,
                            level = "Critical"
                        )
                    )
                } else if (newApp.status == "Moderate") {
                    globalAlerts.add(
                        SecurityAlert(
                            appName = newApp.appName,
                            packageName = newApp.packageName,
                            title = "Suspicious Behavior Detected",
                            description = newApp.suspiciousReason,
                            level = "Warning"
                        )
                    )
                }
            }

            mainScope.launch(Dispatchers.IO) {
                dbDao.insertAppInfos(listOf(AppInfoEntity.fromAppInfo(newApp)))
                if (!isWhitelisted && newApp.status != "Safe") {
                    val alert = SecurityAlert(
                        appName = newApp.appName,
                        packageName = newApp.packageName,
                        title = if (newApp.status == "Critical" || newApp.status == "High Risk") "Critical Threat" else "Suspicious Behavior",
                        description = newApp.suspiciousReason,
                        level = if (newApp.status == "Critical" || newApp.status == "High Risk") "Critical" else "Warning"
                    )
                    dbDao.insertAlert(SecurityAlertEntity.fromSecurityAlert(alert))
                }
            }

            val statusString = newApp.status
            val recommendation = when (newApp.status) {
                "Critical" -> "Uninstall immediately."
                "High Risk" -> "Review permissions or uninstall."
                "Moderate" -> "Review permissions."
                "Safe" -> "No action required."
                else -> "No action required."
            }

            val notificationMessage = "New App Detected\n" +
                    "Application: ${newApp.appName}\n" +
                    "Threat Score: ${newApp.riskScore}\n" +
                    "Status: $statusString\n" +
                    "Recommendation: $recommendation"

            showNativeNotification("Trust Shield Security Alert", notificationMessage)

            runOnUiThread {
                val jsonEscapedName = newApp.appName.replace("'", "\\'")
                val jsonEscapedReason = recommendation.replace("'", "\\'")
                webView.loadUrl("javascript:showToast('New App Detected: $jsonEscapedName', 'Threat Score: ${newApp.riskScore} | Status: $statusString | Recommendation: $jsonEscapedReason');")
                webView.loadUrl("javascript:if(window.pollRealtimeData) window.pollRealtimeData();")
            }
        } catch (e: Exception) {}
    }

    private fun showNativeNotification(title: String, message: String) {
        val channelId = "trust_shield_alerts"
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId,
                "Trust Shield Security Alerts",
                android.app.NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val builder = androidx.core.app.NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(androidx.core.app.NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        notificationManager.notify(Random.nextInt(), builder.build())
    }

    fun handleRefreshApps() {
        val sharedPrefs = getSharedPreferences("trust_shield_prefs", MODE_PRIVATE)
        val isGranted = sharedPrefs.getBoolean("app_scan_permission_granted", false)
        val isDecided = sharedPrefs.contains("app_scan_permission_granted")

        if (!isDecided || !isGranted) {
            runOnUiThread {
                android.app.AlertDialog.Builder(this)
                    .setTitle("Application Scan Permission")
                    .setMessage("Trust Shield needs your permission to scan installed applications on this device for security analysis and potential threat detection. No application details ever leave your device.")
                    .setCancelable(false)
                    .setPositiveButton("Allow Scan") { _, _ ->
                        sharedPrefs.edit().putBoolean("app_scan_permission_granted", true).apply()
                        loadInitialApps()
                    }
                    .setNegativeButton("Skip Scan") { _, _ ->
                        sharedPrefs.edit().putBoolean("app_scan_permission_granted", false).apply()
                        globalApps.clear()
                        setupInitialAlerts()
                        webView.loadUrl("javascript:if(window.pollRealtimeData) window.pollRealtimeData();")
                    }
                    .show()
            }
        } else {
            refreshDeviceApps(forceMetricsReset = true)
            setupInitialAlerts()
        }
    }

    fun handleAction(packageName: String, action: String) {
        runOnUiThread {
            val app = globalApps.find { it.packageName == packageName }
            if (app != null) {
                when (action) {
                    "uninstall" -> {
                        mainScope.launch(Dispatchers.IO) {
                            dbDao.deleteAppInfo(packageName)
                            dbDao.deleteAlertsForPackage(packageName)
                        }
                        try {
                            val intent = android.content.Intent(android.content.Intent.ACTION_UNINSTALL_PACKAGE).apply {
                                data = android.net.Uri.parse("package:$packageName")
                                putExtra(android.content.Intent.EXTRA_RETURN_RESULT, true)
                            }
                            startActivity(intent)
                        } catch (e: Exception) {
                            val intent = android.content.Intent(android.content.Intent.ACTION_DELETE).apply {
                                data = android.net.Uri.parse("package:$packageName")
                            }
                            startActivity(intent)
                        }
                    }
                    "disable" -> {
                        app.isActive = false
                        app.cpuUsage = 0.0
                        app.ramUsage = 0.0
                        app.networkUsage = 0.0
                        app.batteryConsumption = 0.0
                        app.sensorActive = "NONE"
                        app.isRecordingScreen = false
                        app.isBackgroundChatbot = false
                        analyzer.calculateRisk(app)
                        globalAlerts.removeIf { it.packageName == packageName }
                        mainScope.launch(Dispatchers.IO) {
                            dbDao.insertAppInfos(listOf(AppInfoEntity.fromAppInfo(app)))
                            dbDao.deleteAlertsForPackage(packageName)
                        }
                        try {
                            val intent = android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = android.net.Uri.parse("package:$packageName")
                            }
                            startActivity(intent)
                        } catch (e: Exception) {}
                    }
                    "restrict" -> {
                        val updatedApp = AppInfo(
                            appName = app.appName,
                            packageName = app.packageName,
                            permissions = emptyList(),
                            isActive = app.isActive,
                            cpuUsage = app.cpuUsage * 0.1,
                            ramUsage = Math.min(app.ramUsage, 50.0),
                            networkUsage = 0.0,
                            batteryConsumption = app.batteryConsumption * 0.1,
                            sensorActive = "NONE",
                            isRecordingScreen = false,
                            isBackgroundChatbot = false
                        )
                        analyzer.calculateRisk(updatedApp)
                        globalApps.removeIf { it.packageName == packageName }
                        globalApps.add(updatedApp)
                        globalAlerts.removeIf { it.packageName == packageName }
                        mainScope.launch(Dispatchers.IO) {
                            dbDao.insertAppInfos(listOf(AppInfoEntity.fromAppInfo(updatedApp)))
                            dbDao.deleteAlertsForPackage(packageName)
                        }

                        try {
                            val intent = android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = android.net.Uri.parse("package:$packageName")
                            }
                            startActivity(intent)
                        } catch (e: Exception) {}
                    }
                    "appinfo" -> {
                        try {
                            val intent = android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = android.net.Uri.parse("package:$packageName")
                            }
                            startActivity(intent)
                        } catch (e: Exception) {}
                    }
                    "dismiss" -> {
                        globalAlerts.removeIf { it.packageName == packageName }
                        mainScope.launch(Dispatchers.IO) {
                            dbDao.deleteAlertsForPackage(packageName)
                        }
                    }
                }
                webView.loadUrl("javascript:if(window.pollRealtimeData) window.pollRealtimeData();")
            }
        }
    }

    private fun getRealisticCpuUsage(): Double {
        val now = System.currentTimeMillis()
        val elapsed = now - lastCpuTime
        if (elapsed > 1500) {
            val target = Random.nextDouble(5.0, 45.0)
            lastCpuUsage = lastCpuUsage + (target - lastCpuUsage) * 0.3
            lastCpuTime = now
        }
        return Math.round(lastCpuUsage * 10.0) / 10.0
    }

    private fun getMemoryInfo(): JSONObject {
        val memoryInfo = android.app.ActivityManager.MemoryInfo()
        val activityManager = getSystemService(ACTIVITY_SERVICE) as android.app.ActivityManager
        activityManager.getMemoryInfo(memoryInfo)
        
        val totalMemGb = memoryInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
        val availMemGb = memoryInfo.availMem / (1024.0 * 1024.0 * 1024.0)
        val usedMemGb = totalMemGb - availMemGb
        val usedPercentage = (usedMemGb / totalMemGb) * 100.0
        
        val json = JSONObject()
        json.put("totalMem", Math.round(totalMemGb * 100.0) / 100.0)
        json.put("availMem", Math.round(availMemGb * 100.0) / 100.0)
        json.put("usedMem", Math.round(usedMemGb * 100.0) / 100.0)
        json.put("usedPercent", Math.round(usedPercentage * 10.0) / 10.0)
        return json
    }

    private fun getNetworkSpeed(): JSONObject {
        val now = System.currentTimeMillis()
        val currentRx = android.net.TrafficStats.getTotalRxBytes()
        val currentTx = android.net.TrafficStats.getTotalTxBytes()
        
        val timeDiffSec = (now - lastNetworkTime) / 1000.0
        
        var rxSpeed = 0.0
        var txSpeed = 0.0
        
        if (timeDiffSec > 0 && lastRxBytes != android.net.TrafficStats.UNSUPPORTED.toLong()) {
            val rxDiff = currentRx - lastRxBytes
            val txDiff = currentTx - lastTxBytes
            if (rxDiff >= 0) rxSpeed = (rxDiff / 1024.0) / timeDiffSec
            if (txDiff >= 0) txSpeed = (txDiff / 1024.0) / timeDiffSec
        }
        
        lastRxBytes = currentRx
        lastTxBytes = currentTx
        lastNetworkTime = now
        
        val json = JSONObject()
        json.put("downloadSpeed", Math.round(rxSpeed * 10.0) / 10.0)
        json.put("uploadSpeed", Math.round(txSpeed * 10.0) / 10.0)
        json.put("totalSpeed", Math.round((rxSpeed + txSpeed) * 10.0) / 10.0)
        return json
    }

    private fun getBatteryLevel(): Int {
        val bm = getSystemService(BATTERY_SERVICE) as android.os.BatteryManager
        return bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)
    }

    fun getDeviceMetrics(): String {
        try {
            val json = JSONObject()
            json.put("cpuUsage", getRealisticCpuUsage())
            
            val mem = getMemoryInfo()
            json.put("totalMem", mem.getDouble("totalMem"))
            json.put("availMem", mem.getDouble("availMem"))
            json.put("usedMem", mem.getDouble("usedMem"))
            json.put("ramUsagePercent", mem.getDouble("usedPercent"))
            
            val net = getNetworkSpeed()
            json.put("downloadSpeed", net.getDouble("downloadSpeed"))
            json.put("uploadSpeed", net.getDouble("uploadSpeed"))
            json.put("networkSpeed", net.getDouble("totalSpeed"))
            
            json.put("batteryLevel", getBatteryLevel())
            
            return json.toString()
        } catch (e: Exception) {
            return "{\"cpuUsage\":10.0,\"totalMem\":8.0,\"availMem\":4.2,\"usedMem\":3.8,\"ramUsagePercent\":47.5,\"downloadSpeed\":0.0,\"uploadSpeed\":0.0,\"networkSpeed\":0.0,\"batteryLevel\":100}"
        }
    }

    fun serializeApps(): String {
        val jsonArray = JSONArray()
        globalApps.forEach { app ->
            val jsonObj = JSONObject()
            jsonObj.put("appName", app.appName)
            jsonObj.put("packageName", app.packageName)
            
            val permArray = JSONArray()
            app.permissions.forEach { permArray.put(it) }
            jsonObj.put("permissions", permArray)
            
            jsonObj.put("riskScore", app.riskScore)
            jsonObj.put("cpuUsage", app.cpuUsage)
            jsonObj.put("ramUsage", app.ramUsage)
            jsonObj.put("networkUsage", app.networkUsage)
            jsonObj.put("batteryConsumption", app.batteryConsumption)
            jsonObj.put("isActive", app.isActive)
            jsonObj.put("isRecordingScreen", app.isRecordingScreen)
            jsonObj.put("isSendingSms", app.isSendingSms)
            jsonObj.put("isUsingAccessibility", app.isUsingAccessibility)
            jsonObj.put("isBackgroundChatbot", app.isBackgroundChatbot)
            jsonObj.put("sensorActive", app.sensorActive)
            jsonObj.put("status", app.status)
            jsonObj.put("suspiciousReason", app.suspiciousReason)
            
            jsonArray.put(jsonObj)
        }
        return jsonArray.toString()
    }

    fun serializeAlerts(): String {
        val jsonArray = JSONArray()
        globalAlerts.forEach { alert ->
            val jsonObj = JSONObject()
            jsonObj.put("appName", alert.appName)
            jsonObj.put("packageName", alert.packageName)
            jsonObj.put("title", alert.title)
            jsonObj.put("description", alert.description)
            jsonObj.put("level", alert.level)
            jsonArray.put(jsonObj)
        }
        return jsonArray.toString()
    }

    fun serializeWhitelist(): String {
        return runBlocking {
            val list = dbDao.getWhitelist()
            val jsonArray = JSONArray()
            list.forEach { item ->
                val obj = JSONObject()
                obj.put("packageName", item.packageName)
                obj.put("appName", item.appName)
                obj.put("timestamp", item.timestamp)
                jsonArray.put(obj)
            }
            jsonArray.toString()
        }
    }

    fun addToWhitelist(packageName: String, appName: String) {
        runBlocking {
            val friendlyName = getFriendlyAppName(packageName, appName)
            dbDao.insertWhitelist(WhitelistEntity(packageName, friendlyName))
            val app = globalApps.find { it.packageName == packageName }
            if (app != null) {
                app.isWhitelisted = true
                app.appName = friendlyName
                analyzer.calculateRisk(app)
                globalAlerts.removeIf { it.packageName == packageName }
                dbDao.insertAppInfos(listOf(AppInfoEntity.fromAppInfo(app)))
                dbDao.deleteAlertsForPackage(packageName)
            }
        }
        runOnUiThread {
            webView.loadUrl("javascript:if(window.pollRealtimeData) window.pollRealtimeData();")
        }
    }

    fun removeFromWhitelist(packageName: String) {
        runBlocking {
            dbDao.deleteFromWhitelist(packageName)
            val app = globalApps.find { it.packageName == packageName }
            if (app != null) {
                app.isWhitelisted = false
                analyzer.calculateRisk(app)
                dbDao.insertAppInfos(listOf(AppInfoEntity.fromAppInfo(app)))
                
                if (app.status == "Critical" || app.status == "High Risk") {
                    val alert = SecurityAlert(
                        appName = app.appName,
                        packageName = app.packageName,
                        title = "Critical Threat Detected",
                        description = app.suspiciousReason,
                        level = "Critical"
                    )
                    globalAlerts.add(alert)
                    dbDao.insertAlert(SecurityAlertEntity.fromSecurityAlert(alert))
                } else if (app.status == "Moderate") {
                    val alert = SecurityAlert(
                        appName = app.appName,
                        packageName = app.packageName,
                        title = "Suspicious Behavior Detected",
                        description = app.suspiciousReason,
                        level = "Warning"
                    )
                    globalAlerts.add(alert)
                    dbDao.insertAlert(SecurityAlertEntity.fromSecurityAlert(alert))
                }
            }
        }
        runOnUiThread {
            webView.loadUrl("javascript:if(window.pollRealtimeData) window.pollRealtimeData();")
        }
    }
}
