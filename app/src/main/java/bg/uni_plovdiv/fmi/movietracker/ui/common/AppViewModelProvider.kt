package bg.uni_plovdiv.fmi.movietracker.ui.common

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import bg.uni_plovdiv.fmi.movietracker.MovieTrackerApp
import bg.uni_plovdiv.fmi.movietracker.ui.details.DetailsViewModel
import bg.uni_plovdiv.fmi.movietracker.ui.edit.EditMovieViewModel
import bg.uni_plovdiv.fmi.movietracker.ui.list.MyListViewModel
import bg.uni_plovdiv.fmi.movietracker.ui.search.SearchViewModel

/** Фабрика, която инжектира Repository от AppContainer във всеки ViewModel. */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { MyListViewModel(repository()) }
        initializer { SearchViewModel(repository()) }
        initializer { EditMovieViewModel(createSavedStateHandle(), repository()) }
        initializer { DetailsViewModel(createSavedStateHandle(), repository()) }
    }

    private fun CreationExtras.repository() =
        (this[APPLICATION_KEY] as MovieTrackerApp).container.movieRepository
}
