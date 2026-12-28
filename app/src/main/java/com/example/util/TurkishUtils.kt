package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TurkishUtils {

    val turkishLocale: Locale = Locale.forLanguageTag("tr-TR")

    fun normalizeForSearch(text: String): String {
        return text
            .replace('İ', 'i')
            .replace('I', 'ı')
            .lowercase(turkishLocale)
            .replace('0', 'o')
            .trim()
    }

    fun matchesBloodType(donorBloodType: String, query: String): Boolean {
        val normDonor = donorBloodType.trim().uppercase(Locale.US).replace('0', 'O')
        val normQuery = query.trim().uppercase(Locale.US).replace('0', 'O')
        return normDonor == normQuery || normDonor.contains(normQuery)
    }

    fun normalizePhoneForWhatsApp(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        return when {
            digits.startsWith("90") && digits.length >= 12 -> digits
            digits.startsWith("0") && digits.length == 11 -> "9$digits"
            digits.length == 10 && digits.startsWith("5") -> "90$digits"
            else -> digits
        }
    }

    fun formatPhoneDisplay(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        return when {
            digits.length == 11 && digits.startsWith("0") ->
                "${digits.substring(0, 4)} ${digits.substring(4, 7)} ${digits.substring(7, 9)} ${digits.substring(9, 11)}"
            digits.length == 10 && digits.startsWith("5") ->
                "0${digits.substring(0, 3)} ${digits.substring(3, 6)} ${digits.substring(6, 8)} ${digits.substring(8, 10)}"
            digits.length == 12 && digits.startsWith("90") ->
                "+90 ${digits.substring(2, 5)} ${digits.substring(5, 8)} ${digits.substring(8, 10)} ${digits.substring(10, 12)}"
            else -> rawPhone.trim()
        }
    }

    fun formatDialUri(rawPhone: String): String {
        val cleaned = rawPhone.filter { it.isDigit() || it == '+' }
        return "tel:$cleaned"
    }

    fun todayDayKey(nowMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(nowMillis))
    }

    fun formatDateShort(millis: Long): String {
        val sdf = SimpleDateFormat("dd.MM.yyyy", turkishLocale)
        return sdf.format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy • HH:mm", turkishLocale)
        return sdf.format(Date(millis))
    }

    fun formatMonthLabel(year: Int, monthZeroIndexed: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val sdf = SimpleDateFormat("MMM", turkishLocale)
        return sdf.format(cal.time).replaceFirstChar { it.titlecase(turkishLocale) }
    }

    fun monthKey(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
        return sdf.format(Date(millis))
    }

    fun lastSixMonthBuckets(nowMillis: Long = System.currentTimeMillis()): List<Pair<String, String>> {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, -5)
        }
        val result = mutableListOf<Pair<String, String>>()
        val keyFmt = SimpleDateFormat("yyyy-MM", Locale.US)
        val lblFmt = SimpleDateFormat("MMM", turkishLocale)
        repeat(6) {
            val key = keyFmt.format(cal.time)
            val label = lblFmt.format(cal.time).replaceFirstChar { it.titlecase(turkishLocale) }
            result.add(key to label)
            cal.add(Calendar.MONTH, 1)
        }
        return result
    }

    fun initials(fullName: String): String {
        val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase(turkishLocale)
            else -> "${parts.first().first()}${parts.last().first()}".uppercase(turkishLocale)
        }
    }

    fun buildThankYouMessage(
        template: String,
        fullName: String,
        bloodType: String,
        dateMillis: Long
    ): String {
        return template
            .replace("{ad}", fullName.trim())
            .replace("{kan_grubu}", bloodType)
            .replace("{tarih}", formatDateShort(dateMillis))
    }

    val turkishCities: List<String> = listOf(
        "Adana", "Adıyaman", "Afyonkarahisar", "Ağrı", "Aksaray", "Amasya", "Ankara", "Antalya",
        "Ardahan", "Artvin", "Aydın", "Balıkesir", "Bartın", "Batman", "Bayburt", "Bilecik",
        "Bingöl", "Bitlis", "Bolu", "Burdur", "Bursa", "Çanakkale", "Çankırı", "Çorum",
        "Denizli", "Diyarbakır", "Düzce", "Edirne", "Elazığ", "Erzincan", "Erzurum", "Eskişehir",
        "Gaziantep", "Giresun", "Gümüşhane", "Hakkari", "Hatay", "Iğdır", "Isparta", "İstanbul",
        "İzmir", "Kahramanmaraş", "Karabük", "Karaman", "Kars", "Kastamonu", "Kayseri", "Kırıkkale",
        "Kırklareli", "Kırşehir", "Kilis", "Kocaeli", "Konya", "Kütahya", "Malatya", "Manisa",
        "Mardin", "Mersin", "Muğla", "Muş", "Nevşehir", "Niğde", "Ordu", "Osmaniye",
        "Rize", "Sakarya", "Samsun", "Siirt", "Sinop", "Sivas", "Şanlıurfa", "Şırnak",
        "Tekirdağ", "Tokat", "Trabzon", "Tunceli", "Uşak", "Van", "Yalova", "Yozgat", "Zonguldak"
    )
}
