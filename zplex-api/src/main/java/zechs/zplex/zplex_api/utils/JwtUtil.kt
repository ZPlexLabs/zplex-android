package zechs.zplex.zplex_api.utils

import android.util.Base64
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import zechs.zplex.zplex_api.data.local.user.User
import javax.inject.Inject
import javax.inject.Named

class JwtUtil @Inject constructor(
    @Named("storageJson") private val json: Json
) {

    fun decodeJwtPayload(token: String): User? {
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return null
            val payloadJson = String(Base64.decode(parts[1], Base64.URL_SAFE))
            json.decodeFromString<User>(payloadJson)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}