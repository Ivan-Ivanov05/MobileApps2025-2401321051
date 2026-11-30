package bg.uni_plovdiv.fmi.movietracker.ui

import androidx.lifecycle.SavedStateHandle
import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import bg.uni_plovdiv.fmi.movietracker.data.repository.DefaultMovieRepository
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import bg.uni_plovdiv.fmi.movietracker.fakes.FakeMovieApi
import bg.uni_plovdiv.fmi.movietracker.fakes.FakeMovieDao
import bg.uni_plovdiv.fmi.movietracker.fakes.MainDispatcherRule
import bg.uni_plovdiv.fmi.movietracker.ui.details.DetailsViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DetailsViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val dao = FakeMovieDao()
    private val repository = DefaultMovieRepository(dao, FakeMovieApi())

    private fun TestScope.viewModelFor(id: Long): DetailsViewModel {
        val vm = DetailsViewModel(SavedStateHandle(mapOf("movieId" to id)), repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.movie.collect {} }
        return vm
    }

    @Test
    fun loadsMovieById() = runTest(mainRule.dispatcher) {
        val id = repository.saveMovie(Movie(title = "Arrival", year = "2016"))
        val vm = viewModelFor(id)
        advanceUntilIdle()

        assertEquals(id, vm.movieId)
        assertEquals("Arrival", vm.movie.value?.title)
    }

    @Test
    fun missingMovie_staysNull_andHasNoShareText() = runTest(mainRule.dispatcher) {
        val vm = viewModelFor(42L)
        advanceUntilIdle()

        assertNull(vm.movie.value)
        assertNull(vm.shareText())
    }

    @Test
    fun shareText_containsTitleAndRating() = runTest(mainRule.dispatcher) {
        val id = repository.saveMovie(
            Movie(title = "Heat", year = "1995", status = MovieStatus.WATCHED, rating = 4),
        )
        val vm = viewModelFor(id)
        advanceUntilIdle()

        val text = vm.shareText()!!
        assertTrue(text.contains("Heat (1995)"))
        assertTrue(text.contains("★★★★☆"))
    }

    @Test
    fun delete_removesMovie_andCallsOnDone() = runTest(mainRule.dispatcher) {
        val id = repository.saveMovie(Movie(title = "Up"))
        val vm = viewModelFor(id)
        advanceUntilIdle()

        var done = false
        vm.delete { done = true }
        advanceUntilIdle()

        assertTrue(done)
        assertTrue(dao.movies.value.isEmpty())
    }

    @Test
    fun delete_withoutMovie_doesNothing() = runTest(mainRule.dispatcher) {
        repository.saveMovie(Movie(title = "Up"))
        val vm = viewModelFor(99L)
        advanceUntilIdle()

        var done = false
        vm.delete { done = true }
        advanceUntilIdle()

        assertFalse(done)
        assertEquals(1, dao.movies.value.size)
    }
}
