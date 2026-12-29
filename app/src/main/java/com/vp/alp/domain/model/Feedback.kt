package com.vp.alp.domain.model

data class Feedback (
    val id: Int,
    val userId: Int,
    val topikId: Int,
    val isiPesan: String,
    val balasan: String?,
    val namauser: String,
    val courseOwnerId: Int? = null
)