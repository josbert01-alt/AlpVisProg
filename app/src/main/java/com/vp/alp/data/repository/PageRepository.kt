package com.vp.alp.data.repository

import com.vp.alp.data.remote.AlpApi
import com.vp.alp.data.remote.dto.CreatePageRequest
import com.vp.alp.data.remote.dto.UpdatePageRequest
import com.vp.alp.domain.model.Page
import com.vp.alp.util.safeCall

class PageRepository(
    private val api: AlpApi
) {
    data class PageLoadResult(
        val pages: List<Page>,
        val isOwner: Boolean
    )
    suspend fun getPages(topikId: Int): Result<PageLoadResult> = safeCall {
        val response = api.getPages(topikId)

        PageLoadResult(
            pages = response.pages
                .map { it.toDomain() }
                .sortedBy { it.urutan },
            isOwner = response.isOwner
        )
    }

    suspend fun createPage(
        judul: String,
        isi: String,
        gambar: String?,
        urutan: Int,
        topikId: Int
    ): Result<Page> = safeCall {
        api.createPage(
            CreatePageRequest(
                judul = judul,
                isi = isi,
                gambar = gambar,
                urutan = urutan,
                topikId = topikId
            )
        ).toDomain()
    }

    suspend fun updatePage(
        id: Int,
        judul: String,
        isi: String,
        gambar: String?,
        urutan: Int
    ): Result<Page> = safeCall {
        api.updatePage(
            id,
            UpdatePageRequest(
                judul = judul,
                isi = isi,
                gambar = gambar,
                urutan = urutan
            )
        ).toDomain()
    }

    suspend fun deletePage(id: Int): Result<Unit> = safeCall {
        val response = api.deletePage(id)
        if (!response.isSuccessful) {
            throw Exception("Gagal menghapus Page")
        }
    }
}
