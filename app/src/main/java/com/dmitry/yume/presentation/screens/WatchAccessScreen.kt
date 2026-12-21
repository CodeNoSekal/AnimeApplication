package com.dmitry.yume.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.dmitry.yume.domain.models.WatchLink
import com.dmitry.yume.domain.models.WatchRestriction
import com.dmitry.yume.presentation.components.BackTopBar
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType
import kotlinx.coroutines.launch

@Composable
internal fun WatchAccessScreen(access: WatchRestriction, onBack: () -> Unit) {
    val links = (access as? WatchRestriction.Regional)?.links.orEmpty()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val handler = LocalUriHandler.current
    Scaffold(
        topBar = { BackTopBar(if (links.isEmpty()) "Доступ к просмотру" else "Где смотреть", onBack) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, if (links.isEmpty()) Alignment.CenterVertically else Alignment.Top)
        ) {
            if (links.isEmpty()) {
                Icon(Icons.Outlined.Lock, null,
                    Modifier.size(72.dp).background(colors.accent.copy(alpha = .14f), CircleShape).padding(18.dp),
                    tint = colors.accent)
                val forbidden = access == WatchRestriction.Forbidden
                Text(if (forbidden) "Тайтл недоступен" else "Просмотр недоступен", style = YumeType.h2)
                Text(
                    if (forbidden) "Описание и просмотр этого аниме недоступны в вашей стране."
                    else "В вашей стране просмотр ограничен. Ссылок на официальные площадки пока нет.",
                    style = YumeType.bodyMedium, color = colors.textSecondary, textAlign = TextAlign.Center
                )
                TextButton(onClick = onBack) { Text("Вернуться назад") }
            } else {
                Text("Выберите площадку для просмотра аниме. Ссылка откроется в приложении сервиса или браузере.",
                    Modifier.fillMaxWidth().padding(bottom = 8.dp), style = YumeType.bodyMedium, color = colors.textSecondary)
                links.forEach { link ->
                    Surface(
                        onClick = {
                            try {
                                handler.openUri(link.url)
                            } catch (_: Exception) {
                                scope.launch { snackbar.showSnackbar("Не удалось открыть ссылку. Проверьте, установлен ли браузер.") }
                            }
                        },
                        shape = RoundedCornerShape(16.dp), color = colors.surfaceRaised
                    ) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(colors.accent.copy(alpha = .16f)),
                                contentAlignment = Alignment.Center) {
                                Text(link.provider.take(1).uppercase(), style = YumeType.h3, color = colors.accent)
                                if (link.logo != null) AsyncImage(link.logo, null, Modifier.fillMaxSize())
                            }
                            Text(link.provider, Modifier.weight(1f), style = YumeType.bodyMedium, color = colors.textPrimary)
                            Icon(Icons.AutoMirrored.Outlined.OpenInNew, null, Modifier.size(20.dp), tint = colors.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Preview(locale = "ru", widthDp = 360, heightDp = 680)
@Composable
private fun ForbiddenPreview() {
    YumePreview { WatchAccessScreen(WatchRestriction.Forbidden) {} }
}

@Preview(locale = "ru", widthDp = 360, heightDp = 680)
@Composable
private fun PlatformsPreview() {
    YumePreview {
        WatchAccessScreen(WatchRestriction.Regional(listOf(WatchLink("Кинопоиск", "https://example.org")))) {}
    }
}
