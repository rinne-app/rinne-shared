package com.rinne.libraries.position.core

/**
 * Keys of a manual order (the synced `position` of notes, folders, tasks and the other arranged
 * types), used by the client and the server alike: strings that sort by their characters, so an item
 * moves by getting a key between its new neighbours and nothing else changes (fractional indexing).
 * Digits and letters only, `0`–`9`, `A`–`Z`, `a`–`z` in that order; a key never ends with `0`, so
 * there is always room between two keys.
 */
object Positions {
    private const val Digits = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"
    private const val Zero = '0'
    private val Base = Digits.length

    /** A key after [before] and before [after] (`null`: no neighbour on that side). */
    fun between(before: String?, after: String?): String {
        require(before == null || after == null || before < after) { "$before must sort before $after" }
        require(before?.endsWith(Zero) != true && after?.endsWith(Zero) != true) { "keys never end with $Zero" }
        return midpoint(before.orEmpty(), after)
    }

    /** Keys for [count] items in a row: the first manual order of a list. */
    fun spread(count: Int): List<String> {
        var previous: String? = null
        return List(count) { between(previous, null).also { previous = it } }
    }

    private fun midpoint(low: String, high: String?): String {
        if (high != null) {
            // A shared prefix stays; the key is decided after it (a short low key reads as padded with zeros).
            var shared = 0
            while (shared < high.length && (low.getOrNull(shared) ?: Zero) == high[shared]) shared++
            if (shared > 0) return high.substring(0, shared) + midpoint(low.drop(shared), high.drop(shared))
        }
        val lowDigit = low.firstOrNull()?.let(Digits::indexOf) ?: 0
        val highDigit = high?.let { Digits.indexOf(it.first()) } ?: Base
        return when {
            highDigit - lowDigit > 1 -> Digits[(lowDigit + highDigit) / 2].toString()
            // Adjacent digits: the high key's first digit alone sorts between them.
            high != null && high.length > 1 -> high.substring(0, 1)
            // No room at this digit: keep the low one and go one digit further.
            else -> Digits[lowDigit] + midpoint(low.drop(1), null)
        }
    }
}
