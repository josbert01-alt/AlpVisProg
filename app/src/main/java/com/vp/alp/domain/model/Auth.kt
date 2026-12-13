package com.vp.alp.domain.model

import com.vp.alp.data.remote.dto.UserDto
import kotlinx.serialization.Serializable

@Serializable
data class Auth(
    val message: String,
    val token: String? = null,
    val user: UserDto? = null
)

