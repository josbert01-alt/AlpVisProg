package com.vp.alp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PageDto(
    val id: Int,
    val judul: String,
    val isi: String,
    val gambar: String? = null,
    val urutan: Int = 1,
    val topikId: Int
)

@Serializable
data class CreatePageRequest(
    val judul: String,
    val isi: String,
    val gambar: String? = null,
    val urutan: Int,
    val topikId: Int
)

@Serializable
data class UpdatePageRequest(
    val judul: String,
    val isi: String,
    val gambar: String? = null,
    val urutan: Int
)
@Serializable
data class PageResponseDto(
    val pages: List<PageDto>,
    val isOwner: Boolean
)
