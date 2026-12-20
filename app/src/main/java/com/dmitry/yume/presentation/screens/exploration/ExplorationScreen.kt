package com.dmitry.yume.presentation.screens.exploration

import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.dmitry.yume.domain.models.AppError
import com.dmitry.yume.presentation.components.SkeletonBlock
import com.dmitry.yume.presentation.ui.theme.YumeType
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dmitry.yume.domain.models.Season
import com.dmitry.yume.domain.models.Section
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.ErrorScreen

@Composable
fun ExplorationScreen(
    onSearchClick: () -> Unit,
    viewModel: ExplorationViewModel = hiltViewModel(),
    onSeasonClick: (Season) -> Unit,
    onSectionClick: (Section) -> Unit,
) {
    val exploreState by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { ExplorationTopBar(onSearchClick) }
    ) { innerPadding ->
        when (val state = exploreState) {
            is ExplorationViewState.Loading -> ExploreLoading(Modifier.padding(innerPadding))

            is ExplorationViewState.Success -> {
                if (state.exploreData.seasons.isEmpty() && state.exploreData.sections.isEmpty()) {
                    Column(Modifier.fillMaxSize().padding(innerPadding),
                        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Подборок пока нет", style = YumeType.bodyMedium)
                        TextButton(onClick = viewModel::load) { Text("Обновить") }
                    }
                } else ExplorationContent(
                    modifier = Modifier.padding(top = innerPadding.calculateTopPadding()),
                    exploreData = state.exploreData,
                    onSeasonClick = onSeasonClick,
                    onSectionClick = onSectionClick,
                )
            }

            is ExplorationViewState.Error -> {
                ErrorScreen(
                    modifier = Modifier.padding(innerPadding),
                    title = "Не удалось загрузить подборки",
                    message = if (state.error == AppError.NoConnection) "Проверьте подключение к интернету"
                        else "Попробуйте ещё раз чуть позже",
                    onRetry = viewModel::load
                )
            }
        }
    }
}


@Composable
internal fun ExploreLoading(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(12.dp).clearAndSetSemantics {
        contentDescription = "Загрузка подборок"
    }, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SkeletonBlock(Modifier.fillMaxWidth().height(170.dp), cornerRadius = 20.dp)
        SkeletonBlock(Modifier.align(Alignment.CenterHorizontally).width(46.dp).height(6.dp))
        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SkeletonBlock(Modifier.weight(1f).height(236.dp), cornerRadius = 18.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(2) { SkeletonBlock(Modifier.fillMaxWidth().height(112.dp), cornerRadius = 18.dp) }
                }
            }
        }
    }
}

@Preview(group = "Подборки", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun ExploreLoadingPreview() {
    YumePreview { ExploreLoading() }
}

@Preview(group = "Подборки", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun ExplorationScreenPreview() {
    YumePreview {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = { ExplorationTopBar({ }) }
        ) { innerPadding ->
            ExplorationContent(
                modifier = Modifier.padding(top = innerPadding.calculateTopPadding()),
                exploreData = PreviewData.explore,
                onSeasonClick = {},
                onSectionClick = {},
            )
        }
    }
}