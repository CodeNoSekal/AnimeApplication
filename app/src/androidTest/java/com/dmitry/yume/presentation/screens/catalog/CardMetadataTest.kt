package com.dmitry.yume.presentation.screens.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.dmitry.yume.presentation.components.list.ListItemCard
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.screens.exploration.components.sections.Sections
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import org.junit.Rule
import org.junit.Test

class CardMetadataTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun cardsShowStatusEpisodesAndYearWithoutMonth() {
        val announcement = PreviewData.heroes.first().copy(
            year = null, airedOn = "2027-04-12", airedOnPrecision = "day"
        )
        compose.setContent {
            YumeTheme {
                Column {
                    ListItemCard(announcement, {})
                    PreviewData.heroes.drop(1).forEach { ListItemCard(it, {}) }
                }
            }
        }
        compose.onNodeWithText("Анонс · 12 серий · 2027").assertExists()
        compose.onNodeWithText("Онгоинг · 7 из 12 серий · 2026").assertExists()
        compose.onNodeWithText("Вышел · 28 серий · 2023").assertExists()
    }

    @Test
    fun bothSectionsRenderWithoutPosters() {
        val pair = PreviewData.sections.take(2).map { it.copy(posters = emptyList()) }
        compose.setContent { YumeTheme { Sections(sections = pair, onSectionClick = {}) } }
        pair.forEach { compose.onNodeWithText(it.title).assertExists() }
    }
}
