package com.vp.alp.data.remote

import com.vp.alp.data.remote.dto.CourseDto
import com.vp.alp.data.remote.dto.CreateCourseRequest
import com.vp.alp.data.remote.dto.CreateTopicRequest
import com.vp.alp.data.remote.dto.TopicDto
import com.vp.alp.domain.model.Auth
import com.vp.alp.domain.model.Login
import com.vp.alp.domain.model.Register
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Daftar endpoint backend ALP (folder backend/). Semua fungsi `suspend` -> aman dipanggil dari coroutine
 * (Retrofit sendiri yang memindahkan pekerjaan jaringan keluar dari Main thread).
 */
interface AlpApi {

    /** Semua course untuk Menu Utama. */
    @GET("courses")
    suspend fun getCourses(): List<CourseDto>

    @POST("courses")
    suspend fun createCourse(
        @Body request: CreateCourseRequest
    ): CourseDto



    @POST("auth/register")
    suspend fun register(@Body request: Register): Response<Auth>

    @POST("auth/login")
    suspend fun login(@Body request: Login): Response<Auth>



    @GET("topics/course/{courseId}")
    suspend fun getTopics(
        @Path("courseId") courseId: Int
    ): List<TopicDto>

    @POST("topics")
    suspend fun createTopic(@Body request: CreateTopicRequest): TopicDto
}
