package com.libro.app

import android.app.Application
import android.util.Log
// import com.google.firebase.analytics.FirebaseAnalytics
// import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.libro.app.analytics.SessionTracker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Main Application class for Librobase
 * Initializes analytics and session tracking services
 */
@HiltAndroidApp
class LibrobaseApplication : Application() {
    
//    @Inject
//    lateinit var sessionTracker: SessionTracker
    
    companion object {
        private const val TAG = "LibrobaseApplication"
        lateinit var instance: LibrobaseApplication
            private set
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        
        // Initialize Firebase Analytics and Crashlytics
//        initializeFirebase()
        
        // Initialize session tracking
        initializeSessionTracking()
        
        Log.d(TAG, "Application initialized with analytics and session tracking")
    }
    
    /**
     * Initialize Firebase services
     */
//    private fun initializeFirebase() {
//        try {
//            // Firebase Analytics is automatically initialized
//            val firebaseAnalytics = FirebaseAnalytics.getInstance(this)
//
//            // Firebase Crashlytics is automatically initialized
//            val crashlytics = FirebaseCrashlytics.getInstance()
//
//            // Set default user properties
//            firebaseAnalytics.setUserProperty("app_version", getAppVersion())
//            firebaseAnalytics.setUserProperty("platform", "android")
//
//            Log.d(TAG, "Firebase services initialized successfully")
//        } catch (e: Exception) {
//            Log.e(TAG, "Failed to initialize Firebase services", e)
//        }
//    }
//
    /**
     * Initialize session tracking
     */
    private fun initializeSessionTracking() {
        try {
            // Session tracker will be injected by Hilt
            // We'll start the session when MainActivity is created
            Log.d(TAG, "Session tracking initialized")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize session tracking", e)
        }
    }
    
    /**
     * Get the current app version
     */
    private fun getAppVersion(): String {
        return try {
            val packageInfo = packageManager.getPackageInfo(packageName, 0)
            packageInfo.versionName ?: "unknown"
        } catch (e: Exception) {
            "unknown"
        }
    }
    
    /**
     * Get the SessionTracker instance
     * This method provides access to the SessionTracker from anywhere in the app
     */
//    fun getSessionTracker(): SessionTracker? {
//        return if (::sessionTracker.isInitialized) {
//            sessionTracker
//        } else {
//            Log.w(TAG, "SessionTracker not initialized yet")
//            null
//        }
//    }
}
