package com.example.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class DonorWithDonations(
    @Embedded val donor: DonorEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "donorId"
    )
    val donations: List<DonationEntity>
) {
    val sortedDonations: List<DonationEntity>
        get() = donations.sortedByDescending { it.donationDateMillis }

    val totalDonations: Int
        get() = donations.size

    val lastDonation: DonationEntity?
        get() = donations.maxByOrNull { it.donationDateMillis }

    fun hasDonatedOn(dayKey: String): Boolean = donations.any { it.donationDayKey == dayKey }
}

data class DonationWithDonor(
    val donation: DonationEntity,
    val donor: DonorEntity
)

data class AppSettings(
    val whatsappEndpoint: String = DEFAULT_WHATSAPP_ENDPOINT,
    val thankYouTemplate: String = DEFAULT_THANK_YOU_TEMPLATE,
    val dailyGoal: Int = DEFAULT_DAILY_GOAL
) {
    companion object {
        const val DEFAULT_WHATSAPP_ENDPOINT = "https://domain.com/api/whatsapp/send"
        const val DEFAULT_THANK_YOU_TEMPLATE =
            "Sayın {ad}, {kan_grubu} kan grubu bağışınız için çok teşekkür ederiz! Hayat kurtardınız. ({tarih})"
        const val DEFAULT_DAILY_GOAL = 20
    }
}
