package bg.uni_plovdiv.fmi.movietracker.domain

import bg.uni_plovdiv.fmi.movietracker.data.local.Movie

/** Обобщение за целия списък: общо, гледани и средна оценка на оценените гледани филми. */
data class MovieStats(
    val total: Int = 0,
    val watched: Int = 0,
    val averageRating: Double? = null,
) {
    companion object {
        fun from(movies: List<Movie>): MovieStats {
            val watched = movies.filter { it.status == MovieStatus.WATCHED }
            val rated = watched.filter { it.rating > 0 }
            return MovieStats(
                total = movies.size,
                watched = watched.size,
                averageRating = if (rated.isEmpty()) null else rated.map { it.rating }.average(),
            )
        }
    }
}
