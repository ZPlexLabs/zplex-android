package zechs.zplex.zplex_api.data.remote.api.login.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)