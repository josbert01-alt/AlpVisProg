package com.vp.alp.data.remote

import com.vp.alp.data.remote.dto.CourseDto
import com.vp.alp.data.remote.dto.CreateCourseRequest
import com.vp.alp.data.remote.dto.CreateFeedbackRequest
import com.vp.alp.data.remote.dto.CreatePageRequest
import com.vp.alp.data.remote.dto.CreateTopicRequest
import com.vp.alp.data.remote.dto.FeedbackDto
import com.vp.alp.data.remote.dto.IkutiRequest
import com.vp.alp.data.remote.dto.PageDto
import com.vp.alp.data.remote.dto.PageResponseDto
import com.vp.alp.data.remote.dto.ProfileDto
import com.vp.alp.data.remote.dto.ReplyFeedbackRequest
import com.vp.alp.data.remote.dto.TopicDto
import com.vp.alp.data.remote.dto.UpdatePageRequest
import com.vp.alp.data.remote.dto.UpdateProfileRequest
import com.vp.alp.domain.model.Auth
import com.vp.alp.domain.model.Login
import com.vp.alp.domain.model.Register
import com.vp.alp.domain.model.StatusIkuti
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Daftar endpoint backend ALP (folder backend/). Semua fungsi `suspend` -> aman dipanggil dari coroutine
 * (Retrofit sendiri yang memindahkan pekerjaan jaringan keluar dari Main thread).
 */
interface AlpApi {

    /** Semua course untuk Menu Utama. */
    @GET("courses")
    suspend fun getCourses(): List<CourseDto>

    /** Cari course berdasarkan judul, untuk halaman Search. */
    @GET("courses")
    suspend fun searchCourses(@Query("search") search: String): List<CourseDto>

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


    @GET("pages/topik/{topikId}")
    suspend fun getPages(
        @Path("topikId") topikId: Int
    ): PageResponseDto

    @POST("pages")
    suspend fun createPage(
        @Body request: CreatePageRequest
    ): PageDto

    @PUT("pages/{id}")
    suspend fun updatePage(
        @Path("id") id: Int,
        @Body request: UpdatePageRequest
    ): PageDto

    @DELETE("pages/{id}")
    suspend fun deletePage(
        @Path("id") id: Int
    ): retrofit2.Response<Unit>


    @GET("feedbacks/topik/{topikId}")
    suspend fun getFeedbacks(@Path("topikId") topikId: Int): List<FeedbackDto>

    /** Profil user yang sedang login. */
    @GET("users/me")
    suspend fun getMyProfile(): ProfileDto

    @PUT("users/me")
    suspend fun updateMyProfile(@Body request: UpdateProfileRequest): ProfileDto

    @Multipart
    @POST("users/me/foto")
    suspend fun uploadFoto(@Part foto: MultipartBody.Part): ProfileDto

    /** Course yang diikuti user, untuk halaman My Progress. */
    @GET("enrollments")
    suspend fun getMyCourses(): List<CourseDto>

    @GET("enrollments/{courseId}")
    suspend fun getStatusIkuti(@Path("courseId") courseId: Int): StatusIkuti

    @POST("enrollments")
    suspend fun ikutiCourse(@Body request: IkutiRequest): StatusIkuti

    @DELETE("enrollments/{courseId}")
    suspend fun berhentiIkuti(@Path("courseId") courseId: Int): StatusIkuti

    @POST("feedbacks")
    suspend fun createFeedback(
        @Body request: CreateFeedbackRequest
    ): FeedbackDto

    @PATCH("feedbacks/{id}/reply")
    suspend fun replyFeedback(
        @Path("id") id: Int,
        @Body request: ReplyFeedbackRequest
    ): FeedbackDto
}
