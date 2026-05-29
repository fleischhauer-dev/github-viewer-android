package de.fhe.wla_app.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import de.fhe.wla_app.storage.PreferencesDataStoreRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BindAppModule {
    @Binds
    @Singleton
    abstract fun bindPreferencesDataStoreRepository(
        impl: PreferencesDataStoreRepository
    ): PreferencesDataStoreRepository
}