package com.vp.alp.data.remote

import com.vp.alp.data.remote.dto.CourseDto
import retrofit2.http.GET

/**
 * Daftar endpoint backend ALP (folder backend/). Semua fungsi `suspend` -> aman dipanggil dari coroutine
 * (Retrofit sendiri yang memindahkan pekerjaan jaringan keluar dari Main thread).
 */
interface AlpApi {

    /** Semua course untuk Menu Utama. */
    @GET("courses")
    suspend fun getCourses(): List<CourseDto>
}
