package zechs.zplex.zplex_api.data.local.downloads

import zechs.zplex.zplex_api.data.remote.api.enums.MediaType

data class DownloadItem(
    val id: String,
    val fileId: String,
    val tmdbId: Int,
    val mediaType: MediaType,
    val title: String,
    val subtitle: String?,
    val seasonNumber: Int?,
    val episodeNumber: Int?,
    val posterPath: String?,
    val status: DownloadStatus,
    val downloadedBytes: Long,
    val totalBytes: Long,
    val filePath: String?,
    val errorMessage: String?,
    val createdAt: Long,
    val updatedAt: Long
)
