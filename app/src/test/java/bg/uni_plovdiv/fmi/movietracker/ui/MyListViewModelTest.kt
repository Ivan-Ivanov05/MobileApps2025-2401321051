package bg.uni_plovdiv.fmi.movietracker.ui

import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import bg.uni_plovdiv.fmi.movietracker.data.repository.DefaultMovieRepository
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import bg.uni_plovdiv.fmi.movietracker.domain.SortOrder
import bg.uni_plovdiv.fmi.movietracker.fakes.FakeMovieApi
import bg.uni_plovdiv.fmi.movietracker.fakes.FakeMovieDao
import bg.uni_plovdiv.fmi.movietracker.fakes.MainDispatcherRule
import bg.uni_plovdiv.fmi.movietracker.ui.list.MyListViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MyListViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val dao = FakeMovieDao()
    private val repository = DefaultMovieRepository(dao, FakeMovieApi())

    private suspend fun seed() {
        repository.saveMovie(Movie(title = "Watched", status = MovieStatus.WATCHED))
        repository.saveMovie(Movie(title = "Later"))
    }

    @Test
    fun filter_showsOnlyMatchingMovies() = runTest(mainRule.dispatcher) {
        seed()
        val vm = MyListViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.movies.collect {} }
        advanceUntilIdle()
        assertEquals(2, vm.movies.value.size)

        vm.setFilter(MovieStatus.WATCHED)
        advanceUntilIdle()
        assertEquals(listOf("Watched"), vm.movies.value.map { it.title })
        assertEquals(MovieStatus.WATCHED, vm.filter.value)
    }

    @Test
    fun deleteAndUndo_restoresMovie() = runTest(mainRule.dispatcher) {
        seed()
        val vm = MyListViewModel(repository)
        val movie = dao.movies.value.first()
        vm.delete(movie)
        advanceUntilIdle()
        assertEquals(1, dao.movies.value.size)

        vm.undoDelete()
        advanceUntilIdle()
        assertEquals(2, dao.movies.value.size)

        vm.undoDelete() // втори undo не прави нищо
        advanceUntilIdle()
        assertEquals(2, dao.movies.value.size)
    }

    @Test
    fun toggleStatus_marksAsWatched() = runTest(mainRule.dispatcher) {
        seed()
        val vm = MyListViewModel(repository)
        val later = dao.movies.value.first { it.title == "Later" }
        vm.toggleStatus(later)
        advanceUntilIdle()
        assertEquals(MovieStatus.WATCHED, dao.movies.value.first { it.title == "Later" }.status)
    }

    @Test
    fun sortByTitle_reordersList() = runTest(mainRule.dispatcher) {
        repository.saveMovie(Movie(title = "Zodiac"))
        repository.saveMovie(Movie(title = "Alien"))
        val vm = MyListViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.movies.collect {} }
        advanceUntilIdle()
        assertEquals(SortOrder.DATE, vm.sort.value)

        vm.setSort(SortOrder.TITLE)
        advanceUntilIdle()
        assertEquals(SortOrder.TITLE, vm.sort.value)
        assertEquals(listOf("Alien", "Zodiac"), vm.movies.value.map { it.title })
    }

    @Test
    fun query_filtersList() = runTest(mainRule.dispatcher) {
        repository.saveMovie(Movie(title = "Dune"))
        repository.saveMovie(Movie(title = "Up"))
        val vm = MyListViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.movies.collect {} }

        vm.setQuery("du")
        advanceUntilIdle()
        assertEquals(listOf("Dune"), vm.movies.value.map { it.title })

        vm.setQuery("")
        advanceUntilIdle()
        assertEquals(2, vm.movies.value.size)
    }
}
