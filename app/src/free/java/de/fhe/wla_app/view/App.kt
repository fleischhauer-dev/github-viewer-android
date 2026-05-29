package de.fhe.wla_app.view

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import de.fhe.wla_app.ui.theme.Wla_appTheme
import de.fhe.wla_app.view.search.SearchPage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() = SearchPage()

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    Wla_appTheme {
        App()
    }
}