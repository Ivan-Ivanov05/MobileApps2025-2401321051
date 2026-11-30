package bg.uni_plovdiv.fmi.movietracker.data.remote

import bg.uni_plovdiv.fmi.movietracker.domain.SearchResult
import com.google.gson.annotations.SerializedName

data class SearchResponseDto(
    @SerializedName("resultCount") val resultCount: Int = 0,
    @SerializedName("results") val results: List<MovieDto> = emptyList(),
)

data class MovieDto(
    @SerializedName("kind") val kind: String? = null,
    @SerializedName("trackId") val trackId: Long? = null,
    @SerializedName("trackName") val trackName: String? = null,
    @SerializedName("releaseDate") val releaseDate: String? = null,
    @SerializedName("primaryGenreName") val primaryGenreName: String? = null,
    @SerializedName("artworkUrl100") val artworkUrl100: String? = null,
    @SerializedName("longDescription") val longDescription: String? = null,
    @SerializedName("shortDescription") val shortDescription: String? = null,
)

/** Типът на пълнометражните филми в iTunes. */
const val KIND_FEATURE_MOVIE = "feature-movie"

/** Превръща DTO от API-то в домейн модел. Връща null при непълни данни или ако не е филм. */
fun MovieDto.toSearchResult(): SearchResult? {
    if (kind != null && kind != KIND_FEATURE_MOVIE) return null
    val id = trackId ?: return null
    val title = trackName?.takeIf { it.isNotBlank() } ?: return null
    return SearchResult(
        remoteId = id,
        title = title,
        year = releaseDate?.take(4)?.takeIf { it.length == 4 && it.all(Char::isDigit) },
        genre = primaryGenreName,
        // iTunes връща 100x100 постер - искаме по-голяма резолюция
        posterUrl = artworkUrl100?.replace("100x100", "600x600"),
        overview = longDescription ?: shortDescription,
    )
}
