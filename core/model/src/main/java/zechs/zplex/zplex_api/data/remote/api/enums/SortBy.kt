package zechs.zplex.zplex_api.data.remote.api.enums

import kotlinx.serialization.Serializable

@Serializable
enum class SortBy {
    DATE_ADDED, IMDB_RATING, RANDOM, RELEASE_DATE, TITLE, RELEASE_YEAR
}