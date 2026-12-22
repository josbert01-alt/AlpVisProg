package com.vp.alp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class FeedbackDto(
    val id: Int,
    val userId: Int,
    val topikId: Int,
    val isiPesan: String,
    val balasan: String?
)
