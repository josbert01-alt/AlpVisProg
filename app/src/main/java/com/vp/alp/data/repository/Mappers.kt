package com.vp.alp.data.repository

import com.vp.alp.BuildConfig
import com.vp.alp.data.remote.dto.CourseDto
import com.vp.alp.domain.model.Course

// server cuma kirim path (contoh: "uploads/art.jpg"), jadi digabung dengan alamat server
private fun gambar(path: String?) = path?.let { "${BuildConfig.BASE_URL}$it" }

fun CourseDto.toDomain() = Course(
    id = id,
    judul = judul,
    deskripsi = deskripsi.orEmpty(),
    gambarUrl = gambar(gambar),
    namaPembuat = pembuat?.nama.orEmpty(),
)
