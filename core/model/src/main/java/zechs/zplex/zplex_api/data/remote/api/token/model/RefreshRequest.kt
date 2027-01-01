package zechs.zplex.zplex_api.data.remote.api.token.model

import kotlinx.serialization.Serializable

@Serializable
data class RefreshRequest(
    val refreshToken: String
)