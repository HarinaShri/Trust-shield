package com.trust.shield

class RiskAnalyzer {

    fun calculateRisk(app: AppInfo): Int {
        if (app.isWhitelisted) {
            app.status = "Safe"
            app.riskScore = 0
            app.suspiciousReason = "Application is whitelisted by user."
            return 0
        }
        if (!app.isActive) {
            app.status = "Safe"
            app.riskScore = 0
            app.suspiciousReason = "Application is currently inactive."
            return 0
        }

        var score = 0
        val reasons = mutableListOf<String>()

        // 1. Core Permissions
        val hasInternet = app.permissions.any { it.endsWith("INTERNET") }
        val hasCamera = app.permissions.any { it.endsWith("CAMERA") }
        val hasMicrophone = app.permissions.any { it.endsWith("RECORD_AUDIO") }
        val hasAccessibility = app.permissions.any { 
            it.contains("ACCESSIBILITY", ignoreCase = true) || it.endsWith("BIND_ACCESSIBILITY_SERVICE") 
        }

        // 2. Personalization & App Category Analysis based on package and label names
        val pkg = app.packageName.lowercase()
        val name = app.appName.lowercase()
        
        val isAiAgentPattern = pkg.contains("chatgpt") || pkg.contains("copilot") || pkg.contains("openai") || 
                               pkg.contains("assistant") || pkg.contains("ai.agent") || 
                               name.contains("assistant") || name.contains("chatbot") || name.contains("ai agent")
                               
        val isAutomationPattern = pkg.contains("tasker") || pkg.contains("automate") || pkg.contains("macro") ||
                                  name.contains("automation") || name.contains("macro")
                                  
        val isSpywarePattern = pkg.contains("spy") || pkg.contains("recorder") || pkg.contains("keylogger") ||
                               name.contains("spyware") || name.contains("screen recorder")

        // 3. Behavior + Evidence Threat Checks (Permissions alone = 0 score!)
        
        // Active Background Surveillance (Mic/Camera)
        if (app.sensorActive != "NONE") {
            if (app.sensorActive == "CAMERA" && hasCamera) {
                score += 40
                reasons.add("Unauthorized camera access: Camera activated in background without active user session")
            } else if (app.sensorActive == "MICROPHONE" && hasMicrophone) {
                score += 40
                reasons.add("Unauthorized microphone access: Microphone activated in background without user knowledge")
            } else if (app.sensorActive == "BOTH" && hasCamera && hasMicrophone) {
                score += 50
                reasons.add("Critical surveillance: Camera and microphone simultaneously active in background")
            }
        }

        // Hidden Screen Recording
        if (app.isRecordingScreen) {
            score += 45
            reasons.add("Active background screen recording or screenshot capture detected")
            if (hasInternet) {
                score += 20
                reasons.add("Critical data exfiltration: Screen capture active with open network sockets")
            }
        }

        // Unauthorized AI Agent activity
        if (app.isBackgroundChatbot || (isAiAgentPattern && app.cpuUsage > 5.0)) {
            score += 30
            reasons.add("Unauthorized AI agent: Chatbot/AI process operating autonomously in background")
            if (hasInternet && app.networkUsage > 15.0) {
                score += 20
                reasons.add("Suspicious AI exfiltration: Background AI sending conversational telemetry")
            }
        }

        // Hidden Accessibility / Automation Abuse
        if (app.isUsingAccessibility && hasAccessibility) {
            if (isAutomationPattern || app.isSendingSms) {
                score += 35
                reasons.add("Hidden automation: Background service hijacking accessibility for automated device inputs")
            } else if (hasInternet) {
                score += 20
                reasons.add("Accessibility abuse risk: Accessibility service active with network capabilities")
            }
        }

        // Automated SMS messaging
        if (app.isSendingSms) {
            score += 30
            reasons.add("Background automation: Autonomous SMS dispatch actions detected")
        }

        // Suspicious Resource Consumption Patterns
        if (app.cpuUsage > 80.0) {
            score += 25
            reasons.add("Resource abuse: Critical background CPU drain (${app.cpuUsage}%) indicating hidden execution")
        } else if (app.cpuUsage > 45.0 && isSpywarePattern) {
            score += 15
            reasons.add("Elevated resource: Spyware process draining CPU in background (${app.cpuUsage}%)")
        }

        if (app.ramUsage > 450.0) {
            score += 20
            reasons.add("Memory anomaly: Massive memory usage (${app.ramUsage} MB) suggesting local model processing")
        }

        if (hasInternet && app.networkUsage > 250.0) {
            score += 25
            reasons.add("Data harvesting: Continuous background exfiltration rate (${app.networkUsage} KB/s)")
        }

        if (app.batteryConsumption > 18.0) {
            score += 15
            reasons.add("Power drain anomaly: Severe battery drain (${app.batteryConsumption}%) in background")
        }

        // 4. Run Heuristic Neural Net Inference (ML behavior classifier)
        val mlpScore = runNeuralNetInference(app)
        if (mlpScore > 0.65) {
            score += 15
            reasons.add(String.format("Neural classifier: Anomalous pattern evaluation matches autonomous AI profile (ML Score: %.2f)", mlpScore))
        }

        // 5. Finalize Score & Categorization (Capped at 100)
        val finalScore = score.coerceIn(0, 100)
        app.riskScore = finalScore

        app.status = when (finalScore) {
            in 0..25 -> "Safe"
            in 26..50 -> "Moderate"
            in 51..75 -> "High Risk"
            else -> "Critical"
        }

        app.suspiciousReason = if (reasons.isEmpty()) {
            "No abnormal behaviors detected. Permissions are configured within normal guidelines."
        } else {
            reasons.joinToString("; ")
        }

        return finalScore
    }

    private fun runNeuralNetInference(app: AppInfo): Double {
        val x1 = (app.cpuUsage / 100.0).coerceIn(0.0, 1.0)
        val x2 = (app.ramUsage / 2048.0).coerceIn(0.0, 1.0)
        val x3 = (app.networkUsage / 5000.0).coerceIn(0.0, 1.0)
        
        var activeBehaviors = 0.0
        if (app.sensorActive != "NONE") activeBehaviors += 0.25
        if (app.isRecordingScreen) activeBehaviors += 0.25
        if (app.isBackgroundChatbot) activeBehaviors += 0.25
        if (app.isUsingAccessibility) activeBehaviors += 0.25
        val x4 = activeBehaviors

        val hasInternet = app.permissions.any { it.endsWith("INTERNET") }
        val x5 = if (hasInternet && (app.networkUsage > 50.0 || app.sensorActive != "NONE")) 1.0 else 0.0

        // Weights emphasize active exfiltration and background automation behaviors
        val weights = doubleArrayOf(0.15, 0.20, 0.25, 0.45, 0.50)
        val bias = -0.45

        val sum = (x1 * weights[0]) + (x2 * weights[1]) + (x3 * weights[2]) + (x4 * weights[3]) + (x5 * weights[4]) + bias
        return 1.0 / (1.0 + Math.exp(-sum))
    }
}


