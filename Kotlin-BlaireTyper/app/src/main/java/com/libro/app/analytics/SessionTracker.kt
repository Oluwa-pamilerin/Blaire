package com.libro.app.analytics

import android.app.Activity
import android.content.Context
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.WindowManager
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.gson.Gson
import com.libro.app.config.ConfigManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Session tracking service that provides LogRocket-like functionality for Android
 * This service tracks user interactions, screen views, and session data
 */
@Singleton
class SessionTracker @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseAnalytics: FirebaseAnalytics,
    private val crashlytics: FirebaseCrashlytics,
    private val configManager: ConfigManager
) {
    
    companion object {
        private const val TAG = "SessionTracker"
    }
    
    private val gson = Gson()
    private val events = mutableListOf<SessionEvent>()
    private var currentSessionId: String? = null
    private var sessionStartTime: Long = 0
    private var lastActivityTime: Long = 0
    private var currentScreenName: String? = null
    private var userId: String? = null
    
    // Coroutine scope for background operations
    private val sessionScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    /**
     * Initialize a new session
     * Call this when the app starts or when a new session begins
     */
    fun startSession(activity: Activity) {
        // Check if analytics is enabled
        if (!configManager.isAnalyticsEnabled()) {
            Log.d(TAG, "Analytics is disabled, skipping session start")
            return
        }
        
        currentSessionId = generateSessionId()
        sessionStartTime = System.currentTimeMillis()
        lastActivityTime = sessionStartTime
        currentScreenName = activity.javaClass.simpleName
        events.clear()
        
        // Log session start to Firebase Analytics
        firebaseAnalytics.logEvent("session_start", null)
        
        // Set user properties if available
        userId?.let { 
            firebaseAnalytics.setUserId(it)
            crashlytics.setUserId(it)
        }
        
        // Track screen view
        trackScreenView(activity.javaClass.simpleName)
        
        Log.d(TAG, "Session started: $currentSessionId")
    }
    
    /**
     * End the current session
     * Call this when the app goes to background or user logs out
     */
    fun endSession() {
        currentSessionId?.let { sessionId ->
            val sessionDuration = System.currentTimeMillis() - sessionStartTime
            
            // Log session end to Firebase Analytics
            val bundle = android.os.Bundle().apply {
                putString("session_id", sessionId)
                putLong("duration_ms", sessionDuration)
                putInt("event_count", events.size)
            }
            firebaseAnalytics.logEvent("session_end", bundle)
            
            // Create session summary for potential future analysis
            val session = createSessionSummary(sessionId, sessionDuration)
            logSessionToCrashlytics(session)
            
            Log.d(TAG, "Session ended: $sessionId, Duration: ${sessionDuration}ms, Events: ${events.size}")
        }
        
        // Reset session data
        currentSessionId = null
        events.clear()
    }
    
    /**
     * Track a screen view event
     * Call this when user navigates to a new screen
     */
    fun trackScreenView(screenName: String) {
        // Check privacy settings - exclude sensitive screens
        if (PrivacyConfig.shouldExcludeScreen(screenName)) {
            Log.d(TAG, "Screen view excluded for privacy: $screenName")
            return
        }
        
        currentScreenName = screenName
        lastActivityTime = System.currentTimeMillis()
        
        // Log to Firebase Analytics using a Bundle to avoid KTX lambda incompatibility
        val screenBundle = android.os.Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenName)
        }
        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, screenBundle)
        
        // Add to session events
        addEvent(SessionEvent(
            eventType = "screen_view",
            timestamp = System.currentTimeMillis(),
            screenName = screenName,
            sessionId = currentSessionId ?: "unknown"
        ))
        
        Log.d(TAG, "Screen view tracked: $screenName")
    }
    
    /**
     * Track a user interaction event (button click, tap, etc.)
     */
    fun trackUserInteraction(
        eventType: String,
        elementId: String? = null,
        elementType: String? = null,
        coordinates: Coordinates? = null,
        metadata: Map<String, Any>? = null
    ) {
        // Check privacy settings - exclude sensitive events
        if (PrivacyConfig.shouldExcludeEvent(eventType)) {
            Log.d(TAG, "Event excluded for privacy: $eventType")
            return
        }
        
        lastActivityTime = System.currentTimeMillis()
        
        // Sanitize sensitive data
        val sanitizedElementId = PrivacyConfig.sanitizeElementId(elementId)
        val sanitizedMetadata = PrivacyConfig.maskSensitiveData(metadata)
        
        // Log to Firebase Analytics
        val interactionBundle = android.os.Bundle().apply {
            putString("event_type", eventType)
            sanitizedElementId?.let { putString("element_id", it) }
            elementType?.let { putString("element_type", it) }
            coordinates?.let {
                putDouble("x_coordinate", it.x.toDouble())
                putDouble("y_coordinate", it.y.toDouble())
            }
        }
        firebaseAnalytics.logEvent("user_interaction", interactionBundle)
        
        // Add to session events
        addEvent(SessionEvent(
            eventType = eventType,
            timestamp = System.currentTimeMillis(),
            screenName = currentScreenName ?: "unknown",
            elementId = sanitizedElementId,
            elementType = elementType,
            coordinates = coordinates,
            metadata = sanitizedMetadata,
            sessionId = currentSessionId ?: "unknown"
        ))
        
        Log.d(TAG, "User interaction tracked: $eventType on $sanitizedElementId")
    }
    
    /**
     * Track a custom event with additional parameters
     */
    fun trackCustomEvent(eventName: String, parameters: Map<String, Any>? = null) {
        lastActivityTime = System.currentTimeMillis()
        
        // Log to Firebase Analytics
        val paramBundle = android.os.Bundle()
        parameters?.forEach { (key, value) ->
            when (value) {
                is String -> paramBundle.putString(key, value)
                is Long -> paramBundle.putLong(key, value)
                is Int -> paramBundle.putLong(key, value.toLong())
                is Double -> paramBundle.putDouble(key, value)
                is Float -> paramBundle.putDouble(key, value.toDouble())
                is Boolean -> paramBundle.putBoolean(key, value)
            }
        }
        firebaseAnalytics.logEvent(eventName, paramBundle)
        
        // Add to session events
        addEvent(SessionEvent(
            eventType = eventName,
            timestamp = System.currentTimeMillis(),
            screenName = currentScreenName ?: "unknown",
            metadata = parameters,
            sessionId = currentSessionId ?: "unknown"
        ))
        
        Log.d(TAG, "Custom event tracked: $eventName")
    }
    
    /**
     * Set user identifier for session tracking
     */
    fun setUserId(userId: String) {
        this.userId = userId
        firebaseAnalytics.setUserId(userId)
        crashlytics.setUserId(userId)
        
        // Add user identification event
        addEvent(SessionEvent(
            eventType = "user_identified",
            timestamp = System.currentTimeMillis(),
            screenName = currentScreenName ?: "unknown",
            metadata = mapOf("user_id" to userId),
            sessionId = currentSessionId ?: "unknown"
        ))
        
        Log.d(TAG, "User ID set: $userId")
    }
    
    /**
     * Track an error or exception
     */
    fun trackError(error: Throwable, context: String? = null) {
        // Log to Crashlytics
        crashlytics.recordException(error)
        
        // Add to session events
        addEvent(SessionEvent(
            eventType = "error",
            timestamp = System.currentTimeMillis(),
            screenName = currentScreenName ?: "unknown",
            metadata = mapOf(
                "error_message" to (error.message ?: "Unknown error"),
                "error_type" to error.javaClass.simpleName,
                "context" to (context ?: "unknown")
            ),
            sessionId = currentSessionId ?: "unknown"
        ))
        
        Log.e(TAG, "Error tracked: ${error.message}", error)
    }
    
    /**
     * Check if session has timed out
     */
    fun isSessionActive(): Boolean {
        val sessionTimeoutMs = configManager.getSessionTimeoutMinutes() * 60 * 1000L
        return currentSessionId != null && 
               (System.currentTimeMillis() - lastActivityTime) < sessionTimeoutMs
    }
    
    /**
     * Get current session information
     */
    fun getCurrentSessionInfo(): Map<String, Any> {
        return mapOf(
            "session_id" to (currentSessionId ?: "none"),
            "start_time" to sessionStartTime,
            "duration_ms" to (System.currentTimeMillis() - sessionStartTime),
            "event_count" to events.size,
            "current_screen" to (currentScreenName ?: "unknown"),
            "user_id" to (userId ?: "anonymous")
        )
    }
    
    // Private helper methods
    
    private fun addEvent(event: SessionEvent) {
        val maxEvents = configManager.getMaxEventsPerSession()
        if (events.size >= maxEvents) {
            // Remove oldest events to prevent memory issues
            events.removeAt(0)
        }
        events.add(event)
    }
    
    private fun generateSessionId(): String {
        return "session_${System.currentTimeMillis()}_${UUID.randomUUID().toString().substring(0, 8)}"
    }
    
    private fun createSessionSummary(sessionId: String, duration: Long): UserSession {
        val deviceInfo = DeviceInfo(
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL,
            androidVersion = Build.VERSION.RELEASE,
            screenResolution = getScreenResolution(),
            orientation = getScreenOrientation()
        )
        
        return UserSession(
            sessionId = sessionId,
            userId = userId,
            startTime = sessionStartTime,
            endTime = System.currentTimeMillis(),
            events = events.toList(),
            deviceInfo = deviceInfo,
            appVersion = getAppVersion()
        )
    }
    
    private fun logSessionToCrashlytics(session: UserSession) {
        // Log session summary to Crashlytics for debugging
        crashlytics.setCustomKey("session_id", session.sessionId)
        crashlytics.setCustomKey("session_duration", session.endTime!! - session.startTime)
        crashlytics.setCustomKey("event_count", session.events.size)
        crashlytics.setCustomKey("app_version", session.appVersion)
    }
    
    private fun getScreenResolution(): String {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val display = windowManager.defaultDisplay
        val size = android.graphics.Point()
        display.getSize(size)
        return "${size.x}x${size.y}"
    }
    
    private fun getScreenOrientation(): String {
        return when (context.resources.configuration.orientation) {
            android.content.res.Configuration.ORIENTATION_PORTRAIT -> "portrait"
            android.content.res.Configuration.ORIENTATION_LANDSCAPE -> "landscape"
            else -> "unknown"
        }
    }
    
    private fun getAppVersion(): String {
        return try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            packageInfo.versionName ?: "unknown"
        } catch (e: Exception) {
            "unknown"
        }
    }
}
