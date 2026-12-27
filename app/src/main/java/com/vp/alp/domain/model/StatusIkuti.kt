package com.vp.alp.domain.model

import kotlinx.serialization.Serializable

/** Hubungan user yang login dengan sebuah course. */
@Serializable
data class StatusIkuti(
    val diikuti: Boolean,
    val pemilik: Boolean, // true = course ini buatan user sendiri
)
