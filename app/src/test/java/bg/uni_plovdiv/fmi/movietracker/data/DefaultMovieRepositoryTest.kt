package bg.uni_plovdiv.fmi.movietracker.data

import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import bg.uni_plovdiv.fmi.movietracker.data.remote.MovieApi
import bg.uni_plovdiv.fmi.movietracker.data.remote.toSearchResult
import bg.uni_plovdiv.fmi.movietracker.data.repository.DefaultMovieRepository
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import bg.uni_plovdiv.fmi.movietracker.fakes.FakeMovieApi
import bg.uni_plovdiv.fmi.movietracker.fakes.FakeMovieDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultMovieRepositoryTest {
    private val dao = FakeMovieDao()
    private val api = FakeMovieApi()
    private var now = 1_000L
    private val repository = DefaultMovieRepository(dao, api, clock = { now++ })

    @Test
    fun saveNewMovie_insertsAndTrimsTitle() = runTest {
        val id = repository.saveMovie(Movie(title = "  Up  "))
        assertEquals("Up", repository.getMovie(id)!!.title)
    }

    @Test
    fun saveExistingMovie_updatesIt() = runTest {
        val id = repository.saveMovie(Movie(title = "Up"))
        repository.saveMovie(repository.getMovie(id)!!.copy(note = "great"))
        assertEquals("great", repository.getMovie(id)!!.note)
        assertEquals(1, dao.movies.value.size)
    }

    @Test
    fun deleteAndRestore_movie() = runTest {
        val id = repository.saveMovie(Movie(title = "Up"))
        val movie = repository.getMovie(id)!!
        repository.deleteMovie(movie)
        assertNull(repository.getMovie(id))
        repository.restoreMovie(movie)
        assertEquals("Up", repository.getMovie(id)!!.title)
    }

    @Test
    fun observeMovies_filtersByStatus() = runTest {
        repository.saveMovie(Movie(title = "A", status = MovieStatus.WATCHED))
        repository.saveMovie(Movie(title = "B"))
        assertEquals(listOf("A"), repository.observeMovies(MovieStatus.WATCHED).first().map { it.title })
        assertEquals(2, repository.observeMovies(null).first().size)
    }

    @Test
    fun toggleStatus_changesStatus() = runTest {
        val id = repository.saveMovie(Movie(title = "A"))
        repository.toggleStatus(repository.getMovie(id)!!)
        assertEquals(MovieStatus.WATCHED, repository.getMovie(id)!!.status)
    }

    @Test
    fun searchRemote_blankQuery_doesNotCallApi() = runTest {
        assertTrue(repository.searchRemote("  ").isEmpty())
        assertEquals(0, api.calls)
    }

    @Test
    fun searchRemote_mapsAndDeduplicates() = runTest {
        api.results = listOf(FakeMovieApi.dto(1, "A"), FakeMovieApi.dto(1, "A"), FakeMovieApi.dto(2, "B"))
        val results = repository.searchRemote(" a ")
        assertEquals("a", api.lastTerm)
        assertEquals(listOf(1L, 2L), results.map { it.remoteId })
    }

    @Test
    fun searchRemote_alwaysAsksTheUsStore() = runTest {
        api.results = listOf(FakeMovieApi.dto(1, "Inception"))
        repository.searchRemote("inception")
        assertEquals("US", api.lastCountry)
        assertEquals(listOf<String?>(MovieApi.MEDIA_MOVIE), api.requestedMedia)
    }

    @Test
    fun searchRemote_emptyMovieSearch_fallsBackToUnfilteredAndKeepsOnlyMovies() = runTest {
        api.unfilteredResults = listOf(
            FakeMovieApi.dto(1, "Inception (Soundtrack)", kind = "song"),
            FakeMovieApi.dto(2, "Inception"),
        )
        val results = repository.searchRemote("inception")

        assertEquals(listOf<String?>(MovieApi.MEDIA_MOVIE, null), api.requestedMedia)
        assertEquals(listOf("Inception"), results.map { it.title })
    }

    @Test
    fun searchRemote_bothSearchesEmpty_returnsEmptyList() = runTest {
        assertTrue(repository.searchRemote("nothing").isEmpty())
        assertEquals(2, api.calls)
    }

    @Test
    fun addFromSearch_preventsDuplicates() = runTest {
        val result = FakeMovieApi.dto(5, "Dune").toSearchResult()!!
        assertTrue(repository.addFromSearch(result))
        assertFalse(repository.addFromSearch(result))
        assertEquals(1, dao.movies.value.size)
        assertEquals(MovieStatus.WATCHLIST, dao.movies.value.single().status)
    }
}
