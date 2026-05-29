package de.fhe.wla_app.view.detail.detailcontent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import de.fhe.wla_app.R
import de.fhe.wla_app.storage.models.detail.RepositoryOwnerResponse
import de.fhe.wla_app.utils.HelperFunctions
import de.fhe.wla_app.utils.HelperFunctions.HeightSpacer
import de.fhe.wla_app.utils.HelperFunctions.WidthSpacer
import de.fhe.wla_app.utils.HelperFunctions.openUrlInBrowser
import de.fhe.wla_app.utils.PaidPreviewData
import de.fhe.wla_app.utils.formatGitHubResponseDate
import de.fhe.wla_app.view.utils.ZebraKeyValueTable

@Composable
fun OwnerCard(
    repositoryOwnerState: RepositoryOwnerResponse,
    modifier: Modifier = Modifier
) {
    val backgroundColor = Color(0xff34384b)
    val borderColor = Color(0xff6b6b6b)
    val zebraTableRowColors = listOf(Color(0xff494E69), backgroundColor)
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .background(color = backgroundColor, shape = cardShape)
            .border(width = 1.dp, color = borderColor, shape = cardShape)
            .padding(16.dp)
    ) {
        OwnerCardHeader(repositoryOwnerState)
        OwnerBio(bio = repositoryOwnerState.bio)
        OwnerInfoTable(
            items = createOwnerInfoItems(repositoryOwnerState),
            zebraRowColors = zebraTableRowColors
        )
    }
}

@Composable
private fun OwnerCardHeader(repositoryOwnerState: RepositoryOwnerResponse) {
    val context = LocalContext.current

    Row(verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(
            placeholder = painterResource(id = R.drawable.image_placeholder),
            model = ImageRequest.Builder(context)
                .data(repositoryOwnerState.avatarUrl)
                .build(),
            contentDescription = null,
            modifier = Modifier
                .size(75.dp)
                .clip(CircleShape)
                .clickable { openUrlInBrowser(context, repositoryOwnerState.htmlUrl) }
        )
        WidthSpacer(width = 8.dp)
        Column {
            Text(
                text = "@${repositoryOwnerState.login}",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xffa7a7a7)
            )
            if (repositoryOwnerState.isHireable == true) {
                HireableBadge()
            }
        }
    }
}

@Composable
private fun HireableBadge() {
    HeightSpacer(height = 4.dp)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Hireable",
            tint = Color.Gray,
            modifier = Modifier.size(16.dp)
        )
        WidthSpacer(width = 4.dp)
        Text(
            text = "Hireable",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )
    }
}

@Composable
private fun OwnerBio(bio: String?) {
    Text(
        text = bio ?: "No bio available",
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .padding(vertical = 8.dp, horizontal = 4.dp),
        color = Color.White
    )
}

@Composable
private fun OwnerInfoTable(items: List<Pair<String, String>>, zebraRowColors: List<Color>) {
    ZebraKeyValueTable(
        zebraRowColors = zebraRowColors,
        items = items,
        textColor = Color.White
    )
}

private fun createOwnerInfoItems(repositoryOwnerState: RepositoryOwnerResponse): List<Pair<String, String>> {
    return listOf(
        "Company:" to (repositoryOwnerState.company ?: "Not specified"),
        "Followers:" to repositoryOwnerState.followers.toString(),
        "Following:" to repositoryOwnerState.following.toString(),
        "Public Repositories:" to repositoryOwnerState.publicRepos.toString(),
        "Created:" to repositoryOwnerState.createdAt.formatGitHubResponseDate(),
        "Last Activity:" to repositoryOwnerState.updatedAt.formatGitHubResponseDate()
    )
}

@Composable
@Preview(
    showBackground = true,
    backgroundColor = 0xff2c2c4c
)
fun OwnerCardPreview() {
    val isRepositoryOwnerHireable = true
    val repositoryOwnerState = PaidPreviewData.getRepositoryOwnerResponse(isRepositoryOwnerHireable)

    OwnerCard(
        repositoryOwnerState = repositoryOwnerState,
    )
}
