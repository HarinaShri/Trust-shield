package com.trust.shield;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0086\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0003\n\u0002\u0010%\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0013\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0016\u0010&\u001a\u00020\'2\u0006\u0010(\u001a\u00020\u001b2\u0006\u0010)\u001a\u00020\u001bJ\b\u0010*\u001a\u00020\'H\u0002J\b\u0010+\u001a\u00020,H\u0002J\u0006\u0010-\u001a\u00020\u001bJ\b\u0010.\u001a\u00020/H\u0002J\b\u00100\u001a\u00020/H\u0002J\b\u00101\u001a\u00020\u0016H\u0002J\u0016\u00102\u001a\u00020\'2\u0006\u0010(\u001a\u00020\u001b2\u0006\u00103\u001a\u00020\u001bJ\u0006\u00104\u001a\u00020\'J\b\u00105\u001a\u00020\'H\u0002J\u0012\u00106\u001a\u00020\'2\b\u00107\u001a\u0004\u0018\u000108H\u0015J\b\u00109\u001a\u00020\'H\u0014J\u0010\u0010:\u001a\u00020\'2\b\b\u0002\u0010;\u001a\u00020#J\u000e\u0010<\u001a\u00020\'2\u0006\u0010(\u001a\u00020\u001bJ\u0006\u0010=\u001a\u00020\'J\u0006\u0010>\u001a\u00020\'J\u0010\u0010?\u001a\u00020\'2\u0006\u0010@\u001a\u00020\u001bH\u0002J\u0010\u0010A\u001a\u00020\'2\u0006\u0010(\u001a\u00020\u001bH\u0002J\u0006\u0010B\u001a\u00020\u001bJ\u0006\u0010C\u001a\u00020\u001bJ\u0006\u0010D\u001a\u00020\u001bJ\u0006\u0010E\u001a\u00020\u001bJ\b\u0010F\u001a\u00020\'H\u0002J\u0018\u0010G\u001a\u00020\'2\u0006\u0010H\u001a\u00020\u001b2\u0006\u0010I\u001a\u00020\u001bH\u0002J\b\u0010J\u001a\u00020\'H\u0002R\u0011\u0010\u0003\u001a\u00020\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006R\u000e\u0010\u0007\u001a\u00020\bX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082.\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0017\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00110\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u000fR\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0014X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0014X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0019\u001a\u000e\u0012\u0004\u0012\u00020\u001b\u0012\u0004\u0012\u00020\u00140\u001aX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u001c\u001a\u000e\u0012\u0004\u0012\u00020\u001b\u0012\u0004\u0012\u00020\u00140\u001aX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u0014X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u001fX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0010\u0010 \u001a\u0004\u0018\u00010!X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020#X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020%X\u0082.\u00a2\u0006\u0002\n\u0000\u00a8\u0006K"}, d2 = {"Lcom/trust/shield/MainActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "analyzer", "Lcom/trust/shield/RiskAnalyzer;", "getAnalyzer", "()Lcom/trust/shield/RiskAnalyzer;", "database", "Lcom/trust/shield/db/TrustShieldDatabase;", "dbDao", "Lcom/trust/shield/db/TrustShieldDao;", "globalAlerts", "Ljava/util/concurrent/CopyOnWriteArrayList;", "Lcom/trust/shield/SecurityAlert;", "getGlobalAlerts", "()Ljava/util/concurrent/CopyOnWriteArrayList;", "globalApps", "Lcom/trust/shield/AppInfo;", "getGlobalApps", "lastCpuTime", "", "lastCpuUsage", "", "lastNetworkTime", "lastRxBytes", "lastRxBytesMap", "", "", "lastRxTimeMap", "lastTxBytes", "mainScope", "Lkotlinx/coroutines/CoroutineScope;", "packageReceiver", "Landroid/content/BroadcastReceiver;", "telemetryStarted", "", "webView", "Landroid/webkit/WebView;", "addToWhitelist", "", "packageName", "appName", "generateDeepScanReport", "getBatteryLevel", "", "getDeviceMetrics", "getMemoryInfo", "Lorg/json/JSONObject;", "getNetworkSpeed", "getRealisticCpuUsage", "handleAction", "action", "handleRefreshApps", "loadInitialApps", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onDestroy", "refreshDeviceApps", "forceMetricsReset", "removeFromWhitelist", "runDeepScan", "runQuickScan", "saveScanHistoryToDb", "type", "scanInstalledPackage", "serializeAlerts", "serializeApps", "serializeScanHistory", "serializeWhitelist", "setupInitialAlerts", "showNativeNotification", "title", "message", "startTelemetryLoop", "app_debug"})
public final class MainActivity extends androidx.appcompat.app.AppCompatActivity {
    @org.jetbrains.annotations.NotNull()
    private final java.util.concurrent.CopyOnWriteArrayList<com.trust.shield.AppInfo> globalApps = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.concurrent.CopyOnWriteArrayList<com.trust.shield.SecurityAlert> globalAlerts = null;
    @org.jetbrains.annotations.NotNull()
    private final com.trust.shield.RiskAnalyzer analyzer = null;
    private android.webkit.WebView webView;
    private boolean telemetryStarted = false;
    @org.jetbrains.annotations.Nullable()
    private android.content.BroadcastReceiver packageReceiver;
    private com.trust.shield.db.TrustShieldDatabase database;
    private com.trust.shield.db.TrustShieldDao dbDao;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.CoroutineScope mainScope = null;
    private long lastCpuTime;
    private double lastCpuUsage = 15.0;
    private long lastRxBytes;
    private long lastTxBytes;
    private long lastNetworkTime;
    @org.jetbrains.annotations.NotNull()
    private final java.util.Map<java.lang.String, java.lang.Long> lastRxBytesMap = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.Map<java.lang.String, java.lang.Long> lastRxTimeMap = null;
    
    public MainActivity() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.concurrent.CopyOnWriteArrayList<com.trust.shield.AppInfo> getGlobalApps() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.concurrent.CopyOnWriteArrayList<com.trust.shield.SecurityAlert> getGlobalAlerts() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.trust.shield.RiskAnalyzer getAnalyzer() {
        return null;
    }
    
    @java.lang.Override()
    @android.annotation.SuppressLint(value = {"SetJavaScriptEnabled", "JavascriptInterface"})
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    @java.lang.Override()
    protected void onDestroy() {
    }
    
    private final void loadInitialApps() {
    }
    
    private final void setupInitialAlerts() {
    }
    
    private final void startTelemetryLoop() {
    }
    
    public final void runQuickScan() {
    }
    
    public final void runDeepScan() {
    }
    
    private final void saveScanHistoryToDb(java.lang.String type) {
    }
    
    private final void generateDeepScanReport() {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String serializeScanHistory() {
        return null;
    }
    
    public final void refreshDeviceApps(boolean forceMetricsReset) {
    }
    
    private final void scanInstalledPackage(java.lang.String packageName) {
    }
    
    private final void showNativeNotification(java.lang.String title, java.lang.String message) {
    }
    
    public final void handleRefreshApps() {
    }
    
    public final void handleAction(@org.jetbrains.annotations.NotNull()
    java.lang.String packageName, @org.jetbrains.annotations.NotNull()
    java.lang.String action) {
    }
    
    private final double getRealisticCpuUsage() {
        return 0.0;
    }
    
    private final org.json.JSONObject getMemoryInfo() {
        return null;
    }
    
    private final org.json.JSONObject getNetworkSpeed() {
        return null;
    }
    
    private final int getBatteryLevel() {
        return 0;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getDeviceMetrics() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String serializeApps() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String serializeAlerts() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String serializeWhitelist() {
        return null;
    }
    
    public final void addToWhitelist(@org.jetbrains.annotations.NotNull()
    java.lang.String packageName, @org.jetbrains.annotations.NotNull()
    java.lang.String appName) {
    }
    
    public final void removeFromWhitelist(@org.jetbrains.annotations.NotNull()
    java.lang.String packageName) {
    }
}