package com.dmitry.yume.data.response

import com.dmitry.yume.domain.models.Status
import com.dmitry.yume.domain.models.WatchStatus
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class StatusResponse(
    @param:Json(name = "anime_id")
    val animeId: Int,
    @param:Json(name = "watch_status")
    val watchStatus: String? = null,
    val favorite: Boolean = false,
    val score: Int? = null,
    val review: String? = null
)

fun StatusResponse.toDomain(): Status =
    Status(
        animeId,
        WatchStatus.fromRaw(watchStatus),
        favorite,
        score,
        review
    )
