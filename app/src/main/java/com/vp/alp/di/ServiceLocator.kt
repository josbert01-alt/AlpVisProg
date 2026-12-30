package com.vp.alp.di

import android.util.Log
import com.vp.alp.BuildConfig
import com.vp.alp.data.remote.AlpApi
import com.vp.alp.data.repository.AuthRepository
import com.vp.alp.data.repository.CourseRepository
import com.vp.alp.data.repository.EnrollmentRepository
import com.vp.alp.data.repository.PageRepository
import com.vp.alp.data.repository.TopicRepository
import com.vp.alp.data.repository.UserRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import android.content.Context
import com.vp.alp.data.local.TokenManager
import com.vp.alp.data.repository.FeedbackRepository
import okhttp3.Interceptor

/**
 * Tempat membuat objek-objek singleton (Retrofit, Repository) secara manual.
 * Pada project besar bagian ini biasanya diganti Hilt/Koin.
 */

object ServiceLocator {

    private lateinit var tokenManager: TokenManager

    fun initialize(context: Context) {
        tokenManager = TokenManager(context.applicationContext)
    }

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->

                val originalRequest = chain.request()

                val token = tokenManager.getToken()

                val newRequest = if (!token.isNullOrBlank()) {
                    originalRequest.newBuilder()
                        .header("Authorization", "Bearer $token")
                        .build()
                } else {
                    originalRequest
                }

                chain.proceed(newRequest)
            }
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG)
                        HttpLoggingInterceptor.Level.BASIC
                    else
                        HttpLoggingInterceptor.Level.NONE
                }
            )
            .build()
    }

    private val api: AlpApi by lazy {
        Log.d("API_CONFIG", "BASE_URL = ${BuildConfig.BASE_URL}")

        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                json.asConverterFactory("application/json".toMediaType())
            )
            .build()
            .create(AlpApi::class.java)
    }

    val courseRepository: CourseRepository by lazy {
        CourseRepository(api)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(api, tokenManager)
    }

    val topicRepository: TopicRepository by lazy {
        TopicRepository(api)
    }

    val userRepository: UserRepository by lazy {
        UserRepository(api)
    }

    val enrollmentRepository: EnrollmentRepository by lazy {
        EnrollmentRepository(api)
    }

    val pageRepository: PageRepository by lazy {
        PageRepository(api)
    }

    val feedbackRepository: FeedbackRepository by lazy {
        FeedbackRepository(api)
    }
}
