package com.vp.alp.data.repository

import com.vp.alp.BuildConfig
import com.vp.alp.data.remote.dto.CourseDto
import com.vp.alp.data.remote.dto.FeedbackDto
import com.vp.alp.data.remote.dto.PageDto
import com.vp.alp.data.remote.dto.ProfileDto
import com.vp.alp.data.remote.dto.TopicDto
import com.vp.alp.domain.model.Course
import com.vp.alp.domain.model.Feedback
import com.vp.alp.domain.model.Page
import com.vp.alp.domain.model.Profile
import com.vp.alp.domain.model.Topic

// server cuma kirim path (contoh: "uploads/art.jpg"), jadi digabung dengan alamat server
// kalau isinya sudah alamat lengkap (diketik user di Add Course), dipakai apa adanya
private fun gambar(path: String?) = path?.let {
    if (it.startsWith("http")) it else "${BuildConfig.BASE_URL}$it"
}

fun CourseDto.toDomain() = Course(
    id = id,
    judul = judul,
    deskripsi = deskripsi.orEmpty(),
    gambarUrl = gambar(gambar),
    namaPembuat = pembuat?.nama.orEmpty(),
)

fun TopicDto.toDomain(): Topic {
    return Topic(
        id = id,
        judul = judul,
        deskripsi = deskripsi,
        gambar = gambar(gambar),
        urutan = urutan,
        courseId = courseId
    )
}

fun PageDto.toDomain(): Page {
    return Page(
        id = id,
        judul = judul,
        isi = isi,
        gambarUrl = gambar(gambar),
        urutan = urutan
    )
}

fun FeedbackDto.toDomain(): Feedback {
    return Feedback(
        id = id,
        userId = userId,
        topikId = topikId,
        isiPesan = isiPesan,
        balasan = balasan,
        namauser = this.user?.nama ?: "Anonim",
        courseOwnerId = this.topik?.course?.pembuatId
    )
}

fun ProfileDto.toDomain() = Profile(
    id = id,
    nama = nama,
    email = email,
    role = role,
    fotoUrl = gambar(foto),
    bio = bio.orEmpty(),
    courses = courses.map { it.toDomain() },
)
