package com.vp.alp.data.repository

import com.vp.alp.data.remote.AlpApi
import com.vp.alp.data.remote.dto.IkutiRequest
import com.vp.alp.domain.model.Course
import com.vp.alp.domain.model.StatusIkuti
import com.vp.alp.util.safeCall

/** Pintu data course yang diikuti user. */
class EnrollmentRepository(private val api: AlpApi) {

    /** Semua course yang diikuti, untuk halaman My Progress. */
    suspend fun getMyCourses(): Result<List<Course>> = safeCall {
        api.getMyCourses().map { it.toDomain() }
    }

    suspend fun getStatus(courseId: Int): Result<StatusIkuti> = safeCall {
        api.getStatusIkuti(courseId)
    }

    suspend fun ikuti(courseId: Int): Result<StatusIkuti> = safeCall {
        api.ikutiCourse(IkutiRequest(courseId))
    }

    suspend fun berhenti(courseId: Int): Result<StatusIkuti> = safeCall {
        api.berhentiIkuti(courseId)
    }
}
