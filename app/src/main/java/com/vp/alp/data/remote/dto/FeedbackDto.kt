package com.vp.alp.data.remote.dto

import kotlinx.serialization.Serializable


@Serializable
data class FeedbackUserDto(
    val id: Int,
    val nama: String,
    val role: String? = null
)
@Serializable
data class FeedbackDto(
    val id: Int,
    val userId: Int,
    val topikId: Int,
    val isiPesan: String,
    val balasan: String? = null,
    val user: FeedbackUserDto? = null,
    val topik: FeedbackTopikDto? = null
)
@Serializable
data class FeedbackCourseDto(
    val pembuatId: Int
)

@Serializable
data class FeedbackTopikDto(
    val course: FeedbackCourseDto? = null
)


@Serializable
data class CreateFeedbackRequest(
    val userId: Int,
    val topikId: Int,
    val isiPesan: String
)

@Serializable
data class ReplyFeedbackRequest(
    val balasan: String
)