package zechs.zplex.zplex_api.data.remote.api.suggestions

import kotlinx.serialization.Serializable

@Serializable
data class SuggestionMediaItem(
    val tmdbId: Int,
    val title: String,
    val posterPath: String?,
    val backdropPath: String?,
    val type: SuggestionType,
    val release: String
)

