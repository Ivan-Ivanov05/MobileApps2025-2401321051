package bg.uni_plovdiv.fmi.movietracker.domain

/** Филм, върнат от онлайн търсенето (още не е записан локално). */
data class SearchResult(
    val remoteId: Long,
    val title: String,
    val year: String?,
    val genre: String?,
    val posterUrl: String?,
    val overview: String?,
)
