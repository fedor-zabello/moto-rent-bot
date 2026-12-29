package com.motorent.telegram.handler

/**
 * Normalizes and validates a phone number entered by the user (manual input or
 * a shared contact). The result is limited to an optional leading `+` followed
 * by 10-15 digits, which both normalizes Russian numbers (`8`/`7` → `+7`) and
 * guarantees that no character other than digits ever reaches downstream
 * storage or the CRM.
 */
object PhoneNumber {

    private val PATTERN = Regex("^\\+\\d{10,15}$")

    /**
     * Returns the normalized `+<digits>` form, or `null` when the input cannot be
     * parsed into a valid phone number.
     */
    fun normalize(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val hasPlus = raw.contains('+')
        val digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return null

        val normalized = when {
            hasPlus -> "+$digits"
            digits.length == 11 && digits.startsWith('8') -> "+7" + digits.substring(1)
            digits.length == 11 && digits.startsWith('7') -> "+$digits"
            else -> "+$digits"
        }

        return normalized.takeIf { PATTERN.matches(it) }
    }
}
