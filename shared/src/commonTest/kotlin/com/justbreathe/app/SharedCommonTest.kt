package com.justbreathe.app

import kotlin.test.Test
import kotlin.test.assertEquals

class SharedCommonTest {

    @Test
    fun testBreathingTechniquesList() {
        assertEquals(4, techniques.size)
        val resonant = techniques.first { it.name == "Resonant Breathing" }
        assertEquals("5.5", resonant.inhale.formatOneDecimal())
        assertEquals("5.5", resonant.exhale.formatOneDecimal())
    }

    @Test
    fun testFloatFormatOneDecimal() {
        assertEquals("4.0", 4f.formatOneDecimal())
        assertEquals("5.5", 5.5f.formatOneDecimal())
        assertEquals("0.0", 0f.formatOneDecimal())
        assertEquals("7.8", 7.77f.formatOneDecimal())
        assertEquals("15.0", 15f.formatOneDecimal())
    }
}