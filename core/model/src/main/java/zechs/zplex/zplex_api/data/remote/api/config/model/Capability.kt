package zechs.zplex.zplex_api.data.remote.api.config.model

import kotlinx.serialization.Serializable

@Serializable
data class Capability(
    val description: String,
    val id: Int,
    val label: String
)