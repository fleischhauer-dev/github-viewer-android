package de.fhe.wla_app.utils

import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import de.fhe.wla_app.di.PaidBindAppModule
import de.fhe.wla_app.storage.GitHubRepository
import de.fhe.wla_app.storage.PaidGitHubRepository
import de.fhe.wla_app.utils.auth.AuthRepository
import de.fhe.wla_app.utils.auth.AuthRepositoryImpl
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [PaidBindAppModule::class]
)
abstract class TestPaidBindAppModule {
    @Binds
    @Singleton
    abstract fun bindPaidGitHubRepository(
        paidGitHubRepository: FakePaidGitHubRepository
    ): PaidGitHubRepository

    @Binds
    @Singleton
    abstract fun bindGitHubRepository(
        paidGitHubRepository: FakePaidGitHubRepository
    ): GitHubRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository
}