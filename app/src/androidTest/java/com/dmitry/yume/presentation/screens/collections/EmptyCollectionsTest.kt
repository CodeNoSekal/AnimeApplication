package com.dmitry.yume.presentation.screens.collections

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.paging.PagingData
import com.dmitry.yume.domain.models.Anime
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EmptyCollectionsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun newAccountCanStartSearchingFromEmptyFavorites() {
        val lists = CollectionTab.entries.associateWith { MutableStateFlow(PagingData.empty<Anime>()) }
        var searchOpened = false
        compose.setContent {
            YumeTheme { CollectionsContent(lists, {}, { searchOpened = true }) }
        }
        compose.onNodeWithText("В избранном пока пусто").assertIsDisplayed()
        compose.onNodeWithText("Ничего не найдено").assertDoesNotExist()
        compose.onNodeWithText("Обновить").assertDoesNotExist()
        compose.onNodeWithText("Найти аниме").performClick()
        compose.runOnIdle { assertTrue(searchOpened) }
    }
}
