package com.vp.alp.data.repository

import android.content.ContentResolver
import android.net.Uri
import com.vp.alp.data.remote.AlpApi
import com.vp.alp.data.remote.dto.UpdateProfileRequest
import com.vp.alp.domain.model.Profile
import com.vp.alp.util.safeCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Pintu data profil user yang sedang login. */
class UserRepository(private val api: AlpApi) {

    suspend fun getMyProfile(): Result<Profile> = safeCall {
        api.getMyProfile().toDomain()
    }

    suspend fun updateMyProfile(nama: String, bio: String): Result<Profile> = safeCall {
        api.updateMyProfile(UpdateProfileRequest(nama = nama, bio = bio)).toDomain()
    }

    /** Baca foto dari galeri HP, lalu kirim ke server. */
    suspend fun uploadFoto(contentResolver: ContentResolver, uri: Uri): Result<Profile> = safeCall {
        val jenis = contentResolver.getType(uri) ?: "image/jpeg"
        val isiFile = withContext(Dispatchers.IO) {
            contentResolver.openInputStream(uri)!!.use { it.readBytes() }
        }
        val foto = MultipartBody.Part.createFormData(
            "foto", // harus sama dengan upload.single("foto") di backend
            "foto",
            isiFile.toRequestBody(jenis.toMediaType()),
        )
        api.uploadFoto(foto).toDomain()
    }
}
