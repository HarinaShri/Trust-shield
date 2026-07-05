package com.trust.shield

import android.webkit.JavascriptInterface

class AndroidBridge(
    private val activity: MainActivity
) {
    @JavascriptInterface
    fun getApps(): String {
        return activity.serializeApps()
    }

    @JavascriptInterface
    fun refreshApps(): String {
        activity.refreshDeviceApps(forceMetricsReset = true)
        return activity.serializeApps()
    }

    @JavascriptInterface
    fun getAlerts(): String {
        return activity.serializeAlerts()
    }

    @JavascriptInterface
    fun runScan(): String {
        activity.runQuickScan()
        return activity.serializeApps()
    }

    @JavascriptInterface
    fun runQuickScan(): String {
        activity.runQuickScan()
        return activity.serializeApps()
    }

    @JavascriptInterface
    fun runDeepScan(): String {
        activity.runDeepScan()
        return activity.serializeApps()
    }

    @JavascriptInterface
    fun getScanHistory(): String {
        return activity.serializeScanHistory()
    }

    @JavascriptInterface
    fun takeAction(packageName: String, action: String): String {
        activity.handleAction(packageName, action)
        return "{\"success\":true}"
    }

    @JavascriptInterface
    fun getDeviceMetrics(): String {
        return activity.getDeviceMetrics()
    }

    @JavascriptInterface
    fun getWhitelist(): String {
        return activity.serializeWhitelist()
    }

    @JavascriptInterface
    fun addToWhitelist(packageName: String, appName: String): String {
        activity.addToWhitelist(packageName, appName)
        return "{\"success\":true}"
    }

    @JavascriptInterface
    fun removeFromWhitelist(packageName: String): String {
        activity.removeFromWhitelist(packageName)
        return "{\"success\":true}"
    }
}


