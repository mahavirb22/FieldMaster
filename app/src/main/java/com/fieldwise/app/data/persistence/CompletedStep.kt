package com.fieldwise.app.data.persistence

/**
 * How a repair step was verified.
 */
enum class VerificationMethod {
    TAP,         // Manual "Say Done" button tap
    VOICE,       // Voice recognition trigger
    AUTO_VISION  // Automatic LED state verification
}

/**
 * A single completed repair step saved in the job session.
 */
data class CompletedStep(
    val id: Int,
    val title: String,
    val instruction: String,
    val verifiedAtMs: Long,
    val verificationMethod: VerificationMethod
)
