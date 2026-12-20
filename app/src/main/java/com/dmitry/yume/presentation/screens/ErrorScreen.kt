package com.dmitry.yume.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Scaffold
import androidx.compose.material3.CircularProgressIndicator
import com.dmitry.yume.presentation.components.BackTopBar
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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

@Composable
internal fun PageStatus(
    page: String,
    onBack: () -> Unit,
    title: String? = null,
    message: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    Scaffold(topBar = { BackTopBar(page, onBack) }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            if (title == null) CircularProgressIndicator()
            else ErrorScreen(title = title, message = message, onRetry = onRetry)
        }
    }
}

@Preview(group = "Плеер", locale = "ru", widthDp = 360, heightDp = 640)
@Composable
private fun PlayerLoadingPreview() {
    YumePreview { PageStatus("Плеер", {}) }
}

@Composable
fun ErrorScreen(
    modifier: Modifier = Modifier,
    title: String,
    message: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, alignment = Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(R.drawable.exclamation),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(50.dp)
        )

        Text(
            text = title,
            style = YumeType.h2,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )

        message?.let {
            Text(
                text = it,
                style = YumeType.bodyMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
        }

        onRetry?.let {
            Button(
                onClick = it,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Попробовать ещё раз",
                    style = YumeType.bodyMedium,
                    color = colors.textPrimary
                )
            }
        }
    }
}

@Preview(group = "Экраны", locale = "ru", widthDp = 360, heightDp = 800)
@Composable
private fun ErrorScreenPreview() {
    YumePreview {
        ErrorScreen(
            title = "Ошибка №1",
            message = "Короткое сообщение об ошибке",
            onRetry = { }
        )
    }
}
