package de.fhe.wla_app.view.model

import de.fhe.wla_app.storage.models.detail.RepositoryOwnerResponse
import de.fhe.wla_app.storage.models.detail.RepositoryResponse

data class DetailUiState(
    val repository: RepositoryResponse,
    val repositoryOwner: RepositoryOwnerResponse
)
