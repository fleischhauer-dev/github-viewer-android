package de.fhe.wla_app.di

import android.content.Context
import android.content.SharedPreferences
import com.squareup.moshi.Moshi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import de.fhe.wla_app.storage.PaidGitHubApiService
import de.fhe.wla_app.utils.auth.AuthInterceptor
import de.fhe.wla_app.utils.auth.AuthRepositoryImpl
import de.fhe.wla_app.utils.auth.AuthConfiguration
import de.fhe.wla_app.utils.auth.AuthRepository
import de.fhe.wla_app.utils.auth.AuthStateManager
import de.fhe.wla_app.utils.constants.NetworkConstants
import kotlinx.coroutines.sync.Mutex
import net.openid.appauth.AuthorizationService
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PaidAppModule {
    @Singleton
    @Provides
    fun provideAuthorizationService(@ApplicationContext context: Context): AuthorizationService {
        return AuthorizationService(context)
    }

    @Provides
    @Singleton
    fun provideAuthStateManager(sharedPreferences: SharedPreferences): AuthStateManager {
        return AuthStateManager(sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideAuthConfiguration(@ApplicationContext context: Context, sharedPreferences: SharedPreferences): AuthConfiguration {
        return AuthConfiguration(context, sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideAuthInterceptor(authRepository: AuthRepository, mutex: Mutex): AuthInterceptor {
        return AuthInterceptor(authRepository, mutex)
    }

    @Provides
    fun provideMutex(): Mutex {
        return Mutex()
    }

    @Singleton
    @Provides
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        val logging = HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)
        val headerInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("X-GitHub-Api-Version", "2022-11-28")
                .addHeader("Accept", "application/vnd.github+json")
                .build()
            chain.proceed(request)
        }

        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor(headerInterceptor)
            .addInterceptor(authInterceptor)
            .build()
    }

    @Singleton
    @Provides
    fun provideGitHubApiService(okHttpClient: OkHttpClient, moshi: Moshi): PaidGitHubApiService {
        return Retrofit.Builder()
            .baseUrl(NetworkConstants.GITHUB_BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .client(okHttpClient)
            .build()
            .create(PaidGitHubApiService::class.java)
    }
}