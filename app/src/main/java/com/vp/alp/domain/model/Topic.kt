package com.vp.alp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Topic(
    val id: Int,
    val judul: String,
    val deskripsi: String,
    val gambar: String? = null,
    val urutan: Int = 1,
    val courseId: Int,
)