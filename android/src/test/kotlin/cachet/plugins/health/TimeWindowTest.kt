package cachet.plugins.health

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/**
 * Regression for [orderWindow]. Pure-logic: exercises
 * the window normalization that backstops every Health Connect read against a
 * non-ordered (start >= end) window, with no Health Connect / Flutter / Android
 * dependency, so it is a plain JVM unit test.
 */
class TimeWindowTest {
    private val t0 = Instant.ofEpochMilli(1_700_000_000_000L)
    private val fortyFiveMin = 45L * 60 * 1000
    private val t1 = t0.plusMillis(fortyFiveMin)

    @Test
    fun orderedWindowIsUntouched() {
        val w = orderWindow(t0, t1)
        assertEquals(t0, w.start)
        assertEquals(t1, w.end)
        assertEquals(false, w.corrected)
    }

    @Test
    fun invertedWindowIsSwappedFlaggedAndSpanPreserved() {
        val w = orderWindow(t1, t0)
        assertEquals(t0, w.start)
        assertEquals(t1, w.end)
        assertTrue("inverted window must be flagged corrected", w.corrected)
        assertTrue("result must be strictly ordered", w.start.isBefore(w.end))
        assertEquals(fortyFiveMin, w.end.toEpochMilli() - w.start.toEpochMilli())
    }

    @Test
    fun zeroWidthWindowIsWidenedSoItCannotThrow() {
        val w = orderWindow(t0, t0)
        assertTrue("zero-width window must be flagged corrected", w.corrected)
        assertTrue("result must be strictly ordered", w.start.isBefore(w.end))
        assertEquals(1L, w.end.toEpochMilli() - w.start.toEpochMilli())
    }
}
