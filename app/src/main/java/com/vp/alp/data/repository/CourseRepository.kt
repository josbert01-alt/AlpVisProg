package com.vp.alp.data.repository

import retrofit2.HttpException
import android.content.ContentResolver
import android.net.Uri
import com.vp.alp.data.remote.AlpApi
import com.vp.alp.domain.model.Course
import com.vp.alp.util.safeCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class CourseRepository(private val api: AlpApi) {

    suspend fun getCourses(): Result<List<Course>> = safeCall {
        api.getCourses().map { it.toDomain() }
    }

    suspend fun searchCourses(search: String): Result<List<Course>> = safeCall {
        api.searchCourses(search).map { it.toDomain() }
    }

    suspend fun createCourse(
        contentResolver: ContentResolver,
        judul: String,
        deskripsi: String,
        gambarUri: Uri?,
        pembuatId: Int,
    ): Result<Course> = safeCall {
        val judulPart = judul.toRequestBody("text/plain".toMediaType())
        val deskripsiPart = deskripsi.toRequestBody("text/plain".toMediaType())
        val pembuatIdPart = pembuatId.toString().toRequestBody("text/plain".toMediaType())

        val gambarPart = gambarUri?.let { uri ->
            val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
            val bytes = withContext(Dispatchers.IO) {
                contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("Tidak dapat membaca gambar yang dipilih")
            }
            MultipartBody.Part.createFormData(
                name = "gambar",
                filename = "course_image",
                body = bytes.toRequestBody(mimeType.toMediaType()),
            )
        }

        api.createCourse(judulPart, deskripsiPart, pembuatIdPart, gambarPart).toDomain()
    }

    suspend fun updateCourse(
        contentResolver: ContentResolver,
        id: Int,
        judul: String,
        deskripsi: String,
        gambarUri: Uri?,
    ): Result<Course> = safeCall {
        val textType = "text/plain".toMediaType()
        val gambarPart = gambarUri?.let { uri ->
            val mime = contentResolver.getType(uri) ?: "image/jpeg"
            val bytes = withContext(Dispatchers.IO) {
                contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("Tidak dapat membaca gambar yang dipilih")
            }
            MultipartBody.Part.createFormData("gambar", "course_image", bytes.toRequestBody(mime.toMediaType()))
        }
        api.updateCourse(
            id, judul.toRequestBody(textType), deskripsi.toRequestBody(textType), gambarPart
        ).toDomain()
    }

    suspend fun deleteCourse(id: Int): Result<Unit> = safeCall {
        val response = api.deleteCourse(id)
        if (!response.isSuccessful) throw HttpException(response)
    }
}
