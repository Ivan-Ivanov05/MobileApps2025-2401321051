package bg.uni_plovdiv.fmi.movietracker.ui

import androidx.lifecycle.SavedStateHandle
import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import bg.uni_plovdiv.fmi.movietracker.data.repository.DefaultMovieRepository
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import bg.uni_plovdiv.fmi.movietracker.domain.ValidationError
import bg.uni_plovdiv.fmi.movietracker.fakes.FakeMovieApi
import bg.uni_plovdiv.fmi.movietracker.fakes.FakeMovieDao
import bg.uni_plovdiv.fmi.movietracker.fakes.MainDispatcherRule
import bg.uni_plovdiv.fmi.movietracker.ui.edit.EditEvent
import bg.uni_plovdiv.fmi.movietracker.ui.edit.EditMovieViewModel
import bg.uni_plovdiv.fmi.movietracker.ui.edit.MovieForm
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EditMovieViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val dao = FakeMovieDao()
    private val repository = DefaultMovieRepository(dao, FakeMovieApi())

    private fun vm(id: Long = 0L) =
        EditMovieViewModel(SavedStateHandle(mapOf(EditMovieViewModel.ARG_MOVIE_ID to id)), repository)

    @Test
    fun newMovie_startsEmptyAndLoaded() = runTest(mainRule.dispatcher) {
        val vm = vm()
        assertTrue(vm.state.value.isNew)
        assertTrue(vm.state.value.isLoaded)
    }

    @Test
    fun invalidForm_showsErrors_andDoesNotSave() = runTest(mainRule.dispatcher) {
        val vm = vm()
        vm.save(MovieForm(title = "", year = "12"))
        advanceUntilIdle()
        assertEquals(
            listOf(ValidationError.TITLE_REQUIRED, ValidationError.YEAR_INVALID),
            vm.state.value.errors,
        )
        assertTrue(dao.movies.value.isEmpty())
    }

    @Test
    fun validForm_createsMovie_andEmitsSaved() = runTest(mainRule.dispatcher) {
        val vm = vm()
        vm.save(MovieForm(title = "Arrival", year = "2016", status = MovieStatus.WATCHED, rating = 5))
        assertEquals(EditEvent.Saved, vm.events.first())
        val saved = dao.movies.value.single()
        assertEquals("Arrival", saved.title)
        assertEquals(5, saved.rating)
    }

    @Test
    fun watchlistMovie_resetsRatingToZero() = runTest(mainRule.dispatcher) {
        val vm = vm()
        vm.save(MovieForm(title = "Later", rating = 4, status = MovieStatus.WATCHLIST))
        advanceUntilIdle()
        assertEquals(0, dao.movies.value.single().rating)
    }

    @Test
    fun existingMovie_isLoadedAndUpdated() = runTest(mainRule.dispatcher) {
        val id = repository.saveMovie(Movie(title = "Old", remoteId = 99, posterUrl = "url"))
        val vm = vm(id)
        advanceUntilIdle()
        assertFalse(vm.state.value.isNew)
        assertEquals("Old", vm.state.value.form.title)

        vm.save(vm.state.value.form.copy(title = "New"))
        advanceUntilIdle()
        val updated = dao.movies.value.single()
        assertEquals("New", updated.title)
        assertEquals("url", updated.posterUrl) // полетата от API се запазват
    }

    @Test
    fun newMovie_untouchedForm_hasNoUnsavedChanges() = runTest(mainRule.dispatcher) {
        val vm = vm()
        assertFalse(vm.hasUnsavedChanges(MovieForm()))
        assertFalse(vm.hasUnsavedChanges(MovieForm(title = "   ")))
    }

    @Test
    fun newMovie_typedTitle_hasUnsavedChanges() = runTest(mainRule.dispatcher) {
        assertTrue(vm().hasUnsavedChanges(MovieForm(title = "Dune")))
    }

    @Test
    fun existingMovie_detectsOnlyRealChanges() = runTest(mainRule.dispatcher) {
        val id = repository.saveMovie(Movie(title = "Up", note = "great"))
        val vm = vm(id)
        advanceUntilIdle()
        val loaded = vm.state.value.form
        assertFalse(vm.hasUnsavedChanges(loaded))
        assertFalse(vm.hasUnsavedChanges(loaded.copy(rating = 3))) // рейтинг за негледан филм се игнорира
        assertTrue(vm.hasUnsavedChanges(loaded.copy(note = "changed")))
    }
}
