package zechs.zplex.zplex_api.data.remote.api.stream.model

import kotlinx.serialization.Serializable

@Serializable
data class StreamGrantResponse(
    val grant: String,
    val tokenType: String
)
