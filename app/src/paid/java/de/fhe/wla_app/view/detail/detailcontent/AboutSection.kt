package de.fhe.wla_app.view.detail.detailcontent

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.fhe.wla_app.R
import de.fhe.wla_app.storage.models.detail.RepositoryResponse
import de.fhe.wla_app.utils.HelperFunctions.HeightSpacer
import de.fhe.wla_app.utils.PaidPreviewData

@Composable
fun AboutSection(repositoryState: RepositoryResponse, modifier: Modifier = Modifier) {
    val contentColorOnBackground = Color.White

    Column(modifier = modifier) {
        // Description
        Text(
            text = repositoryState.description ?: "No description available",
            style = MaterialTheme.typography.bodyMedium,
            color = contentColorOnBackground,
        )

        HeightSpacer(height = 16.dp)
        Divider(
            modifier = Modifier
                .height(1.dp),
            color = Color.White
        )
        HeightSpacer(height = 16.dp)

        // Status (Archived / Template)
        RepositoryStatusRow(
            isArchived = repositoryState.archived,
            isTemplate = repositoryState.isTemplate,
            contentColor = contentColorOnBackground
        )

        if (repositoryState.archived || repositoryState.isTemplate) {
            HeightSpacer(height = 16.dp)
        }

        // Topics
        TopicChips(repositoryState.topics)

        HeightSpacer(height = 16.dp)
        Divider(
            modifier = Modifier
                .height(1.dp),
            color = Color.White
        )
    }
}

@Composable
private fun RepositoryStatusRow(
    isArchived: Boolean,
    isTemplate: Boolean,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        if (isArchived) {
            StatusIconWithText(
                iconId = R.drawable.ic_is_archived,
                label = "Archived",
                contentColor = contentColor
            )
        }
        if (isTemplate) {
            if (isArchived) Spacer(modifier = Modifier.width(8.dp))
            StatusIconWithText(
                iconId = R.drawable.ic_is_template,
                label = "Template",
                contentColor = contentColor
            )
        }
    }
}

@Composable
private fun StatusIconWithText(
    @DrawableRes iconId: Int,
    label: String,
    contentColor: Color
) {
    Icon(
        painter = painterResource(id = iconId),
        contentDescription = label,
        tint = contentColor
    )
    Text(
        text = " $label",
        style = MaterialTheme.typography.bodyMedium,
        color = contentColor
    )
}


@Composable
@Preview(
    showBackground = true,
    backgroundColor = 0xcc34384b
)
fun AboutSectionPreview() {
    AboutSection(repositoryState = PaidPreviewData.repositoryResponse)
}