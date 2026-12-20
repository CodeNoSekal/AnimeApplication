package com.dmitry.yume.presentation.screens.collections

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.R
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType
import com.dmitry.yume.presentation.ui.theme.statusColor

@Composable
internal fun EmptyCollection(tab: CollectionTab, onSearchClick: () -> Unit) {
    val tint = tab.status?.let { colors.statusColor(it) } ?: colors.violet
    val (icon, hint) = when (tab) {
        CollectionTab.FAVORITES -> R.drawable.heart_24 to
            "Нажмите на сердечко на странице аниме, чтобы добавить его в избранное."
        CollectionTab.WATCHING -> R.drawable.play_24 to
            "Выберите «Смотрю» на странице аниме, чтобы оно появилось здесь."
        CollectionTab.PLANNED -> R.drawable.plus_small to
            "Отметьте аниме как «В планах», чтобы вернуться к нему позже."
        CollectionTab.COMPLETED -> R.drawable.eye_24 to
            "Здесь появятся аниме, которые вы отметите как «Просмотрено»."
        CollectionTab.DROPPED -> R.drawable.pause_24 to
            "Здесь появятся аниме, которые вы отметите как «Брошено»."
    }
    Column(
        Modifier.widthIn(max = 340.dp).verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painterResource(icon), null,
            Modifier.size(72.dp).background(tint.copy(alpha = 0.13f), CircleShape).padding(20.dp),
            tint = tint
        )
        Spacer(Modifier.height(18.dp))
        Text(
            if (tab == CollectionTab.FAVORITES) "В избранном пока пусто" else "Список пока пуст",
            style = YumeType.h2, color = colors.textPrimary, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(hint, style = YumeType.body, color = colors.textSecondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
        Button(onClick = onSearchClick, shape = RoundedCornerShape(14.dp), modifier = Modifier.heightIn(min = 48.dp)) {
            Icon(painterResource(R.drawable.search_24), null, Modifier.size(17.dp))
            Spacer(Modifier.width(8.dp))
            Text("Найти аниме", style = YumeType.bodyMedium)
        }
    }
}

@Preview(group = "Коллекции", locale = "ru", widthDp = 360)
@Composable
private fun EmptyCollectionPreview() {
    YumePreview { EmptyCollection(CollectionTab.PLANNED, {}) }
}
