package com.libro.app.analytics

import com.google.gson.annotations.SerializedName

/**
 * Data class representing a user interaction event for session tracking
 * This helps track user behavior similar to LogRocket's session replay functionality
 */
data class SessionEvent(
    @SerializedName("event_type")
    val eventType: String, // e.g., "screen_view", "button_click", "scroll", "gesture"
    
    @SerializedName("timestamp")
    val timestamp: Long, // Unix timestamp in milliseconds
    
    @SerializedName("screen_name")
    val screenName: String, // Current screen/activity name
    
    @SerializedName("element_id")
    val elementId: String? = null, // ID of the UI element interacted with
    
    @SerializedName("element_type")
    val elementType: String? = null, // Type of element (Button, TextField, etc.)
    
    @SerializedName("coordinates")
    val coordinates: Coordinates? = null, // X,Y coordinates of interaction
    
    @SerializedName("metadata")
    val metadata: Map<String, Any>? = null, // Additional event-specific data
    
    @SerializedName("session_id")
    val sessionId: String // Unique session identifier
)

/**
 * Data class for storing coordinate information
 */
data class Coordinates(
    @SerializedName("x")
    val x: Float,
    
    @SerializedName("y")
    val y: Float
)

/**
 * Data class representing a complete user session
 */
data class UserSession(
    @SerializedName("session_id")
    val sessionId: String,
    
    @SerializedName("user_id")
    val userId: String? = null, // Optional user identifier
    
    @SerializedName("start_time")
    val startTime: Long,
    
    @SerializedName("end_time")
    val endTime: Long? = null,
    
    @SerializedName("events")
    val events: List<SessionEvent> = emptyList(),
    
    @SerializedName("device_info")
    val deviceInfo: DeviceInfo,
    
    @SerializedName("app_version")
    val appVersion: String
)

/**
 * Data class for device information
 */
data class DeviceInfo(
    @SerializedName("manufacturer")
    val manufacturer: String,
    
    @SerializedName("model")
    val model: String,
    
    @SerializedName("android_version")
    val androidVersion: String,
    
    @SerializedName("screen_resolution")
    val screenResolution: String,
    
    @SerializedName("orientation")
    val orientation: String
)
