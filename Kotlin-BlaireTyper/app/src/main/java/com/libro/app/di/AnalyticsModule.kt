package com.libro.app.di

import android.content.Context
// import com.google.firebase.analytics.FirebaseAnalytics
// import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.libro.app.analytics.SessionTracker
import com.libro.app.config.ConfigManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing analytics-related dependencies
 * This module provides Firebase Analytics, Crashlytics, and SessionTracker instances
 */
@Module
@InstallIn(SingletonComponent::class)
object AnalyticsModule {
    
    /**
     * Provides Firebase Analytics instance
     */
//    @Provides
//    @Singleton
//    fun provideFirebaseAnalytics(@ApplicationContext context: Context): FirebaseAnalytics {
//        return FirebaseAnalytics.getInstance(context)
//    }
    
    /**
     * Provides Firebase Crashlytics instance
     */
//    @Provides
//    @Singleton
//    fun provideFirebaseCrashlytics(): FirebaseCrashlytics {
//        return FirebaseCrashlytics.getInstance()
//    }
    
    /**
     * Provides SessionTracker instance
     * This is the main analytics service that provides LogRocket-like functionality
     */
//    @Provides
//    @Singleton
//    fun provideSessionTracker(
//        @ApplicationContext context: Context,
//        firebaseAnalytics: FirebaseAnalytics,
//        crashlytics: FirebaseCrashlytics,
//        configManager: ConfigManager
//    ): SessionTracker {
//        return SessionTracker(context, firebaseAnalytics, crashlytics, configManager)
//    }
}
