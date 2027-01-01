package zechs.zplex.zplex_api.data.remote.api.tvshows

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Episode(
    val id: Int,
    val title: String?,
    val episodeNumber: Short?,
    val seasonNumber: Short?,
    val overview: String?,
    val runtime: Short?,
    @SerialName("release_date") val releaseDate: String?,
    val stillPath: String?,
    val fileId: String?
)
