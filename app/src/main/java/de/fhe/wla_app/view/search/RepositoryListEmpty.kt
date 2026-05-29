package de.fhe.wla_app.view.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.fhe.wla_app.R
import de.fhe.wla_app.utils.HelperFunctions
import de.fhe.wla_app.utils.HelperFunctions.HeightSpacer

@Composable
fun RepositoryListEmpty(
    lastQuery: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                color = Color(0x9934384b),
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = 1.dp,
                color = Color(0xff6b6b6b),
                shape = RoundedCornerShape(16.dp)
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_search_no_results),
            contentDescription = null,
            modifier = Modifier
                .size(103.dp)
        )

        HeightSpacer(height = 8.dp)

        Text(
            text = "No Results for\n\"${lastQuery}\"",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xffececec),
            textAlign = TextAlign.Center
        )

        HeightSpacer(height = 16.dp)

        Text(
            text = "Please try another search",
            fontSize = 16.sp,
            color = Color(0xffececec),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
@Preview
fun RepositoryListEmptyPreview() {
    val lastQuery = "cat"
    val padding = 24.dp

    RepositoryListEmpty(
        lastQuery = lastQuery,
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
    )
}