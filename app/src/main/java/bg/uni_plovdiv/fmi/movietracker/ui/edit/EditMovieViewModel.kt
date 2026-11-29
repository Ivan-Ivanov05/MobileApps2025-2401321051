package bg.uni_plovdiv.fmi.movietracker.ui.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import bg.uni_plovdiv.fmi.movietracker.data.repository.MovieRepository
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import bg.uni_plovdiv.fmi.movietracker.domain.MovieValidator
import bg.uni_plovdiv.fmi.movietracker.domain.ValidationError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class MovieForm(
    val title: String = "",
    val year: String = "",
    val genre: String = "",
    val overview: String = "",
    val note: String = "",
    val status: MovieStatus = MovieStatus.WATCHLIST,
    val rating: Int = 0,
)

data class EditUiState(
    val isNew: Boolean = true,
    val isLoaded: Boolean = false,
    val form: MovieForm = MovieForm(),
    val errors: List<ValidationError> = emptyList(),
)

sealed interface EditEvent {
    data object Saved : EditEvent
}

class EditMovieViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MovieRepository,
) : ViewModel() {
    private val movieId: Long = savedStateHandle.get<Long>(ARG_MOVIE_ID) ?: 0L
    private var original: Movie? = null

    /** Формата такава, каквато е била при отваряне - за проверка за незапазени промени. */
    private var initialForm = MovieForm()

    private val _state = MutableStateFlow(EditUiState(isNew = movieId == 0L))
    val state: StateFlow<EditUiState> = _state.asStateFlow()

    private val _events = Channel<EditEvent>(Channel.BUFFERED)
    val events: Flow<EditEvent> = _events.receiveAsFlow()

    init {
        if (movieId == 0L) {
            _state.value = _state.value.copy(isLoaded = true)
        } else {
            viewModelScope.launch {
                val movie = repository.getMovie(movieId)
                original = movie
                initialForm = movie?.toForm() ?: MovieForm()
                _state.value = EditUiState(
                    isNew = movie == null,
                    isLoaded = true,
                    form = initialForm,
                )
            }
        }
    }

    /** True, ако потребителят е променил нещо спрямо отворената форма. */
    fun hasUnsavedChanges(form: MovieForm): Boolean = form.normalized() != initialForm.normalized()

    private fun MovieForm.normalized() = copy(
        title = title.trim(),
        year = year.trim(),
        genre = genre.trim(),
        overview = overview.trim(),
        note = note.trim(),
        // оценка има значение само за гледан филм
        rating = if (status == MovieStatus.WATCHED) rating else 0,
    )

    /** Create (нов филм) или Update (съществуващ). */
    fun save(form: MovieForm) {
        val errors = MovieValidator.validate(form.title, form.year, form.rating)
        _state.value = _state.value.copy(form = form, errors = errors)
        if (errors.isNotEmpty()) return

        val base = original ?: Movie(title = form.title)
        val movie = base.copy(
            title = form.title.trim(),
            year = form.year.trim().ifBlank { null },
            genre = form.genre.trim().ifBlank { null },
            overview = form.overview.trim().ifBlank { null },
            note = form.note.trim(),
            status = form.status,
            rating = if (form.status == MovieStatus.WATCHED) form.rating else 0,
        )
        viewModelScope.launch {
            repository.saveMovie(movie)
            _events.send(EditEvent.Saved)
        }
    }

    private fun Movie.toForm() = MovieForm(
        title = title,
        year = year.orEmpty(),
        genre = genre.orEmpty(),
        overview = overview.orEmpty(),
        note = note,
        status = status,
        rating = rating,
    )

    companion object {
        const val ARG_MOVIE_ID = "movieId"
    }
}
