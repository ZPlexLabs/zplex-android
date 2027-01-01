package zechs.zplex.zplex_api.data.remote.api

import kotlinx.serialization.Serializable

@Serializable
data class MediaListItem(
    val tmdbId: Int,
    val title: String,
    val posterPath: String?,
    val imdbRating: Double?,
    val release: String
)