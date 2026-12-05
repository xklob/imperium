package io.klob.imperium.input

import io.klob.imperium.ui.theme.shiftedRainbowColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KonamiDetectorTest {

    private val fullSequence = listOf(
        KonamiKey.UP,
        KonamiKey.UP,
        KonamiKey.DOWN,
        KonamiKey.DOWN,
        KonamiKey.LEFT,
        KonamiKey.RIGHT,
        KonamiKey.LEFT,
        KonamiKey.RIGHT,
        KonamiKey.B,
        KonamiKey.A,
    )

    @Test
    fun fullSequenceMarksBAndTriggersOnA() {
        val detector = KonamiDetector()
        val results = fullSequence.map { detector.onKey(it) }
        assertEquals(
            listOf(
                KonamiKeyResult.IGNORED,
                KonamiKeyResult.IGNORED,
                KonamiKeyResult.IGNORED,
                KonamiKeyResult.IGNORED,
                KonamiKeyResult.IGNORED,
                KonamiKeyResult.IGNORED,
                KonamiKeyResult.IGNORED,
                KonamiKeyResult.IGNORED,
                KonamiKeyResult.MATCHED_B,
                KonamiKeyResult.TRIGGERED,
            ),
            results,
        )

        // Repeating the sequence triggers again cleanly
        assertEquals(KonamiKeyResult.TRIGGERED, fullSequence.map { detector.onKey(it) }.last())
    }

    @Test
    fun strayBDoesNotMatchStepEight() {
        val detector = KonamiDetector()
        assertEquals(KonamiKeyResult.IGNORED, detector.onKey(KonamiKey.B))
        assertEquals(KonamiKeyResult.IGNORED, detector.onKey(KonamiKey.UP))
        assertEquals(KonamiKeyResult.IGNORED, detector.onKey(KonamiKey.B))
    }

    @Test
    fun overlappingPrefixCompletesSequence() {
        val detector = KonamiDetector()
        assertEquals(KonamiKeyResult.IGNORED, detector.onKey(KonamiKey.UP))
        val results = fullSequence.map { detector.onKey(it) }
        assertEquals(KonamiKeyResult.MATCHED_B, results[8])
        assertEquals(KonamiKeyResult.TRIGGERED, results[9])
    }

    @Test
    fun unknownKeyResetsProgress() {
        val detector = KonamiDetector()
        fullSequence.take(8).forEach { detector.onKey(it) }
        assertEquals(KonamiKeyResult.IGNORED, detector.onKey(null))
        assertEquals(KonamiKeyResult.IGNORED, detector.onKey(KonamiKey.B))
        assertEquals(KonamiKeyResult.IGNORED, detector.onKey(KonamiKey.A))
    }

    @Test
    fun sevenVersionTapsWithinThreeSecondsTriggers() {
        val detector = KonamiDetector()
        for (i in 0 until 6) {
            assertFalse(detector.onVersionTap(i * 400L))
        }
        assertTrue(detector.onVersionTap(3_000L))

        // Counter clears after triggering
        assertFalse(detector.onVersionTap(3_100L))
    }

    @Test
    fun sevenVersionTapsOutsideThreeSecondWindowDoesNotTriggerUntilWindowFills() {
        val detector = KonamiDetector()
        assertFalse(detector.onVersionTap(0L))
        for (i in 1..5) {
            assertFalse(detector.onVersionTap(2_000L + i * 100L))
        }
        // 7th tap is 3001ms after the 1st tap -> only 6 taps within 3000ms
        assertFalse(detector.onVersionTap(3_001L))
        // 8th tap brings 7 taps within [2100, 3200] -> triggers
        assertTrue(detector.onVersionTap(3_200L))
    }

    @Test
    fun rainbowColorShiftWrapsSeamlessly() {
        val start = shiftedRainbowColors(0f)
        val wrapped = shiftedRainbowColors(1f)
        assertEquals(7, start.size)
        assertEquals(start, wrapped)
    }
}
