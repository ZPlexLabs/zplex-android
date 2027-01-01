package zechs.zplex.zplex_api.data.remote.api.login.model

import kotlinx.serialization.Serializable

@Serializable
data class SignupRequest(
    val firstName: String,
    val lastName: String,
    val username: String,
    val password: String
)