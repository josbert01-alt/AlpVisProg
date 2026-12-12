package com.vp.alp.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * DTO = bentuk data persis seperti JSON dari server (backend Express).
 * Dipisahkan dari model domain supaya perubahan JSON tidak merembet ke UI.
 */
@Serializable
data class CourseDto(
    val id: Int,
    val judul: String,
    val deskripsi: String? = null,
    val gambar: String? = null,
    val pembuat: PembuatDto? = null,
)

@Serializable
data class PembuatDto(
    val id: Int,
    val nama: String,
)
@Serializable
data class CreateCourseRequest(
    val judul: String,
    val deskripsi: String,
    val gambar: String? = null,
    val pembuatId: Int
)
