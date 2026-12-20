package com.dmitry.yume.presentation.screens.catalog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.dmitry.yume.presentation.screens.detail.components.Genres
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LabelChipsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun overflowExpandsAndKeepsLabelType() {
        var selection: Pair<String, Boolean>? = null
        compose.setContent {
            YumeTheme {
                Box(Modifier.width(270.dp)) {
                    Genres(listOf("Фэнтези", "Сёнен"), listOf("Алхимия", "Военное", "Взросление", "Дружба")) { name, tag ->
                        selection = name to tag
                    }
                }
            }
        }
        compose.onNodeWithText("Фэнтези").performClick()
        compose.runOnIdle { assertEquals("Фэнтези" to false, selection) }
        compose.onNodeWithText("Дружба").assertIsNotDisplayed()
        val hidden = listOf("Фэнтези", "Сёнен", "Алхимия", "Военное", "Взросление", "Дружба")
            .count { !compose.onNodeWithText(it).isDisplayed() }
        compose.onNodeWithText("ещё $hidden").assertIsDisplayed().performClick()
        compose.onNodeWithText("Дружба").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals("Дружба" to true, selection) }
        compose.onNodeWithText("Свернуть").performClick()
        compose.onNodeWithText("ещё $hidden").assertIsDisplayed()
    }
}
