package zechs.zplex.zplex_api.data.remote.api.playlist.model

import zechs.zplex.zplex_api.data.remote.api.enums.MediaType
import kotlinx.serialization.Serializable

@Serializable
data class PlaylistResponse(
    val id: Long,
    val name: String,
    val createdAt: String,
    val updatedAt: String
)

@Serializable
data class PlaylistDetailResponse(
    val id: Long,
    val name: String,
    val createdAt: String,
    val updatedAt: String,
    val items: List<PlaylistItemResponse>
)

@Serializable
data class PlaylistItemResponse(
    val id: Long,
    val mediaType: MediaType,
    val tmdbId: Int,
    val position: Int,
    val addedAt: String
)

@Serializable
data class PlaylistNameRequest(
    val name: String
)

@Serializable
data class PlaylistItemRequest(
    val mediaType: MediaType,
    val tmdbId: Int
)

@Serializable
data class PlaylistReorderRequest(
    val itemIds: List<Long>
)
