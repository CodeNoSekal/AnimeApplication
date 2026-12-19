package com.dmitry.yume.presentation.screens.player

import com.dmitry.yume.domain.models.PlaybackEpisode
import com.dmitry.yume.domain.models.PlaybackCatalog
import com.dmitry.yume.domain.models.Provider
import com.dmitry.yume.domain.models.VideoQuality
import com.dmitry.yume.domain.models.PlaybackSource
import com.dmitry.yume.domain.models.Voiceover
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackTest {

    @Test
    fun `returns error when there are no available episodes`() {
        val result = selectPlayback(
            playerData(episode(isAvailable = false))
        )

        assertError(result, "Нет доступных эпизодов")
    }

    @Test
    fun `returns error when selected episode has no sources`() {
        val result = selectPlayback(
            playerData(episode(sources = emptyList()))
        )

        assertError(result, "Нет доступных эпизодов")
    }

    @Test
    fun `returns error when every source has no voiceovers`() {
        val result = selectPlayback(
            playerData(
                episode(
                    sources = listOf(
                        PlaybackSource(Provider.Libria, emptyList()),
                        PlaybackSource(Provider.Kodik, emptyList())
                    )
                )
            )
        )

        assertError(result, "Нет доступных озвучек")
    }

    @Test
    fun `falls back to first source when preferred source is unavailable`() {
        val result = selectPlayback(
            playerData(
                episode(
                    sources = listOf(
                        PlaybackSource(
                            provider = Provider.Libria,
                            voiceovers = listOf(voiceover(id = 1))
                        ),
                        PlaybackSource(
                            provider = Provider.Kodik,
                            voiceovers = listOf(voiceover(id = 2))
                        )
                    )
                )
            ),
            PlaybackPreference(
                episodeNumber = 1,
                sourceProvider = Provider.Unknown("missing"),
                voiceoverId = 2,
                quality = VideoQuality.FHD,
                positionMs = 12_000L
            )
        )

        val resolved = result as PlaybackResolution.Success
        assertEquals(Provider.Libria, resolved.sourceProvider)
        assertEquals(1, resolved.voiceoverId)
        assertEquals(12_000L, resolved.positionMs)
    }

    @Test
    fun `falls back to first voiceover when preferred voiceover is unavailable`() {
        val result = selectPlayback(
            playerData(
                episode(
                    sources = listOf(
                        PlaybackSource(
                            provider = Provider.Libria,
                            voiceovers = listOf(voiceover(id = 1))
                        )
                    )
                )
            ),
            PlaybackPreference(
                episodeNumber = 1,
                sourceProvider = Provider.Libria,
                voiceoverId = 99,
                quality = VideoQuality.FHD,
                positionMs = 0L
            )
        )

        val resolved = result as PlaybackResolution.Success
        assertEquals(1, resolved.voiceoverId)
        assertEquals("Voiceover 1", resolved.voiceover)
    }

    @Test
    fun `resets position when saved episode is no longer available`() {
        val result = selectPlayback(
            playerData(
                episode(id = 1, isAvailable = false),
                episode(
                    id = 2,
                    sources = listOf(
                        PlaybackSource(
                            Provider.Libria,
                            listOf(voiceover(id = 2))
                        )
                    )
                )
            ),
            PlaybackPreference(
                episodeNumber = 1,
                sourceProvider = Provider.Libria,
                voiceoverId = 1,
                quality = VideoQuality.FHD,
                positionMs = 25_000L
            )
        )

        val resolved = result as PlaybackResolution.Success
        assertEquals(2, resolved.episodeNumber)
        assertEquals(0L, resolved.positionMs)
    }

    @Test
    fun `navigation skips unreleased episodes and episodes without playable audio in both directions`() {
        val catalog = playerData(
            episode(id = 1),
            episode(id = 2, isAvailable = false),
            episode(id = 3, sources = emptyList()),
            episode(id = 4, sources = listOf(PlaybackSource(Provider.Kodik, emptyList()))),
            episode(id = 5)
        )

        assertEquals(EpisodeNavigation(null, 5), catalog.navigationFor(1))
        assertEquals(EpisodeNavigation(1, null), catalog.navigationFor(5))
        assertEquals(EpisodeNavigation(null, null), catalog.navigationFor(99))
    }

    @Test
    fun `empty preferred source falls back without losing the episode position`() {
        val catalog = playerData(episode(sources = listOf(
            PlaybackSource(Provider.Kodik, emptyList()),
            PlaybackSource(Provider.Libria, listOf(voiceover(3)))
        )))
        val saved = PlaybackPreference(1, Provider.Kodik, 2, VideoQuality.HD, 5_000L)
        val result = selectPlayback(catalog, saved) as PlaybackResolution.Success
        assertEquals(Provider.Libria, result.sourceProvider)
        assertEquals(3, result.voiceoverId)
        assertEquals(5_000L, result.positionMs)
    }

    @Test
    fun `resume skips episodes with empty sources and resets the position`() {
        val catalog = playerData(episode(id = 1, sources = emptyList()), episode(id = 2))
        val saved = PlaybackPreference(1, null, null, null, 5_000L)
        val result = selectPlayback(catalog, saved) as PlaybackResolution.Success
        assertEquals(2, result.episodeNumber)
        assertEquals(0L, result.positionMs)
    }

    @Test
    fun `episode navigation follows actual sparse list order`() {
        val data = playerData(
            episode(id = 1),
            episode(id = 4),
            episode(id = 9)
        )

        val navigation = data.navigationFor(selectedEpisodeNumber = 4)

        assertEquals(1, navigation.previousEpisodeId)
        assertEquals(9, navigation.nextEpisodeId)
    }

    private fun assertError(result: PlaybackResolution, message: String) {
        assertTrue(result is PlaybackResolution.Error)
        assertEquals(message, (result as PlaybackResolution.Error).message)
    }

    private fun playerData(vararg episodes: PlaybackEpisode) = PlaybackCatalog(
        animeId = 10,
        title = "Test",
        episodesTotal = episodes.size,
        episodesAvailable = episodes.count { it.isAvailable },
        hasKodik = true,
        hasLibria = true,
        episodes = episodes.toList()
    )

    private fun episode(
        id: Int = 1,
        isAvailable: Boolean = true,
        sources: List<PlaybackSource> = listOf(
            PlaybackSource(
                Provider.Libria,
                listOf(voiceover(id = 1))
            )
        )
    ) = PlaybackEpisode(
        number = id,
        title = null,
        airDate = "",
        isAvailable = isAvailable,
        sources = sources
    )

    private fun voiceover(
        id: Int,
    ) = Voiceover(
        id = id,
        name = "Voiceover $id",
        maxQuality = VideoQuality.Unknown,
        logoUrl = "",
    )
}
