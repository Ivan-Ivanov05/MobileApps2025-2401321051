package bg.uni_plovdiv.fmi.movietracker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MovieValidatorTest {
    @Test
    fun validInput_hasNoErrors() {
        assertTrue(MovieValidator.validate("Inception", "2010", 5).isEmpty())
    }

    @Test
    fun blankTitle_isRejected() {
        assertEquals(listOf(ValidationError.TITLE_REQUIRED), MovieValidator.validate("   ", "", 0))
    }

    @Test
    fun emptyYear_isAllowed() {
        assertTrue(MovieValidator.validate("Movie", "", 0).isEmpty())
    }

    @Test
    fun yearOutOfRange_isRejected() {
        assertEquals(listOf(ValidationError.YEAR_INVALID), MovieValidator.validate("Movie", "1700", 0))
        assertEquals(listOf(ValidationError.YEAR_INVALID), MovieValidator.validate("Movie", "abcd", 0))
    }

    @Test
    fun ratingOutOfRange_isRejected() {
        assertEquals(listOf(ValidationError.RATING_INVALID), MovieValidator.validate("Movie", "", 6))
    }

    @Test
    fun multipleErrors_areAllReported() {
        val errors = MovieValidator.validate("", "99", -1)
        assertEquals(3, errors.size)
    }

    @Test
    fun statusToggle_switchesBothWays() {
        assertEquals(MovieStatus.WATCHED, MovieStatus.WATCHLIST.toggled())
        assertEquals(MovieStatus.WATCHLIST, MovieStatus.WATCHED.toggled())
    }
}
