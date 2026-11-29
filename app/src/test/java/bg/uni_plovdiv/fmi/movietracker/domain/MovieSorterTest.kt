package bg.uni_plovdiv.fmi.movietracker.domain

import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import org.junit.Assert.assertEquals
import org.junit.Test

class MovieSorterTest {
    private val movies = listOf(
        Movie(id = 1, title = "b movie", rating = 3, updatedAt = 10),
        Movie(id = 2, title = "A movie", rating = 5, updatedAt = 30),
        Movie(id = 3, title = "c movie", rating = 5, updatedAt = 20),
    )

    @Test
    fun byDate_newestFirst() {
        assertEquals(listOf(2L, 3L, 1L), MovieSorter.sort(movies, SortOrder.DATE).map { it.id })
    }

    @Test
    fun byTitle_alphabetical_ignoringCase() {
        assertEquals(listOf(2L, 1L, 3L), MovieSorter.sort(movies, SortOrder.TITLE).map { it.id })
    }

    @Test
    fun byRating_highestFirst_thenByTitle() {
        assertEquals(listOf(2L, 3L, 1L), MovieSorter.sort(movies, SortOrder.RATING).map { it.id })
    }

    @Test
    fun emptyList_staysEmpty() {
        assertEquals(emptyList<Movie>(), MovieSorter.sort(emptyList(), SortOrder.TITLE))
    }
}
