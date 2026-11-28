package bg.uni_plovdiv.fmi.movietracker.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bg.uni_plovdiv.fmi.movietracker.data.repository.MovieRepository
import bg.uni_plovdiv.fmi.movietracker.domain.SearchResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface SearchUiState {
    data object Idle : SearchUiState

    data object Loading : SearchUiState

    data object Empty : SearchUiState

    data class Success(val results: List<SearchResult>) : SearchUiState

    data class Error(val isNetwork: Boolean) : SearchUiState
}

sealed interface SearchEvent {
    data class Added(val title: String) : SearchEvent

    data class AlreadyInList(val title: String) : SearchEvent
}

class SearchViewModel(private val repository: MovieRepository) : ViewModel() {
    private val _state = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private val _events = Channel<SearchEvent>(Channel.BUFFERED)
    val events: Flow<SearchEvent> = _events.receiveAsFlow()

    private var searchJob: Job? = null
    private var lastQuery = ""

    /** Търси автоматично 400ms след последното натискане на клавиш (debounce). */
    fun onQueryChanged(query: String) {
        if (query.trim() == lastQuery) return
        lastQuery = query.trim()
        searchJob?.cancel()
        if (lastQuery.length < MIN_QUERY_LENGTH) {
            _state.value = SearchUiState.Idle
            return
        }
        searchJob = viewModelScope.launch {
            delay(DEBOUNCE_MS)
            search(lastQuery)
        }
    }

    fun retry() {
        searchJob?.cancel()
        searchJob = viewModelScope.launch { search(lastQuery) }
    }

    private suspend fun search(query: String) {
        if (query.isBlank()) return
        _state.value = SearchUiState.Loading
        _state.value = try {
            val results = repository.searchRemote(query)
            if (results.isEmpty()) SearchUiState.Empty else SearchUiState.Success(results)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            SearchUiState.Error(isNetwork = true)
        } catch (e: Exception) {
            SearchUiState.Error(isNetwork = false)
        }
    }

    fun addToList(result: SearchResult) {
        viewModelScope.launch {
            val added = repository.addFromSearch(result)
            _events.send(if (added) SearchEvent.Added(result.title) else SearchEvent.AlreadyInList(result.title))
        }
    }

    companion object {
        const val DEBOUNCE_MS = 400L
        const val MIN_QUERY_LENGTH = 2
    }
}
