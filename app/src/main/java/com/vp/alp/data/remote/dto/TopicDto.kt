package com.vp.alp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class TopicDto(
    val id: Int,
    val judul: String,
    val deskripsi: String,
    val gambar: String? = null,
    val urutan: Int = 1,
    val courseId: Int
)

@Serializable
data class CreateTopicRequest(
    val judul: String,
    val deskripsi: String,
    val gambar: String? = null,
    val urutan: Int = 1,
    val courseId: Int
)
