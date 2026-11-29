package bg.uni_plovdiv.fmi.movietracker.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import bg.uni_plovdiv.fmi.movietracker.data.repository.MovieRepository
import bg.uni_plovdiv.fmi.movietracker.domain.MovieQuery
import bg.uni_plovdiv.fmi.movietracker.domain.MovieSorter
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStats
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import bg.uni_plovdiv.fmi.movietracker.domain.SortOrder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MyListViewModel(private val repository: MovieRepository) : ViewModel() {
    private val _filter = MutableStateFlow<MovieStatus?>(null)
    val filter: StateFlow<MovieStatus?> = _filter.asStateFlow()

    private val _sort = MutableStateFlow(SortOrder.DATE)
    val sort: StateFlow<SortOrder> = _sort.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /** Read: списъкът се обновява автоматично при всяка промяна в Room. */
    val movies: StateFlow<List<Movie>> = combine(
        _filter.flatMapLatest { repository.observeMovies(it) },
        _sort,
        _query,
    ) { list, order, query -> MovieSorter.sort(list.filter { MovieQuery.matches(it, query) }, order) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    /** Статистика за целия списък (независимо от филтъра и търсенето). */
    val stats: StateFlow<MovieStats> = repository.observeMovies(null)
        .map(MovieStats::from)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), MovieStats())

    private var lastDeleted: Movie? = null

    fun setFilter(status: MovieStatus?) {
        _filter.value = status
    }

    fun setSort(order: SortOrder) {
        _sort.value = order
    }

    fun setQuery(query: String) {
        _query.value = query
    }

    fun toggleStatus(movie: Movie) {
        viewModelScope.launch { repository.toggleStatus(movie) }
    }

    fun delete(movie: Movie) {
        lastDeleted = movie
        viewModelScope.launch { repository.deleteMovie(movie) }
    }

    fun undoDelete() {
        val movie = lastDeleted ?: return
        lastDeleted = null
        viewModelScope.launch { repository.restoreMovie(movie) }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
