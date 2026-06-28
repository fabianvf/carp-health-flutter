package cachet.plugins.health

import java.time.Instant

/**
 * Result of normalizing a read window so it is always strictly ordered
 * (start before end). [corrected] is true when the input was non-ordered and
 * had to be fixed — callers log that so a wonky window is visible, not silent.
 */
internal data class OrderedWindow(
    val start: Instant,
    val end: Instant,
    val corrected: Boolean,
)

/**
 * Normalize a (start, end) pair into a strictly-ordered window.
 *
 * Health Connect's `TimeRangeFilter.between(start, end)` throws
 * `IllegalArgumentException("startTime must be before endTime")` for any
 * non-ordered window, and the plugin's blanket read catch swallows that into
 * an EMPTY list — so a single bad window would empty the whole read. Rather
 * than drop data, normalize:
 *
 *  - ordered (start < end): unchanged.
 *  - zero-width (start == end): widen the end by 1ms so the boundary record(s)
 *    are still returned instead of throwing.
 *  - inverted (start > end): swap, so the intended span is still read.
 *
 * Pure (only `java.time.Instant`) so it is unit-testable on a plain JVM without
 * Health Connect, Flutter, or an emulator.
 */
internal fun orderWindow(start: Instant, end: Instant): OrderedWindow = when {
    start.isBefore(end) -> OrderedWindow(start, end, corrected = false)
    start == end -> OrderedWindow(start, end.plusMillis(1), corrected = true)
    else -> OrderedWindow(end, start, corrected = true)
}
