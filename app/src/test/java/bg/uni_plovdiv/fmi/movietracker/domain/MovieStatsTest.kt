package bg.uni_plovdiv.fmi.movietracker.domain

import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MovieStatsTest {
    @Test
    fun emptyList_givesZeroStats() {
        assertEquals(MovieStats(0, 0, null), MovieStats.from(emptyList()))
    }

    @Test
    fun averageCountsOnlyRatedWatchedMovies() {
        val stats = MovieStats.from(
            listOf(
                Movie(title = "A", status = MovieStatus.WATCHED, rating = 4),
                Movie(title = "B", status = MovieStatus.WATCHED, rating = 5),
                Movie(title = "C", status = MovieStatus.WATCHED, rating = 0),
                Movie(title = "D", status = MovieStatus.WATCHLIST),
            ),
        )
        assertEquals(4, stats.total)
        assertEquals(3, stats.watched)
        assertEquals(4.5, stats.averageRating!!, 0.001)
    }

    @Test
    fun noRatedMovies_givesNullAverage() {
        val stats = MovieStats.from(listOf(Movie(title = "D")))
        assertEquals(1, stats.total)
        assertEquals(0, stats.watched)
        assertNull(stats.averageRating)
    }
}
