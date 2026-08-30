package com.fieldwise.app.data.vision

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ModelNumberParserTest {

    @Test
    fun `parse returns model number when explicit MODEL prefix is present`() {
        val input = "NETGEAR Nighthawk\nMODEL: XR500-AC2600\nS/N: 12345678"
        val result = ModelNumberParser.parse(input)
        assertEquals("XR500-AC2600", result)
    }

    @Test
    fun `parse returns model when M-N prefix is present`() {
        val input = "WiFi 6 Router\nM/N: R7000-100NAS\nMade in Vietnam"
        val result = ModelNumberParser.parse(input)
        assertEquals("R7000-100NAS", result)
    }

    @Test
    fun `parse returns standalone model pattern when no prefix is given`() {
        val input = "TP-Link ARCHER-AX50 Dual-Band Gigabit"
        val result = ModelNumberParser.parse(input)
        assertEquals("ARCHER-AX50", result)
    }

    @Test
    fun `parse returns null when raw text is blank or null`() {
        assertNull(ModelNumberParser.parse(null))
        assertNull(ModelNumberParser.parse(""))
        assertNull(ModelNumberParser.parse("   "))
    }

    @Test
    fun `parse returns null when text contains no valid model pattern`() {
        val input = "POWER INTERNET ETHERNET WIRELESS PASSED"
        assertNull(ModelNumberParser.parse(input))
    }
}
