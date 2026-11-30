package bg.uni_plovdiv.fmi.movietracker.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class MovieStatusTest {
    @Test
    fun toggled_switchesBetweenStatuses() {
        assertEquals(MovieStatus.WATCHED, MovieStatus.WATCHLIST.toggled())
        assertEquals(MovieStatus.WATCHLIST, MovieStatus.WATCHED.toggled())
    }

    @Test
    fun toggledTwice_returnsOriginal() {
        MovieStatus.entries.forEach { assertEquals(it, it.toggled().toggled()) }
    }
}
