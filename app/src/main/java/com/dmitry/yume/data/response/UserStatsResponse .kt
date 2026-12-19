package com.dmitry.yume.data.response

import com.dmitry.yume.domain.models.WatchStatus
import com.dmitry.yume.domain.models.LibraryStatusItem
import com.dmitry.yume.domain.models.UserStats
import com.dmitry.yume.domain.models.ProfileLibrary
import com.dmitry.yume.domain.models.ProfileWatch
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UserStatsResponse(
    val watch: ProfileWatchResponse,
    val library: ProfileLibraryResponse,
    val ratings: ProfileRatingResponse,
    val reviews: ProfileReviewResponse,
    @param:Json(name = "top_genres")
    val topGenres: List<MyGenreResponse>? = null,
)

@JsonClass(generateAdapter = true)
data class ProfileWatchResponse(
    @param:Json(name = "watched_hours")
    val watchedHours: Float,
    @param:Json(name = "last_watched_text")
    val lastWatchedText: String? = null,
)

@JsonClass(generateAdapter = true)
data class ProfileLibraryResponse(
    val total: Int,
    val watching: Int,
    val planned: Int,
    val completed: Int,
    val dropped: Int,
    val lists: List<LibraryStatusItemResponse>,
)

@JsonClass(generateAdapter = true)
data class LibraryStatusItemResponse(
    val key: String,
    val title: String,
    val count: Int = 0,
)

@JsonClass(generateAdapter = true)
data class ProfileRatingResponse(
    val count: Int,
    val average: Double? = null,
)


@JsonClass(generateAdapter = true)
data class ProfileReviewResponse(val count: Int = 0)

@JsonClass(generateAdapter = true)
data class MyGenreResponse(
    val name: String,
    val count: Int,
)

fun UserStatsResponse.toDomain() = UserStats(
    watch = ProfileWatch(
        watchedHours = watch.watchedHours.toInt(),
        lastWatchedText = watch.lastWatchedText.orEmpty()
    ),
    library = ProfileLibrary(
        total = library.total,
        watching = library.watching,
        planned = library.planned,
        completed = library.completed,
        dropped = library.dropped,
        lists = library.lists.map {
            LibraryStatusItem(watchStatus = WatchStatus.fromRaw(it.key), title = it.title, count = it.count) },
    ),
)
