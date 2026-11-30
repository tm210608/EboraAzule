package com.talaveracity.app.di

import android.content.Context
import android.content.pm.ApplicationInfo
import com.talaveracity.app.data.remote.CulturalApiService
import com.talaveracity.app.data.remote.GoogleFormsFeedbackApi
import com.talaveracity.app.data.remote.OpenMeteoApiService
import com.talaveracity.app.data.remote.StaticPlansApiService
import com.talaveracity.app.data.remote.StaticPlansConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(@ApplicationContext context: Context): OkHttpClient {
        val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (isDebuggable) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl("https://api.example.com/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun provideCulturalApiService(retrofit: Retrofit): CulturalApiService {
        return retrofit.create(CulturalApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideStaticPlansApiService(retrofit: Retrofit): StaticPlansApiService {
        return retrofit.create(StaticPlansApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideStaticPlansConfig(): StaticPlansConfig {
        return StaticPlansConfig(url = StaticPlansApiService.STATIC_PLANS_URL)
    }

    @Provides
    @Singleton
    fun provideOpenMeteoApiService(okHttpClient: OkHttpClient, json: Json): OpenMeteoApiService {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(OpenMeteoApiService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(OpenMeteoApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideGoogleFormsFeedbackApi(okHttpClient: OkHttpClient): GoogleFormsFeedbackApi {
        return Retrofit.Builder()
            .baseUrl("https://docs.google.com/")
            .client(okHttpClient)
            .build()
            .create(GoogleFormsFeedbackApi::class.java)
    }
}
