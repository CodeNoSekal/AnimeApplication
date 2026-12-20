package com.dmitry.yume.domain.models

data class Anime(
    val id: Int,
    val title: String?,
    val titleEn: String?,
    val posterUrl: String?,
    val year: Int?,
    val rating: Double?,
    val status: String? = null,
    val favorite: Boolean,

    val kind: String?,
    val episodes: Int?,
    val episodesAvailable: Int?,

    val genres: List<String>?,

    val watchStatus: WatchStatus? = null,
    val myScore: Int? = null,
    val airedOn: String? = null,
    val airedOnPrecision: String? = null,
    val tags: List<String> = emptyList(),
)
