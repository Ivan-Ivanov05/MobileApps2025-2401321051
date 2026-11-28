package bg.uni_plovdiv.fmi.movietracker.domain

import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareTextBuilderTest {
    @Test
    fun watchedMovie_containsTitleYearAndStars() {
        val text = ShareTextBuilder.build(
            Movie(title = "Inception", year = "2010", genre = "Sci-Fi", status = MovieStatus.WATCHED, rating = 4),
        )
        assertTrue(text.contains("Inception (2010)"))
        assertTrue(text.contains("Жанр: Sci-Fi"))
        assertTrue(text.contains("★★★★☆"))
    }

    @Test
    fun watchlistMovie_mentionsWatchlist_andNote() {
        val text = ShareTextBuilder.build(Movie(title = "Dune", note = "с приятели"))
        assertTrue(text.contains("В списъка ми за гледане"))
        assertTrue(text.contains("„с приятели“"))
        assertFalse(text.contains("★"))
    }
}
