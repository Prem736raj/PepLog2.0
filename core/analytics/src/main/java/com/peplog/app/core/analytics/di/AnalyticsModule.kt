package com.peplog.app.core.analytics.di

import android.content.Context
import com.peplog.app.core.analytics.AnalyticsEngine
import com.peplog.app.core.analytics.worker.AnalyticsWorkerScheduler
import com.peplog.app.core.model.repository.AnalyticsRepository
import com.peplog.app.core.model.repository.ProtocolRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AnalyticsModule {

    @Provides
    @Singleton
    fun provideAnalyticsEngine(
        analyticsRepository: AnalyticsRepository,
        protocolRepository: ProtocolRepository
    ): AnalyticsEngine {
        return AnalyticsEngine(analyticsRepository, protocolRepository)
    }

    @Provides
    @Singleton
    fun provideAnalyticsWorkerScheduler(
        @ApplicationContext context: Context
    ): AnalyticsWorkerScheduler {
        return AnalyticsWorkerScheduler(context)
    }
}
