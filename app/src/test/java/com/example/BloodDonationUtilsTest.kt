package com.example

import com.example.util.TurkishUtils
import com.example.util.ValidationUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BloodDonationUtilsTest {

    @Test
    fun phoneNormalization_formatsTurkishNumbersForWhatsApp() {
        assertEquals("905321234567", TurkishUtils.normalizePhoneForWhatsApp("0532 123 45 67"))
        assertEquals("905321234567", TurkishUtils.normalizePhoneForWhatsApp("5321234567"))
        assertEquals("905321234567", TurkishUtils.normalizePhoneForWhatsApp("+90 532 123 45 67"))
    }

    @Test
    fun bloodTypeMatching_handlesTurkishZeroAndLetterO() {
        assertTrue(TurkishUtils.matchesBloodType("O+", "0+"))
        assertTrue(TurkishUtils.matchesBloodType("O-", "0-"))
        assertTrue(TurkishUtils.matchesBloodType("AB+", "ab+"))
        assertFalse(TurkishUtils.matchesBloodType("A+", "B+"))
    }

    @Test
    fun tcknValidation_checksFormatAndChecksum() {
        assertFalse(ValidationUtils.isValidTcknFormat("01234567890"))
        assertFalse(ValidationUtils.isValidTcknFormat("12345"))
        assertTrue(ValidationUtils.isValidTcknFormat("10000000146"))
        assertTrue(ValidationUtils.matchesTcknChecksum("10000000146"))
        assertFalse(ValidationUtils.matchesTcknChecksum("11111111111"))
    }

    @Test
    fun endpointValidation_requiresHttpOrHttps() {
        assertTrue(ValidationUtils.isValidEndpointUrl("https://domain.com/api/whatsapp/send"))
        assertTrue(ValidationUtils.isValidEndpointUrl("http://192.168.1.5:3000/send"))
        assertFalse(ValidationUtils.isValidEndpointUrl("domain.com/api"))
        assertFalse(ValidationUtils.isValidEndpointUrl(""))
    }

    @Test
    fun thankYouTemplate_replacesPlaceholders() {
        val msg = TurkishUtils.buildThankYouMessage(
            template = "Teşekkürler {ad}, {kan_grubu} ({tarih})",
            fullName = "Ayşe Demir",
            bloodType = "0+",
            dateMillis = 1735286400000L
        )
        assertTrue(msg.contains("Ayşe Demir"))
        assertTrue(msg.contains("0+"))
    }
}
