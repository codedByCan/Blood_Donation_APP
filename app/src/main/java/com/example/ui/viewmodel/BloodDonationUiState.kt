package com.example.ui.viewmodel

import com.example.data.model.AppSettings
import com.example.data.model.BloodType
import com.example.data.model.DonationWithDonor
import com.example.data.model.DonorEntity
import com.example.data.model.DonorWithDonations

enum class MainTab(val route: String) {
    HOME("home"),
    DONORS("donors"),
    STATS("stats")
}

data class BloodTypeStat(
    val bloodType: String,
    val donationCount: Int,
    val uniqueDonorCount: Int,
    val todayDonationCount: Int
)

data class MonthlyTrendPoint(
    val monthKey: String,
    val label: String,
    val count: Int
)

data class CityStat(
    val city: String,
    val donorCount: Int,
    val donationCount: Int
)

data class DashboardStats(
    val todayDayKey: String = "",
    val todayDonations: Int = 0,
    val todayUniqueDonors: Int = 0,
    val totalDonors: Int = 0,
    val totalDonations: Int = 0,
    val sentWhatsAppCount: Int = 0,
    val failedWhatsAppCount: Int = 0,
    val bloodTypeStats: List<BloodTypeStat> = BloodType.allLabels.map {
        BloodTypeStat(it, 0, 0, 0)
    },
    val monthlyTrend: List<MonthlyTrendPoint> = emptyList(),
    val cityStats: List<CityStat> = emptyList(),
    val recentDonations: List<DonationWithDonor> = emptyList()
)

data class BloodDonationUiState(
    val isLoading: Boolean = true,
    val activeTab: MainTab = MainTab.HOME,
    val searchQuery: String = "",
    val selectedBloodType: String? = null,
    val allDonors: List<DonorWithDonations> = emptyList(),
    val filteredDonors: List<DonorWithDonations> = emptyList(),
    val stats: DashboardStats = DashboardStats(),
    val settings: AppSettings = AppSettings(),
    val selectedDonorId: Long? = null,
    val editingDonor: DonorEntity? = null,
    val isDonorFormOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val isProcessingDonation: Boolean = false,
    val formError: String? = null
)

sealed class UiEvent {
    data class ShowMessage(val message: String, val isError: Boolean = false) : UiEvent()
    data class ShowDonationResult(
        val donorName: String,
        val bloodType: String,
        val success: Boolean,
        val detail: String,
        val donationId: Long
    ) : UiEvent()
}
