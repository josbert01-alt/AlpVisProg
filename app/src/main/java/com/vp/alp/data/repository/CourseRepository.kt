package com.vp.alp.data.repository

import com.vp.alp.data.remote.AlpApi
import com.vp.alp.data.remote.dto.CreateCourseRequest
import com.vp.alp.domain.model.Course
import com.vp.alp.util.safeCall

/**
 * Satu-satunya pintu data course untuk ViewModel.
 * ViewModel tidak tahu apakah data berasal dari Retrofit, database, atau lainnya.
 */
class CourseRepository(private val api: AlpApi) {

    /** Semua course untuk Menu Utama. */
    suspend fun getCourses(): Result<List<Course>> = safeCall {
        api.getCourses().map { it.toDomain() }
    }

    /** Cari course berdasarkan judul, untuk halaman Search. */
    suspend fun searchCourses(search: String): Result<List<Course>> = safeCall {
        api.searchCourses(search).map { it.toDomain() }
    }

    suspend fun createCourse(
        judul: String,
        deskripsi: String,
        gambar: String,
        pembuatId: Int
    ): Result<Course> = safeCall {

        api.createCourse(
            CreateCourseRequest(
                judul = judul,
                deskripsi = deskripsi,
                gambar = gambar.ifBlank { null },
                pembuatId = pembuatId
            )
        ).toDomain()
    }
}
