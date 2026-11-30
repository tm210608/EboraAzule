package com.talaveracity.app.di

import com.talaveracity.app.data.local.AssetEvergreenPlansDataSource
import com.talaveracity.app.data.local.EvergreenPlansDataSource
import com.talaveracity.app.data.repository.CulturalRepositoryImpl
import com.talaveracity.app.data.repository.FeedbackRepositoryImpl
import com.talaveracity.app.data.repository.PlanRepositoryImpl
import com.talaveracity.app.data.repository.WeatherRepositoryImpl
import com.talaveracity.app.domain.repository.CulturalRepository
import com.talaveracity.app.domain.repository.FeedbackRepository
import com.talaveracity.app.domain.repository.PlanRepository
import com.talaveracity.app.domain.repository.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCulturalRepository(
        culturalRepositoryImpl: CulturalRepositoryImpl
    ): CulturalRepository

    @Binds
    @Singleton
    abstract fun bindFeedbackRepository(
        feedbackRepositoryImpl: FeedbackRepositoryImpl
    ): FeedbackRepository

    @Binds
    @Singleton
    abstract fun bindPlanRepository(
        planRepositoryImpl: PlanRepositoryImpl
    ): PlanRepository

    @Binds
    @Singleton
    abstract fun bindWeatherRepository(
        weatherRepositoryImpl: WeatherRepositoryImpl
    ): WeatherRepository

    @Binds
    @Singleton
    abstract fun bindEvergreenPlansDataSource(
        assetEvergreenPlansDataSource: AssetEvergreenPlansDataSource
    ): EvergreenPlansDataSource
}
