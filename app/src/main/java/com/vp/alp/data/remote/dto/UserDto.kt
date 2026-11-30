package com.vp.alp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    val foto: String?,
    val bio: String?
)