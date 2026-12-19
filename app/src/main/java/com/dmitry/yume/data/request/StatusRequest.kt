package com.dmitry.yume.data.request

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class StatusRequest(
    @param:Json(name = "watch_status")
    val status: String?
)

@JsonClass(generateAdapter = true)
data class FavoriteRequest(
    val favorite: Boolean
)

@JsonClass(generateAdapter = true)
data class ScoreRequest(
    val score: Int?
)

@JsonClass(generateAdapter = true)
data class ReviewRequest(
    val review: String?
)
