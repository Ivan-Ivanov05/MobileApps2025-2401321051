package bg.uni_plovdiv.fmi.movietracker.data.repository

import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import bg.uni_plovdiv.fmi.movietracker.data.local.MovieDao
import bg.uni_plovdiv.fmi.movietracker.data.remote.MovieApi
import bg.uni_plovdiv.fmi.movietracker.data.remote.toSearchResult
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import bg.uni_plovdiv.fmi.movietracker.domain.SearchResult
import kotlinx.coroutines.flow.Flow

class DefaultMovieRepository(
    private val dao: MovieDao,
    private val api: MovieApi,
    private val clock: () -> Long = System::currentTimeMillis,
) : MovieRepository {
    override fun observeMovies(filter: MovieStatus?): Flow<List<Movie>> =
        if (filter == null) dao.observeAll() else dao.observeByStatus(filter)

    override fun observeMovie(id: Long): Flow<Movie?> = dao.observeById(id)

    override suspend fun getMovie(id: Long): Movie? = dao.getById(id)

    override suspend fun saveMovie(movie: Movie): Long {
        val stamped = movie.copy(title = movie.title.trim(), updatedAt = clock())
        return if (stamped.id == 0L) {
            dao.insert(stamped)
        } else {
            dao.update(stamped)
            stamped.id
        }
    }

    override suspend fun deleteMovie(movie: Movie) = dao.delete(movie)

    override suspend fun restoreMovie(movie: Movie) {
        dao.insert(movie)
    }

    override suspend fun toggleStatus(movie: Movie) {
        dao.update(movie.copy(status = movie.status.toggled(), updatedAt = clock()))
    }

    override suspend fun searchRemote(query: String): List<SearchResult> {
        if (query.isBlank()) return emptyList()
        return api.searchMovies(query.trim()).results.mapNotNull { it.toSearchResult() }
            .distinctBy { it.remoteId }
    }

    override suspend fun addFromSearch(result: SearchResult): Boolean {
        if (dao.existsByRemoteId(result.remoteId)) return false
        dao.insert(
            Movie(
                remoteId = result.remoteId,
                title = result.title,
                year = result.year,
                genre = result.genre,
                posterUrl = result.posterUrl,
                overview = result.overview,
                status = MovieStatus.WATCHLIST,
                updatedAt = clock(),
            ),
        )
        return true
    }
}
