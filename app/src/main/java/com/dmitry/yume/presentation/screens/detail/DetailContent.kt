package com.dmitry.yume.presentation.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import com.dmitry.yume.R
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.domain.models.AnimeDetailed
import com.dmitry.yume.presentation.preview.PreviewData
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.detail.StatusViewState
import com.dmitry.yume.presentation.screens.detail.components.AnimeInformation
import com.dmitry.yume.presentation.screens.detail.components.Description
import com.dmitry.yume.presentation.screens.detail.components.FavoriteButton
import com.dmitry.yume.presentation.screens.detail.components.Genres
import com.dmitry.yume.presentation.screens.detail.components.MainTitle
import com.dmitry.yume.presentation.screens.detail.components.OriginalTitle
import com.dmitry.yume.presentation.screens.detail.components.PlayButton
import com.dmitry.yume.presentation.screens.detail.components.Poster
import com.dmitry.yume.presentation.screens.detail.components.Rating
import com.dmitry.yume.presentation.screens.detail.components.Relations
import com.dmitry.yume.presentation.screens.detail.components.StatusButton

@Composable
fun DetailContent(
    animeData: AnimeDetailed,
    statusState: StatusViewState,
    onFavoriteClick: () -> Unit,
    onStatusClick: () -> Unit,
    onScoreClick: () -> Unit,
    onPlayClick: (Int) -> Unit,
    onRelationClick: (Int) -> Unit,
    onAllRelationsClick: () -> Unit,
    onRetryPersonal: () -> Unit,
    isSaving: Boolean = false,
    onLoginClick: () -> Unit = {},
    onLabelClick: (String, Boolean) -> Unit = { _, _ -> },
) {
    val guest = statusState == StatusViewState.Guest
    val personal = (statusState as? StatusViewState.Success)?.status
    val actionsEnabled = personal != null && !isSaving
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Poster(animeData.posterUrl)
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            MainTitle(animeData.title)
            if (!animeData.titleEn.isNullOrBlank() && animeData.titleEn != animeData.title) OriginalTitle(animeData.titleEn)
        }
        if (!guest) Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FavoriteButton(onFavoriteClick, statusState, enabled = actionsEnabled)
            Box(Modifier.weight(1f)) {
                StatusButton(onStatusClick, statusState, enabled = actionsEnabled)
            }
        }
        if (statusState is StatusViewState.Error) {
            TextButton(onClick = onRetryPersonal) { Text("Повторить загрузку личных данных") }
        }
        PlayButton(onPlayClick, animeData)
        if (guest) GuestActions(animeData.rating, onLoginClick)
        Description(animeData.description)
        AnimeInformation(animeData)
        Genres(animeData.genres, animeData.tags, onLabelClick)
        if (!guest) {
            Spacer(Modifier.height(4.dp))
            Rating(animeData.rating, personal?.score, actionsEnabled, onScoreClick)
        }
        if (animeData.relations.distinctBy { it.id }.size > 1) {
            Spacer(Modifier.height(4.dp))
            Relations(
                items = animeData.relations,
                modifier = Modifier.padding(horizontal = 14.dp),
                currentTitleId = animeData.id,
                onItemClick = onRelationClick,
                onShowAllClick = onAllRelationsClick
            )
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Preview(group = "Тайтл", locale = "ru", widthDp = 360)
@Composable
private fun DetailContentPreview() {
    YumePreview {
        DetailContent(PreviewData.detail, StatusViewState.Success(PreviewData.personal), {}, {}, {}, {}, {}, {}, {})
    }
}

@Composable
private fun GuestActions(rating: Double?, onLoginClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        rating?.takeIf { it > 0 }?.let {
            Icon(painterResource(R.drawable.star_24), "Рейтинг", Modifier.size(16.dp), tint = colors.rating)
            Text("%.1f".format(it), style = YumeType.bodyMedium, color = colors.textPrimary)
        }
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onLoginClick) {
            Text("Войти, чтобы добавить в список", style = YumeType.sm, color = colors.textSecondary)
        }
    }
}

@Preview(group = "Тайтл", locale = "ru", widthDp = 360)
@Composable
private fun GuestActionsPreview() {
    YumePreview { GuestActions(8.7, {}) }
}
