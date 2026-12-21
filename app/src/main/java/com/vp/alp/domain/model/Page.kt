package com.vp.alp.domain.model

data class Page(
    val id: Int,
    val judul: String,
    val isi: String,
    val gambarUrl: String?,
    val urutan: Int
)
