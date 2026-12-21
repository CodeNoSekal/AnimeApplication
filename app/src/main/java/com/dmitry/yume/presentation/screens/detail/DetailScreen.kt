package com.dmitry.yume.presentation.screens.detail

import com.dmitry.yume.presentation.screens.WatchAccessScreen
import com.dmitry.yume.domain.models.WatchRestriction
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.domain.models.AnimeDetailed
import com.dmitry.yume.domain.models.WatchStatus
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.detail.components.Background
import com.dmitry.yume.presentation.screens.detail.components.ScorePickerContent
import com.dmitry.yume.presentation.screens.detail.components.StatusPickerContent
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    onBackClick: () -> Unit,
    onPlayClick: (Int) -> Unit,
    animeData: AnimeDetailed,
    statusState: StatusViewState,
    onStatusSelected: (WatchStatus?) -> Unit,
    onFavoriteClick: () -> Unit,
    onRelationClick: (Int) -> Unit,
    actionState: DetailActionState,
    scoreEditor: ScoreEditorState,
    onScoreClick: () -> Unit,
    onScoreDismiss: () -> Unit,
    onScoreSave: (Int?) -> Unit,
    onErrorDismiss: () -> Unit,
    onRetryPersonal: () -> Unit,
    onLoginClick: () -> Unit = {},
    onLabelClick: (String, Boolean) -> Unit = { _, _ -> },
) {
    var showPlatforms by rememberSaveable(animeData.id) { mutableStateOf(false) }
    var showStatusSheet by rememberSaveable(animeData.id) { mutableStateOf(false) }
    var showAllRelations by rememberSaveable(animeData.id) { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()
    val startFadePx = with(LocalDensity.current) { 300.dp.toPx() }
    val fadeDistancePx = with(LocalDensity.current) { 30.dp.toPx() }
    val topBarAlpha by remember(startFadePx, fadeDistancePx) {
        derivedStateOf { ((scrollState.value - startFadePx) / fadeDistancePx).coerceIn(0f, 1f) }
    }
    LaunchedEffect(actionState.error, scoreEditor.isOpen) {
        if (!scoreEditor.isOpen) actionState.error?.let {
            snackbar.showSnackbar(it)
            onErrorDismiss()
        }
    }
    if (showPlatforms && animeData.showWatchOptions) {
        BackHandler { showPlatforms = false }
        WatchAccessScreen(WatchRestriction.Regional(animeData.watchLinks)) { showPlatforms = false }
        return
    }
    BackHandler(enabled = showAllRelations) { showAllRelations = false }
    if (showAllRelations) {
        RelationsScreen(
            items = animeData.relations,
            currentTitleId = animeData.id,
            onBackClick = { showAllRelations = false },
            onItemClick = onRelationClick
        )
        return
    }
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { DetailTopBar(onBackClick, topBarAlpha) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { innerPadding ->
        Column(
            Modifier.fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(scrollState)
        ) {
            Box(Modifier.fillMaxWidth()) {
                Background(animeData.posterUrl)
                DetailContent(
                    animeData = animeData,
                    statusState = statusState,
                    onFavoriteClick = onFavoriteClick,
                    onStatusClick = { showStatusSheet = true },
                    onScoreClick = onScoreClick,
                    onPlayClick = { if (animeData.showWatchOptions) showPlatforms = true else onPlayClick(it) },
                    onRelationClick = onRelationClick,
                    onAllRelationsClick = { showAllRelations = true },
                    onRetryPersonal = onRetryPersonal,
                    onLoginClick = onLoginClick,
                    onLabelClick = onLabelClick,
                    isSaving = actionState.isSaving
                )
            }
        }
    }
    if (showStatusSheet && statusState is StatusViewState.Success) {
        ModalBottomSheet(
            onDismissRequest = { showStatusSheet = false },
            containerColor = colors.surfaceCard,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            StatusPickerContent(
                statusState.status,
                onStatusSelected = {
                    showStatusSheet = false
                    onStatusSelected(it)
                },
                enabled = !actionState.isSaving
            )
        }
    }
    if (scoreEditor.isOpen) {
        ModalBottomSheet(
            onDismissRequest = onScoreDismiss,
            containerColor = colors.surfaceCard,
            sheetGesturesEnabled = !actionState.isSaving,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            ScorePickerContent(
                title = animeData.title ?: animeData.titleEn,
                initialScore = scoreEditor.initialScore,
                isSaving = actionState.isSaving,
                error = actionState.error,
                onSave = onScoreSave
            )
        }
    }
}

@Preview(group = "Тайтл", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun DetailPreview() = PreviewDetail(StatusViewState.Success(PreviewData.personal))

@Preview(name = "Без авторизации", group = "Тайтл", locale = "ru", widthDp = 360, heightDp = 960)
@Composable
private fun GuestDetailPreview() = PreviewDetail(StatusViewState.Guest)

@Composable
private fun PreviewDetail(status: StatusViewState) {
    YumePreview {
        DetailScreen(
            onBackClick = {},
            onPlayClick = {},
            animeData = PreviewData.detail,
            statusState = status,
            onStatusSelected = {},
            onFavoriteClick = {},
            onRelationClick = {},
            actionState = DetailActionState(),
            scoreEditor = ScoreEditorState(),
            onScoreClick = {},
            onScoreDismiss = {},
            onScoreSave = {},
            onErrorDismiss = {},
            onRetryPersonal = {},
        )
    }
}
