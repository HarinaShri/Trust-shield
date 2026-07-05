package com.trust.shield

data class SecurityAlert(
    val appName: String,
    val packageName: String,
    val title: String,
    val description: String,
    val level: String // Critical, Warning, Info
)
