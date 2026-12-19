package com.dmitry.yume.presentation.screens.profile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.dmitry.yume.presentation.screens.profile.main.GuestContent
import com.dmitry.yume.presentation.screens.profile.main.components.cards.TotalCard
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GuestScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun listsPrompt() = checkActions(true)
    @Test fun guestProfile() = checkActions(false)

    @Test fun newlyAddedTitleLeavesOtherListsEmpty() {
        val library = ProfilePreviewData.newUserStats.library
        val firstTitle = library.copy(total = 1, watching = 1,
            lists = library.lists.mapIndexed { index, item -> item.copy(count = if (index == 0) 1 else 0) })
        compose.setContent { YumeTheme { TotalCard(data = firstTitle) } }
        compose.onNodeWithText("1").assertIsDisplayed()
    }

    private fun checkActions(lists: Boolean) {
        val events = mutableListOf<String>()
        compose.setContent {
            YumeTheme {
                GuestContent({ events += "login" }, { events += "register" }, lists)
            }
        }
        compose.onNodeWithText(if (lists) "Войдите, чтобы открыть списки" else "Ваш профиль в Yume")
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Войти").performScrollTo().performClick()
        compose.onNodeWithText("Создать аккаунт").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(listOf("login", "register"), events) }
    }
}
