package de.fhe.wla_app.view.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.fhe.wla_app.di.IoDispatcher
import de.fhe.wla_app.storage.PaidGitHubRepository
import de.fhe.wla_app.utils.enums.PageState
import de.fhe.wla_app.view.model.DetailUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailRepoViewModel @Inject constructor(
    private val gitHubRepository: PaidGitHubRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {
    private var _detailUiState = MutableStateFlow<PageState<DetailUiState>>(PageState.Loading())
    val detailUiState = _detailUiState.asStateFlow()

    fun fetchRepositoryAndOwner(ownerLogin: String, repoName: String) {
        _detailUiState.value = PageState.Loading()
        viewModelScope.launch(ioDispatcher) {
            val repositoryClient = gitHubRepository.fetchRepositoryByOwnerAndName(ownerLogin, repoName)
            val repositoryOwnerClient = gitHubRepository.fetchRepositoryOwnerByName(ownerLogin)

            if (repositoryClient.isSuccessful && repositoryOwnerClient.isSuccessful) {
                _detailUiState.value = PageState.Success(
                    DetailUiState(
                        repository = repositoryClient.body()!!,
                        repositoryOwner = repositoryOwnerClient.body()!!
                    )
                )
            } else {
                val errorMessages = mutableListOf<String>()

                if (!repositoryClient.isSuccessful) {
                    val repoError = repositoryClient.errorBody()?.string() ?: "Unknown repo error"
                    errorMessages.add(repoError)
                }

                if (!repositoryOwnerClient.isSuccessful) {
                    val ownerError = repositoryOwnerClient.errorBody()?.string() ?: "Unknown owner error"
                    errorMessages.add(ownerError)
                }

                _detailUiState.value = PageState.Error(
                    message = errorMessages.joinToString(" | ")
                )
            }
        }
    }

}