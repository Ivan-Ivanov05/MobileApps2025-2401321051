package bg.uni_plovdiv.fmi.movietracker.domain

import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MovieQueryTest {
    private val movie = Movie(title = "Interstellar", genre = "Sci-Fi", year = "2014", note = "гледах с брат ми")

    @Test
    fun blankQuery_matchesEverything() {
        assertTrue(MovieQuery.matches(movie, "   "))
    }

    @Test
    fun matchesTitle_ignoringCase() {
        assertTrue(MovieQuery.matches(movie, "STELL"))
    }

    @Test
    fun matchesGenreYearAndNote() {
        assertTrue(MovieQuery.matches(movie, "sci"))
        assertTrue(MovieQuery.matches(movie, "2014"))
        assertTrue(MovieQuery.matches(movie, "брат"))
    }

    @Test
    fun unrelatedQuery_doesNotMatch() {
        assertFalse(MovieQuery.matches(movie, "Titanic"))
    }
}
