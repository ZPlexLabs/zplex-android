package zechs.zplex.zplex_api.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import zechs.zplex.zplex_api.data.remote.api.admin.AdminApi
import zechs.zplex.zplex_api.data.remote.api.config.ConfigApi
import zechs.zplex.zplex_api.data.remote.api.login.LoginApi
import zechs.zplex.zplex_api.data.remote.api.me.MeApi
import zechs.zplex.zplex_api.data.remote.api.movies.MovieApi
import zechs.zplex.zplex_api.data.remote.api.playlist.PlaylistApi
import zechs.zplex.zplex_api.data.remote.api.stream.StreamApi
import zechs.zplex.zplex_api.data.remote.api.suggestions.SuggestionApi
import zechs.zplex.zplex_api.data.remote.api.token.TokenApi
import zechs.zplex.zplex_api.data.remote.api.tvshows.TvShowApi
import zechs.zplex.zplex_api.data.remote.interceptor.EndpointInterceptor
import zechs.zplex.zplex_api.data.remote.interceptor.TokenInterceptor
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ZPlexApiModule {

    @Provides
    @Singleton
    @Named("zplex_http_client_for_token")
    fun provideZPlexHttpClientForToken(
        @Named("base_client") baseHttpClient: OkHttpClient,
        endpointInterceptor: EndpointInterceptor
    ): OkHttpClient {
        return baseHttpClient.newBuilder()
            .addInterceptor(endpointInterceptor)
            .build()
    }

    @Provides
    @Singleton
    @Named("zplex_http_client")
    fun provideZPlexHttpClient(
        @Named("base_client") baseHttpClient: OkHttpClient,
        endpointInterceptor: EndpointInterceptor,
        tokenInterceptor: TokenInterceptor
    ): OkHttpClient {
        return baseHttpClient.newBuilder()
            .addInterceptor(endpointInterceptor)
            .addInterceptor(tokenInterceptor)
            .build()
    }

    @Provides
    @Singleton
    @Named("zplex_retrofit")
    fun provideMainRetrofit(
        @Named("zplex_http_client") client: OkHttpClient,
        @Named("networkJson") json: Json
    ): Retrofit {
        val contentType = "application/json; charset=utf-8".toMediaType()
        return Retrofit.Builder()
            .baseUrl("http://localhost")
            .client(client)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun provideTokenApi(
        @Named("zplex_http_client_for_token") client: OkHttpClient,
        @Named("networkJson") json: Json
    ): TokenApi {
        val contentType = "application/json; charset=utf-8".toMediaType()
        return Retrofit.Builder()
            .baseUrl("http://localhost")
            .client(client)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(TokenApi::class.java)
    }

    @Provides
    @Singleton
    fun provideLoginApi(@Named("zplex_retrofit") retrofit: Retrofit): LoginApi {
        return retrofit.create(LoginApi::class.java)
    }

    @Provides
    @Singleton
    fun provideConfigApi(@Named("zplex_retrofit") retrofit: Retrofit): ConfigApi {
        return retrofit.create(ConfigApi::class.java)
    }

    @Provides
    @Singleton
    fun provideMovieApi(@Named("zplex_retrofit") retrofit: Retrofit): MovieApi {
        return retrofit.create(MovieApi::class.java)
    }

    @Provides
    @Singleton
    fun provideTvShowApi(@Named("zplex_retrofit") retrofit: Retrofit): TvShowApi {
        return retrofit.create(TvShowApi::class.java)
    }

    @Provides
    @Singleton
    fun provideStreamApi(@Named("zplex_retrofit") retrofit: Retrofit): StreamApi {
        return retrofit.create(StreamApi::class.java)
    }

    @Provides
    @Singleton
    fun provideMeApi(@Named("zplex_retrofit") retrofit: Retrofit): MeApi {
        return retrofit.create(MeApi::class.java)
    }

    @Provides
    @Singleton
    fun providePlaylistApi(@Named("zplex_retrofit") retrofit: Retrofit): PlaylistApi {
        return retrofit.create(PlaylistApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAdminApi(@Named("zplex_retrofit") retrofit: Retrofit): AdminApi {
        return retrofit.create(AdminApi::class.java)
    }

    @Provides
    @Singleton
    fun provideSuggestionApi(@Named("zplex_retrofit") retrofit: Retrofit): SuggestionApi {
        return retrofit.create(SuggestionApi::class.java)
    }
}