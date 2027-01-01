package zechs.zplex.zplex_api.data.remote.api.media

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IdNamePair(
    val id: Int,
    val name: String
)

@Serializable
data class Cast(
    val name: String?,
    val role: String?,
    val image: String?,
    val gender: String?
)

@Serializable
data class Crew(
    val name: String?,
    val job: String?,
    val image: String?
)

@Serializable
data class Studio(
    val id: String?,
    val name: String?,
    @SerialName("logo_path") val logoPath: String?,
    @SerialName("origin_country") val originCountry: String?
)
