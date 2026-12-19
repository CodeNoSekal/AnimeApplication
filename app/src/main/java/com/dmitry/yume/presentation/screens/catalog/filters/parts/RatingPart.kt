package com.dmitry.yume.presentation.screens.catalog.filters.parts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmitry.yume.presentation.preview.YumePreview
import com.dmitry.yume.presentation.screens.catalog.filters.components.YearField
import com.dmitry.yume.presentation.ui.theme.YumeTheme.colors
import com.dmitry.yume.presentation.ui.theme.YumeType

@Composable
fun RatingPart(

) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ){
        Text(
            text = "Рейтинг",
            style = YumeType.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier
                .height(30.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            YearField(
                label = "От",
                year = null,
                onClick = {},
                modifier = Modifier.weight(1.0f)
            )

            Text(
                text = "-",
                color = colors.textMuted
            )

            YearField(
                label = "До",
                year = null,
                onClick = {},
                modifier = Modifier.weight(1.0f)
            )
        }
    }
}

@Preview(group = "Каталог", locale = "ru", widthDp = 360)
@Composable
private fun RatingPartPreview() {
    YumePreview {
        RatingPart()
    }
}