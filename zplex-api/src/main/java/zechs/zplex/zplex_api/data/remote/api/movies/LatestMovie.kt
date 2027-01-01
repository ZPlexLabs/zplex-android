package zechs.zplex.zplex_api.data.remote.api.movies

import kotlinx.serialization.Serializable

@Serializable
data class LatestMovie(
    val tmdbId: Int,
    val title: String,
    val posterPath: String?,
    val backdropPath: String?,
    val release: String
)