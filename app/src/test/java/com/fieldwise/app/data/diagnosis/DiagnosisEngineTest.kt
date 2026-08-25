package com.fieldwise.app.data.diagnosis

import com.fieldwise.app.data.vision.LedState
import com.fieldwise.app.data.vision.LedStates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for [DiagnosisEngine].
 *
 * Each test covers one explicit rule branch. Tests run on the JVM (no Android deps).
 * Run via: ./gradlew test
 */
class DiagnosisEngineTest {

    // --- Rule 1: Power failure ---

    @Test
    fun `diagnose power off returns power failure`() {
        val result = DiagnosisEngine.diagnose(
            LedStates(power = LedState.OFF, wan = LedState.OFF, internet = LedState.OFF)
        )
        assertEquals("Power failure", result.diagnosisHeadline)
        assertEquals(95, result.confidencePercentage)
    }

    @Test
    fun `diagnose power off sets all checks to failed`() {
        val result = DiagnosisEngine.diagnose(
            LedStates(power = LedState.OFF, wan = LedState.RED, internet = LedState.OFF)
        )
        assertTrue("All condition checks should be failed for power-off",
            result.conditionChecks.none { it.passed })
    }

    // --- Rule 2: WAN connection failure (demo case) ---

    @Test
    fun `diagnose power green wan red internet off returns WAN connection failure`() {
        val result = DiagnosisEngine.diagnose(
            LedStates(power = LedState.GREEN, wan = LedState.RED, internet = LedState.OFF)
        )
        assertEquals("WAN connection failure", result.diagnosisHeadline)
        assertEquals(87, result.confidencePercentage)
    }

    @Test
    fun `diagnose WAN failure condition checks has power and LAN passed, WAN and internet failed`() {
        val result = DiagnosisEngine.diagnose(
            LedStates(power = LedState.GREEN, wan = LedState.RED, internet = LedState.OFF)
        )
        val checkMap = result.conditionChecks.associateBy { it.label }
        assertTrue(checkMap["Power connected"]?.passed == true)
        assertTrue(checkMap["LAN cable detected"]?.passed == true)
        assertTrue(checkMap["WAN connection"]?.passed == false)
        assertTrue(checkMap["Internet indicator"]?.passed == false)
    }

    @Test
    fun `diagnose WAN failure evidence list is not empty`() {
        val result = DiagnosisEngine.diagnose(
            LedStates(power = LedState.GREEN, wan = LedState.RED, internet = LedState.OFF)
        )
        assertTrue("Evidence list must not be empty", result.evidenceBullets.isNotEmpty())
    }

    // --- Rule 3: No fault detected ---

    @Test
    fun `diagnose all green returns no fault detected`() {
        val result = DiagnosisEngine.diagnose(
            LedStates(power = LedState.GREEN, wan = LedState.GREEN, internet = LedState.GREEN)
        )
        assertEquals("No fault detected", result.diagnosisHeadline)
        assertEquals(99, result.confidencePercentage)
    }

    @Test
    fun `diagnose all green all checks pass`() {
        val result = DiagnosisEngine.diagnose(
            LedStates(power = LedState.GREEN, wan = LedState.GREEN, internet = LedState.GREEN)
        )
        assertTrue("All checks must pass for all-green LED state",
            result.conditionChecks.all { it.passed })
    }

    // --- Rule 4: No upstream link ---

    @Test
    fun `diagnose power green wan off returns no upstream link`() {
        val result = DiagnosisEngine.diagnose(
            LedStates(power = LedState.GREEN, wan = LedState.OFF, internet = LedState.OFF)
        )
        assertEquals("No upstream link", result.diagnosisHeadline)
        assertEquals(82, result.confidencePercentage)
    }

    // --- Fallback rule ---

    @Test
    fun `diagnose unrecognized state returns manual inspection fallback`() {
        // GREEN power, RED wan, GREEN internet — an unusual combination
        val result = DiagnosisEngine.diagnose(
            LedStates(power = LedState.GREEN, wan = LedState.RED, internet = LedState.GREEN)
        )
        assertEquals("Unknown fault — manual inspection required", result.diagnosisHeadline)
        assertEquals(60, result.confidencePercentage)
    }

    // --- Object name propagation ---

    @Test
    fun `diagnose uses provided objectName in result`() {
        val result = DiagnosisEngine.diagnose(
            ledStates = LedStates(power = LedState.GREEN, wan = LedState.GREEN, internet = LedState.GREEN),
            objectName = "Test Router Model X"
        )
        assertEquals("Test Router Model X", result.objectName)
    }
}
