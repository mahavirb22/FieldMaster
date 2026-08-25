package com.fieldwise.app.data.voice

/**
 * Defines the set of spoken phrases that trigger step confirmation.
 * Case-insensitive matching is applied by [VoiceInputManager].
 *
 * Extend this set to support additional languages or phrasing variants.
 */
object VoiceTrigger {
    val CONFIRM_PHRASES: Set<String> = setOf(
        "done",
        "okay done",
        "ok done",
        "finished",
        "complete",
        "confirmed",
        "yes done",
        "i'm done"
    )

    /**
     * Returns true if [spokenText] matches any confirmation phrase.
     * Matching is case-insensitive and trims surrounding whitespace.
     */
    fun isConfirmation(spokenText: String): Boolean {
        val normalized = spokenText.trim().lowercase()
        return CONFIRM_PHRASES.any { phrase -> normalized.contains(phrase) }
    }
}
