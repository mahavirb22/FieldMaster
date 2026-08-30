package com.fieldwise.app.data.vision

/**
 * Lightweight, plain-Kotlin parser for extracting hardware model and serial numbers
 * from OCR text blocks recognized by ML Kit Text Recognition.
 *
 * Has zero Android/Camera dependencies, making it easily unit-testable.
 */
object ModelNumberParser {

    private val EXPLICIT_PREFIX_REGEX = Regex(
        "(?i)(?:MODEL|M/N|MOD|S/N|SERIAL|P/N|PART)[:\\s]*([A-Z0-9\\-_]{4,25})"
    )

    private val STANDALONE_MODEL_REGEX = Regex(
        "\\b([A-Z]{1,6}[0-9]{2,6}(?:-[A-Z0-9]{2,8})?|[A-Z0-9]{2,8}-[A-Z0-9]{2,8})\\b"
    )

    private val IGNORED_WORDS = setOf(
        "ROUTER", "NETGEAR", "LINKSYS", "TPLINK", "TP-LINK", "ASUS", "CISCO",
        "STATUS", "PASSED", "FAILED", "POWER", "INTERNET", "ETHERNET", "WIRELESS",
        "DEFAULT", "SYSTEM", "ONLINE", "BUTTON", "REBOOT", "CANCEL", "SELECT"
    )

    /**
     * Parses the raw OCR text string and returns the extracted model/serial number,
     * or null if no confident pattern matches.
     */
    fun parse(rawText: String?): String? {
        if (rawText.isNullOrBlank()) return null

        // 1. Try explicit prefix search (e.g. "MODEL: XR500-AC2600" -> "XR500-AC2600")
        val explicitMatch = EXPLICIT_PREFIX_REGEX.find(rawText)
        if (explicitMatch != null) {
            val candidate = explicitMatch.groupValues[1].trim().trimEnd('.', ',', ':')
            if (isValidCandidate(candidate)) {
                return candidate
            }
        }

        // 2. Search line-by-line for standalone model patterns (e.g. "XR500-AC2600", "R7000", "ARCHER-AX50")
        val lines = rawText.split("\n", "\r")
        for (line in lines) {
            val matches = STANDALONE_MODEL_REGEX.findAll(line)
            for (match in matches) {
                val candidate = match.groupValues[1].trim()
                if (isValidCandidate(candidate)) {
                    return candidate
                }
            }
        }

        return null
    }

    private fun isValidCandidate(candidate: String): Boolean {
        if (candidate.length < 5 || candidate.length > 25) return false
        val upper = candidate.uppercase()
        if (IGNORED_WORDS.contains(upper)) return false

        // Must contain at least one digit and at least one letter (or hyphenated letter/num)
        val hasLetter = upper.any { it in 'A'..'Z' }
        val hasDigit = upper.any { it in '0'..'9' }

        return hasLetter && hasDigit
    }
}
