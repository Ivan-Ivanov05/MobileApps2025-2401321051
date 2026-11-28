package bg.uni_plovdiv.fmi.movietracker.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import bg.uni_plovdiv.fmi.movietracker.data.repository.MovieRepository
import bg.uni_plovdiv.fmi.movietracker.domain.ShareTextBuilder
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MovieRepository,
) : ViewModel() {
    val movieId: Long = savedStateHandle.get<Long>("movieId") ?: 0L

    val movie: StateFlow<Movie?> = repository.observeMovie(movieId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun shareText(): String? = movie.value?.let(ShareTextBuilder::build)

    fun delete(onDone: () -> Unit) {
        val current = movie.value ?: return
        viewModelScope.launch {
            repository.deleteMovie(current)
            onDone()
        }
    }
}
