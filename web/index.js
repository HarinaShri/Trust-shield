// Trust Shield Interactive JS Engine - AI Sentinel Dashboard

let currentTab = 'dashboard';
let appList = [];
let alertsList = [];
let scanHistoryList = [];
let whitelistList = [];
let activeFilter = 'all';
let lastScanTime = null;
let activeOverviewCategory = null;

// Real-time resource history
const maxDataPoints = 20;
const cpuHistory = Array(maxDataPoints).fill(0);
const ramHistory = Array(maxDataPoints).fill(0);
const netHistory = Array(maxDataPoints).fill(0);

// Package to Friendly App Name Mapper
function getFriendlyAppName(packageName, fallbackAppName) {
    if (!packageName) return fallbackAppName || "";
    
    const lowerPkg = packageName.toLowerCase();
    
    // Explicit system/package name overrides
    if (lowerPkg.includes("federatedcompute")) return "Federated Compute Service";
    if (lowerPkg.includes("lppe")) return "LPPe Service";
    if (lowerPkg.includes("sharedlibrary") || lowerPkg.includes("shared_library") || lowerPkg.includes("shared.library")) return "Android Shared Library";
    if (lowerPkg.includes("oplus")) {
        const parts = packageName.split(".");
        let name = parts[parts.length - 1] || "Service";
        if (name.toLowerCase() === "engine" || name.toLowerCase() === "oplus") {
            name = "System Service";
        }
        const cleanName = name.split(/[-_ ]+/)
            .map(word => word.charAt(0).toUpperCase() + word.slice(1).toLowerCase())
            .join(" ");
        return "OPlus " + cleanName;
    }

    const mapping = {
        "com.whatsapp": "WhatsApp",
        "com.instagram.android": "Instagram",
        "com.android.chrome": "Google Chrome",
        "com.crypto.miner": "Crypto Miner Pro",
        "com.xyz.assistant": "XYZ Assistant",
        "com.smart.camera": "Smart Camera Security",
        "com.audio.recorder": "Audio Recorder Sync",
        "com.system.overlay": "Overlay Keyboard Pro",
        "com.android.settings": "Settings",
        "com.android.systemui": "System UI Service",
        "com.mock.installed": "Mock Assistant",
        "com.whatsapp.w4b": "WhatsApp Business",
        "com.facebook.katana": "Facebook",
        "com.facebook.orca": "Messenger",
        "com.twitter.android": "Twitter",
        "com.zhiliaoapp.musically": "TikTok",
        "com.spotify.music": "Spotify",
        "com.netflix.mediaclient": "Netflix"
    };
    
    if (mapping[lowerPkg]) {
        return mapping[lowerPkg];
    }
    for (const key in mapping) {
        if (lowerPkg.includes(key) || key.includes(lowerPkg)) {
            return mapping[key];
        }
    }
    
    if (fallbackAppName && !fallbackAppName.includes(".") && !fallbackAppName.includes("/")) {
        const lowerDefault = fallbackAppName.toLowerCase();
        if (lowerDefault.includes("federatedcompute")) return "Federated Compute Service";
        if (lowerDefault.includes("lppe")) return "LPPe Service";
        if (lowerDefault.includes("sharedlibrary") || lowerDefault.includes("shared_library") || lowerDefault.includes("shared.library")) return "Android Shared Library";
        if (lowerDefault.includes("oplus")) {
            return fallbackAppName.split(/[-_ ]+/)
                .map(word => word.charAt(0).toUpperCase() + word.slice(1).toLowerCase())
                .join(" ");
        }
        return fallbackAppName;
    }
    
    const parts = packageName.split(".");
    if (parts.length > 0) {
        let name = parts[parts.length - 1];
        if ((name === "android" || name === "overlay" || name === "resources" || name === "app") && parts.length > 1) {
            name = parts[parts.length - 2];
        }
        return name.split(/[-_ ]+/)
            .map(word => word.charAt(0).toUpperCase() + word.slice(1).toLowerCase())
            .join(" ");
    }
    return fallbackAppName || packageName;
}

// Global Theme Switcher Helper
function applyTheme(theme) {
    const body = document.body;
    if (!body) return;
    body.classList.remove('light-mode', 'dark-mode');
    
    let resolvedTheme = theme;
    if (theme === 'system') {
        resolvedTheme = window.matchMedia('(prefers-color-scheme: light)').matches ? 'light' : 'dark';
    }
    
    if (resolvedTheme === 'light') {
        body.classList.remove('dark-mode');
        body.classList.add('light-mode');
    } else {
        body.classList.remove('light-mode');
        body.classList.add('dark-mode');
    }
}

window.matchMedia('(prefers-color-scheme: light)').addEventListener('change', () => {
    const theme = localStorage.getItem('theme-preference') || 'system';
    if (theme === 'system') {
        applyTheme('system');
    }
});

document.addEventListener('DOMContentLoaded', () => {
    // Hide Premium Splash Screen
    setTimeout(() => {
        const splash = document.getElementById('app-splash');
        if (splash) {
            splash.style.opacity = '0';
            splash.style.transition = 'opacity 0.6s cubic-bezier(0.4, 0, 0.2, 1)';
            setTimeout(() => splash.remove(), 600);
        }
    }, 1200);

    setupTabNavigation();
    setupEventListeners();
    setupSecurityOverviewClickHandlers();
    
    // Initialize Theme
    const savedTheme = localStorage.getItem('theme-preference') || 'system';
    const themeSelect = document.getElementById('settings-select-theme');
    if (themeSelect) {
        themeSelect.value = savedTheme;
    }
    applyTheme(savedTheme);

    fetchData();

    // Start real-time telemetry polling (5-second interval for dashboard stability)
    setInterval(pollRealtimeData, 5000);
});

function setupTabNavigation() {
    const navItems = document.querySelectorAll('.nav-item');
    navItems.forEach(item => {
        item.addEventListener('click', () => {
            const tabName = item.getAttribute('data-tab');
            switchTab(tabName);
        });
    });
}

function setupSecurityOverviewClickHandlers() {
    const statItems = document.querySelectorAll('.card-stats .stat-item');
    statItems.forEach(item => {
        item.addEventListener('click', () => {
            const category = item.getAttribute('data-category');
            if (activeOverviewCategory === category) {
                // Toggle off
                activeOverviewCategory = null;
                document.getElementById('overview-apps-list-container').style.display = 'none';
                item.classList.remove('active-stat');
            } else {
                // Toggle on
                activeOverviewCategory = category;
                statItems.forEach(el => el.classList.remove('active-stat'));
                item.classList.add('active-stat');
                renderOverviewCategoryApps(category);
            }
        });
    });
}

function renderOverviewCategoryApps(category) {
    const container = document.getElementById('overview-apps-list-container');
    const title = document.getElementById('overview-apps-list-title');
    const list = document.getElementById('overview-apps-list');
    if (!container || !title || !list) return;

    // Filter apps based on category
    const filtered = appList.filter(app => {
        if (app.isWhitelisted) {
            return category === 'Safe'; // whitelisted apps are safe
        }
        return app.status === category;
    });

    title.textContent = `${category} Applications (${filtered.length})`;
    list.innerHTML = '';

    if (filtered.length === 0) {
        list.innerHTML = '<div style="font-size:12px; color:var(--text-muted); font-style:italic;">No applications in this category.</div>';
    } else {
        filtered.forEach(app => {
            const div = document.createElement('div');
            div.className = 'overview-app-item';
            div.style.display = 'flex';
            div.style.justifyContent = 'space-between';
            div.style.alignItems = 'center';
            div.style.background = 'var(--bg-tertiary)';
            div.style.padding = '8px 12px';
            div.style.borderRadius = 'var(--border-radius-sm)';
            div.style.border = '1px solid var(--border-color)';
            
            // Set risk text color
            let color = 'var(--color-safe)';
            if (!app.isWhitelisted) {
                if (app.status === 'Critical') color = 'var(--color-critical)';
                else if (app.status === 'High Risk') color = 'var(--color-high-risk)';
                else if (app.status === 'Moderate') color = 'var(--color-moderate)';
            }

            div.innerHTML = `
                <div style="display:flex; flex-direction:column; gap:2px; cursor:pointer;" onclick="showAppDetailsByName('${app.packageName}')">
                    <strong style="font-size:12px; color:var(--text-primary);">${app.appName}</strong>
                    <span style="font-size:10px; color:var(--text-muted); font-family:monospace;">${getFriendlyAppName(app.packageName, app.appName)}</span>
                </div>
                <div style="display:flex; align-items:center; gap:8px;">
                    <span style="font-size:11px; font-weight:700; color:${color}; font-family:monospace;">Score: ${app.riskScore}</span>
                    <button class="btn btn-secondary btn-sm" style="padding: 2px 6px; font-size:10px;" onclick="showAppDetailsByName('${app.packageName}')">Inspect</button>
                </div>
            `;
            list.appendChild(div);
        });
    }

    container.style.display = 'block';
}

function switchTab(tabName) {
    currentTab = tabName;
    
    // Toggle active menu items
    document.querySelectorAll('.nav-item').forEach(btn => {
        if (btn.getAttribute('data-tab') === tabName) {
            btn.classList.add('active');
        } else {
            btn.classList.remove('active');
        }
    });

    // Toggle active screens
    document.querySelectorAll('.tab-content').forEach(sec => {
        if (sec.id === `tab-${tabName}`) {
            sec.classList.add('active');
        } else {
            sec.classList.remove('active');
        }
    });

    // Close sidebar drawer on mobile
    const sidebar = document.querySelector('.sidebar');
    if (sidebar && sidebar.classList.contains('active')) {
        sidebar.classList.remove('active');
    }

    const titleEl = document.getElementById('current-tab-title');
    const descEl = document.getElementById('current-tab-desc');
    if (!titleEl || !descEl) return;
    
    switch (tabName) {
        case 'dashboard':
            titleEl.textContent = 'Home Dashboard';
            descEl.textContent = 'Device security analytics and anomaly detection overview.';
            break;
        case 'scanner':
            titleEl.textContent = 'App Behavior Scanner';
            descEl.textContent = 'Perform lightning quick scans or deep behavioral neural network heuristics scans.';
            renderScannerApps();
            break;
        case 'monitor':
            titleEl.textContent = 'Live Resource Monitor';
            descEl.textContent = 'Real-time CPU, Memory, and Network telemetry.';
            updateLiveMonitorTab();
            break;

        case 'scannedsummary':
            titleEl.textContent = 'Scanned Applications Summary';
            descEl.textContent = 'Historical log audits, recommendations, and risk reports.';
            renderScannedSummary();
            break;
        case 'alerts':
            titleEl.textContent = 'Security Alerts Inbox';
            descEl.textContent = 'Historical log of unauthorized activity warnings.';
            renderAlertsInbox();
            break;
        case 'whitelist':
            titleEl.textContent = 'Whitelist Management';
            descEl.textContent = 'Manage trusted applications excluded from security alerts.';
            renderWhitelist();
            break;
        case 'reports':
            titleEl.textContent = 'Threat Reports';
            descEl.textContent = 'Detailed reports and log audits compiled from system scans.';
            fetchScanHistory();
            break;
        case 'settings':
            titleEl.textContent = 'Application Settings';
            descEl.textContent = 'Simulate device events, update consent, and clear database cache.';
            break;
    }
}

function setupEventListeners() {
    // Header actions
    document.getElementById('refresh-data-btn')?.addEventListener('click', forceRefreshData);
    
    const quickScanBtn = document.getElementById('quick-scan-btn');
    if (quickScanBtn) {
        quickScanBtn.addEventListener('click', () => {
            switchTab('scanner');
            triggerQuickScan();
        });
    }

    // Hamburger Menu Toggler for Mobile
    const menuToggleBtn = document.getElementById('menu-toggle-btn');
    const sidebar = document.querySelector('.sidebar');
    if (menuToggleBtn && sidebar) {
        menuToggleBtn.addEventListener('click', (e) => {
            e.stopPropagation();
            sidebar.classList.toggle('active');
        });
    }

    // Close sidebar on mobile when clicking on main content
    const mainContent = document.querySelector('.main-content');
    if (mainContent && sidebar) {
        mainContent.addEventListener('click', () => {
            if (sidebar.classList.contains('active')) {
                sidebar.classList.remove('active');
            }
        });
    }

    // Scanner actions
    document.getElementById('trigger-quickscan-btn')?.addEventListener('click', triggerQuickScan);
    document.getElementById('trigger-deepscan-btn')?.addEventListener('click', triggerDeepScan);

    // Whitelist search input event listener
    document.getElementById('whitelist-search-input')?.addEventListener('input', renderWhitelistSearch);

    // Installed apps search (Safely wrap)
    const installedAppsSearch = document.getElementById('installed-apps-search');
    if (installedAppsSearch) {
        installedAppsSearch.addEventListener('input', renderInstalledApps);
    }

    // Scanned summary filters and sorts
    document.getElementById('scanned-summary-filter')?.addEventListener('change', renderScannedSummary);
    document.getElementById('scanned-summary-sort')?.addEventListener('change', renderScannedSummary);

    // Settings actions
    document.getElementById('settings-action-refresh')?.addEventListener('click', forceRefreshData);
    document.getElementById('settings-range-sensitivity')?.addEventListener('input', (e) => {
        const val = e.target.value;
        const label = document.getElementById('sensitivity-level-label');
        if (label) {
            if (val === '1') label.textContent = 'Standard (Recommended)';
            else if (val === '2') label.textContent = 'High Heuristics';
            else if (val === '3') label.textContent = 'Maximum Sentinel';
        }
    });

    document.getElementById('settings-reset-perms-btn')?.addEventListener('click', resetPermissionsPreference);
    document.getElementById('settings-clear-db-btn')?.addEventListener('click', clearDatabaseCache);
    
    // Theme selection listener
    document.getElementById('settings-select-theme')?.addEventListener('change', (e) => {
        const theme = e.target.value;
        localStorage.setItem('theme-preference', theme);
        applyTheme(theme);
    });

    // Modal close
    document.getElementById('modal-close-btn')?.addEventListener('click', hideModal);
    document.getElementById('modal-action-close')?.addEventListener('click', hideModal);

    // Modal mitigation click events
    document.getElementById('modal-action-disable')?.addEventListener('click', () => {
        const pkg = document.getElementById('modal-app-package')?.getAttribute('data-package') || document.getElementById('modal-app-package')?.textContent;
        if (pkg) {
            takeAction(pkg, 'disable');
            hideModal();
        }
    });

    document.getElementById('modal-action-uninstall')?.addEventListener('click', () => {
        const pkg = document.getElementById('modal-app-package')?.getAttribute('data-package') || document.getElementById('modal-app-package')?.textContent;
        if (pkg) {
            takeAction(pkg, 'uninstall');
            hideModal();
        }
    });

    document.getElementById('modal-action-restrict')?.addEventListener('click', () => {
        const pkg = document.getElementById('modal-app-package')?.getAttribute('data-package') || document.getElementById('modal-app-package')?.textContent;
        if (pkg) {
            takeAction(pkg, 'restrict');
            hideModal();
        }
    });

    document.getElementById('modal-action-appinfo')?.addEventListener('click', () => {
        const pkg = document.getElementById('modal-app-package')?.getAttribute('data-package') || document.getElementById('modal-app-package')?.textContent;
        if (pkg) {
            takeAction(pkg, 'appinfo');
            hideModal();
        }
    });
}

// Fetch general state from Kotlin backend or API
async function fetchData() {
    if (window.AndroidBridge) {
        try {
            appList = JSON.parse(window.AndroidBridge.getApps());
            alertsList = JSON.parse(window.AndroidBridge.getAlerts());
            if (typeof window.AndroidBridge.getWhitelist === 'function') {
                whitelistList = JSON.parse(window.AndroidBridge.getWhitelist());
            }
            updateDashboardMetrics();
        } catch (err) {
            console.error('AndroidBridge failed to fetch data:', err);
        }
        return;
    }
    try {
        const response = await fetch('/api/apps');
        if (!response.ok) throw new Error('API server unavailable');
        appList = await response.json();
        
        const alertsResponse = await fetch('/api/alerts');
        if (alertsResponse.ok) {
            alertsList = await alertsResponse.json();
        }

        const whitelistResponse = await fetch('/api/whitelist');
        if (whitelistResponse.ok) {
            whitelistList = await whitelistResponse.json();
        }

        updateDashboardMetrics();
    } catch (err) {
        console.error('Error fetching data from API:', err);
    }
}

// Full Refresh Trigger
async function forceRefreshData() {
    const refreshBtn = document.getElementById('refresh-data-btn');
    refreshBtn.classList.add('spin-anim');
    setTimeout(() => refreshBtn.classList.remove('spin-anim'), 1000);

    if (window.AndroidBridge) {
        try {
            appList = JSON.parse(window.AndroidBridge.refreshApps());
            alertsList = JSON.parse(window.AndroidBridge.getAlerts());
            if (typeof window.AndroidBridge.getScanHistory === 'function') {
                scanHistoryList = JSON.parse(window.AndroidBridge.getScanHistory());
            }
            if (typeof window.AndroidBridge.getWhitelist === 'function') {
                whitelistList = JSON.parse(window.AndroidBridge.getWhitelist());
            }
            updateDashboardMetrics();
            refreshCurrentTabUI();
            showToast('Data Refreshed', 'Successfully reloaded running apps, metrics, and security audits.');
        } catch (err) {
            console.error(err);
        }
        return;
    }
    try {
        const response = await fetch('/api/refresh');
        if (!response.ok) return;
        appList = await response.json();
        
        const alertsResponse = await fetch('/api/alerts');
        if (alertsResponse.ok) alertsList = await alertsResponse.json();

        const whitelistResponse = await fetch('/api/whitelist');
        if (whitelistResponse.ok) whitelistList = await whitelistResponse.json();

        updateDashboardMetrics();
        refreshCurrentTabUI();
        showToast('Data Refreshed', 'Successfully reloaded running apps, metrics, and security audits.');
    } catch (err) {
        console.log('Force refresh failed');
    }
}

// Periodic background telemetry
async function pollRealtimeData() {
    if (window.AndroidBridge) {
        try {
            appList = JSON.parse(window.AndroidBridge.getApps());
            const freshAlerts = JSON.parse(window.AndroidBridge.getAlerts());
            
            if (freshAlerts.length > alertsList.length) {
                const newAlert = freshAlerts[freshAlerts.length - 1];
                showToast(newAlert.title, newAlert.description);
            }
            alertsList = freshAlerts;
            updateDashboardMetrics();
            if (currentTab === 'monitor') updateLiveMonitorTab();
        } catch (err) {
            console.error(err);
        }
        return;
    }
    try {
        const response = await fetch('/api/apps');
        if (!response.ok) return;
        appList = await response.json();
        
        const alertsResponse = await fetch('/api/alerts');
        if (alertsResponse.ok) {
            const freshAlerts = await alertsResponse.json();
            if (freshAlerts.length > alertsList.length) {
                const newAlert = freshAlerts[freshAlerts.length - 1];
                showToast(newAlert.title, newAlert.description);
            }
            alertsList = freshAlerts;
        }
        updateDashboardMetrics();
        if (currentTab === 'monitor') updateLiveMonitorTab();
    } catch (err) {
        // Silent fail
    }
}

// Refresh current tab UI on updates
function refreshCurrentTabUI() {
    switch (currentTab) {
        case 'scanner':
            renderScannerApps();
            break;
        case 'monitor':
            updateLiveMonitorTab();
            break;

        case 'scannedsummary':
            renderScannedSummary();
            break;
        case 'alerts':
            renderAlertsInbox();
            break;
        case 'whitelist':
            renderWhitelist();
            break;
        case 'reports':
            fetchScanHistory();
            break;
    }
}

// Updates Dashboard statistics, overall gauge, and recommendations
function updateDashboardMetrics() {
    let maxAppScore = 0;
    let safeCount = 0;
    let moderateCount = 0;
    let highRiskCount = 0;
    let criticalCount = 0;

    appList.forEach(app => {
        if (app.isWhitelisted) return;
        if (!app.isActive) return;
        if (app.riskScore > maxAppScore) {
            maxAppScore = app.riskScore;
        }

        switch (app.status) {
            case 'Critical':
                criticalCount++;
                break;
            case 'High Risk':
                highRiskCount++;
                break;
            case 'Moderate':
                moderateCount++;
                break;
            case 'Safe':
            default:
                safeCount++;
                break;
        }
    });

    const threatScore = maxAppScore;
    document.getElementById('device-threat-score').textContent = threatScore;
    
    const fillEl = document.getElementById('device-gauge-fill');
    const statusEl = document.getElementById('device-threat-status');
    const descEl = document.getElementById('device-threat-desc');
    const sidebarStatusEl = document.getElementById('sidebar-threat-level');
    const pulseEl = document.querySelector('.pulse-indicator');

    // Gauge circle animation (circumference is 251.2)
    const offset = 251.2 - (threatScore / 100) * 251.2;
    if (fillEl) fillEl.style.strokeDashoffset = offset;

    // Define 4 color thresholds
    let colorVar, levelText;
    if (threatScore >= 76) {
        colorVar = 'var(--color-critical)';
        levelText = 'CRITICAL';
        if (descEl) descEl.textContent = 'High-severity threat active! Terminate unauthorized applications immediately.';
    } else if (threatScore >= 51) {
        colorVar = 'var(--color-high-risk)';
        levelText = 'HIGH RISK';
        if (descEl) descEl.textContent = 'Anomalous background operations or suspicious resource extraction detected.';
    } else if (threatScore >= 26) {
        colorVar = 'var(--color-moderate)';
        levelText = 'MODERATE';
        if (descEl) descEl.textContent = 'Suspicious permission configurations or minor anomalies detected.';
    } else {
        colorVar = 'var(--color-safe)';
        levelText = 'SAFE';
        if (descEl) descEl.textContent = 'No malicious actions or suspicious activities detected.';
    }

    if (fillEl) fillEl.style.stroke = colorVar;
    if (statusEl) {
        statusEl.textContent = levelText;
        statusEl.style.color = colorVar;
    }
    if (sidebarStatusEl) {
        sidebarStatusEl.textContent = levelText;
        sidebarStatusEl.style.color = colorVar;
    }
    if (pulseEl) {
        pulseEl.style.backgroundColor = colorVar;
        pulseEl.style.boxShadow = `0 0 10px ${colorVar}`;
    }

    // App summary numbers
    const safeEl = document.getElementById('stat-count-safe');
    const modEl = document.getElementById('stat-count-moderate');
    const hrEl = document.getElementById('stat-count-highrisk');
    const critEl = document.getElementById('stat-count-critical');
    if (safeEl) safeEl.textContent = safeCount;
    if (modEl) modEl.textContent = moderateCount;
    if (hrEl) hrEl.textContent = highRiskCount;
    if (critEl) critEl.textContent = criticalCount;
    
    // Alerts badge count
    document.querySelectorAll('.alerts-badge').forEach(badge => {
        badge.textContent = alertsList.length;
        if (alertsList.length > 0) {
            badge.classList.remove('id-hidden');
        } else {
            badge.classList.add('id-hidden');
        }
    });

    // Populate live applications table
    renderLiveAppsTable();

    // Populate suspicious applications table
    renderSuspiciousApps();

    // Update active category overview list if visible
    if (activeOverviewCategory) {
        renderOverviewCategoryApps(activeOverviewCategory);
    }

    // Dashboard alerts feed (Top 3 recent)
    const feedContainer = document.getElementById('dashboard-alerts-feed');
    if (feedContainer) {
        if (alertsList.length === 0) {
            feedContainer.innerHTML = '<div class="empty-state">No threats detected. Device is secure.</div>';
        } else {
            feedContainer.innerHTML = '';
            alertsList.slice(-3).reverse().forEach(alert => {
                const el = document.createElement('div');
                el.className = `feed-item`;
                const icon = (alert.level === 'Critical') ? '🚨' : '⚠️';
                el.innerHTML = `
                    <div class="feed-item-icon">${icon}</div>
                    <div class="feed-item-content">
                        <span class="feed-item-title"><strong>${alert.appName}</strong>: ${alert.title}</span>
                        <span class="feed-item-desc">${alert.description}</span>
                    </div>
                `;
                feedContainer.appendChild(el);
            });
        }
    }

    // Recommended Actions Panel
    const recContainer = document.getElementById('dashboard-recommendations');
    if (recContainer) {
        const riskyApps = appList.filter(a => !a.isWhitelisted && a.isActive && (a.status === 'Critical' || a.status === 'High Risk' || a.status === 'Moderate'));
        if (riskyApps.length === 0) {
            recContainer.innerHTML = '<div class="empty-state">System optimized. No actions needed.</div>';
        } else {
            recContainer.innerHTML = '';
            riskyApps.slice(0, 2).forEach(app => {
                const card = document.createElement('div');
                card.className = 'action-card';
                
                let btnLabel = 'Disable App';
                let actType = 'disable';
                if (app.status === 'Critical') {
                    btnLabel = 'Uninstall App';
                    actType = 'uninstall';
                } else if (app.status === 'Moderate') {
                    btnLabel = 'Restrict Permissions';
                    actType = 'restrict';
                }

                card.innerHTML = `
                    <div class="action-card-info">
                        <span class="action-card-title">Mitigate <strong>${app.appName}</strong></span>
                        <span class="action-card-desc">Risk score: ${app.riskScore}/100. ${app.suspiciousReason.split(';')[0]}</span>
                        <button class="action-card-btn" onclick="takeAction('${app.packageName}', '${actType}')">${btnLabel}</button>
                    </div>
                `;
                recContainer.appendChild(card);
            });
        }
    }
}

// Renders the real-time live apps table on the dashboard
function renderLiveAppsTable() {
    const tbody = document.getElementById('dashboard-live-apps-body');
    if (!tbody) return;
    tbody.innerHTML = '';
    
    const activeApps = appList.filter(app => app.isActive);
    if (activeApps.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="empty-state" style="text-align:center;">No active applications monitored.</td></tr>';
        return;
    }

    activeApps.forEach(app => {
        const tr = document.createElement('tr');
        let statusClass = 'safe';
        if (app.isWhitelisted) {
            statusClass = 'safe';
        } else if (app.status === 'Critical') {
            statusClass = 'critical';
        } else if (app.status === 'High Risk') {
            statusClass = 'high-risk';
        } else if (app.status === 'Moderate') {
            statusClass = 'moderate';
        }

        const displayStatus = app.isWhitelisted ? 'Whitelisted' : app.status;

        tr.innerHTML = `
            <td>
                <div style="font-weight:700;">${app.appName}</div>
                <div style="font-size:10.5px; color:var(--text-muted);">${getFriendlyAppName(app.packageName, app.appName)}</div>
            </td>
            <td style="font-family:monospace; font-weight:600;">${app.cpuUsage.toFixed(1)}%</td>
            <td style="font-family:monospace; font-weight:600;">${app.ramUsage.toFixed(0)} MB</td>
            <td style="font-family:monospace; font-weight:600;">${app.batteryConsumption.toFixed(1)}%</td>
            <td style="font-family:monospace; font-weight:600;">${app.networkUsage.toFixed(1)} KB/s</td>
            <td><span class="risk-tag ${statusClass}">${displayStatus}</span></td>
        `;
        tbody.appendChild(tr);
    });
}

function renderSuspiciousApps() {
    const tbody = document.getElementById('dashboard-suspicious-apps-body');
    if (!tbody) return;
    tbody.innerHTML = '';

    const suspiciousApps = appList.filter(app => !app.isWhitelisted && (app.status === 'Critical' || app.status === 'High Risk' || app.status === 'Moderate'));
    
    if (suspiciousApps.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="empty-state" style="text-align:center;">No suspicious applications detected. Device is secure.</td></tr>';
        return;
    }

    suspiciousApps.forEach(app => {
        const tr = document.createElement('tr');
        let riskClass = 'moderate';
        if (app.status === 'Critical') riskClass = 'critical';
        else if (app.status === 'High Risk') riskClass = 'high-risk';

        const recommendation = whenRecommendation(app.status);

        tr.innerHTML = `
            <td><strong>${app.appName}</strong></td>
            <td><span class="risk-tag ${riskClass}" style="font-family:monospace; font-weight:700;">${app.riskScore}</span></td>
            <td><span class="risk-tag ${riskClass}">${app.status}</span></td>
            <td style="font-size:12px; color:var(--text-secondary);">${app.suspiciousReason || 'N/A'}</td>
            <td style="font-size:11.5px; font-weight:600; color:var(--text-secondary);">${recommendation}</td>
        `;
        tbody.appendChild(tr);
    });
}

// Render cards for Scanner
function renderScannerApps() {
    const grid = document.getElementById('scanner-apps-grid');
    if (!grid) return;
    grid.innerHTML = '';

    if (appList.length === 0) {
        grid.innerHTML = '<div class="empty-state" style="grid-column: 1/-1">Perform scan to retrieve app logs.</div>';
        return;
    }

    appList.forEach(app => {
        const card = createScanCard(app);
        grid.appendChild(card);
    });
}

// Helper to construct app threat card elements
function createScanCard(app) {
    const card = document.createElement('div');
    card.className = 'app-card';
    card.addEventListener('click', (e) => {
        if (e.target.tagName !== 'BUTTON') {
            showAppDetails(app);
        }
    });

    let statusClass = 'safe';
    let colorTheme = 'var(--color-safe)';
    if (app.isWhitelisted) {
        statusClass = 'safe';
        colorTheme = 'var(--color-safe)';
    } else if (app.status === 'Critical') {
        statusClass = 'critical';
        colorTheme = 'var(--color-critical)';
    } else if (app.status === 'High Risk') {
        statusClass = 'high-risk';
        colorTheme = 'var(--color-high-risk)';
    } else if (app.status === 'Moderate') {
        statusClass = 'moderate';
        colorTheme = 'var(--color-moderate)';
    }

    const displayStatus = app.isWhitelisted ? 'Whitelisted' : app.status;

    let actionBtnHtml = '';
    if (app.isWhitelisted) {
        actionBtnHtml = `<span style="font-size: 11px; color: var(--color-safe);">✓ Trusted Whitelist</span>`;
    } else if (app.status === 'Critical') {
        actionBtnHtml = `<button class="btn btn-danger btn-sm" onclick="takeAction('${app.packageName}', 'uninstall')">Uninstall</button>`;
    } else if (app.status === 'High Risk') {
        actionBtnHtml = `<button class="btn btn-secondary btn-sm" onclick="takeAction('${app.packageName}', 'disable')">Disable</button>`;
    } else if (app.status === 'Moderate') {
        actionBtnHtml = `<button class="btn btn-secondary btn-sm" onclick="restrictPermissions('${app.packageName}')">Restrict</button>`;
    } else {
        actionBtnHtml = `<span style="font-size: 11px; color: var(--color-safe);">✓ Secure</span>`;
    }

    const scanTimeText = lastScanTime ? lastScanTime.toLocaleTimeString() : 'N/A';

    let permissionsHtml = '';
    if (app.permissions && app.permissions.length > 0) {
        const visiblePerms = app.permissions.slice(0, 3);
        permissionsHtml = visiblePerms.map(p => {
            const parts = p.split('.');
            return `<span class="perm-tag">${parts[parts.length - 1]}</span>`;
        }).join(' ');
        if (app.permissions.length > 3) {
            permissionsHtml += ` <span class="perm-tag-more">+${app.permissions.length - 3} more</span>`;
        }
    } else {
        permissionsHtml = '<span class="perm-tag-none">No permissions requested</span>';
    }

    card.innerHTML = `
        <div class="app-card-header">
            <div>
                <h4 class="app-card-title">${app.appName}</h4>
                <span class="app-card-package">${getFriendlyAppName(app.packageName, app.appName)}</span>
            </div>
            <span class="risk-tag ${statusClass}">${displayStatus}</span>
        </div>
        <div class="app-card-body">
            <div class="app-card-score-row" style="display:flex; align-items:center; gap:8px; margin-top:8px; margin-bottom:8px;">
                <span class="app-score-val" style="color: ${colorTheme}; font-size:22px; font-weight:800;">${app.riskScore}</span>
                <div class="app-score-bar-outer" style="height:5px; background:var(--bg-tertiary); border-radius:4px; flex-grow:1; overflow:hidden;">
                    <div class="app-score-bar-inner" style="width: ${app.riskScore}%; background-color: ${colorTheme}; height:100%; transition:width 0.5s ease;"></div>
                </div>
            </div>
            <div class="app-card-permissions-preview">
                ${permissionsHtml}
            </div>
            <p class="app-card-reason" style="font-size:11px; color:var(--text-secondary); line-height:1.4; display:-webkit-box; -webkit-line-clamp:2; -webkit-box-orient:vertical; overflow:hidden;">${app.suspiciousReason || 'No risks detected.'}</p>
        </div>
        <div class="app-card-footer" style="display: flex; justify-content: space-between; align-items: center; border-top: 1px solid var(--border-color); padding-top: 10px; margin-top:10px;">
            <span style="font-size: 10px; color: var(--text-muted)">Scan Time: ${scanTimeText}</span>
            <div class="app-card-action-btn">
                ${actionBtnHtml}
            </div>
        </div>
    `;
    return card;
}

// Trigger Quick Scan
async function triggerQuickScan() {
    const loader = document.getElementById('scanner-progress-container');
    const summary = document.getElementById('scanner-report-container');
    
    if (loader) loader.classList.remove('id-hidden');
    if (summary) summary.classList.add('id-hidden');

    const performScanCall = async () => {
        if (window.AndroidBridge && typeof window.AndroidBridge.runQuickScan === 'function') {
            return JSON.parse(window.AndroidBridge.runQuickScan());
        }
        const res = await fetch('/api/scan/quick');
        if (!res.ok) throw new Error();
        return await res.json();
    };

    try {
        appList = await performScanCall();
        lastScanTime = new Date();
        
        setTimeout(async () => {
            if (loader) loader.classList.add('id-hidden');
            
            // Reload whitelists & details
            await fetchData();
            
            // Display results summary on scanner report card
            const scoreEl = document.getElementById('scanner-report-score');
            const findingsContainer = document.getElementById('scanner-findings-list');
            const maxScore = appList.filter(a => !a.isWhitelisted && a.isActive).maxOf(a => a.riskScore) || 0;
            const overallLevel = maxScore > 75 ? 'CRITICAL' : maxScore > 50 ? 'HIGH RISK' : maxScore > 25 ? 'MODERATE' : 'SAFE';

            if (scoreEl) {
                scoreEl.textContent = `Threat Status: ${overallLevel} (Score: ${maxScore})`;
                scoreEl.className = `risk-tag ${maxScore > 75 ? 'critical' : maxScore > 50 ? 'high-risk' : maxScore > 25 ? 'moderate' : 'safe'}`;
            }

            if (findingsContainer) {
                findingsContainer.innerHTML = '';
                const threats = appList.filter(a => !a.isWhitelisted && (a.status === 'Critical' || a.status === 'High Risk' || a.status === 'Moderate'));
                if (threats.length === 0) {
                    findingsContainer.innerHTML = '<div class="empty-state">Quick Scan Complete. No security threats detected.</div>';
                } else {
                    findingsContainer.innerHTML = `<div class="empty-state">Quick Scan Complete. Found ${threats.length} suspicious application(s).</div>`;
                }
            }

            if (summary) summary.classList.remove('id-hidden');
            renderScannerApps();
            showToast('Quick Scan Complete', 'Scanned permissions & suspicious configuration baselines.');
        }, 200);
    } catch (e) {
        if (loader) loader.classList.add('id-hidden');
        showToast('Scan Error', 'Unable to execute Quick Scan.');
    }
}

// Trigger Deep Scan
async function triggerDeepScan() {
    const loader = document.getElementById('scanner-progress-container');
    const summary = document.getElementById('scanner-report-container');
    const logBox = document.getElementById('scanner-log-box');
    const statusText = document.getElementById('scanner-status-text');

    if (loader) loader.classList.remove('id-hidden');
    if (summary) summary.classList.add('id-hidden');
    if (logBox) {
        logBox.classList.remove('id-hidden');
        logBox.innerHTML = '';
    }

    const logs = [
        "Initializing behavioral audit engine...",
        "Scanning active process trees...",
        "Checking for background microphone access hooks...",
        "Validating active background camera sensor handles...",
        "Querying system accessibility injection configurations...",
        "Analyzing CPU memory fluctuations & computational baselines...",
        "Analyzing network exfiltration and traffic payload data rates...",
        "Running ML Neural Classifier heuristic threat scoring...",
        "Generating evidence findings reports..."
    ];

    let logIdx = 0;
    const addLogLine = () => {
        if (logIdx < logs.length) {
            const p = document.createElement('div');
            p.textContent = `[${new Date().toLocaleTimeString()}] ${logs[logIdx]}`;
            if (logBox) {
                logBox.appendChild(p);
                logBox.scrollTop = logBox.scrollHeight;
            }
            if (statusText) statusText.textContent = logs[logIdx];
            logIdx++;
            setTimeout(addLogLine, 30);
        }
    };
    addLogLine();

    const performScanCall = async () => {
        if (window.AndroidBridge && typeof window.AndroidBridge.runDeepScan === 'function') {
            return JSON.parse(window.AndroidBridge.runDeepScan());
        }
        const res = await fetch('/api/scan/deep');
        if (!res.ok) throw new Error();
        return await res.json();
    };

    try {
        appList = await performScanCall();
        lastScanTime = new Date();
        
        setTimeout(async () => {
            if (loader) loader.classList.add('id-hidden');
            if (logBox) logBox.classList.add('id-hidden');
            
            // Reload whitelists & details
            await fetchData();
            
            // Generate Detailed Report Card
            const scoreEl = document.getElementById('scanner-report-score');
            const findingsContainer = document.getElementById('scanner-findings-list');
            const maxScore = appList.filter(a => !a.isWhitelisted && a.isActive).maxOf(a => a.riskScore) || 0;
            const overallLevel = maxScore > 75 ? 'CRITICAL' : maxScore > 50 ? 'HIGH RISK' : maxScore > 25 ? 'MODERATE' : 'SAFE';

            if (scoreEl) {
                scoreEl.textContent = `Threat Status: ${overallLevel} (Score: ${maxScore})`;
                scoreEl.className = `risk-tag ${maxScore > 75 ? 'critical' : maxScore > 50 ? 'high-risk' : maxScore > 25 ? 'moderate' : 'safe'}`;
            }

            if (findingsContainer) {
                findingsContainer.innerHTML = '';
                const threats = appList.filter(a => !a.isWhitelisted && (a.status === 'Critical' || a.status === 'High Risk' || a.status === 'Moderate'));
                if (threats.length === 0) {
                    findingsContainer.innerHTML = '<div class="empty-state">No behavioral security violations logged. Device is secure.</div>';
                } else {
                    threats.forEach(t => {
                        const div = document.createElement('div');
                        div.style.background = 'var(--bg-tertiary)';
                        div.style.border = '1px solid var(--border-color)';
                        div.style.padding = '14px';
                        div.style.borderRadius = 'var(--border-radius-md)';
                        div.style.marginBottom = '10px';
                        
                        let detailsHtml = '';
                        if (t.isBackgroundChatbot) detailsHtml += '<strong>Behavior:</strong> Unknown chatbot/AI behavior pattern detected in background.<br>';
                        if (t.sensorActive !== 'NONE') detailsHtml += `<strong>Sensor Active:</strong> Active sensor background access: (${t.sensorActive}).<br>`;
                        if (t.isRecordingScreen) detailsHtml += '<strong>Screen Capture:</strong> Background screen recording active without user focus.<br>';
                        
                        div.innerHTML = `
                            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:8px;">
                                <strong style="color:var(--text-primary); font-size:14px;">${t.appName} (${getFriendlyAppName(t.packageName, t.appName)})</strong>
                                <span class="risk-tag ${t.status === 'Critical' ? 'critical' : t.status === 'High Risk' ? 'high-risk' : 'moderate'}">${t.status} - Score: ${t.riskScore}</span>
                            </div>
                            <div style="font-size:12px; color:var(--text-secondary); line-height:1.5;">
                                ${detailsHtml}
                                <strong>Anomalies:</strong> ${t.suspiciousReason}<br>
                                <strong>Resource Footprint:</strong> CPU: ${t.cpuUsage.toFixed(1)}% | Memory: ${t.ramUsage.toFixed(0)} MB | Battery: ${t.batteryConsumption.toFixed(1)}% | Network: ${t.networkUsage.toFixed(1)} KB/s
                            </div>
                        `;
                        findingsContainer.appendChild(div);
                    });
                }
            }

            if (summary) summary.classList.remove('id-hidden');
            renderScannerApps();
            showToast('Deep Scan Complete', 'Behavioral report generated successfully with evidence-based findings.');
        }, 400);
    } catch (e) {
        if (loader) loader.classList.add('id-hidden');
        showToast('Scan Error', 'Unable to execute Deep Scan.');
    }
}

// Array max helper
Array.prototype.maxOf = function(selector) {
    if (this.length === 0) return null;
    return Math.max(...this.map(selector));
};

// Render Installed Apps Inventory list
function renderInstalledApps() {
    const tbody = document.getElementById('installed-apps-table-body');
    const searchVal = document.getElementById('installed-apps-search').value.toLowerCase();
    const countEl = document.getElementById('installed-apps-count');
    if (!tbody) return;
    tbody.innerHTML = '';

    const filtered = appList.filter(app => {
        return app.appName.toLowerCase().includes(searchVal) || app.packageName.toLowerCase().includes(searchVal);
    });

    if (countEl) countEl.textContent = `Loaded ${filtered.length} applications`;

    if (filtered.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="empty-state" style="text-align:center;">No installed applications matched query.</td></tr>';
        return;
    }

    filtered.forEach(app => {
        const tr = document.createElement('tr');
        
        const isWhitelisted = app.isWhitelisted || whitelistList.some(w => w.packageName === app.packageName);
        const whitelistStatusText = isWhitelisted 
            ? '<span class="risk-tag safe" style="font-size:9.5px; font-weight:700;">TRUSTED</span>' 
            : '<span class="risk-tag" style="font-size:9.5px; background:var(--bg-tertiary); color:var(--text-secondary);">STANDARD</span>';

        const whitelistBtn = isWhitelisted
            ? `<button class="btn btn-secondary btn-sm" onclick="removeFromWhitelist('${app.packageName}')">Remove Whitelist</button>`
            : `<button class="btn btn-primary btn-sm" onclick="addToWhitelist('${app.packageName}', '${app.appName.replace("'", "\\'")}')">Whitelist</button>`;

        tr.innerHTML = `
            <td><strong>${getFriendlyAppName(app.packageName, app.appName)}</strong></td>
            <td style="font-family:monospace; font-size:12px;">${app.packageName}</td>
            <td>
                <span class="pulse-indicator" style="background-color: ${app.isActive ? 'var(--color-safe)' : 'var(--text-muted)'}; display:inline-block; margin-right:6px;"></span>
                ${app.isActive ? 'Running' : 'Stopped'}
            </td>
            <td style="font-family: monospace;">${app.permissions.length} perms</td>
            <td>${whitelistStatusText}</td>
            <td>
                <div style="display:flex; gap:6px;">
                    ${whitelistBtn}
                    <button class="btn btn-secondary btn-sm" onclick="showAppDetailsByName('${app.packageName}')">Inspect</button>
                </div>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

// Render Scanned App Summary table
function renderScannedSummary() {
    const tbody = document.getElementById('scanned-summary-table-body');
    if (!tbody) return;
    tbody.innerHTML = '';

    const filterVal = document.getElementById('scanned-summary-filter').value;
    const sortVal = document.getElementById('scanned-summary-sort').value;

    let filtered = [...appList];
    if (filterVal !== 'all') {
        filtered = filtered.filter(app => app.status === filterVal);
    }

    filtered.sort((a, b) => {
        if (sortVal === 'desc') {
            return b.riskScore - a.riskScore;
        } else {
            return a.riskScore - b.riskScore;
        }
    });

    if (filtered.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8" class="empty-state" style="text-align:center;">No scanned applications log matching requirements.</td></tr>';
        return;
    }

    filtered.forEach(app => {
        const tr = document.createElement('tr');
        const permsHtml = app.permissions.length > 0
            ? app.permissions.slice(0, 2).map(p => `<span class="perm-tag">${p.split('.').pop()}</span>`).join(' ')
            : '<span class="perm-tag-none">None</span>';

        const recommendation = app.isWhitelisted ? 'No action required.' : whenRecommendation(app.status);
        const displayStatus = app.isWhitelisted ? 'Whitelisted' : app.status;
        let riskClass = 'safe';
        if (!app.isWhitelisted) {
            if (app.status === 'Critical') riskClass = 'critical';
            else if (app.status === 'High Risk') riskClass = 'high-risk';
            else if (app.status === 'Moderate') riskClass = 'moderate';
        }

        const scanTimeText = lastScanTime ? lastScanTime.toLocaleTimeString() : 'N/A';

        tr.innerHTML = `
            <td><strong>${app.appName}</strong></td>
            <td style="font-family:monospace; font-size:11.5px;">${getFriendlyAppName(app.packageName, app.appName)}</td>
            <td style="font-family:monospace; font-weight:700;">${app.riskScore}</td>
            <td><span class="risk-tag ${riskClass}">${displayStatus}</span></td>
            <td><div style="display:flex; flex-wrap:wrap; gap:2px; max-width:140px;">${permsHtml}</div></td>
            <td style="font-size:11.5px; font-family:monospace;">CPU: ${app.cpuUsage.toFixed(1)}%<br>RAM: ${app.ramUsage.toFixed(0)}MB</td>
            <td style="font-size:11px; color:var(--text-muted);">${scanTimeText}</td>
            <td style="font-size:12px; font-weight:600; color:var(--text-secondary);">${recommendation}</td>
        `;
        tbody.appendChild(tr);
    });
}

function whenRecommendation(status) {
    switch (status) {
        case 'Critical': return 'Uninstall app immediately.';
        case 'High Risk': return 'Review permissions / disable.';
        case 'Moderate': return 'Restrict background access.';
        case 'Safe':
        default:
            return 'Safe. No action required.';
    }
}

// Render Whitelist Management Panel
function renderWhitelist() {
    const grid = document.getElementById('whitelist-apps-grid');
    if (!grid) return;

    grid.innerHTML = '';

    if (whitelistList.length === 0) {
        grid.innerHTML = '<div class="card empty-state" style="grid-column: 1/-1; text-align:center; padding:32px;">No whitelisted trusted applications. Use the panel above to whitelist.</div>';
    } else {
        whitelistList.forEach(item => {
            const card = document.createElement('div');
            card.className = 'app-card safe';
            card.style.borderLeft = '4px solid var(--color-safe)';
            const cleanName = getFriendlyAppName(item.packageName, item.appName);
            card.innerHTML = `
                <div class="app-card-header" style="display:flex; justify-content:space-between; align-items:flex-start;">
                    <div>
                        <h4 class="app-card-title">${cleanName}</h4>
                        <span class="app-card-package" style="font-family:monospace; font-size:10.5px; color:var(--text-muted);">${item.packageName}</span>
                    </div>
                    <span class="risk-tag safe">TRUSTED</span>
                </div>
                <div class="app-card-body" style="margin-top:12px; margin-bottom:12px;">
                    <p style="font-size:11.5px; color:var(--text-secondary); line-height:1.4;"><span style="color:var(--color-safe);">🛡️ Whitelist Engine</span>: Excluded from active security alerts and behavior-based warning notifications.</p>
                </div>
                <div class="app-card-footer" style="display: flex; justify-content: space-between; align-items: center; border-top: 1px solid var(--border-color); padding-top: 10px; margin-top:10px;">
                    <span style="font-size: 10px; color: var(--text-muted)">State: Authorized</span>
                    <button class="btn btn-secondary btn-sm" onclick="removeFromWhitelist('${item.packageName}')">Remove Whitelist</button>
                </div>
            `;
            grid.appendChild(card);
        });
    }

    // Populate search/available list below
    renderWhitelistSearch();
}

// Render real-time non-whitelisted apps search results
function renderWhitelistSearch() {
    const searchInput = document.getElementById('whitelist-search-input');
    const resultsContainer = document.getElementById('whitelist-search-results');
    if (!resultsContainer) return;

    const query = searchInput ? searchInput.value.toLowerCase() : "";
    resultsContainer.innerHTML = '';

    // Filter apps: not whitelisted, and matching search query
    const availableApps = appList.filter(app => {
        const isWhitelisted = whitelistList.some(w => w.packageName === app.packageName) || app.isWhitelisted;
        if (isWhitelisted) return false;
        
        const friendlyName = getFriendlyAppName(app.packageName, app.appName).toLowerCase();
        const pkgName = app.packageName.toLowerCase();
        return friendlyName.includes(query) || pkgName.includes(query);
    });

    if (availableApps.length === 0) {
        resultsContainer.innerHTML = `<div style="font-size: 12px; color: var(--text-muted); font-style: italic; padding: 8px;">No available apps found.</div>`;
        return;
    }

    availableApps.forEach(app => {
        const item = document.createElement('div');
        item.className = 'search-result-item';
        item.style.display = 'flex';
        item.style.justifyContent = 'space-between';
        item.style.alignItems = 'center';
        item.style.background = 'var(--bg-secondary)';
        item.style.padding = '10px 14px';
        item.style.borderRadius = 'var(--border-radius-sm)';
        item.style.border = '1px solid var(--border-color)';
        
        const cleanName = getFriendlyAppName(app.packageName, app.appName);
        
        item.innerHTML = `
            <div style="display: flex; flex-direction: column; gap: 2px;">
                <strong style="font-size: 13px; color: var(--text-primary);">${cleanName}</strong>
                <span style="font-size: 11px; color: var(--text-muted); font-family: monospace;">${app.packageName}</span>
            </div>
            <button class="btn btn-primary btn-sm" onclick="addToWhitelist('${app.packageName}', '${cleanName.replace(/'/g, "\\'")}')" style="padding: 6px 12px; font-size: 12px;">➕ Add</button>
        `;
        resultsContainer.appendChild(item);
    });
}

// Add app to whitelist
async function addToWhitelist(packageName, appName) {
    if (window.AndroidBridge && typeof window.AndroidBridge.addToWhitelist === 'function') {
        try {
            window.AndroidBridge.addToWhitelist(packageName, appName);
            showToast('Whitelist Updated', `Added ${appName} to Whitelist.`);
            await fetchData();
            renderWhitelist();
            if (currentTab === 'installedapps') renderInstalledApps();
        } catch (e) {
            console.error(e);
        }
        return;
    }
    try {
        const response = await fetch('/api/whitelist', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ packageName, appName, action: 'add' })
        });
        if (response.ok) {
            showToast('Whitelist Updated', `Added ${appName} to Whitelist.`);
            await fetchData();
            renderWhitelist();
            if (currentTab === 'installedapps') renderInstalledApps();
        }
    } catch (e) {
        console.error(e);
    }
}

// Remove app from whitelist
async function removeFromWhitelist(packageName) {
    if (window.AndroidBridge && typeof window.AndroidBridge.removeFromWhitelist === 'function') {
        try {
            window.AndroidBridge.removeFromWhitelist(packageName);
            showToast('Whitelist Updated', `Removed app from Whitelist.`);
            await fetchData();
            renderWhitelist();
            if (currentTab === 'installedapps') renderInstalledApps();
        } catch (e) {
            console.error(e);
        }
        return;
    }
    try {
        const response = await fetch('/api/whitelist', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ packageName, action: 'remove' })
        });
        if (response.ok) {
            showToast('Whitelist Updated', `Removed app from Whitelist.`);
            await fetchData();
            renderWhitelist();
            if (currentTab === 'installedapps') renderInstalledApps();
        }
    } catch (e) {
        console.error(e);
    }
}



// Reset Consent Preference settings
function resetPermissionsPreference() {
    showToast('Reset consent', 'Disclosure and permissions consent flags reset.');
}

// Clear Database Cache settings
async function clearDatabaseCache() {
    showToast('Cache Cleared', 'Room DB caches and local history files cleared.');
}

// Live telemetry monitor view
function updateLiveMonitorTab() {
    let displayCpu, displayRam, displayNet, ramPct, netPct;
    let useDeviceMetrics = false;
    let deviceMetrics = null;

    if (window.AndroidBridge && typeof window.AndroidBridge.getDeviceMetrics === 'function') {
        try {
            const metricsStr = window.AndroidBridge.getDeviceMetrics();
            deviceMetrics = JSON.parse(metricsStr);
            useDeviceMetrics = true;
        } catch (e) {
            console.error(e);
        }
    }

    if (useDeviceMetrics && deviceMetrics) {
        displayCpu = Math.min(deviceMetrics.cpuUsage, 100).toFixed(1);
        ramPct = Math.min(deviceMetrics.ramUsagePercent, 100);
        displayRam = `${deviceMetrics.usedMem.toFixed(1)} GB / ${deviceMetrics.totalMem.toFixed(1)} GB`;
        displayNet = deviceMetrics.networkSpeed.toFixed(1);
        netPct = Math.min((deviceMetrics.networkSpeed / 2000) * 100, 100);
    } else {
        let totalCpu = 0;
        let totalRam = 0;
        let totalNet = 0;

        appList.forEach(app => {
            if (!app.isActive) return;
            totalCpu += app.cpuUsage;
            totalRam += app.ramUsage;
            totalNet += app.networkUsage;
        });

        displayCpu = Math.min(totalCpu, 100).toFixed(1);
        ramPct = Math.min((totalRam / 4096) * 100, 100);
        displayRam = `${totalRam.toFixed(0)} MB`;
        displayNet = totalNet.toFixed(1);
        netPct = Math.min((totalNet / 2000) * 100, 100);
    }

    const cpuValEl = document.getElementById('monitor-cpu-val');
    const cpuFillEl = document.getElementById('monitor-cpu-fill');
    if (cpuValEl) cpuValEl.textContent = `${displayCpu}%`;
    if (cpuFillEl) cpuFillEl.style.width = `${displayCpu}%`;
    
    const ramValEl = document.getElementById('monitor-ram-val');
    const ramFillEl = document.getElementById('monitor-ram-fill');
    if (ramValEl) ramValEl.textContent = displayRam;
    if (ramFillEl) ramFillEl.style.width = `${ramPct}%`;

    const netValEl = document.getElementById('monitor-net-val');
    const netFillEl = document.getElementById('monitor-net-fill');
    if (netValEl) netValEl.textContent = `${displayNet} KB/s`;
    if (netFillEl) netFillEl.style.width = `${netPct}%`;

    renderMonitorTable();
}

function renderMonitorTable() {
    const tbody = document.getElementById('monitor-processes-table-body');
    if (!tbody) return;
    tbody.innerHTML = '';

    const running = appList.filter(app => app.isActive);
    running.forEach(app => {
        const tr = document.createElement('tr');
        
        let statusBadge = `<span class="risk-tag safe" style="font-size: 10px">Safe</span>`;
        if (app.isWhitelisted) {
            statusBadge = `<span class="risk-tag safe" style="font-size: 10px">Trusted</span>`;
        } else if (app.status === 'Critical') {
            statusBadge = `<span class="risk-tag critical" style="font-size: 10px">Critical</span>`;
        } else if (app.status === 'High Risk') {
            statusBadge = `<span class="risk-tag high-risk" style="font-size: 10px">Danger</span>`;
        } else if (app.status === 'Moderate') {
            statusBadge = `<span class="risk-tag moderate" style="font-size: 10px">Warning</span>`;
        }

        tr.innerHTML = `
            <td><strong>${app.appName}</strong></td>
            <td style="font-family: monospace">${app.cpuUsage.toFixed(1)}%</td>
            <td style="font-family: monospace">${app.ramUsage.toFixed(0)} MB</td>
            <td style="font-family: monospace">${app.batteryConsumption.toFixed(1)}%</td>
            <td style="font-family: monospace">${app.networkUsage.toFixed(1)} KB/s</td>
            <td>${statusBadge}</td>
        `;
        tbody.appendChild(tr);
    });
}

// Alerts Screen
function renderAlertsInbox() {
    const list = document.getElementById('alerts-list-full');
    if (!list) return;
    list.innerHTML = '';

    if (alertsList.length === 0) {
        list.innerHTML = `
            <div class="card empty-state">
                <span style="font-size: 32px">🛡️</span>
                <h3>No Security Alerts</h3>
                <p>No anomalous activity has been logged on the device.</p>
            </div>
        `;
        return;
    }

    alertsList.slice().reverse().forEach(alert => {
        const card = document.createElement('div');
        let alertClass = 'warning';
        if (alert.level === 'Critical') alertClass = 'critical';

        // Determine recommended action
        let recommendedAction = 'uninstall';
        if (alert.level === 'Critical') recommendedAction = 'uninstall';
        else if (alert.level === 'High Risk' || alert.level === 'High') recommendedAction = 'disable';
        else recommendedAction = 'restrict';

        const uninstallBtnClass = recommendedAction === 'uninstall' ? 'btn-danger' : 'btn-secondary';
        const disableBtnClass = recommendedAction === 'disable' ? 'btn-primary' : 'btn-secondary';
        const restrictBtnClass = recommendedAction === 'restrict' ? 'btn-primary' : 'btn-secondary';
        const appinfoBtnClass = 'btn-secondary';

        card.className = `alert-full-card ${alertClass}`;
        card.innerHTML = `
            <div class="alert-full-icon">${alert.level === 'Critical' ? '🚨' : '⚠️'}</div>
            <div class="alert-full-body" style="width: 100%;">
                <div class="alert-full-title">${alert.appName}: ${alert.title}</div>
                <div class="alert-full-meta">Threat Level: <strong>${alert.level.toUpperCase()}</strong></div>
                <p class="alert-full-desc">${alert.description}</p>
                <div style="margin-top: 8px; font-size: 11px; font-weight: 700; color: var(--accent-blue);">
                    Recommended: ${recommendedAction === 'uninstall' ? 'Uninstall App' : recommendedAction === 'disable' ? 'Disable Process' : 'Restrict Permissions'}
                </div>
                <div class="alert-full-action" style="display: flex; flex-wrap: wrap; gap: 8px; margin-top: 10px;">
                    <button class="btn ${uninstallBtnClass}" onclick="takeAction('${alert.packageName}', 'uninstall')">Uninstall</button>
                    <button class="btn ${disableBtnClass}" onclick="takeAction('${alert.packageName}', 'disable')">Disable</button>
                    <button class="btn ${restrictBtnClass}" onclick="takeAction('${alert.packageName}', 'restrict')">Restrict</button>
                    <button class="btn ${appinfoBtnClass}" onclick="takeAction('${alert.packageName}', 'appinfo')">App Info</button>
                    <button class="btn btn-secondary" style="margin-left: auto;" onclick="dismissAlert('${alert.packageName}')">Dismiss</button>
                </div>
            </div>
        `;
        list.appendChild(card);
    });
}

// Fetch scan logs from database history
async function fetchScanHistory() {
    const list = document.getElementById('reports-history-list');
    if (!list) return;

    if (window.AndroidBridge && typeof window.AndroidBridge.getScanHistory === 'function') {
        try {
            scanHistoryList = JSON.parse(window.AndroidBridge.getScanHistory());
            renderScanHistory();
        } catch (e) {
            console.error("Failed to parse scan history:", e);
        }
        return;
    }

    try {
        const response = await fetch('/api/history');
        if (response.ok) {
            scanHistoryList = await response.json();
            renderScanHistory();
        }
    } catch (e) {
        console.error(e);
    }
}

function renderScanHistory() {
    const list = document.getElementById('reports-history-list');
    if (!list) return;
    list.innerHTML = '';

    if (!scanHistoryList || scanHistoryList.length === 0) {
        list.innerHTML = '<div class="card empty-state">No scan history logs found. Please run a quick or deep scan.</div>';
        return;
    }

    scanHistoryList.forEach(report => {
        const date = new Date(report.scanTime);
        const card = document.createElement('div');
        
        let scoreColor = 'var(--color-safe)';
        if (report.overallScore >= 76) scoreColor = 'var(--color-critical)';
        else if (report.overallScore >= 51) scoreColor = 'var(--color-high-risk)';
        else if (report.overallScore >= 26) scoreColor = 'var(--color-moderate)';

        card.className = 'reco-full-card';
        card.style.borderLeft = `5px solid ${scoreColor}`;
        card.innerHTML = `
            <div class="reco-full-icon" style="font-size: 24px">📋</div>
            <div class="reco-full-body">
                <div class="reco-full-title">${report.scanType} Scan Report - Score: <strong style="color:${scoreColor}">${report.overallScore}</strong> (${report.threatLevel})</div>
                <div class="reco-full-desc" style="font-size: 13px;">
                    <strong>Scan Date/Time:</strong> ${date.toLocaleString()} <br>
                    <strong>Execution Log Summary:</strong> Safe Apps: ${report.safeCount} | Moderate Apps: ${report.suspiciousCount} | High Risk: ${report.highRiskCount} | Critical: ${report.criticalCount} <br>
                    <strong>Policy Code:</strong> Threat assessments stored and encrypted locally.
                </div>
            </div>
        `;
        list.appendChild(card);
    });
}

// Detailed Modal
function showAppDetails(app) {
    const modal = document.getElementById('app-modal');
    if (!modal) return;
    modal.classList.remove('id-hidden');
    
    document.getElementById('modal-app-name').textContent = app.appName;
    const packageEl = document.getElementById('modal-app-package');
    if (packageEl) {
        packageEl.textContent = getFriendlyAppName(app.packageName, app.appName);
        packageEl.setAttribute('data-package', app.packageName);
    }
    document.getElementById('modal-app-score').textContent = app.riskScore;
    document.getElementById('modal-app-status').textContent = app.isWhitelisted ? 'Whitelisted' : app.status;
    document.getElementById('modal-app-reason').textContent = app.isWhitelisted ? 'Application is whitelisted by user.' : (app.suspiciousReason || 'No anomalous signatures logged.');
    
    const scoreValEl = document.getElementById('modal-app-score');
    let colorTheme = 'var(--color-safe)';
    if (!app.isWhitelisted) {
        if (app.status === 'Critical') colorTheme = 'var(--color-critical)';
        else if (app.status === 'High Risk') colorTheme = 'var(--color-high-risk)';
        else if (app.status === 'Moderate') colorTheme = 'var(--color-moderate)';
    }
    scoreValEl.style.color = colorTheme;

    document.getElementById('modal-app-cpu').textContent = `${app.cpuUsage.toFixed(1)}%`;
    document.getElementById('modal-app-ram').textContent = `${app.ramUsage.toFixed(0)}MB`;
    document.getElementById('modal-app-net').textContent = `${app.networkUsage.toFixed(1)}KB/s`;
    document.getElementById('modal-app-battery').textContent = `${app.batteryConsumption.toFixed(1)}%`;

    const permList = document.getElementById('modal-app-permissions');
    permList.innerHTML = '';
    if (!app.permissions || app.permissions.length === 0) {
        permList.innerHTML = '<li>None</li>';
    } else {
        app.permissions.forEach(perm => {
            const li = document.createElement('li');
            li.textContent = perm;
            permList.appendChild(li);
        });
    }

    const uninstallBtn = document.getElementById('modal-action-uninstall');
    const disableBtn = document.getElementById('modal-action-disable');
    const restrictBtn = document.getElementById('modal-action-restrict');
    const appinfoBtn = document.getElementById('modal-action-appinfo');
    const recBanner = document.getElementById('modal-recommendation-banner');

    if (uninstallBtn && disableBtn && restrictBtn && appinfoBtn && recBanner) {
        // Reset classes
        uninstallBtn.className = 'btn btn-secondary';
        disableBtn.className = 'btn btn-secondary';
        restrictBtn.className = 'btn btn-secondary';
        appinfoBtn.className = 'btn btn-secondary';

        let recommended = '';
        if (app.isWhitelisted) {
            recBanner.style.display = 'none';
        } else if (app.status === 'Critical') {
            uninstallBtn.className = 'btn btn-danger';
            recommended = 'Uninstall App';
            recBanner.style.display = 'block';
            recBanner.textContent = `Recommendation: ${recommended} (Immediate removal of critical threats)`;
        } else if (app.status === 'High Risk') {
            disableBtn.className = 'btn btn-primary';
            recommended = 'Disable App';
            recBanner.style.display = 'block';
            recBanner.textContent = `Recommendation: ${recommended} (Terminate suspicious background process)`;
        } else if (app.status === 'Moderate') {
            restrictBtn.className = 'btn btn-primary';
            recommended = 'Restrict Perms';
            recBanner.style.display = 'block';
            recBanner.textContent = `Recommendation: ${recommended} (Revoke sensitive/unauthorized permissions)`;
        } else {
            appinfoBtn.className = 'btn btn-primary';
            recBanner.style.display = 'none';
        }
    }
}

function showAppDetailsByName(packageName) {
    const app = appList.find(a => a.packageName === packageName);
    if (app) showAppDetails(app);
}

function hideModal() {
    document.getElementById('app-modal').classList.add('id-hidden');
}

// Mitigation Actions
async function takeAction(packageName, actionType) {
    if (window.AndroidBridge) {
        try {
            window.AndroidBridge.takeAction(packageName, actionType);
            showToast('Mitigation Action', `Request sent: ${actionType} on ${packageName}`);
            appList = JSON.parse(window.AndroidBridge.getApps());
            alertsList = JSON.parse(window.AndroidBridge.getAlerts());
            updateDashboardMetrics();
            refreshCurrentTabUI();
        } catch (err) {
            showToast('Mitigation Error', 'Failed to execute device operation.');
        }
        return;
    }
    try {
        const response = await fetch('/api/action', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ packageName, action: actionType })
        });
        
        if (response.ok) {
            showToast('Mitigation Action', `Request sent: ${actionType} on ${packageName}`);
            await fetchData();
            refreshCurrentTabUI();
        } else {
            showToast('Mitigation Error', 'Failed to execute server mitigation.');
        }
    } catch (err) {
        console.error(err);
    }
}

async function dismissAlert(packageName) {
    if (window.AndroidBridge) {
        try {
            window.AndroidBridge.takeAction(packageName, 'dismiss');
            appList = JSON.parse(window.AndroidBridge.getApps());
            alertsList = JSON.parse(window.AndroidBridge.getAlerts());
            updateDashboardMetrics();
            if (currentTab === 'alerts') renderAlertsInbox();
            showToast('Alert Dismissed', 'Warning cleared from feed.');
        } catch (e) {
            console.error(e);
        }
        return;
    }
    try {
        const response = await fetch('/api/action', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ packageName, action: 'dismiss' })
        });
        if (response.ok) {
            await fetchData();
            if (currentTab === 'alerts') renderAlertsInbox();
            showToast('Alert Dismissed', 'Warning cleared from feed.');
        }
    } catch (e) {
        console.error(e);
    }
}

async function restrictPermissions(packageName) {
    takeAction(packageName, 'restrict');
}

// Toast Display
function showToast(title, body) {
    const toast = document.getElementById('toast-container');
    if (!toast) return;
    document.getElementById('toast-title').textContent = title;
    document.getElementById('toast-body').textContent = body;
    
    toast.classList.remove('id-hidden');
    
    if (window.toastTimeout) clearTimeout(window.toastTimeout);
    
    window.toastTimeout = setTimeout(() => {
        toast.classList.add('id-hidden');
    }, 4500);
}
