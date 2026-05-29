package de.fhe.wla_app.view.detail.detailcontent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.fhe.wla_app.utils.PaidPreviewData
import de.fhe.wla_app.utils.PreviewData

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TopicChips(topics: List<String>?) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        if (!topics.isNullOrEmpty()) {
            topics.forEach { topic ->
                TopicChip(topic)
            }
        } else {
            Text(
                text = "No topics specified.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }
    }
}

@Composable
fun TopicChip(topic: String) {
    Box(
        modifier = Modifier
            .background(Color(0xFFADD8E6), shape = RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        Text(text = topic, style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF003366)))
    }
}

@Preview
@Composable
fun TopicChipsPreview() {
    TopicChips(topics = PaidPreviewData.topics)
}