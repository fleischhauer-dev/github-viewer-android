package de.fhe.wla_app.view.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.fhe.wla_app.R
import de.fhe.wla_app.storage.models.search.RepositoryItem
import de.fhe.wla_app.utils.HelperFunctions
import de.fhe.wla_app.utils.formatGitHubResponseDate

@Composable
fun RepositoryDetails(
    repository: RepositoryItem,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = repository.name,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color.White
        )

        Text(
            text = "@${repository.owner.name}",
            fontSize = 14.sp,
            color = Color(0xffa7a7a7)
        )

        HelperFunctions.HeightSpacer(height = 8.dp)

        Text(
            text = repository.description.orEmpty(),
            fontSize = 14.sp,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )

        HelperFunctions.HeightSpacer(height = 8.dp)

        RepositoryStats(
            stargazers = repository.stargazers_count,
            forks = repository.forks_count,
            updatedAt = repository.updated_at
        )
    }
}

@Composable
fun RepositoryStats(
    stargazers: Int,
    forks: Int,
    updatedAt: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatItem(
                icon = Icons.Default.StarBorder,
                count = stargazers
            )
            HelperFunctions.WidthSpacer(width = 8.dp)
            StatItem(
                icon = painterResource(id = R.drawable.ic_git_fork),
                count = forks
            )
        }

        Text(
            text = "Updated: ${updatedAt.formatGitHubResponseDate()}",
            fontSize = 12.sp,
            color = Color.White
        )
    }
}

@Composable
fun StatItem(
    icon: Any,
    count: Int,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        when (icon) {
            is ImageVector -> Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color(0xfff2f2f7)
            )
            is Painter -> Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color(0xfff2f2f7)
            )
        }

        HelperFunctions.WidthSpacer(width = 4.dp)

        Text(
            text = count.toString(),
            fontSize = 12.sp,
            color = Color.White
        )
    }
}