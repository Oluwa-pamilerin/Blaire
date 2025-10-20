package com.libro.app.config

import android.content.Context
import android.util.Log
import java.io.IOException
import java.util.*

/**
 * Configuration manager for reading environment variables and secrets
 * This class provides secure access to configuration data stored in assets/config.properties
 */
class ConfigManager(private val context: Context) {
    
    companion object {
        private const val TAG = "ConfigManager"
        private const val CONFIG_FILE = "config.properties"
    }
    
    private val properties = Properties()
    private var isLoaded = false
    
    init {
        loadConfig()
    }
    
    /**
     * Load configuration from assets/config.properties
     */
    private fun loadConfig() {
        try {
            context.assets.open(CONFIG_FILE).use { inputStream ->
                properties.load(inputStream)
                isLoaded = true
                Log.d(TAG, "Configuration loaded successfully")
            }
        } catch (e: IOException) {
            Log.e(TAG, "Failed to load configuration file", e)
            // Use default values if config file is not found
            loadDefaultConfig()
        }
    }
    
    /**
     * Load default configuration values
     */
    private fun loadDefaultConfig() {
        // Firebase Configuration
        properties.setProperty("firebase.project.id", "default-project-id")
        properties.setProperty("firebase.api.key", "default-api-key")
        properties.setProperty("firebase.app.id", "default-app-id")
        properties.setProperty("firebase.storage.bucket", "default-bucket")
        
        // Analytics Configuration
        properties.setProperty("analytics.enabled", "true")
        properties.setProperty("analytics.debug.mode", "false")
        properties.setProperty("analytics.session.timeout.minutes", "30")
        properties.setProperty("analytics.max.events.per.session", "1000")
        
        // Privacy Settings
        properties.setProperty("privacy.mask.sensitive.data", "true")
        properties.setProperty("privacy.exclude.login.screens", "true")
        properties.setProperty("privacy.data.retention.days", "30")
        properties.setProperty("privacy.anonymize.data", "true")
        
        // Development Settings
        properties.setProperty("debug.analytics.logs", "true")
        properties.setProperty("development.mode", "false")
        
        // Feature Flags
        properties.setProperty("feature.session.replay", "true")
        properties.setProperty("feature.error.tracking", "true")
        properties.setProperty("feature.user.identification", "true")
        properties.setProperty("feature.navigation.tracking", "true")
        
        isLoaded = true
        Log.w(TAG, "Using default configuration values")
    }
    
    /**
     * Get a string property value
     */
    fun getString(key: String, defaultValue: String = ""): String {
        return properties.getProperty(key, defaultValue)
    }
    
    /**
     * Get a boolean property value
     */
    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean {
        return properties.getProperty(key, defaultValue.toString()).toBoolean()
    }
    
    /**
     * Get an integer property value
     */
    fun getInt(key: String, defaultValue: Int = 0): Int {
        return try {
            properties.getProperty(key, defaultValue.toString()).toInt()
        } catch (e: NumberFormatException) {
            Log.w(TAG, "Invalid integer value for key: $key, using default: $defaultValue")
            defaultValue
        }
    }
    
    /**
     * Get a long property value
     */
    fun getLong(key: String, defaultValue: Long = 0L): Long {
        return try {
            properties.getProperty(key, defaultValue.toString()).toLong()
        } catch (e: NumberFormatException) {
            Log.w(TAG, "Invalid long value for key: $key, using default: $defaultValue")
            defaultValue
        }
    }
    
    // Firebase Configuration Getters
    
    fun getFirebaseProjectId(): String = getString("firebase.project.id")
    fun getFirebaseApiKey(): String = getString("firebase.api.key")
    fun getFirebaseAppId(): String = getString("firebase.app.id")
    fun getFirebaseStorageBucket(): String = getString("firebase.storage.bucket")
    
    // Analytics Configuration Getters
    
    fun isAnalyticsEnabled(): Boolean = getBoolean("analytics.enabled", true)
    fun isAnalyticsDebugMode(): Boolean = getBoolean("analytics.debug.mode", false)
    fun getSessionTimeoutMinutes(): Int = getInt("analytics.session.timeout.minutes", 30)
    fun getMaxEventsPerSession(): Int = getInt("analytics.max.events.per.session", 1000)
    
    // Privacy Configuration Getters
    
    fun shouldMaskSensitiveData(): Boolean = getBoolean("privacy.mask.sensitive.data", true)
    fun shouldExcludeLoginScreens(): Boolean = getBoolean("privacy.exclude.login.screens", true)
    fun getDataRetentionDays(): Int = getInt("privacy.data.retention.days", 30)
    fun shouldAnonymizeData(): Boolean = getBoolean("privacy.anonymize.data", true)
    
    // Development Configuration Getters
    
    fun isDebugLogsEnabled(): Boolean = getBoolean("debug.analytics.logs", true)
    fun isDevelopmentMode(): Boolean = getBoolean("development.mode", false)
    
    // Feature Flag Getters
    
    fun isSessionReplayEnabled(): Boolean = getBoolean("feature.session.replay", true)
    fun isErrorTrackingEnabled(): Boolean = getBoolean("feature.error.tracking", true)
    fun isUserIdentificationEnabled(): Boolean = getBoolean("feature.user.identification", true)
    fun isNavigationTrackingEnabled(): Boolean = getBoolean("feature.navigation.tracking", true)
    
    // LogRocket Configuration Getters (if using third-party service)
    
    fun getLogRocketAppId(): String = getString("logrocket.app.id")
    fun isLogRocketEnabled(): Boolean = getBoolean("logrocket.enabled", false)
    
    // API Configuration Getters (if using custom backend)
    
    fun getAnalyticsApiBaseUrl(): String = getString("analytics.api.base.url")
    fun getAnalyticsApiKey(): String = getString("analytics.api.key")
    
    /**
     * Check if configuration is properly loaded
     */
    fun isConfigLoaded(): Boolean = isLoaded
    
    /**
     * Get all configuration keys (for debugging)
     */
    fun getAllKeys(): Set<String> = properties.stringPropertyNames()
    
    /**
     * Validate critical configuration values
     */
    fun validateConfig(): Boolean {
        val criticalKeys = listOf(
            "firebase.project.id",
            "firebase.api.key",
            "firebase.app.id"
        )
        
        val missingKeys = criticalKeys.filter { key ->
            getString(key).isEmpty() || getString(key) == "default-$key"
        }
        
        if (missingKeys.isNotEmpty()) {
            Log.w(TAG, "Missing or default configuration values for: $missingKeys")
            return false
        }
        
        return true
    }
}

