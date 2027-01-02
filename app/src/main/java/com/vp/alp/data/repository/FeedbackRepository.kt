package com.vp.alp.data.repository

import com.vp.alp.data.remote.AlpApi
import com.vp.alp.data.remote.dto.CreateFeedbackRequest
import com.vp.alp.data.remote.dto.ReplyFeedbackRequest
import com.vp.alp.domain.model.Feedback
import com.vp.alp.util.safeCall

class FeedbackRepository (private val api: AlpApi) {

    suspend fun getFeedbacks(topikId: Int): Result<List<Feedback>> = safeCall {
        api.getFeedbacks(topikId).map { it.toDomain() }
    }

    suspend fun createFeedback( userId: Int, topikId: Int, isiPesan: String ): Result<Feedback> = safeCall {
        api.createFeedback(
            CreateFeedbackRequest(
                userId = userId,
                topikId = topikId,
                isiPesan = isiPesan
            )
        ).toDomain()
    }

    suspend fun replyFeedback(feedbackId: Int, balasan: String): Result<Feedback> = safeCall {
        api.replyFeedback(
            id = feedbackId,
            request = ReplyFeedbackRequest(
                balasan = balasan
            )
        ).toDomain()
    }

    suspend fun deleteFeedback( feedbackId: Int ): Result<Unit> = safeCall {
        val response = api.deleteFeedback(feedbackId)
        if (!response.isSuccessful) throw Exception("Gagal menghapus ulasan")
    }


}