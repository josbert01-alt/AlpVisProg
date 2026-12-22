package com.vp.alp.data.repository

import com.vp.alp.data.remote.AlpApi
import com.vp.alp.domain.model.Feedback
import com.vp.alp.util.safeCall

class FeedbackRepository (private val api: AlpApi) {

    suspend fun getFeedbacks(topikId: Int): Result<List<Feedback>> = safeCall {
        api.getFeedbacks(topikId).map { it.toDomain() }
    }
}