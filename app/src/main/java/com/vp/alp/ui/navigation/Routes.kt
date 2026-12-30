    package com.vp.alp.ui.navigation

import kotlinx.serialization.Serializable

/** Route type-safe: tidak ada lagi string "courseClass/{id}" yang rawan typo. */

// ---- 4 halaman di bottom navigation ----
@Serializable
data object HomeRoute

@Serializable
data object SearchRoute

@Serializable
data object ProgressRoute

@Serializable
data object ProfileRoute

// ---- halaman lain ----
@Serializable
data class CourseClassRoute(val courseId: Int)


//login & register
@Serializable
data object LoginRoute

@Serializable
data object SignUpRoute

@Serializable
data class TopicRoute(
    val courseId: Int,
    val courseName: String,
    val courseDeskripsi: String,
    val courseGambarUrl: String? = null,
)


    @Serializable
    data class PageRoute(
        val topikId: Int,
        val topicTitle: String
    )

    @Serializable
    data class FeedbackRoute(val topikId: Int)

@Serializable
data object EditProfileRoute
