package com.dmitry.yume.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import com.dmitry.yume.R
import com.dmitry.yume.domain.models.Anime
import com.dmitry.yume.presentation.screens.detail.formatAnimeDate

internal fun Anime.premiere(): String? {
    val date = airedOn?.trim()?.takeIf { it.isNotBlank() }
    val precision = when (airedOnPrecision) {
        "day", "month", "year" -> airedOnPrecision
        else -> if (date?.length == 7) "month" else "year"
    }
    val fullDate = if (date?.length == 7) "$date-01" else date
    return formatAnimeDate(fullDate, precision)
        ?: year?.takeIf { it > 0 }?.toString()
        ?: date?.takeIf { it.length == 4 && it.toIntOrNull() != null }
}

internal fun Anime.genreLine() = genres.orEmpty().map { it.trim() }
    .filter { it.isNotEmpty() }.distinct().joinToString(", ")

@Composable
internal fun Anime.episodeCount(): String? {
    if (kind == "movie") return null
    val available = episodesAvailable?.takeIf { it > 0 }
    val total = episodes?.takeIf { it > 0 }
    if (status == "ongoing") {
        if (available == null) return null
        return if (total != null && total >= available)
            pluralStringResource(R.plurals.episodes_of, total, available, total.toString())
        else pluralStringResource(R.plurals.episodes, available, available)
    }
    val count = total ?: available ?: return null
    return pluralStringResource(R.plurals.episodes, count, count)
}
