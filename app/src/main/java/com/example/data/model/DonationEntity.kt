package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object WhatsAppDeliveryStatus {
    const val PENDING = "PENDING"
    const val SENT = "SENT"
    const val FAILED = "FAILED"
}

@Entity(
    tableName = "donations",
    foreignKeys = [
        ForeignKey(
            entity = DonorEntity::class,
            parentColumns = ["id"],
            childColumns = ["donorId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["donorId"]),
        Index(value = ["donationDayKey"]),
        Index(value = ["donationDateMillis"])
    ]
)
data class DonationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val donorId: Long,
    val donationDateMillis: Long = System.currentTimeMillis(),
    val donationDayKey: String,
    val locationNote: String = "",
    val whatsappStatus: String = WhatsAppDeliveryStatus.PENDING,
    val whatsappMessage: String = "",
    val whatsappResponseDetail: String = ""
)
