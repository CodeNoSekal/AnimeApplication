package com.dmitry.yume.domain.models

enum class WatchStatus(
    val raw: String,
) {
    Watching("watching"),
    Planned("planned"),
    Completed("completed"),
    Dropped("dropped");

    companion object {
        fun fromRaw(raw: String?): WatchStatus? = entries.firstOrNull { it.raw == raw }
    }
}