package bg.uni_plovdiv.fmi.movietracker.data

import bg.uni_plovdiv.fmi.movietracker.data.remote.MovieDto
import bg.uni_plovdiv.fmi.movietracker.data.remote.toSearchResult
import bg.uni_plovdiv.fmi.movietracker.fakes.FakeMovieApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MovieMapperTest {
    @Test
    fun fullDto_isMappedCorrectly() {
        val result = FakeMovieApi.dto(7, "Inception").toSearchResult()!!
        assertEquals(7L, result.remoteId)
        assertEquals("Inception", result.title)
        assertEquals("2010", result.year)
        assertEquals("https://img/600x600bb.jpg", result.posterUrl)
    }

    @Test
    fun dtoWithoutIdOrTitle_isSkipped() {
        assertNull(MovieDto(trackId = null, trackName = "X").toSearchResult())
        assertNull(MovieDto(trackId = 1, trackName = " ").toSearchResult())
    }

    @Test
    fun nonMovieKind_isSkipped() {
        assertNull(FakeMovieApi.dto(1, "Inception (Soundtrack)", kind = "song").toSearchResult())
        assertEquals("X", MovieDto(trackId = 1, trackName = "X").toSearchResult()!!.title)
    }

    @Test
    fun invalidReleaseDate_givesNullYear() {
        assertNull(MovieDto(trackId = 1, trackName = "X", releaseDate = "n/a").toSearchResult()!!.year)
    }
}
