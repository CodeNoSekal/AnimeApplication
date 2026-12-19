package com.dmitry.yume.di

import com.dmitry.yume.BuildConfig
import com.dmitry.yume.data.api.AnimeApi
import com.dmitry.yume.data.api.AuthApi
import com.dmitry.yume.data.api.ExploreApi
import com.dmitry.yume.data.api.MeApi
import com.dmitry.yume.data.api.MetaApi
import com.dmitry.yume.data.api.PlaybackApi
import com.dmitry.yume.data.api.RefreshApi
import com.dmitry.yume.data.api.VerificationApi
import com.dmitry.yume.data.authorization.AuthInterceptor
import com.dmitry.yume.data.authorization.TokenAuthenticator
import com.squareup.moshi.Moshi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.logging.HttpLoggingInterceptor.Level
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Qualifier
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Qualifier @Retention(AnnotationRetention.BINARY)
    annotation class AuthClient

    @Qualifier @Retention(AnnotationRetention.BINARY)
    annotation class MainClient

    private const val BASE_URL = "https://api.yumeanime.space/"

    @Provides @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor{
        return HttpLoggingInterceptor().apply {
            redactHeader("Authorization")
            redactHeader("Cookie")
            redactHeader("Set-Cookie")
            level = if (BuildConfig.DEBUG) Level.BASIC else Level.NONE
        }
    }

    @Provides @Singleton @MainClient
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        authInterceptor: AuthInterceptor,
        authenticator: TokenAuthenticator
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .authenticator(authenticator)
            .build()
    }

    @Provides @Singleton @AuthClient
    fun provideAuthOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .build()
    }

    @Provides @Singleton @MainClient
    fun provideRetrofit(
        @MainClient okHttpClient: OkHttpClient,
        moshi: Moshi
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi).withNullSerialization())
            .build()
    }

    @Provides @Singleton @AuthClient
    fun provideAuthRetrofit(
        @AuthClient okHttpClient: OkHttpClient,
        moshi: Moshi
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    fun provideTestApi(
        @MainClient retrofit: Retrofit
    ): AnimeApi {
        return retrofit.create(AnimeApi::class.java)
    }

    @Provides
    @Singleton
    fun providePlaybackApi(
        @MainClient retrofit: Retrofit
    ): PlaybackApi {
        return retrofit.create(PlaybackApi::class.java)
    }

    @Provides
    @Singleton
    fun provideRefreshApi(
        @AuthClient retrofit: Retrofit
    ): RefreshApi =
        retrofit.create(RefreshApi::class.java)

    @Provides
    @Singleton
    fun provideAuthApi(
        @MainClient retrofit: Retrofit
    ): AuthApi {
        return retrofit.create(AuthApi::class.java)
    }

    @Provides
    @Singleton
    fun provideVerificationApi(
        @MainClient retrofit: Retrofit
    ): VerificationApi {
        return retrofit.create(VerificationApi::class.java)
    }

    @Provides
    @Singleton
    fun provideMeApi(
        @MainClient retrofit: Retrofit
    ): MeApi {
        return retrofit.create(MeApi::class.java)
    }

    @Provides
    @Singleton
    fun provideMetaApi(
        @MainClient retrofit: Retrofit
    ): MetaApi {
        return retrofit.create(MetaApi::class.java)
    }

    @Provides
    @Singleton
    fun provideExploreApi(
        @MainClient retrofit: Retrofit
    ): ExploreApi {
        return retrofit.create(ExploreApi::class.java)
    }
}
