package com.example

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.SettingsRepository
import com.example.data.remote.WhatsAppService
import com.example.data.repository.BloodDonationRepository

class AppContainer(context: Context) {
    private val database: AppDatabase = AppDatabase.getInstance(context)
    val settingsRepository: SettingsRepository = SettingsRepository(context)
    val whatsAppService: WhatsAppService = WhatsAppService()
    val repository: BloodDonationRepository = BloodDonationRepository(
        dao = database.bloodDonationDao(),
        settingsRepository = settingsRepository,
        whatsAppService = whatsAppService
    )
}
