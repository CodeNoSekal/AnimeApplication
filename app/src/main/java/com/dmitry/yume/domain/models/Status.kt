package com.dmitry.yume.domain.models

data class Status(
    val animeId: Int,
    val watchStatus: WatchStatus?,
    val favorite: Boolean,
    val score: Int?,
    val review: String?
)