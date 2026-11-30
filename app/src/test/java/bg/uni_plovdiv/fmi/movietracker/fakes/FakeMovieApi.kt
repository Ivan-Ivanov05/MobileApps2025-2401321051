package bg.uni_plovdiv.fmi.movietracker.fakes

import bg.uni_plovdiv.fmi.movietracker.data.remote.KIND_FEATURE_MOVIE
import bg.uni_plovdiv.fmi.movietracker.data.remote.MovieApi
import bg.uni_plovdiv.fmi.movietracker.data.remote.MovieDto
import bg.uni_plovdiv.fmi.movietracker.data.remote.SearchResponseDto
import java.io.IOException

class FakeMovieApi : MovieApi {
    /** Отговор при търсене с media=movie. */
    var results: List<MovieDto> = emptyList()

    /** Отговор при резервното търсене без media филтър. */
    var unfilteredResults: List<MovieDto> = emptyList()
    var failWith: Exception? = null
    var lastTerm: String? = null
    var lastCountry: String? = null
    val requestedMedia = mutableListOf<String?>()
    var calls = 0

    override suspend fun searchMovies(
        term: String,
        media: String?,
        entity: String?,
        limit: Int,
        country: String,
    ): SearchResponseDto {
        calls++
        lastTerm = term
        lastCountry = country
        requestedMedia += media
        failWith?.let { throw it }
        val list = if (media == null) unfilteredResults else results
        return SearchResponseDto(list.size, list)
    }

    companion object {
        fun dto(id: Long, title: String, year: String = "2010", kind: String = KIND_FEATURE_MOVIE) = MovieDto(
            kind = kind,
            trackId = id,
            trackName = title,
            releaseDate = "$year-07-16T07:00:00Z",
            primaryGenreName = "Sci-Fi",
            artworkUrl100 = "https://img/100x100bb.jpg",
            longDescription = "Description of $title",
        )

        val networkError = IOException("offline")
    }
}
