package com.dmitry.yume.data.request

import com.dmitry.yume.domain.models.SearchOptions
import com.dmitry.yume.domain.models.WatchStatus
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlin.Int
import kotlin.collections.List

@JsonClass(generateAdapter = true)
data class OptionsRequest(
    @param:Json(name = "genre_ids")
    val genreIds: List<Int>?,
    @param:Json(name = "exclude_genre_ids")
    val excludeGenreIds: List<Int>?,
    @param:Json(name = "year_from")
    val yearFrom: Int?,
    @param:Json(name = "year_to")
    val yearTo: Int?,
    @param:Json(name = "statuses")
    val statuses: List<String>?,
    @param:Json(name = "exclude_statuses")
    val excludeStatuses: List<String>?,
    @param:Json(name = "kinds")
    val kinds: List<String>?,
    @param:Json(name = "exclude_kinds")
    val excludeKinds: List<String>?,
    @param:Json(name = "min_rating")
    val minRating: Double?,
    @param:Json(name = "max_rating")
    val maxRating: Double?,
    @param:Json(name = "watch_statuses")
    val watchStatuses: List<String>?,
    @param:Json(name = "exclude_watch_statuses")
    val excludeWatchStatuses: List<String>?,
    @param:Json(name = "sort")
    val sort: String = "rating",
    @param:Json(name = "order")
    val order: String = "desc",
    @param:Json(name = "tag_ids") val tagIds: List<Int>? = null,
    @param:Json(name = "exclude_tag_ids") val excludeTagIds: List<Int>? = null,
    @param:Json(name = "any_genre") val anyGenre: Boolean = false,
    @param:Json(name = "any_tag") val anyTag: Boolean = false,
) {
    companion object {
        fun from(options: SearchOptions): OptionsRequest =
            OptionsRequest(
                genreIds = options.genreIds.takeIf { it.isNotEmpty() },
                excludeGenreIds = options.excludeGenreIds.takeIf { it.isNotEmpty() },
                tagIds = options.tagIds.takeIf { it.isNotEmpty() },
                excludeTagIds = options.excludeTagIds.takeIf { it.isNotEmpty() },
                anyGenre = options.anyGenre,
                anyTag = options.anyTag,
                yearFrom = options.yearFrom,
                yearTo = options.yearTo,
                statuses = options.statuses.takeIf { it.isNotEmpty() },
                excludeStatuses = options.excludeStatuses.takeIf { it.isNotEmpty() },
                kinds = options.kinds.takeIf { it.isNotEmpty() },
                excludeKinds = options.excludeKinds.takeIf { it.isNotEmpty() },
                minRating = options.minRating,
                maxRating = options.maxRating,
                watchStatuses = options.watchStatuses.map { it.raw }.takeIf { it.isNotEmpty() },
                excludeWatchStatuses = options.excludeWatchStatuses.map { it.raw }.takeIf { it.isNotEmpty() },
                sort = options.sort,
                order = options.order,
            )
    }
}

