package com.trust.shield

import java.io.File

class ReportGenerator {

    fun generateReport(apps: List<AppInfo>, outputPath: String): String {
        val json = StringBuilder()
        json.append("[\n")
        apps.forEachIndexed { index, app ->
            json.append("  {\n")
            json.append("    \"appName\": \"${escapeJson(app.appName)}\",\n")
            json.append("    \"packageName\": \"${escapeJson(app.packageName)}\",\n")
            
            // serialize permissions list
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
            
            if (index < apps.size - 1) {
                json.append("  },\n")
            } else {
                json.append("  }\n")
            }
        }
        json.append("]")

        val file = File(outputPath)
        file.parentFile?.mkdirs()
        file.writeText(json.toString())
        return json.toString()
    }

    private fun escapeJson(str: String): String {
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t")
    }
}
