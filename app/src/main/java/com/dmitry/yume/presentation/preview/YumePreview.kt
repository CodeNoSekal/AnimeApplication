package com.dmitry.yume.presentation.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toDrawable
import coil3.annotation.ExperimentalCoilApi
import coil3.asImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import com.dmitry.yume.R
import com.dmitry.yume.presentation.ui.theme.YumeTheme

// Coil maps these preview-only addresses to packaged drawables.
internal const val DANDADAN = "preview://dandadan"
internal const val JJK = "preview://jjk"
internal const val FRIEREN = "preview://frieren"

@OptIn(ExperimentalCoilApi::class)
@Composable
fun YumePreview(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val handler = remember(context) {
        AsyncImagePreviewHandler { request ->
            val resource = when (request.data) {
                DANDADAN -> R.drawable.preview_dandadan
                JJK -> R.drawable.preview_jjk
                FRIEREN -> R.drawable.preview_frieren
                else -> null
            }
            val drawable = resource?.let { ContextCompat.getDrawable(context, it) }
                ?: 0xFF2A2833.toInt().toDrawable()
            drawable.asImage()
        }
    }

    YumeTheme {
        CompositionLocalProvider(LocalAsyncImagePreviewHandler provides handler) {
            Box(Modifier.background(YumeTheme.colors.surfaceBg)) {
                content()
            }
        }
    }
}
