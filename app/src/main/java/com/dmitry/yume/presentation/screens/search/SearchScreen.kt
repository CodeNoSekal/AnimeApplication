package com.dmitry.yume.presentation.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.dmitry.yume.R
import com.dmitry.yume.domain.models.Anime
import com.dmitry.yume.presentation.components.list.AnimeList
import com.dmitry.yume.presentation.components.list.ListItemCard
import com.dmitry.yume.presentation.components.list.ListItemPlaceholder
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.preview.rememberPreviewAnime
import com.dmitry.yume.presentation.ui.theme.YumeTheme
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun SearchScreen(
    onItemClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val state by viewModel.query.collectAsStateWithLifecycle()
    val result = viewModel.searchResult.collectAsLazyPagingItems()
    val history by viewModel.history.collectAsStateWithLifecycle()
    SearchContent(
        state = state,
        result = result,
        history = history,
        onItemClick = onItemClick,
        onBackClick = onBackClick,
        onQueryChange = viewModel::onQueryChange,
        onClearQuery = viewModel::clearQuery,
        onClearHistory = viewModel::clearHistory,
        onRemoveFromHistory = viewModel::removeFromHistory,
        onAddToHistory = viewModel::addToHistory,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchContent(
    state: TextFieldValue,
    result: LazyPagingItems<Anime>,
    history: SearchHistoryViewState,
    onItemClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    onQueryChange: (TextFieldValue) -> Unit,
    onClearQuery: () -> Unit,
    onClearHistory: () -> Unit,
    onRemoveFromHistory: (Int) -> Unit,
    onAddToHistory: (Int) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    var restoreKeyboard by rememberSaveable { mutableStateOf(true) }
    val keyboard = LocalSoftwareKeyboardController.current
    val isPreview = LocalInspectionMode.current
    val isKeyboardVisible = WindowInsets.isImeVisible

    LaunchedEffect(Unit) {
        if (restoreKeyboard && !isPreview) {
            focusRequester.requestFocus()
            keyboard?.show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick
            ) {
                Icon(
                    painterResource(R.drawable.arrow_small_left_24),
                    contentDescription = "Назад"
                )
            }
            BasicTextField(
                value = state,
                onValueChange = onQueryChange,
                singleLine = true,
                keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                textStyle = YumeType.body.copy(
                    color = YumeTheme.colors.textPrimary
                ),
                cursorBrush = SolidColor(YumeTheme.colors.accent),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f),
                            contentAlignment = Alignment.CenterStart,
                        ){
                            innerTextField()
                            if (state.text.isEmpty()){
                                Text(
                                    text = "Поиск аниме...",
                                    style = YumeType.body.copy(
                                        color = YumeTheme.colors.textPrimary
                                    )
                                )
                            }
                        }

                        if (state.text.isNotEmpty()){
                            IconButton(
                                onClick = onClearQuery
                            ) {
                                Icon(
                                    painterResource(R.drawable.cross_24),
                                    contentDescription = "Очистить запрос",
                                    Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            )
        }

        val listState = androidx.compose.runtime.key(state.text.trim()) { rememberLazyListState() }

        if (state.text.isBlank()) {
            if (history.isLoading) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    userScrollEnabled = false,
                ) {
                    items(count = 6) { ListItemPlaceholder() }
                }
            } else if (history.items.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("История", style = YumeType.h2, modifier = Modifier.weight(1f))
                    TextButton(onClick = onClearHistory) { Text(
                        text = "Очистить",
                        style = YumeType.body,
                        color = colors.textMuted
                    ) }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(history.items, key = { it.id }) { anime ->
                        ListItemCard(
                            anime = anime,
                            onItemClick = { id ->
                                restoreKeyboard = isKeyboardVisible
                                onItemClick(id)
                            },
                            action = {
                                IconButton(onClick = { onRemoveFromHistory(anime.id) }) {
                                    Icon(
                                        painterResource(R.drawable.cross_24),
                                        contentDescription = "Удалить из истории",
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            },
                        )
                    }
                }
            }
        } else {
            AnimeList(
                state = listState,
                animeItems = result,
                onItemClick = { id ->
                    restoreKeyboard = isKeyboardVisible
                    onAddToHistory(id)
                    onItemClick(id)
                },
                contentPadding = PaddingValues(0.dp)
            )
        }
    }

}

@Preview(group = "Поиск", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun SearchResultsPreview() {
    YumePreview {
        SearchContent(
            state = TextFieldValue("Магическая битва"),
            result = rememberPreviewAnime(PreviewData.searchResults).collectAsLazyPagingItems(),
            history = SearchHistoryViewState(PreviewData.listCards.take(3), isLoading = false),
            onItemClick = {},
            onBackClick = {},
            onQueryChange = {},
            onClearQuery = {},
            onClearHistory = {},
            onRemoveFromHistory = {},
            onAddToHistory = {},
        )
    }
}

@Preview(group = "Поиск", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun SearchHistoryPreview() {
    YumePreview {
        SearchContent(
            state = TextFieldValue(""),
            result = rememberPreviewAnime(PreviewData.searchResults).collectAsLazyPagingItems(),
            history = SearchHistoryViewState(PreviewData.listCards.take(3), isLoading = false),
            onItemClick = {},
            onBackClick = {},
            onQueryChange = {},
            onClearQuery = {},
            onClearHistory = {},
            onRemoveFromHistory = {},
            onAddToHistory = {},
        )
    }
}
