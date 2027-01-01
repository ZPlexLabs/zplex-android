package zechs.zplex.zplex_api.data.remote.api.config.model.filter

import kotlinx.serialization.Serializable

@Serializable
data class Studio(
    val id: Int,
    val name: String
)