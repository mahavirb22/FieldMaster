package com.fieldwise.app.data.persistence

/**
 * A complete record of one field service session, from scan to job report.
 *
 * Built incrementally during the GuidedRepair flow and persisted by
 * [JobSessionRepository] when the final step is verified.
 */
data class JobSession(
    /** Unique identifier (timestamp-based for simplicity). */
    val id: String,

    /** Unix timestamp (ms) when the session started (camera opened). */
    val startTimeMs: Long,

    /** Total elapsed time in milliseconds from scan to final verification. */
    val elapsedMs: Long,

    /** Human-readable device name, e.g. "Wi-Fi Router". */
    val objectName: String,

    /** Diagnosis headline from [DiagnosisEngine], e.g. "WAN connection failure". */
    val diagnosedProblem: String,

    /** Full evidence bullet list from [DiagnosisEngine]. */
    val evidenceList: List<String>,

    /** AI confidence score (0–100). */
    val confidencePercentage: Int,

    /** Ordered list of completed repair steps with timing and verification method. */
    val completedSteps: List<CompletedStep>,

    /** Final LED states observed after all steps completed. */
    val finalLedStates: FinalLedSnapshot,

    /** Optional extracted model number from OCR. */
    val modelNumber: String? = null,

    /** Honest session outcome determined by the final verification gate. */
    val outcome: JobOutcome = JobOutcome.RESOLVED,

    /** Human-readable result status, e.g. "Issue resolved". */
    val result: String = "Issue resolved"
)

/** Serialization-friendly snapshot of LED states (avoids persisting the enum directly). */
data class FinalLedSnapshot(
    val power: String,
    val wan: String,
    val internet: String
)
