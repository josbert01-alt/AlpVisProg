package com.vp.alp.domain.model

/** Model untuk halaman My Profile dan Edit Profile (dipakai UI). */
data class Profile(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    val fotoUrl: String?,
    val bio: String,
    val courses: List<Course>,
)
