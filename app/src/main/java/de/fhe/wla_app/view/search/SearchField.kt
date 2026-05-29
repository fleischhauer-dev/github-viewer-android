package de.fhe.wla_app.view.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.fhe.wla_app.R
import de.fhe.wla_app.utils.HelperFunctions.WidthSpacer

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    var hasFocus by remember { mutableStateOf(false) }

    val contentColor = if (query.isNotBlank()) Color.Black else Color(0xffa4a4a4)
    val containerColor = if (query.isNotBlank()) Color(0xb3ffffff) else Color(0x26ffffff)
    val borderModifier = if (hasFocus) {
        Modifier.border(
            width = 1.dp,
            color = Color(0xff73cbe3),
            shape = RoundedCornerShape(24.dp)
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(color = containerColor, shape = RoundedCornerShape(24.dp))
            .then(borderModifier)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SearchIcon(query = query, contentColor = contentColor)
        SearchTextField(
            query = query,
            hasFocus = hasFocus,
            onFocusChange = { hasFocus = it },
            onQueryChange = onQueryChange,
            contentColor = contentColor,
            modifier = Modifier
                .weight(1f)
                .testTag(stringResource(id = R.string.test_tag_query_text_field))
        )
        ClearIcon(
            query = query,
            onSearchClear = onSearchClear,
            contentColor = contentColor
        )
    }
}

@Composable
private fun SearchIcon(query: String, contentColor: Color) {
    if (query.isBlank()) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = contentColor
        )
        WidthSpacer(width = 8.dp)
    }
}

@Composable
private fun SearchTextField(
    query: String,
    hasFocus: Boolean,
    onFocusChange: (Boolean) -> Unit,
    onQueryChange: (String) -> Unit,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    val textFieldText = if (hasFocus && query.isBlank()) {
        ""
    } else if (query.isBlank()) {
        "Enter repository name"
    } else {
        query
    }

    BasicTextField(
        value = textFieldText,
        onValueChange = onQueryChange,
        textStyle = LocalTextStyle.current.copy(
            fontSize = 16.sp,
            color = contentColor
        ),
        singleLine = true,
        modifier = modifier
            .onFocusChanged { focusState -> onFocusChange(focusState.isFocused) }
            .background(Color.Transparent)
            .padding(0.dp)
    )
}

@Composable
private fun ClearIcon(
    query: String,
    onSearchClear: () -> Unit,
    contentColor: Color
) {
    if (query.isNotBlank()) {
        WidthSpacer(width = 8.dp)
        Icon(
            painter = painterResource(id = R.drawable.ic_search_clear),
            contentDescription = null,
            modifier = Modifier
                .size(24.dp)
                .rotate(45f)
                .clickable { onSearchClear() },
            tint = contentColor
        )
    }
}


@Preview(
    showBackground = true,
    backgroundColor = 0xFF000000,
)
@Composable
fun SearchFieldPreview() {
    val containerHeight = 40.dp

    SearchField(
        query = "cat",
        onQueryChange = {},
        onSearchClear = {},
        modifier = Modifier
            .height(containerHeight)
    )
}