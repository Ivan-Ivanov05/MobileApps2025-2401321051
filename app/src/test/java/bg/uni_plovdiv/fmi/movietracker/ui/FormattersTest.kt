package bg.uni_plovdiv.fmi.movietracker.ui

import bg.uni_plovdiv.fmi.movietracker.ui.common.subtitleOf
import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {
    @Test
    fun subtitle_joinsYearAndGenre() {
        assertEquals("2010 • Sci-Fi", subtitleOf("2010", "Sci-Fi"))
    }

    @Test
    fun subtitle_skipsMissingParts() {
        assertEquals("2010", subtitleOf("2010", null))
        assertEquals("Drama", subtitleOf(" ", "Drama"))
    }

    @Test
    fun subtitle_isEmptyWhenNothingKnown() {
        assertEquals("", subtitleOf(null, ""))
    }
}
