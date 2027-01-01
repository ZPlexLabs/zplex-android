package zechs.zplex.zplex_api.data.remote.api.tvshows

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Season(
    val id: Int,
    val name: String?,
    @SerialName("poster_path") val posterPath: String?,
    @SerialName("release_date") val releaseDate: String?,
    @SerialName("release_year") val releaseYear: Short?,
    @SerialName("season_number") val seasonNumber: Short?,
    @SerialName("episodes_count") val episodeCount: Short?
)
