package com.vp.alp.di

import android.util.Log
import com.vp.alp.BuildConfig
import com.vp.alp.data.remote.AlpApi
import com.vp.alp.data.repository.AuthRepository
import com.vp.alp.data.repository.CourseRepository
import com.vp.alp.data.repository.TopicRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Tempat membuat objek-objek singleton (Retrofit, Repository) secara manual.
 * Pada project besar bagian ini biasanya diganti Hilt/Koin.
 */
object ServiceLocator {

    private val json = Json { ignoreUnknownKeys = true } // abaikan field baru dari server

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
                else HttpLoggingInterceptor.Level.NONE
            })
            .build()
    }

    private val api: AlpApi by lazy {
        Log.d("API_CONFIG", "BASE_URL = ${BuildConfig.BASE_URL}")
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(AlpApi::class.java)
    }

    val courseRepository: CourseRepository by lazy { CourseRepository(api) }

    val authRepository: AuthRepository by lazy { AuthRepository(api)}

    val topicRepository: TopicRepository by lazy { TopicRepository(api) }
}
