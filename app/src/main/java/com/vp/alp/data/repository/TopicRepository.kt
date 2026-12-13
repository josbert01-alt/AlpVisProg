
package com.vp.alp.data.repository

import com.vp.alp.data.remote.AlpApi
import com.vp.alp.data.remote.dto.CreateTopicRequest
import com.vp.alp.domain.model.Topic
import com.vp.alp.util.safeCall

/**
 * Satu-satunya pintu data topic untuk ViewModel.
 * ViewModel tidak tahu apakah data berasal dari Retrofit,
 * database, atau lainnya.
 */
class TopicRepository(private val api: AlpApi) {

    /**
     * Semua topic berdasarkan course.
     */
    suspend fun getTopics(
        courseId: Int
    ): Result<List<Topic>> = safeCall {
        api.getTopics(courseId).map { it.toDomain() }
    }

    /**
     * Membuat topic baru.
     */
    suspend fun createTopic(
        judul: String,
        deskripsi: String,
        gambar: String,
        urutan: Int,
        courseId: Int
    ): Result<Topic> = safeCall {

        api.createTopic(
            CreateTopicRequest(
                judul = judul,
                deskripsi = deskripsi,
                gambar = gambar.ifBlank { null },
                urutan = urutan,
                courseId = courseId
            )
        ).toDomain()
    }
}
