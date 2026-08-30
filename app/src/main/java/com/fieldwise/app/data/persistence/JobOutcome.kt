package com.fieldwise.app.data.persistence

/**
 * Honest outcome of a field service repair session after the final verification gate.
 */
enum class JobOutcome {
    /** Target state camera-confirmed by HSV / vision verifier after final gate check. */
    RESOLVED,

    /** Final gate camera-confirmed expected target state, but one or more steps used manual tap/voice override. */
    MANUALLY_CONFIRMED,

    /** Expected target state was not confirmed by camera after retry window / user marked unresolved. */
    ESCALATED
}
