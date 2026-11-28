package bg.uni_plovdiv.fmi.movietracker.domain

import bg.uni_plovdiv.fmi.movietracker.data.local.Movie

/** Генерира текста, който се изпраща чрез Share Intent. */
object ShareTextBuilder {
    fun build(movie: Movie): String = buildString {
        append("🎬 ")
        append(movie.title)
        movie.year?.takeIf { it.isNotBlank() }?.let { append(" ($it)") }
        appendLine()
        movie.genre?.takeIf { it.isNotBlank() }?.let { appendLine("Жанр: $it") }
        if (movie.status == MovieStatus.WATCHED && movie.rating > 0) {
            appendLine("Моята оценка: " + "★".repeat(movie.rating) + "☆".repeat(MovieValidator.MAX_RATING - movie.rating))
        } else if (movie.status == MovieStatus.WATCHLIST) {
            appendLine("В списъка ми за гледане!")
        }
        movie.note.takeIf { it.isNotBlank() }?.let { appendLine("„$it“") }
        append("— изпратено от MovieTracker")
    }
}
