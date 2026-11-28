package bg.uni_plovdiv.fmi.movietracker.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import bg.uni_plovdiv.fmi.movietracker.data.repository.MovieRepository
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MyListViewModel(private val repository: MovieRepository) : ViewModel() {
    private val _filter = MutableStateFlow<MovieStatus?>(null)
    val filter: StateFlow<MovieStatus?> = _filter.asStateFlow()

    /** Read: списъкът се обновява автоматично при всяка промяна в Room. */
    val movies: StateFlow<List<Movie>> = _filter
        .flatMapLatest { repository.observeMovies(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private var lastDeleted: Movie? = null

    fun setFilter(status: MovieStatus?) {
        _filter.value = status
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
