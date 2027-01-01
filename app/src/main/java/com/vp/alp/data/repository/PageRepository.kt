package com.vp.alp.data.repository

import android.content.ContentResolver
import android.net.Uri
import com.vp.alp.data.remote.AlpApi
import com.vp.alp.domain.model.Page
import com.vp.alp.util.safeCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class PageRepository(private val api: AlpApi) {
    data class PageLoadResult(val pages: List<Page>, val isOwner: Boolean)

    suspend fun getPages(topikId: Int): Result<PageLoadResult> = safeCall {
        val response = api.getPages(topikId)
        PageLoadResult(response.pages.map { it.toDomain() }.sortedBy { it.urutan }, response.isOwner)
    }

    private suspend fun imagePart(resolver: ContentResolver, uri: Uri?): MultipartBody.Part? = uri?.let {
        val mime = resolver.getType(it) ?: "image/jpeg"
        val bytes = withContext(Dispatchers.IO) {
            resolver.openInputStream(it)?.use { stream -> stream.readBytes() }
                ?: throw IllegalStateException("Tidak dapat membaca gambar yang dipilih")
        }
        MultipartBody.Part.createFormData("gambar", "page_image", bytes.toRequestBody(mime.toMediaType()))
    }

    suspend fun createPage(
        resolver: ContentResolver, judul: String, isi: String, gambarUri: Uri?, urutan: Int, topikId: Int
    ): Result<Page> = safeCall {
        val text = "text/plain".toMediaType()
        api.createPage(
            judul.toRequestBody(text), isi.toRequestBody(text), urutan.toString().toRequestBody(text),
            topikId.toString().toRequestBody(text), imagePart(resolver, gambarUri)
        ).toDomain()
    }

    suspend fun updatePage(
        resolver: ContentResolver, id: Int, judul: String, isi: String, gambarUri: Uri?, urutan: Int
    ): Result<Page> = safeCall {
        val text = "text/plain".toMediaType()
        api.updatePage(
            id, judul.toRequestBody(text), isi.toRequestBody(text), urutan.toString().toRequestBody(text),
            imagePart(resolver, gambarUri)
        ).toDomain()
    }

    suspend fun deletePage(id: Int): Result<Unit> = safeCall {
        val response = api.deletePage(id)
        if (!response.isSuccessful) throw Exception("Gagal menghapus Page")
    }
}
