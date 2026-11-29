package com.dmitry.yume.presentation.screens.profile.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.domain.models.User
import com.dmitry.yume.presentation.preview.PreviewImages
import com.dmitry.yume.presentation.screens.profile.ProfilePreviewData
import com.dmitry.yume.presentation.screens.profile.components.Glowing
import com.dmitry.yume.presentation.screens.profile.main.components.ProfileActionsTopBar
import com.dmitry.yume.presentation.screens.profile.main.components.VerificationCard
import com.dmitry.yume.presentation.ui.theme.YumeTheme

@Composable
fun UnverifiedProfileContent(
    user: User,
    onEditClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onVerificationClick: () -> Unit,
    onRefresh: () -> Unit,
    isRefreshing: Boolean,
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            ProfileActionsTopBar(
                onEditClick = onEditClick,
                onSettingsClick = onSettingsClick,
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ){ innerPadding ->
        Box(
            modifier = Modifier
                .padding(bottom = innerPadding.calculateBottomPadding())
                .fillMaxSize()
        ){
            Glowing()

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp)
                        .verticalScroll(scrollState)
                ) {
                    UserContent(
                        user = user
                    )

                    VerificationCard(
                        email = user.email,
                        onVerificationClick = onVerificationClick
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14131A)
@Composable
private fun ProfileContentPreview() {
    YumeTheme {
        PreviewImages {
            UnverifiedProfileContent(
                user = ProfilePreviewData.user,
                onEditClick = {},
                onSettingsClick = {},
                onVerificationClick = {},
                onRefresh = { },
                isRefreshing = false,
            )
        }
    }
}