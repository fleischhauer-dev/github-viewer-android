package de.fhe.wla_app.view.viewmodel

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import de.fhe.wla_app.utils.navigation.NavRoute
import de.fhe.wla_app.utils.navigation.TopLevelDestinations
import de.fhe.wla_app.view.model.SharedRepoImageData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {
    private val _lastDetailImageData = MutableStateFlow(SharedRepoImageData())

    val lastDetailImageData = _lastDetailImageData.asStateFlow()

    fun setLastDetailImageData(lastDetailImageData: SharedRepoImageData) {
        _lastDetailImageData.value = lastDetailImageData
    }
}