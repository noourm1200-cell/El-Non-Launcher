package com.elnon.launcher

import com.elnon.launcher.data.SpotlightEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpotlightEngineTest {

    @Test
    fun evaluateMath_handlesBasicAndPrecedence() {
        assertEquals("100", SpotlightEngine.evaluateMath("25*4"))
        assertEquals("14", SpotlightEngine.evaluateMath("2 + 3 * 4"))
        assertEquals("20", SpotlightEngine.evaluateMath("(2 + 3) * 4"))
        assertEquals("12.5", SpotlightEngine.evaluateMath("25 ÷ 2"))
        assertEquals("1,000", SpotlightEngine.evaluateMath("10 × 100"))
    }

    @Test
    fun evaluateMath_rejectsPlainNumbersAndInvalidInput() {
        assertNull(SpotlightEngine.evaluateMath("2026"))
        assertNull(SpotlightEngine.evaluateMath("-5"))
        assertNull(SpotlightEngine.evaluateMath("10/0"))
        assertNull(SpotlightEngine.evaluateMath("whatsapp"))
    }

    @Test
    fun scoreMatch_ranksExactAndPrefixHigher() {
        val exact = SpotlightEngine.scoreMatch("camera", "camera", "com.android.camera")
        val prefix = SpotlightEngine.scoreMatch("cam", "camera", "com.android.camera")
        val sub = SpotlightEngine.scoreMatch("cmr", "camera", "com.android.camera")
        assertTrue(exact > prefix)
        assertTrue(prefix > sub)
        assertTrue(sub > 0)
    }
}
