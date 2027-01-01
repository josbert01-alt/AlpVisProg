package com.vp.alp.data.repository

import retrofit2.HttpException
import android.content.ContentResolver
import android.net.Uri
import com.vp.alp.data.remote.AlpApi
import com.vp.alp.domain.model.Topic
import com.vp.alp.util.safeCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Satu-satunya pintu data topic untuk ViewModel.
 * ViewModel tidak tahu apakah data berasal dari Retrofit,
 * database, atau lainnya.
 */

class TopicRepository(private val api: AlpApi) {
    /**
     * Semua topic berdasarkan course.
     */
    suspend fun getTopics(courseId: Int): Result<List<Topic>> = safeCall {
        api.getTopics(courseId).map { it.toDomain() }
    }

    /**
     * Membuat topic baru.
     */
    suspend fun createTopic(
        contentResolver: ContentResolver,
        judul: String,
        deskripsi: String,
        gambarUri: Uri?,
        urutan: Int,
        courseId: Int
    ): Result<Topic> = safeCall {
        val textType = "text/plain".toMediaType()
        val gambarPart = gambarUri?.let { uri ->
            val mime = contentResolver.getType(uri) ?: "image/jpeg"
            val bytes = withContext(Dispatchers.IO) {
                contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("Tidak dapat membaca gambar yang dipilih")
            }
            MultipartBody.Part.createFormData("gambar", "topic_image", bytes.toRequestBody(mime.toMediaType()))
        }
        api.createTopic(
            judul.toRequestBody(textType), deskripsi.toRequestBody(textType),
            urutan.toString().toRequestBody(textType), courseId.toString().toRequestBody(textType), gambarPart
        ).toDomain()
    }

    suspend fun updateTopic(
        contentResolver: ContentResolver,
        id: Int,
        judul: String,
        deskripsi: String,
        gambarUri: Uri?,
    ): Result<Topic> = safeCall {
        val textType = "text/plain".toMediaType()
        val gambarPart = gambarUri?.let { uri ->
            val mime = contentResolver.getType(uri) ?: "image/jpeg"
            val bytes = withContext(Dispatchers.IO) {
                contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("Tidak dapat membaca gambar yang dipilih")
            }
            MultipartBody.Part.createFormData("gambar", "topic_image", bytes.toRequestBody(mime.toMediaType()))
        }
        api.updateTopic(
            id, judul.toRequestBody(textType), deskripsi.toRequestBody(textType), gambarPart
        ).toDomain()
    }

    suspend fun deleteTopic(id: Int): Result<Unit> = safeCall {
        val response = api.deleteTopic(id)
        if (!response.isSuccessful) throw HttpException(response)
    }
}
