package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppSettings
import com.example.data.model.BloodType
import com.example.data.model.DonationEntity
import com.example.data.model.DonationWithDonor
import com.example.data.model.DonorEntity
import com.example.data.model.DonorWithDonations
import com.example.data.model.WhatsAppDeliveryStatus
import com.example.data.remote.WhatsAppSendResult
import com.example.data.repository.BloodDonationRepository
import com.example.data.repository.SaveDonorResult
import com.example.util.TurkishUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BloodDonationViewModel(
    private val repository: BloodDonationRepository
) : ViewModel() {

    private val activeTab = MutableStateFlow(MainTab.HOME)
    private val searchQuery = MutableStateFlow("")
    private val selectedBloodType = MutableStateFlow<String?>(null)
    private val selectedDonorId = MutableStateFlow<Long?>(null)
    private val editingDonor = MutableStateFlow<DonorEntity?>(null)
    private val isDonorFormOpen = MutableStateFlow(false)
    private val isSettingsOpen = MutableStateFlow(false)
    private val isProcessingDonation = MutableStateFlow(false)
    private val formError = MutableStateFlow<String?>(null)

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private val filterFlow = combine(
        activeTab,
        searchQuery,
        selectedBloodType,
        selectedDonorId
    ) { tab, query, blood, donorId ->
        FilterBundle(tab, query, blood, donorId)
    }

    private val modalFlow = combine(
        editingDonor,
        isDonorFormOpen,
        isSettingsOpen,
        isProcessingDonation,
        formError
    ) { edit, formOpen, settingsOpen, processing, error ->
        ModalBundle(edit, formOpen, settingsOpen, processing, error)
    }

    val uiState: StateFlow<BloodDonationUiState> = combine(
        repository.allDonorsWithDonations,
        repository.allDonations,
        repository.settings,
        filterFlow,
        modalFlow
    ) { donorsWithDonations, allDonations, settings, filters, modals ->
        val filtered = filterDonors(donorsWithDonations, filters.query, filters.bloodType)
        val stats = computeStats(donorsWithDonations, allDonations)
        BloodDonationUiState(
            isLoading = false,
            activeTab = filters.tab,
            searchQuery = filters.query,
            selectedBloodType = filters.bloodType,
            allDonors = donorsWithDonations,
            filteredDonors = filtered,
            stats = stats,
            settings = settings,
            selectedDonorId = filters.selectedDonorId,
            editingDonor = modals.editingDonor,
            isDonorFormOpen = modals.isDonorFormOpen,
            isSettingsOpen = modals.isSettingsOpen,
            isProcessingDonation = modals.isProcessingDonation,
            formError = modals.formError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BloodDonationUiState(isLoading = true)
    )

    fun selectTab(tab: MainTab) {
        activeTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun toggleBloodTypeFilter(bloodType: String?) {
        selectedBloodType.value = when {
            bloodType == null -> null
            selectedBloodType.value == bloodType -> null
            else -> bloodType
        }
    }

    fun setBloodTypeAndOpenDonors(bloodType: String) {
        selectedBloodType.value = if (selectedBloodType.value == bloodType) null else bloodType
        activeTab.value = MainTab.DONORS
    }

    fun openDonorDetail(donorId: Long) {
        selectedDonorId.value = donorId
    }

    fun closeDonorDetail() {
        selectedDonorId.value = null
    }

    fun openAddDonorForm() {
        editingDonor.value = null
        formError.value = null
        isDonorFormOpen.value = true
    }

    fun openEditDonorForm(donor: DonorEntity) {
        editingDonor.value = donor
        formError.value = null
        isDonorFormOpen.value = true
    }

    fun closeDonorForm() {
        isDonorFormOpen.value = false
        editingDonor.value = null
        formError.value = null
    }

    fun openSettings() {
        isSettingsOpen.value = true
    }

    fun closeSettings() {
        isSettingsOpen.value = false
    }

    fun saveDonor(
        tckn: String,
        fullName: String,
        age: Int,
        bloodType: String,
        city: String,
        phone: String,
        notes: String,
        recordFirstDonationToday: Boolean
    ) {
        val currentEdit = editingDonor.value
        formError.value = null
        viewModelScope.launch {
            isProcessingDonation.value = recordFirstDonationToday && currentEdit == null
            val result = if (currentEdit == null) {
                repository.saveNewDonor(
                    tckn = tckn,
                    fullName = fullName,
                    age = age,
                    bloodType = bloodType,
                    city = city,
                    phone = phone,
                    notes = notes,
                    recordFirstDonationToday = recordFirstDonationToday
                )
            } else {
                repository.updateDonor(
                    currentEdit.copy(
                        tckn = tckn,
                        fullName = fullName,
                        age = age,
                        bloodType = bloodType,
                        city = city,
                        phone = phone,
                        notes = notes
                    )
                )
            }
            isProcessingDonation.value = false

            when (result) {
                is SaveDonorResult.Success -> {
                    closeDonorForm()
                    val outcome = result.donationOutcome
                    if (outcome != null) {
                        val success = outcome.whatsappResult is WhatsAppSendResult.Success
                        val detail = when (val r = outcome.whatsappResult) {
                            is WhatsAppSendResult.Success -> r.detail
                            is WhatsAppSendResult.Failure -> r.reason
                        }
                        _events.emit(
                            UiEvent.ShowDonationResult(
                                donorName = fullName.trim(),
                                bloodType = bloodType,
                                success = success,
                                detail = detail,
                                donationId = outcome.donationId
                            )
                        )
                    } else {
                        _events.emit(
                            UiEvent.ShowMessage(
                                if (currentEdit == null) "Bağışçı kaydedildi." else "Bağışçı bilgileri güncellendi."
                            )
                        )
                    }
                }
                is SaveDonorResult.DuplicateTckn -> {
                    formError.value = result.message
                }
                is SaveDonorResult.Error -> {
                    formError.value = result.message
                }
            }
        }
    }

    fun deleteDonor(donor: DonorEntity) {
        viewModelScope.launch {
            repository.deleteDonor(donor.id)
            if (selectedDonorId.value == donor.id) {
                selectedDonorId.value = null
            }
            _events.emit(UiEvent.ShowMessage("${donor.fullName} kaydı silindi."))
        }
    }

    fun deleteDonation(donationId: Long) {
        viewModelScope.launch {
            repository.deleteDonation(donationId)
            _events.emit(UiEvent.ShowMessage("Bağış kaydı silindi."))
        }
    }

    fun recordDonationToday(donor: DonorEntity) {
        if (isProcessingDonation.value) return
        viewModelScope.launch {
            isProcessingDonation.value = true
            val outcome = repository.recordDonationToday(donor)
            isProcessingDonation.value = false

            val success = outcome.whatsappResult is WhatsAppSendResult.Success
            val detail = when (val r = outcome.whatsappResult) {
                is WhatsAppSendResult.Success -> r.detail
                is WhatsAppSendResult.Failure -> r.reason
            }
            _events.emit(
                UiEvent.ShowDonationResult(
                    donorName = donor.fullName,
                    bloodType = donor.bloodType,
                    success = success,
                    detail = detail,
                    donationId = outcome.donationId
                )
            )
        }
    }

    fun retryWhatsApp(donationId: Long) {
        viewModelScope.launch {
            val result = repository.retryWhatsApp(donationId)
            when (result) {
                is WhatsAppSendResult.Success -> {
                    _events.emit(UiEvent.ShowMessage("WhatsApp teşekkür mesajı gönderildi."))
                }
                is WhatsAppSendResult.Failure -> {
                    _events.emit(UiEvent.ShowMessage("Gönderilemedi: ${result.reason}", isError = true))
                }
            }
        }
    }

    fun updateSettings(endpoint: String, template: String, dailyGoal: Int) {
        repository.updateSettings(endpoint, template, dailyGoal)
        closeSettings()
        viewModelScope.launch {
            _events.emit(UiEvent.ShowMessage("Ayarlar kaydedildi."))
        }
    }

    fun resetSettings() {
        repository.resetSettings()
        viewModelScope.launch {
            _events.emit(UiEvent.ShowMessage("Varsayılan ayarlara dönüldü."))
        }
    }

    private fun filterDonors(
        donors: List<DonorWithDonations>,
        rawQuery: String,
        selectedBlood: String?
    ): List<DonorWithDonations> {
        val normQuery = TurkishUtils.normalizeForSearch(rawQuery)
        return donors.filter { item ->
            val donor = item.donor
            val bloodMatch = selectedBlood == null || TurkishUtils.matchesBloodType(donor.bloodType, selectedBlood)
            if (!bloodMatch) return@filter false
            if (normQuery.isBlank()) return@filter true

            val nameMatch = TurkishUtils.normalizeForSearch(donor.fullName).contains(normQuery)
            val cityMatch = TurkishUtils.normalizeForSearch(donor.city).contains(normQuery)
            val tcknMatch = donor.tckn.contains(rawQuery.trim())
            val phoneMatch = donor.phone.filter { it.isDigit() }.contains(rawQuery.filter { it.isDigit() }.ifEmpty { "___" })
            val bloodTextMatch = TurkishUtils.matchesBloodType(donor.bloodType, rawQuery)

            nameMatch || cityMatch || tcknMatch || phoneMatch || bloodTextMatch
        }
    }

    private fun computeStats(
        donorsWithDonations: List<DonorWithDonations>,
        allDonations: List<DonationEntity>
    ): DashboardStats {
        val todayKey = TurkishUtils.todayDayKey()
        val donorMap = donorsWithDonations.associateBy { it.donor.id }

        val todayDonationList = allDonations.filter { it.donationDayKey == todayKey }
        val todayUniqueDonors = todayDonationList.map { it.donorId }.toSet().size

        val sentCount = allDonations.count { it.whatsappStatus == WhatsAppDeliveryStatus.SENT }
        val failedCount = allDonations.count { it.whatsappStatus == WhatsAppDeliveryStatus.FAILED }

        val bloodStats = BloodType.allLabels.map { label ->
            val groupDonors = donorsWithDonations.filter {
                TurkishUtils.matchesBloodType(it.donor.bloodType, label)
            }
            val groupDonations = groupDonors.flatMap { it.donations }
            val uniqueWhoDonated = groupDonors.count { it.donations.isNotEmpty() }
            val todayCount = groupDonations.count { it.donationDayKey == todayKey }
            BloodTypeStat(
                bloodType = label,
                donationCount = groupDonations.size,
                uniqueDonorCount = uniqueWhoDonated,
                todayDonationCount = todayCount
            )
        }

        val monthBuckets = TurkishUtils.lastSixMonthBuckets()
        val monthCounts = allDonations.groupingBy { TurkishUtils.monthKey(it.donationDateMillis) }.eachCount()
        val monthlyTrend = monthBuckets.map { (key, label) ->
            MonthlyTrendPoint(
                monthKey = key,
                label = label,
                count = monthCounts[key] ?: 0
            )
        }

        val cityStats = donorsWithDonations
            .groupBy { it.donor.city.trim().ifBlank { "Belirtilmemiş" } }
            .map { (city, list) ->
                CityStat(
                    city = city,
                    donorCount = list.size,
                    donationCount = list.sumOf { it.totalDonations }
                )
            }
            .sortedWith(compareByDescending<CityStat> { it.donationCount }.thenByDescending { it.donorCount })
            .take(6)

        val recentDonations = allDonations
            .mapNotNull { donation ->
                val donor = donorMap[donation.donorId]?.donor ?: return@mapNotNull null
                DonationWithDonor(donation = donation, donor = donor)
            }
            .take(10)

        return DashboardStats(
            todayDayKey = todayKey,
            todayDonations = todayDonationList.size,
            todayUniqueDonors = todayUniqueDonors,
            totalDonors = donorsWithDonations.size,
            totalDonations = allDonations.size,
            sentWhatsAppCount = sentCount,
            failedWhatsAppCount = failedCount,
            bloodTypeStats = bloodStats,
            monthlyTrend = monthlyTrend,
            cityStats = cityStats,
            recentDonations = recentDonations
        )
    }

    private data class FilterBundle(
        val tab: MainTab,
        val query: String,
        val bloodType: String?,
        val selectedDonorId: Long?
    )

    private data class ModalBundle(
        val editingDonor: DonorEntity?,
        val isDonorFormOpen: Boolean,
        val isSettingsOpen: Boolean,
        val isProcessingDonation: Boolean,
        val formError: String?
    )

    companion object {
        fun factory(repository: BloodDonationRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BloodDonationViewModel(repository) as T
                }
            }
        }
    }
}
