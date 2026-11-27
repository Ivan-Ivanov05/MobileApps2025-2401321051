package bg.uni_plovdiv.fmi.movietracker.domain

enum class MovieStatus {
    WATCHLIST,
    WATCHED,
    ;

    fun toggled(): MovieStatus = if (this == WATCHLIST) WATCHED else WATCHLIST
}
