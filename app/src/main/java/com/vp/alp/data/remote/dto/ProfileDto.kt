package com.vp.alp.data.remote.dto

import kotlinx.serialization.Serializable

/** Bentuk JSON dari GET /users/me. */
@Serializable
data class ProfileDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    val foto: String? = null,
    val bio: String? = null,
    val courses: List<CourseDto> = emptyList(),
)

/** Yang dikirim waktu tombol Simpan di Edit Profile ditekan. */
@Serializable
data class UpdateProfileRequest(
    val nama: String,
    val bio: String,
)
