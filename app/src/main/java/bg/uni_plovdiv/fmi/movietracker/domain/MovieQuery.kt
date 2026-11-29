package bg.uni_plovdiv.fmi.movietracker.domain

import bg.uni_plovdiv.fmi.movietracker.data.local.Movie

/** Търсене в локалния списък по заглавие, жанр, година или бележка. */
object MovieQuery {
    fun matches(movie: Movie, query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        return listOfNotNull(movie.title, movie.genre, movie.year, movie.note)
            .any { it.contains(q, ignoreCase = true) }
    }
}
