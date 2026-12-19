package com.dmitry.yume.presentation.screens.player

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.screens.player.screen.components.EpisodePickerContent
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class EpisodePickerTest {
    @get:Rule val compose = createComposeRule()

    @Test fun onlyOtherPlayableEpisodesCanBeSelected() {
        val catalog = PreviewData.playbackCatalog
        val episode = catalog.episodes.first()
        val items = listOf(
            episode.copy(number = 1),
            episode.copy(number = 2, isAvailable = false),
            episode.copy(number = 3, sources = emptyList()),
            episode.copy(number = 4)
        )
        val selected = mutableListOf<Int>()
        compose.setContent {
            YumeTheme {
                EpisodePickerContent(
                    catalog.copy(episodes = items),
                    PlaybackViewState(selectedEpisodeNumber = 1),
                    onEpisodeSelected = { selected += it }
                )
            }
        }
        for (number in 1..3) {
            compose.onNodeWithText("Серия $number").assertIsNotEnabled()
        }
        compose.onNodeWithText("Серия 4").assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(listOf(4), selected) }
    }
}
