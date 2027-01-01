package zechs.zplex.zplex_api.data.remote.api.tvshows

import com.squareup.moshi.Json

data class Season(
    val id: Int,
    val name: String?,
    @param:Json(name = "poster_path") val posterPath: String?,
    @param:Json(name = "release_date") val releaseDate: String?,
    @param:Json(name = "release_year") val releaseYear: Short?,
    @param:Json(name = "season_number") val seasonNumber: Short?,
    @param:Json(name = "episodes_count") val episodeCount: Short?
)
