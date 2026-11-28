package bg.uni_plovdiv.fmi.movietracker.ui

import bg.uni_plovdiv.fmi.movietracker.data.remote.toSearchResult
import bg.uni_plovdiv.fmi.movietracker.data.repository.DefaultMovieRepository
import bg.uni_plovdiv.fmi.movietracker.fakes.FakeMovieApi
import bg.uni_plovdiv.fmi.movietracker.fakes.FakeMovieDao
import bg.uni_plovdiv.fmi.movietracker.fakes.MainDispatcherRule
import bg.uni_plovdiv.fmi.movietracker.ui.search.SearchEvent
import bg.uni_plovdiv.fmi.movietracker.ui.search.SearchUiState
import bg.uni_plovdiv.fmi.movietracker.ui.search.SearchViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SearchViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val api = FakeMovieApi()
    private val dao = FakeMovieDao()
    private val vm = SearchViewModel(DefaultMovieRepository(dao, api))

    @Test
    fun shortQuery_staysIdle() = runTest(mainRule.dispatcher) {
        vm.onQueryChanged("a")
        advanceUntilIdle()
        assertEquals(SearchUiState.Idle, vm.state.value)
        assertEquals(0, api.calls)
    }

    @Test
    fun typing_isDebounced_onlyLastQuerySent() = runTest(mainRule.dispatcher) {
        api.results = listOf(FakeMovieApi.dto(1, "Inception"))
        vm.onQueryChanged("inc")
        advanceTimeBy(100)
        vm.onQueryChanged("incep")
        advanceUntilIdle()
        assertEquals(1, api.calls)
        assertEquals("incep", api.lastTerm)
        assertTrue(vm.state.value is SearchUiState.Success)
    }

    @Test
    fun noResults_givesEmptyState() = runTest(mainRule.dispatcher) {
        vm.onQueryChanged("zzzz")
        advanceUntilIdle()
        assertEquals(SearchUiState.Empty, vm.state.value)
    }

    @Test
    fun networkFailure_givesNetworkError_andRetryRecovers() = runTest(mainRule.dispatcher) {
        api.failWith = FakeMovieApi.networkError
        vm.onQueryChanged("dune")
        advanceUntilIdle()
        assertEquals(SearchUiState.Error(isNetwork = true), vm.state.value)

        api.failWith = null
        api.results = listOf(FakeMovieApi.dto(2, "Dune"))
        vm.retry()
        advanceUntilIdle()
        assertTrue(vm.state.value is SearchUiState.Success)
    }

    @Test
    fun otherFailure_givesGenericError() = runTest(mainRule.dispatcher) {
        api.failWith = IllegalStateException("boom")
        vm.onQueryChanged("dune")
        advanceUntilIdle()
        assertEquals(SearchUiState.Error(isNetwork = false), vm.state.value)
    }

    @Test
    fun addToList_twice_reportsDuplicate() = runTest(mainRule.dispatcher) {
        val result = FakeMovieApi.dto(3, "Up").toSearchResult()!!
        vm.addToList(result)
        assertEquals(SearchEvent.Added("Up"), vm.events.first())
        vm.addToList(result)
        assertEquals(SearchEvent.AlreadyInList("Up"), vm.events.first())
        assertEquals(1, dao.movies.value.size)
    }
}
