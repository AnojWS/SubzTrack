package lk.senevilabs.subztrack

import lk.senevilabs.subztrack.features.insights.spendBreakdown
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The donut chart sweeps each slice from where the previous one ended, so the shares
 * must cover the full circle. A drifting share silently leaves a gap in the ring.
 */
class SpendBreakdownTest {
    @Test
    fun `category shares cover the whole circle`() {
        assertEquals(1.0f, spendBreakdown.sumOf { it.share.toDouble() }.toFloat(), 0.0001f)
    }

    @Test
    fun `every category has a positive share`() {
        assertEquals(emptyList<String>(), spendBreakdown.filter { it.share <= 0f }.map { it.name })
    }
}
