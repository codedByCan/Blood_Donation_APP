package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "donors",
    indices = [
        Index(value = ["tckn"], unique = true),
        Index(value = ["bloodType"]),
        Index(value = ["city"])
    ]
)
data class DonorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tckn: String,
    val fullName: String,
    val age: Int,
    val bloodType: String,
    val city: String,
    val phone: String,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)
