package com.libro.app.analytics

/**
 * Privacy configuration for analytics tracking
 * This class provides LogRocket-like privacy controls for data masking and filtering
 */
object PrivacyConfig {
    
    // Sensitive data patterns that should be masked
    private val sensitivePatterns = listOf(
        "password",
        "pwd",
        "pass",
        "secret",
        "token",
        "key",
        "auth",
        "credential",
        "ssn",
        "social_security",
        "credit_card",
        "card_number",
        "cvv",
        "cvc",
        "pin",
        "email",
        "phone",
        "address",
        "name",
        "first_name",
        "last_name",
        "username"
    )
    
    // Screen names that should not be tracked
    private val excludedScreens = setOf(
        "LoginScreen",
        "RegisterScreen",
        "PasswordResetScreen",
        "PaymentScreen",
        "BillingScreen"
    )
    
    // Event types that should not be tracked
    private val excludedEvents = setOf(
        "password_input",
        "credit_card_input",
        "ssn_input",
        "personal_info_input"
    )
    
    /**
     * Check if a screen should be excluded from tracking
     */
    fun shouldExcludeScreen(screenName: String): Boolean {
        return excludedScreens.contains(screenName)
    }
    
    /**
     * Check if an event should be excluded from tracking
     */
    fun shouldExcludeEvent(eventType: String): Boolean {
        return excludedEvents.contains(eventType)
    }
    
    /**
     * Mask sensitive data in metadata
     */
    fun maskSensitiveData(metadata: Map<String, Any>?): Map<String, Any>? {
        if (metadata == null) return null
        
        return metadata.mapValues { (key, value) ->
            if (isSensitiveKey(key)) {
                "[MASKED]"
            } else if (value is String && isSensitiveValue(value)) {
                "[MASKED]"
            } else {
                value
            }
        }
    }
    
    /**
     * Check if a key contains sensitive information
     */
    private fun isSensitiveKey(key: String): Boolean {
        val lowerKey = key.lowercase()
        return sensitivePatterns.any { pattern ->
            lowerKey.contains(pattern)
        }
    }
    
    /**
     * Check if a value contains sensitive information
     */
    private fun isSensitiveValue(value: String): Boolean {
        val lowerValue = value.lowercase()
        
        // Check for email pattern
        if (lowerValue.contains("@") && lowerValue.contains(".")) {
            return true
        }
        
        // Check for phone number pattern
        if (lowerValue.matches(Regex(".*\\d{3}[-.]?\\d{3}[-.]?\\d{4}.*"))) {
            return true
        }
        
        // Check for credit card pattern
        if (lowerValue.matches(Regex(".*\\d{4}[\\s-]?\\d{4}[\\s-]?\\d{4}[\\s-]?\\d{4}.*"))) {
            return true
        }
        
        // Check for SSN pattern
        if (lowerValue.matches(Regex(".*\\d{3}-\\d{2}-\\d{4}.*"))) {
            return true
        }
        
        return false
    }
    
    /**
     * Sanitize element ID to remove sensitive information
     */
    fun sanitizeElementId(elementId: String?): String? {
        if (elementId == null) return null
        
        var sanitized = elementId

        // Remove common sensitive patterns from element IDs safely
        sensitivePatterns.forEach { pattern ->
            sanitized = sanitized?.replace(Regex("(?i)$pattern"), "[MASKED]")
        }

        return sanitized
    }
    
    /**
     * Get privacy-safe session summary
     */
    fun getPrivacySafeSessionSummary(session: UserSession): Map<String, Any?> {
        return mapOf(
            "session_id" to session.sessionId,
            "user_id" to (if (session.userId != null) "[MASKED]" else null),
            "start_time" to session.startTime,
            "end_time" to session.endTime,
            "event_count" to session.events.size,
            "device_info" to mapOf(
                "manufacturer" to session.deviceInfo.manufacturer,
                "model" to session.deviceInfo.model,
                "android_version" to session.deviceInfo.androidVersion,
                "screen_resolution" to session.deviceInfo.screenResolution,
                "orientation" to session.deviceInfo.orientation
            ),
            "app_version" to session.appVersion,
            "privacy_compliant" to true
        )
    }
    
    /**
     * Check if analytics should be enabled based on user preferences
     */
    fun isAnalyticsEnabled(userPreference: Boolean? = null): Boolean {
        // In a real app, you would check user preferences, privacy settings, etc.
        // For now, we'll default to enabled but respect user preference
        return userPreference ?: true
    }
    
    /**
     * Get data retention period in days
     */
    fun getDataRetentionDays(): Int {
        // GDPR compliance: typically 30 days for session data
        return 30
    }
    
    /**
     * Check if data should be anonymized
     */
    fun shouldAnonymizeData(): Boolean {
        // In a real app, this would be based on user consent and privacy settings
        return true
    }
}
