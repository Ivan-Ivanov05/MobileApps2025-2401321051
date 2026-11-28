package bg.uni_plovdiv.fmi.movietracker.data.repository

import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import bg.uni_plovdiv.fmi.movietracker.domain.SearchResult
import kotlinx.coroutines.flow.Flow

/** Единствен източник на данни за UI слоя (локална БД + REST API). */
interface MovieRepository {
    fun observeMovies(filter: MovieStatus?): Flow<List<Movie>>

    fun observeMovie(id: Long): Flow<Movie?>

    suspend fun getMovie(id: Long): Movie?

    /** Create или Update според това дали id == 0. Връща id на записа. */
    suspend fun saveMovie(movie: Movie): Long

    suspend fun deleteMovie(movie: Movie)

    suspend fun restoreMovie(movie: Movie)

    suspend fun toggleStatus(movie: Movie)

    suspend fun searchRemote(query: String): List<SearchResult>

    /** Връща false, ако филмът вече е в списъка. */
    suspend fun addFromSearch(result: SearchResult): Boolean
}
