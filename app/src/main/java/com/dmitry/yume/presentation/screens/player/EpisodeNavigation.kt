package com.dmitry.yume.presentation.screens.player

import com.dmitry.yume.domain.models.PlaybackCatalog
import com.dmitry.yume.domain.models.PlaybackEpisode

internal val PlaybackEpisode.isPlayable: Boolean
    get() = isAvailable && sources.any { it.voiceovers.isNotEmpty() }

data class EpisodeNavigation(
    val previousEpisodeId: Int?,
    val nextEpisodeId: Int?
)

fun PlaybackCatalog.navigationFor(
    selectedEpisodeNumber: Int
): EpisodeNavigation {
    val index = episodes.indexOfFirst {
        it.number == selectedEpisodeNumber
    }

    if (index == -1) {
        return EpisodeNavigation(
            previousEpisodeId = null,
            nextEpisodeId = null
        )
    }

    return EpisodeNavigation(
        previousEpisodeId = episodes.subList(0, index).lastOrNull { it.isPlayable }?.number,
        nextEpisodeId = episodes.subList(index + 1, episodes.size).firstOrNull { it.isPlayable }?.number
    )
}
