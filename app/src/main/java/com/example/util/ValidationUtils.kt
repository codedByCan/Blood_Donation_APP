package com.example.util

import java.net.URI

object ValidationUtils {

    fun isValidTcknFormat(tckn: String): Boolean {
        val clean = tckn.trim()
        return clean.length == 11 && clean.all { it.isDigit() } && !clean.startsWith("0")
    }

    /**
     * Checks official Turkish Republic ID number checksum rules (informative warning).
     */
    fun matchesTcknChecksum(tckn: String): Boolean {
        if (!isValidTcknFormat(tckn)) return false
        val digits = tckn.map { it - '0' }
        val oddSum = digits[0] + digits[2] + digits[4] + digits[6] + digits[8]
        val evenSum = digits[1] + digits[3] + digits[5] + digits[7]
        val tenth = ((oddSum * 7) - evenSum).mod(10)
        if (tenth != digits[9]) return false
        val totalFirstTen = digits.take(10).sum()
        return (totalFirstTen % 10) == digits[10]
    }

    fun isValidPhone(phone: String): Boolean {
        val digits = phone.filter { it.isDigit() }
        return digits.length in 10..15
    }

    fun isValidAge(ageStr: String): Boolean {
        val age = ageStr.trim().toIntOrNull() ?: return false
        return age in 18..75
    }

    fun isValidEndpointUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (trimmed.isBlank()) return false
        return try {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase()
            (scheme == "https" || scheme == "http") && !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }
}
