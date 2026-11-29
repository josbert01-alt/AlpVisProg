package com.vp.alp.data.repository

import com.vp.alp.data.remote.AlpApi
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
}
