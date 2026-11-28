package bg.uni_plovdiv.fmi.movietracker.fakes

import bg.uni_plovdiv.fmi.movietracker.data.remote.MovieApi
import bg.uni_plovdiv.fmi.movietracker.data.remote.MovieDto
import bg.uni_plovdiv.fmi.movietracker.data.remote.SearchResponseDto
import java.io.IOException

class FakeMovieApi : MovieApi {
    var results: List<MovieDto> = emptyList()
    var failWith: Exception? = null
    var lastTerm: String? = null
    var calls = 0

    override suspend fun searchMovies(term: String, media: String, entity: String, limit: Int): SearchResponseDto {
        calls++
        lastTerm = term
        failWith?.let { throw it }
        return SearchResponseDto(results.size, results)
    }

    companion object {
        fun dto(id: Long, title: String, year: String = "2010") = MovieDto(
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
