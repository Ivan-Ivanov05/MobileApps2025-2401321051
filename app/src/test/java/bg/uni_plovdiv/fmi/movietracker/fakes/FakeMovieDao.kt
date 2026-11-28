package bg.uni_plovdiv.fmi.movietracker.fakes

import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import bg.uni_plovdiv.fmi.movietracker.data.local.MovieDao
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory имитация на Room DAO за unit тестове. */
class FakeMovieDao : MovieDao {
    val movies = MutableStateFlow<List<Movie>>(emptyList())
    private var nextId = 1L

    private fun sorted(list: List<Movie>) = list.sortedByDescending { it.updatedAt }

    override fun observeAll(): Flow<List<Movie>> = movies.map(::sorted)

    override fun observeByStatus(status: MovieStatus): Flow<List<Movie>> =
        movies.map { list -> sorted(list.filter { it.status == status }) }

    override fun observeById(id: Long): Flow<Movie?> = movies.map { list -> list.find { it.id == id } }

    override suspend fun getById(id: Long): Movie? = movies.value.find { it.id == id }

    override suspend fun existsByRemoteId(remoteId: Long): Boolean = movies.value.any { it.remoteId == remoteId }

    override suspend fun insert(movie: Movie): Long {
        val id = if (movie.id == 0L) nextId++ else movie.id
        movies.value = movies.value + movie.copy(id = id)
        return id
    }

    override suspend fun update(movie: Movie) {
        movies.value = movies.value.map { if (it.id == movie.id) movie else it }
    }

    override suspend fun delete(movie: Movie) {
        movies.value = movies.value.filterNot { it.id == movie.id }
    }
}
