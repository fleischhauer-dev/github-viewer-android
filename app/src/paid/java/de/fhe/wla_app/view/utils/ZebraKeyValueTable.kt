package de.fhe.wla_app.view.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun ZebraKeyValueTable(
    zebraRowColors: List<Color>,
    items: List<Pair<String, String>>,
    textColor: Color = Color.Black,
    rowPadding: Dp = 4.dp,
    columnModifier: Modifier = Modifier,
    rowModifier: Modifier = Modifier
) {
    Column(modifier = columnModifier) {
        items.forEachIndexed { index, item ->
            val backgroundColor = zebraRowColors[index % zebraRowColors.size]
            ZebraTableRow(
                label = item.first,
                value = item.second,
                textColor = textColor,
                modifier = rowModifier
                    .background(backgroundColor)
                    .padding(rowPadding)
            )
        }
    }
}

@Composable
fun ZebraTableRow(
    label: String,
    value: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor
        )
    }
}

@Composable
@Preview(showBackground = true)
fun ZebraKeyValueTablePreview() {
    val items = listOf(
        "Company:" to "OpenAI",
        "Followers:" to "200K",
        "Following:" to "180",
        "Public Repositories:" to "42",
        "Created:" to "2020-01-01",
        "Last Activity:" to "2023-01-01"
    )

    val zebraColors = listOf(Color(0xCC34384B), Color(0x6634384B))

    ZebraKeyValueTable(
        zebraRowColors = zebraColors,
        items = items,
        textColor = Color.White,
        rowPadding = 4.dp,
        columnModifier = Modifier
            .padding(16.dp)
            .background(Color.Gray),
        rowModifier = Modifier
    )
}
