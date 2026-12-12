package com.vp.alp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    val foto: String? = null, // bug update: sebelumnya, tidak ada "= null", kemudian saya mau nyoba register , sebenarnya datanya berhasil dibuat dengan 201 pesan success, dengan data user baru di pg admin database local saya, namun di emulator ku masih memunculkan error "Tidak dapat terhubung ke server" ini bisa dilihat pada AuthViewModel.kt pada baris: 59, kemudian saya ngecek pakai "log.d" untuk beberapa debugging bagian masa yang tidak bekerja, dan ketemu error nya saat tahap response, secara singkat, ketika ada response setelah user berhasil registerasi dari back end mengembalikan sebuah token atau objek JSON, token ini berisi field2 dari UserDto, which termasuk atribut2 dari UserDto ini, namun jika dilihat dari AuthController.js ,baris 42, 55, kamu notice ada tulisan data dan select:, nah yg response dikembalikanya adalah bagian "select:" dimana cuman ada 4 atribut yg dikembalikan sebagai response, sementara itu 2 atribut sisanya (foto dan bio) masih kosong, namun JSON tidak bisa accept bahwa ada 2 atribut yang kosong tersebut, makanya ketika kembali ke view model, error nya sangat out of spesifik banget seshingga ke catch yg terakhir yakni "Tidak dapat terhubung ke sesrver", nah jadi solusi nya membuat JSON accept bahwa 2 atribut (bio , foto) ini bisa kossong, salah satunya tinggal tambahin "= null" saja.
    val bio: String? = null
)