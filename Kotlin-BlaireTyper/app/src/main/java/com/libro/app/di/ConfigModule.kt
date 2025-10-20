package com.libro.app.di

import android.content.Context
import com.libro.app.config.ConfigManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing configuration-related dependencies
 * This module provides ConfigManager for accessing environment variables and secrets
 */
@Module
@InstallIn(SingletonComponent::class)
object ConfigModule {
    
    /**
     * Provides ConfigManager instance for accessing configuration data
     */
    @Provides
    @Singleton
    fun provideConfigManager(@ApplicationContext context: Context): ConfigManager {
        return ConfigManager(context)
    }
}

