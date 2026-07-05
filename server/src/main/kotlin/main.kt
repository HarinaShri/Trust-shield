import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpHandler
import com.sun.net.httpserver.HttpServer
import java.io.File
import java.io.IOException
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread
import kotlin.random.Random
import com.trust.shield.AppInfo
import com.trust.shield.AppScanner
import com.trust.shield.RiskAnalyzer
import com.trust.shield.SecurityAlert
import com.trust.shield.ReportGenerator
import com.trust.shield.getFriendlyAppName


// Thread-safe lists to store live state
val globalApps = CopyOnWriteArrayList<AppInfo>()
val globalAlerts = CopyOnWriteArrayList<SecurityAlert>()
val globalScanHistory = CopyOnWriteArrayList<ScanHistoryItem>()
val globalWhitelist = CopyOnWriteArrayList<String>()
val analyzer = RiskAnalyzer()
val reportGenerator = ReportGenerator()


data class ScanHistoryItem(
    val id: Int,
    val scanTime: Long,
    val scanType: String,
    val overallScore: Int,
    val threatLevel: String,
    val safeCount: Int,
    val suspiciousCount: Int,
    val highRiskCount: Int,
    val criticalCount: Int
)

fun main() {
    println("=============================================")
    println("       TRUST SHIELD SECURITY CORE ENGINE     ")
    println("=============================================")

    // 1. Initialize application list from AppScanner
    val scanner = AppScanner()
    val initialApps = scanner.scanApps().onEach {
        it.appName = getFriendlyAppName(it.packageName, it.appName)
    }
    globalApps.addAll(initialApps)

    // Run initial risk assessment
    globalApps.forEach {
        analyzer.calculateRisk(it)
        
        // Populate initial alerts based on scan results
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

    // Save initial scan report to local Room-like JSON data layer
    reportGenerator.generateReport(globalApps.toList(), "src/data/scan_results.json")
    println("Initial security scan report generated at src/data/scan_results.json")

    // 2. Start HTTP Server
    val serverPort = 8080
    val server = HttpServer.create(InetSocketAddress(serverPort), 0)
    
    server.createContext("/api/apps", AppsHandler())
    server.createContext("/api/alerts", AlertsHandler())
    server.createContext("/api/scan/quick", ScanQuickHandler())
    server.createContext("/api/scan/deep", ScanDeepHandler())
    server.createContext("/api/scan", ScanQuickHandler()) // compatibility fallback
    server.createContext("/api/history", HistoryHandler())
    server.createContext("/api/action", ActionHandler())
    server.createContext("/api/refresh", RefreshHandler())
    server.createContext("/api/whitelist", WhitelistHandler())
    server.createContext("/api/simulate/install", SimulateInstallHandler())
    server.createContext("/", StaticFileHandler())
    
    server.executor = java.util.concurrent.Executors.newCachedThreadPool()
    server.start()

    println("Threat Dashboard hosted successfully.")
    println(">>> OPEN IN BROWSER: http://localhost:$serverPort <<<")
    println("=============================================")

    // 3. Start Telemetry Loop
    thread(start = true, isDaemon = true) {
        while (true) {
            Thread.sleep(5000) // update metrics every 5 seconds (prevent excessive UI fluctuations)

            // Fluctuate standard resource metrics for active apps (live animation simulation)
            globalApps.forEach { app ->
                app.isWhitelisted = app.packageName in globalWhitelist
                if (app.isActive) {
                    val cpuBaseline = 1.2
                    val ramBaseline = 90.0
                    val netBaseline = 3.0
                    val batBaseline = 0.5

                    // Extremely small deltas to ensure stable resource updates
                    val cpuDelta = Random.nextDouble(-0.1, 0.1) + (cpuBaseline - app.cpuUsage) * 0.05
                    val ramDelta = Random.nextDouble(-1.0, 1.0) + (ramBaseline - app.ramUsage) * 0.05
                    val netDelta = Random.nextDouble(-0.2, 0.2) + (netBaseline - app.networkUsage) * 0.05
                    val batDelta = Random.nextDouble(-0.02, 0.02) + (batBaseline - app.batteryConsumption) * 0.05

                    app.cpuUsage = (app.cpuUsage + cpuDelta).coerceIn(0.1, 100.0)
                    app.ramUsage = (app.ramUsage + ramDelta).coerceIn(20.0, 2048.0)
                    app.networkUsage = (app.networkUsage + netDelta).coerceIn(0.0, 10000.0)
                    app.batteryConsumption = (app.batteryConsumption + batDelta).coerceIn(0.1, 100.0)
                }
            }
        }
    }
}

// REST: GET /api/apps
class AppsHandler : HttpHandler {
    override fun handle(exchange: HttpExchange) {
        if (exchange.requestMethod.equals("GET", ignoreCase = true)) {
            val response = serializeApps(globalApps.toList())
            sendResponse(exchange, 200, response, "application/json")
        } else {
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain")
        }
    }
}

// REST: GET /api/alerts
class AlertsHandler : HttpHandler {
    override fun handle(exchange: HttpExchange) {
        if (exchange.requestMethod.equals("GET", ignoreCase = true)) {
            val response = serializeAlerts(globalAlerts.toList())
            sendResponse(exchange, 200, response, "application/json")
        } else {
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain")
        }
    }
}

// REST: GET /api/scan/quick (Trigger Quick Scan)
class ScanQuickHandler : HttpHandler {
    override fun handle(exchange: HttpExchange) {
        if (exchange.requestMethod.equals("GET", ignoreCase = true)) {
            // Re-scan and re-evaluate risks
            globalApps.forEach {
                app -> app.isWhitelisted = app.packageName in globalWhitelist
                analyzer.calculateRisk(app)
            }
            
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

            globalScanHistory.add(
                ScanHistoryItem(
                    id = globalScanHistory.size + 1,
                    scanTime = System.currentTimeMillis(),
                    scanType = "Quick",
                    overallScore = overallScore,
                    threatLevel = threatLevel,
                    safeCount = safe,
                    suspiciousCount = moderate,
                    highRiskCount = highRisk,
                    criticalCount = critical
                )
            )

            reportGenerator.generateReport(globalApps.toList(), "src/data/scan_results.json")
            val response = serializeApps(globalApps.toList())
            sendResponse(exchange, 200, response, "application/json")
            println("[SCAN] Quick scan completed and history saved.")
        } else {
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain")
        }
    }
}

// REST: GET /api/scan/deep (Trigger Deep Scan)
class ScanDeepHandler : HttpHandler {
    override fun handle(exchange: HttpExchange) {
        if (exchange.requestMethod.equals("GET", ignoreCase = true)) {
            // Apply heavy telemetry updates simulating detailed resource checks
            globalApps.forEach { app ->
                app.isWhitelisted = app.packageName in globalWhitelist
                if (app.isActive) {
                    app.cpuUsage = Random.nextDouble(5.0, 95.0)
                    app.ramUsage = Random.nextDouble(50.0, 480.0)
                    app.networkUsage = Random.nextDouble(1.0, 320.0)
                    app.batteryConsumption = Random.nextDouble(0.5, 18.0)
                }
                analyzer.calculateRisk(app)
            }
            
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

            globalScanHistory.add(
                ScanHistoryItem(
                    id = globalScanHistory.size + 1,
                    scanTime = System.currentTimeMillis(),
                    scanType = "Deep",
                    overallScore = overallScore,
                    threatLevel = threatLevel,
                    safeCount = safe,
                    suspiciousCount = moderate,
                    highRiskCount = highRisk,
                    criticalCount = critical
                )
            )

            reportGenerator.generateReport(globalApps.toList(), "src/data/scan_results.json")
            val response = serializeApps(globalApps.toList())
            sendResponse(exchange, 200, response, "application/json")
            println("[SCAN] Deep scan completed and history saved.")
        } else {
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain")
        }
    }
}

// REST: GET /api/history (Get scan logs)
class HistoryHandler : HttpHandler {
    override fun handle(exchange: HttpExchange) {
        if (exchange.requestMethod.equals("GET", ignoreCase = true)) {
            val json = StringBuilder()
            json.append("[\n")
            globalScanHistory.forEachIndexed { index, item ->
                json.append("  {\n")
                json.append("    \"id\": ${item.id},\n")
                json.append("    \"scanTime\": ${item.scanTime},\n")
                json.append("    \"scanType\": \"${item.scanType}\",\n")
                json.append("    \"overallScore\": ${item.overallScore},\n")
                json.append("    \"threatLevel\": \"${item.threatLevel}\",\n")
                json.append("    \"safeCount\": ${item.safeCount},\n")
                json.append("    \"suspiciousCount\": ${item.suspiciousCount},\n")
                json.append("    \"highRiskCount\": ${item.highRiskCount},\n")
                json.append("    \"criticalCount\": ${item.criticalCount}\n")
                
                if (index < globalScanHistory.size - 1) json.append("  },\n") else json.append("  }\n")
            }
            json.append("]")
            sendResponse(exchange, 200, json.toString(), "application/json")
        } else {
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain")
        }
    }
}

// REST: POST /api/action (Mitigation triggers)
class ActionHandler : HttpHandler {
    override fun handle(exchange: HttpExchange) {
        if (exchange.requestMethod.equals("POST", ignoreCase = true)) {
            try {
                val body = exchange.requestBody.reader().readText()
                val packageRegex = """\"packageName\"\s*:\s*\"([^\"]+)\"""".toRegex()
                val actionRegex = """\"action\"\s*:\s*\"([^\"]+)\"""".toRegex()

                val packageName = packageRegex.find(body)?.groupValues?.get(1) ?: ""
                val action = actionRegex.find(body)?.groupValues?.get(1) ?: ""

                println("[ACTION] Received action directive '$action' for package: $packageName")

                val app = globalApps.find { it.packageName == packageName }
                if (app != null) {
                    when (action) {
                        "uninstall" -> {
                            globalApps.removeIf { it.packageName == packageName }
                            globalAlerts.removeIf { it.packageName == packageName }
                            globalWhitelist.remove(packageName)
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
                        }
                        "restrict" -> {
                            // Revoke permissions
                            val updatedApp = AppInfo(
                                appName = app.appName,
                                packageName = app.packageName,
                                permissions = emptyList(), // clear permissions
                                isActive = app.isActive,
                                cpuUsage = app.cpuUsage * 0.1,
                                ramUsage = Math.min(app.ramUsage, 50.0),
                                networkUsage = 0.0,
                                batteryConsumption = app.batteryConsumption * 0.1,
                                sensorActive = "NONE",
                                isRecordingScreen = false,
                                isBackgroundChatbot = false,
                                isWhitelisted = app.isWhitelisted
                            )
                            analyzer.calculateRisk(updatedApp)
                            globalApps.removeIf { it.packageName == packageName }
                            globalApps.add(updatedApp)
                            globalAlerts.removeIf { it.packageName == packageName }
                        }
                        "appinfo" -> {
                            // Mock app info call for server UI
                            println("[ACTION] System App Info requested for $packageName")
                        }
                        "dismiss" -> {
                            globalAlerts.removeIf { it.packageName == packageName }
                        }
                    }
                    sendResponse(exchange, 200, "{\"success\":true}", "application/json")
                } else {
                    sendResponse(exchange, 404, "{\"error\":\"App not found\"}", "application/json")
                }
            } catch (e: Exception) {
                sendResponse(exchange, 500, "{\"error\":\"${e.message}\"}", "application/json")
            }
        } else {
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain")
        }
    }
}

// REST: POST/GET /api/refresh
class RefreshHandler : HttpHandler {
    override fun handle(exchange: HttpExchange) {
        // Refresh apps list (fluctuate and re-calculate)
        globalApps.forEach { app ->
            app.isWhitelisted = app.packageName in globalWhitelist
            if (app.isActive) {
                app.cpuUsage = Random.nextDouble(5.0, 95.0)
                app.ramUsage = Random.nextDouble(50.0, 480.0)
                app.networkUsage = Random.nextDouble(1.0, 320.0)
                app.batteryConsumption = Random.nextDouble(0.5, 18.0)
            }
            analyzer.calculateRisk(app)
        }

        // Setup Alerts
        globalAlerts.clear()
        globalApps.forEach { app ->
            if (!app.isWhitelisted) {
                if (app.status == "Critical" || app.status == "High Risk") {
                    globalAlerts.add(
                        SecurityAlert(
                            appName = app.appName,
                            packageName = app.packageName,
                            title = "Critical Threat Detected",
                            description = app.suspiciousReason,
                            level = "Critical"
                        )
                    )
                } else if (app.status == "Moderate") {
                    globalAlerts.add(
                        SecurityAlert(
                            appName = app.appName,
                            packageName = app.packageName,
                            title = "Suspicious Behavior Detected",
                            description = app.suspiciousReason,
                            level = "Warning"
                        )
                    )
                }
            }
        }

        reportGenerator.generateReport(globalApps.toList(), "src/data/scan_results.json")
        val response = serializeApps(globalApps.toList())
        sendResponse(exchange, 200, response, "application/json")
        println("[REFRESH] Standalone server application states refreshed.")
    }
}

// REST: GET/POST /api/whitelist
class WhitelistHandler : HttpHandler {
    override fun handle(exchange: HttpExchange) {
        if (exchange.requestMethod.equals("GET", ignoreCase = true)) {
            val json = StringBuilder()
            json.append("[\n")
            globalWhitelist.forEachIndexed { index, pkg ->
                val app = globalApps.find { it.packageName == pkg }
                val appName = app?.appName ?: getFriendlyAppName(pkg)
                json.append("  {\n")
                json.append("    \"packageName\": \"$pkg\",\n")
                json.append("    \"appName\": \"$appName\"\n")
                if (index < globalWhitelist.size - 1) json.append("  },\n") else json.append("  }\n")
            }
            json.append("]")
            sendResponse(exchange, 200, json.toString(), "application/json")
        } else if (exchange.requestMethod.equals("POST", ignoreCase = true)) {
            try {
                val body = exchange.requestBody.reader().readText()
                val packageRegex = """\"packageName\"\s*:\s*\"([^\"]+)\"""".toRegex()
                val nameRegex = """\"appName\"\s*:\s*\"([^\"]+)\"""".toRegex()
                val actionRegex = """\"action\"\s*:\s*\"([^\"]+)\"""".toRegex()
                
                val packageName = packageRegex.find(body)?.groupValues?.get(1) ?: ""
                val appName = nameRegex.find(body)?.groupValues?.get(1) ?: ""
                val action = actionRegex.find(body)?.groupValues?.get(1) ?: ""

                if (action == "add") {
                    if (!globalWhitelist.contains(packageName)) {
                        globalWhitelist.add(packageName)
                    }
                    val app = globalApps.find { it.packageName == packageName }
                    if (app != null) {
                        app.isWhitelisted = true
                        analyzer.calculateRisk(app)
                        globalAlerts.removeIf { it.packageName == packageName }
                    }
                } else if (action == "remove") {
                    globalWhitelist.remove(packageName)
                    val app = globalApps.find { it.packageName == packageName }
                    if (app != null) {
                        app.isWhitelisted = false
                        analyzer.calculateRisk(app)
                        // Recreate alert if needed
                        if (app.status == "Critical" || app.status == "High Risk") {
                            globalAlerts.add(
                                SecurityAlert(
                                    appName = app.appName,
                                    packageName = app.packageName,
                                    title = "Critical Threat Detected",
                                    description = app.suspiciousReason,
                                    level = "Critical"
                                )
                            )
                        } else if (app.status == "Moderate") {
                            globalAlerts.add(
                                SecurityAlert(
                                    appName = app.appName,
                                    packageName = app.packageName,
                                    title = "Suspicious Behavior Detected",
                                    description = app.suspiciousReason,
                                    level = "Warning"
                                )
                            )
                        }
                    }
                }
                reportGenerator.generateReport(globalApps.toList(), "src/data/scan_results.json")
                sendResponse(exchange, 200, "{\"success\":true}", "application/json")
            } catch (e: Exception) {
                sendResponse(exchange, 500, "{\"error\":\"${e.message}\"}", "application/json")
            }
        } else {
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain")
        }
    }
}

// REST: POST /api/simulate/install
class SimulateInstallHandler : HttpHandler {
    override fun handle(exchange: HttpExchange) {
        if (exchange.requestMethod.equals("POST", ignoreCase = true)) {
            try {
                val body = exchange.requestBody.reader().readText()
                val packageRegex = """\"packageName\"\s*:\s*\"([^\"]+)\"""".toRegex()
                val nameRegex = """\"appName\"\s*:\s*\"([^\"]+)\"""".toRegex()
                val packageName = packageRegex.find(body)?.groupValues?.get(1) ?: "com.mock.installed"
                val appName = getFriendlyAppName(packageName, nameRegex.find(body)?.groupValues?.get(1) ?: "Mock Assistant")

                // Create mock app
                val isWhitelisted = packageName in globalWhitelist
                val newApp = AppInfo(
                    appName = appName,
                    packageName = packageName,
                    permissions = listOf("android.permission.INTERNET", "android.permission.RECORD_AUDIO", "android.permission.SYSTEM_ALERT_WINDOW"),
                    cpuUsage = 15.0,
                    ramUsage = 350.0,
                    networkUsage = 60.0,
                    batteryConsumption = 4.2,
                    isActive = true,
                    isBackgroundChatbot = true,
                    sensorActive = "MICROPHONE",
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

                reportGenerator.generateReport(globalApps.toList(), "src/data/scan_results.json")
                
                val response = serializeApps(listOf(newApp))
                sendResponse(exchange, 200, response, "application/json")
            } catch (e: Exception) {
                sendResponse(exchange, 500, "{\"error\":\"${e.message}\"}", "application/json")
            }
        } else {
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain")
        }
    }
}

// Static File Server Handler
class StaticFileHandler : HttpHandler {
    override fun handle(exchange: HttpExchange) {
        var path = exchange.requestURI.path
        if (path == "/") {
            path = "/index.html"
        }
        val file = File("web" + path)
        if (!file.exists() || file.isDirectory) {
            val response = "404 Not Found"
            sendResponse(exchange, 404, response, "text/plain")
            return
        }

        val contentType = when {
            path.endsWith(".html") -> "text/html"
            path.endsWith(".css") -> "text/css"
            path.endsWith(".js") -> "application/javascript"
            else -> "text/plain"
        }

        val bytes = file.readBytes()
        exchange.responseHeaders.set("Content-Type", contentType)
        exchange.sendResponseHeaders(200, bytes.size.toLong())
        val os = exchange.responseBody
        os.write(bytes)
        os.close()
    }
}

// Utility response sender
fun sendResponse(exchange: HttpExchange, statusCode: Int, body: String, contentType: String) {
    val bytes = body.toByteArray()
    exchange.responseHeaders.set("Content-Type", contentType)
    exchange.sendResponseHeaders(statusCode, bytes.size.toLong())
    val os = exchange.responseBody
    os.write(bytes)
    os.close()
}

// Custom JSON Serializers
fun serializeApps(apps: List<AppInfo>): String {
    val json = StringBuilder()
    json.append("[\n")
    apps.forEachIndexed { index, app ->
        json.append("  {\n")
        json.append("    \"appName\": \"${escapeJson(app.appName)}\",\n")
        json.append("    \"packageName\": \"${escapeJson(app.packageName)}\",\n")
        
        val perms = app.permissions.joinToString(prefix = "[", postfix = "]") { "\"${escapeJson(it)}\"" }
        json.append("    \"permissions\": $perms,\n")
        
        json.append("    \"riskScore\": ${app.riskScore},\n")
        json.append("    \"cpuUsage\": ${app.cpuUsage},\n")
        json.append("    \"ramUsage\": ${app.ramUsage},\n")
        json.append("    \"networkUsage\": ${app.networkUsage},\n")
        json.append("    \"batteryConsumption\": ${app.batteryConsumption},\n")
        json.append("    \"isActive\": ${app.isActive},\n")
        json.append("    \"isRecordingScreen\": ${app.isRecordingScreen},\n")
        json.append("    \"isSendingSms\": ${app.isSendingSms},\n")
        json.append("    \"isUsingAccessibility\": ${app.isUsingAccessibility},\n")
        json.append("    \"isBackgroundChatbot\": ${app.isBackgroundChatbot},\n")
        json.append("    \"sensorActive\": \"${escapeJson(app.sensorActive)}\",\n")
        json.append("    \"status\": \"${escapeJson(app.status)}\",\n")
        json.append("    \"suspiciousReason\": \"${escapeJson(app.suspiciousReason)}\"\n")
        
        if (index < apps.size - 1) json.append("  },\n") else json.append("  }\n")
    }
    json.append("]")
    return json.toString()
}

fun serializeAlerts(alerts: List<SecurityAlert>): String {
    val json = StringBuilder()
    json.append("[\n")
    alerts.forEachIndexed { index, alert ->
        json.append("  {\n")
        json.append("    \"appName\": \"${escapeJson(alert.appName)}\",\n")
        json.append("    \"packageName\": \"${escapeJson(alert.packageName)}\",\n")
        json.append("    \"title\": \"${escapeJson(alert.title)}\",\n")
        json.append("    \"description\": \"${escapeJson(alert.description)}\",\n")
        json.append("    \"level\": \"${escapeJson(alert.level)}\"\n")
        
        if (index < alerts.size - 1) json.append("  },\n") else json.append("  }\n")
    }
    json.append("]")
    return json.toString()
}

fun escapeJson(str: String): String {
    return str.replace("\\", "\\\\")
              .replace("\"", "\\\"")
              .replace("\n", "\\n")
              .replace("\r", "\\r")
              .replace("\t", "\\t")
}
