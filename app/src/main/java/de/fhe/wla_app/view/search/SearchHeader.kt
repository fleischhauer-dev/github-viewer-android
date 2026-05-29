package de.fhe.wla_app.view.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.fhe.wla_app.R
import de.fhe.wla_app.utils.PreviewData
import de.fhe.wla_app.view.model.SearchAppBarArgs

@Composable
fun SearchHeader(
    searchAppBarArgs: SearchAppBarArgs
) {
    val padding = 16.dp
    var isFilterSheetOpen by rememberSaveable {
        mutableStateOf(false)
    }

    Column(
        Modifier
            .padding(top = padding)
            .padding(horizontal = padding)
    ) {
        Spacer(modifier = Modifier.height(19.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_github),
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "GitHub Repo Search",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xffffffff)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            val contentHeight = 40.dp

            SearchField(
                query = searchAppBarArgs.searchQuery,
                onQueryChange = searchAppBarArgs.onSearchQueryChange,
                onSearchClear = searchAppBarArgs.onSearchClear,
                modifier = Modifier
                    .weight(1f)
                    .height(contentHeight)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(contentHeight)
                    .background(color = Color(0xFF314170), shape = CircleShape)
            ) {
                Icon(
                    modifier = Modifier
                        .clickable {
                            isFilterSheetOpen = true
                        }
                        .size(16.dp),
                    imageVector = Icons.Default.FilterAlt,
                    contentDescription = null,
                    tint = Color(0x99FFFFFF)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    FilterBottomSheet(
        isSheetOpen = isFilterSheetOpen,
        closeSheet = { isFilterSheetOpen = false },
        selectedSortOption = searchAppBarArgs.selectedSortOption,
        applySelectedSortOption = searchAppBarArgs.onSortOptionChange
    )
}

@Composable
@Preview
fun SearchHeaderPreview() {
    SearchHeader(
        searchAppBarArgs = PreviewData.searchAppBarArgs
    )
}