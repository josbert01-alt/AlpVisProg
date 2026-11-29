package com.vp.alp.domain.model

/** Model untuk daftar course (dipakai UI). */
data class Course(
    val id: Int,
    val judul: String,
    val deskripsi: String,
    val gambarUrl: String?,
    val namaPembuat: String,
)
