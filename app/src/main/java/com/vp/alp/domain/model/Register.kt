package com.vp.alp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Register(
    val nama: String,
    val email: String,
    val password: String
)