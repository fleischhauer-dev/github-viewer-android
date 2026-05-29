package de.fhe.wla_app.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.fhe.wla_app.storage.GitHubRepository
import de.fhe.wla_app.storage.GitHubRepositoryImpl
import de.fhe.wla_app.storage.PaidGitHubRepository
import de.fhe.wla_app.storage.PaidGitHubRepositoryImpl
import de.fhe.wla_app.utils.auth.AuthConfiguration
import de.fhe.wla_app.utils.auth.AuthInterceptor
import de.fhe.wla_app.utils.auth.AuthRepository
import de.fhe.wla_app.utils.auth.AuthRepositoryImpl
import de.fhe.wla_app.utils.auth.AuthStateManager
import kotlinx.coroutines.sync.Mutex
import net.openid.appauth.AppAuthConfiguration
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PaidBindAppModule {
    @Binds
    @Singleton
    abstract fun bindPaidGitHubRepository(
        paidGitHubRepository: PaidGitHubRepositoryImpl
    ): PaidGitHubRepository

    @Binds
    @Singleton
    abstract fun bindGitHubRepository(
        paidGitHubRepository: PaidGitHubRepositoryImpl
    ): GitHubRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository
}