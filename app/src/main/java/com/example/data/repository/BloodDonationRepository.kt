package com.example.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.data.local.BloodDonationDao
import com.example.data.local.SettingsRepository
import com.example.data.model.AppSettings
import com.example.data.model.DonationEntity
import com.example.data.model.DonorEntity
import com.example.data.model.DonorWithDonations
import com.example.data.model.WhatsAppDeliveryStatus
import com.example.data.remote.WhatsAppSendResult
import com.example.data.remote.WhatsAppService
import com.example.util.TurkishUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

sealed class SaveDonorResult {
    data class Success(val donorId: Long, val donationOutcome: DonationRecordOutcome? = null) : SaveDonorResult()
    data class DuplicateTckn(val message: String = "Bu TCKN ile kayıtlı bir bağışçı zaten mevcut.") : SaveDonorResult()
    data class Error(val message: String) : SaveDonorResult()
}

data class DonationRecordOutcome(
    val donationId: Long,
    val whatsappResult: WhatsAppSendResult,
    val messageSent: String
)

class BloodDonationRepository(
    private val dao: BloodDonationDao,
    private val settingsRepository: SettingsRepository,
    private val whatsAppService: WhatsAppService
) {
    val allDonorsWithDonations: Flow<List<DonorWithDonations>> = dao.observeAllDonorsWithDonations()
    val allDonations: Flow<List<DonationEntity>> = dao.observeAllDonations()
    val settings: StateFlow<AppSettings> = settingsRepository.settings

    fun observeDonor(donorId: Long): Flow<DonorWithDonations?> = dao.observeDonorWithDonations(donorId)

    suspend fun saveNewDonor(
        tckn: String,
        fullName: String,
        age: Int,
        bloodType: String,
        city: String,
        phone: String,
        notes: String,
        recordFirstDonationToday: Boolean
    ): SaveDonorResult {
        val cleanTckn = tckn.trim()
        val existing = dao.getDonorByTckn(cleanTckn)
        if (existing != null) {
            return SaveDonorResult.DuplicateTckn()
        }

        val entity = DonorEntity(
            tckn = cleanTckn,
            fullName = fullName.trim(),
            age = age,
            bloodType = bloodType.trim().uppercase().replace('0', 'O'),
            city = city.trim(),
            phone = phone.trim(),
            notes = notes.trim()
        )

        return try {
            val id = dao.insertDonor(entity)
            val outcome = if (recordFirstDonationToday) {
                recordDonationToday(entity.copy(id = id))
            } else null
            SaveDonorResult.Success(donorId = id, donationOutcome = outcome)
        } catch (_: SQLiteConstraintException) {
            SaveDonorResult.DuplicateTckn()
        } catch (e: Exception) {
            SaveDonorResult.Error(e.localizedMessage ?: "Kayıt sırasında bir hata oluştu.")
        }
    }

    suspend fun updateDonor(donor: DonorEntity): SaveDonorResult {
        val cleanTckn = donor.tckn.trim()
        val existing = dao.getDonorByTckn(cleanTckn)
        if (existing != null && existing.id != donor.id) {
            return SaveDonorResult.DuplicateTckn()
        }
        return try {
            dao.updateDonor(
                donor.copy(
                    tckn = cleanTckn,
                    fullName = donor.fullName.trim(),
                    bloodType = donor.bloodType.trim().uppercase().replace('0', 'O'),
                    city = donor.city.trim(),
                    phone = donor.phone.trim(),
                    notes = donor.notes.trim()
                )
            )
            SaveDonorResult.Success(donorId = donor.id)
        } catch (_: SQLiteConstraintException) {
            SaveDonorResult.DuplicateTckn()
        } catch (e: Exception) {
            SaveDonorResult.Error(e.localizedMessage ?: "Güncelleme sırasında bir hata oluştu.")
        }
    }

    suspend fun deleteDonor(donorId: Long) {
        dao.deleteDonorById(donorId)
    }

    suspend fun deleteDonation(donationId: Long) {
        dao.deleteDonationById(donationId)
    }

    suspend fun recordDonationToday(donor: DonorEntity): DonationRecordOutcome {
        val now = System.currentTimeMillis()
        val dayKey = TurkishUtils.todayDayKey(now)
        val currentSettings = settingsRepository.settings.value
        val message = TurkishUtils.buildThankYouMessage(
            template = currentSettings.thankYouTemplate,
            fullName = donor.fullName,
            bloodType = donor.bloodType,
            dateMillis = now
        )

        val initialDonation = DonationEntity(
            donorId = donor.id,
            donationDateMillis = now,
            donationDayKey = dayKey,
            locationNote = donor.city,
            whatsappStatus = WhatsAppDeliveryStatus.PENDING,
            whatsappMessage = message,
            whatsappResponseDetail = "Gönderiliyor…"
        )
        val donationId = dao.insertDonation(initialDonation)

        val sendResult = whatsAppService.sendThankYouMessage(
            endpointUrl = currentSettings.whatsappEndpoint,
            rawPhone = donor.phone,
            message = message,
            donorName = donor.fullName,
            bloodType = donor.bloodType,
            dateDisplay = TurkishUtils.formatDateShort(now)
        )

        when (sendResult) {
            is WhatsAppSendResult.Success -> {
                dao.updateDonationWhatsAppStatus(
                    donationId = donationId,
                    status = WhatsAppDeliveryStatus.SENT,
                    detail = sendResult.detail,
                    message = message
                )
            }
            is WhatsAppSendResult.Failure -> {
                dao.updateDonationWhatsAppStatus(
                    donationId = donationId,
                    status = WhatsAppDeliveryStatus.FAILED,
                    detail = sendResult.reason,
                    message = message
                )
            }
        }

        return DonationRecordOutcome(
            donationId = donationId,
            whatsappResult = sendResult,
            messageSent = message
        )
    }

    suspend fun retryWhatsApp(donationId: Long): WhatsAppSendResult {
        val donation = dao.getDonationById(donationId)
            ?: return WhatsAppSendResult.Failure("Bağış kaydı bulunamadı.")
        val donor = dao.getDonorById(donation.donorId)
            ?: return WhatsAppSendResult.Failure("Bağışçı kaydı bulunamadı.")

        val currentSettings = settingsRepository.settings.value
        val message = donation.whatsappMessage.ifBlank {
            TurkishUtils.buildThankYouMessage(
                template = currentSettings.thankYouTemplate,
                fullName = donor.fullName,
                bloodType = donor.bloodType,
                dateMillis = donation.donationDateMillis
            )
        }

        dao.updateDonationWhatsAppStatus(
            donationId = donation.id,
            status = WhatsAppDeliveryStatus.PENDING,
            detail = "Yeniden gönderiliyor…",
            message = message
        )

        val sendResult = whatsAppService.sendThankYouMessage(
            endpointUrl = currentSettings.whatsappEndpoint,
            rawPhone = donor.phone,
            message = message,
            donorName = donor.fullName,
            bloodType = donor.bloodType,
            dateDisplay = TurkishUtils.formatDateShort(donation.donationDateMillis)
        )

        when (sendResult) {
            is WhatsAppSendResult.Success -> dao.updateDonationWhatsAppStatus(
                donationId = donation.id,
                status = WhatsAppDeliveryStatus.SENT,
                detail = sendResult.detail,
                message = message
            )
            is WhatsAppSendResult.Failure -> dao.updateDonationWhatsAppStatus(
                donationId = donation.id,
                status = WhatsAppDeliveryStatus.FAILED,
                detail = sendResult.reason,
                message = message
            )
        }
        return sendResult
    }

    fun updateSettings(endpoint: String, template: String, dailyGoal: Int) {
        settingsRepository.updateSettings(endpoint, template, dailyGoal)
    }

    fun resetSettings() {
        settingsRepository.resetDefaults()
    }
}
