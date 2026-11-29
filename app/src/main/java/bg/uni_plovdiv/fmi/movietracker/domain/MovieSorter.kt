package bg.uni_plovdiv.fmi.movietracker.domain

import bg.uni_plovdiv.fmi.movietracker.data.local.Movie

/** Сортиране на списъка - чиста функция, покрита с unit тестове. */
object MovieSorter {
    fun sort(movies: List<Movie>, order: SortOrder): List<Movie> = when (order) {
        SortOrder.DATE -> movies.sortedByDescending { it.updatedAt }
        SortOrder.TITLE -> movies.sortedBy { it.title.lowercase() }
        SortOrder.RATING -> movies.sortedWith(
            compareByDescending<Movie> { it.rating }.thenBy { it.title.lowercase() },
        )
    }
}
