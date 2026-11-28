package bg.uni_plovdiv.fmi.movietracker.domain

enum class ValidationError {
    TITLE_REQUIRED,
    YEAR_INVALID,
    RATING_INVALID,
}

/** Чиста бизнес логика за валидиране на формата - покрита с unit тестове. */
object MovieValidator {
    const val MIN_YEAR = 1888
    const val MAX_YEAR = 2100
    const val MAX_RATING = 5

    fun validate(title: String, year: String, rating: Int): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()
        if (title.isBlank()) errors += ValidationError.TITLE_REQUIRED
        if (year.isNotBlank()) {
            val parsed = year.trim().toIntOrNull()
            if (parsed == null || parsed !in MIN_YEAR..MAX_YEAR) errors += ValidationError.YEAR_INVALID
        }
        if (rating !in 0..MAX_RATING) errors += ValidationError.RATING_INVALID
        return errors
    }
}
