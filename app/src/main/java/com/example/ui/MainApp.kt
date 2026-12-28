package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.screens.DonorDetailScreen
import com.example.ui.screens.DonorFormScreen
import com.example.ui.screens.DonorsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.BlushSoft
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.BloodDonationViewModel
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.UiEvent
import com.example.util.TurkishUtils

@Composable
fun MainApp(viewModel: BloodDonationViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var donationDialogEvent by remember { mutableStateOf<UiEvent.ShowDonationResult?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is UiEvent.ShowDonationResult -> {
                    donationDialogEvent = event
                }
            }
        }
    }

    fun dialPhone(phone: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse(TurkishUtils.formatDialUri(phone)))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Arama uygulaması bulunamadı", Toast.LENGTH_SHORT).show()
        }
    }

    // Back handler when on non-home tab without overlay
    if (uiState.selectedDonorId == null && !uiState.isDonorFormOpen && !uiState.isSettingsOpen && uiState.activeTab != MainTab.HOME) {
        BackHandler {
            viewModel.selectTab(MainTab.HOME)
        }
    }

    val selectedDonorWithDonations = remember(uiState.allDonors, uiState.selectedDonorId) {
        uiState.selectedDonorId?.let { id ->
            uiState.allDonors.firstOrNull { it.donor.id == id }
        }
    }

    // Full-screen overlay routing
    when {
        uiState.isDonorFormOpen -> {
            DonorFormScreen(
                editingDonor = uiState.editingDonor,
                externalError = uiState.formError,
                isProcessing = uiState.isProcessingDonation,
                onDismiss = viewModel::closeDonorForm,
                onSave = viewModel::saveDonor
            )
        }
        uiState.isSettingsOpen -> {
            SettingsScreen(
                settings = uiState.settings,
                totalDonors = uiState.stats.totalDonors,
                totalDonations = uiState.stats.totalDonations,
                onBack = viewModel::closeSettings,
                onSave = viewModel::updateSettings,
                onResetDefaults = viewModel::resetSettings
            )
        }
        selectedDonorWithDonations != null -> {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = PureWhite,
                contentWindowInsets = WindowInsets(0, 0, 0, 0)
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    DonorDetailScreen(
                        item = selectedDonorWithDonations,
                        todayDayKey = uiState.stats.todayDayKey,
                        isProcessingDonation = uiState.isProcessingDonation,
                        onBack = viewModel::closeDonorDetail,
                        onEditClick = viewModel::openEditDonorForm,
                        onDeleteDonorConfirm = viewModel::deleteDonor,
                        onDonateTodayClick = viewModel::recordDonationToday,
                        onCallClick = ::dialPhone,
                        onRetryWhatsApp = viewModel::retryWhatsApp,
                        onDeleteDonation = viewModel::deleteDonation
                    )
                }
            }
        }
        else -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = PureWhite,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    floatingActionButton = {
                        if (uiState.activeTab == MainTab.DONORS) {
                            ExtendedFloatingActionButton(
                                onClick = viewModel::openAddDonorForm,
                                icon = { Icon(Icons.Filled.Add, contentDescription = null, tint = PureWhite) },
                                text = {
                                    Text(
                                        text = stringResource(R.string.action_add_donor),
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                containerColor = CrimsonPrimary,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                                    .testTag("fab_add_donor")
                            )
                        }
                    },
                    bottomBar = {
                        if (!useRail) {
                            AppBottomBar(
                                activeTab = uiState.activeTab,
                                onSelectTab = viewModel::selectTab
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            AppNavRail(
                                activeTab = uiState.activeTab,
                                onSelectTab = viewModel::selectTab
                            )
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            when (uiState.activeTab) {
                                MainTab.HOME -> HomeScreen(
                                    uiState = uiState,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onBloodTypeToggle = viewModel::toggleBloodTypeFilter,
                                    onBloodTypeOpenDonors = viewModel::setBloodTypeAndOpenDonors,
                                    onSettingsClick = viewModel::openSettings,
                                    onAddDonorClick = viewModel::openAddDonorForm,
                                    onSeeAllDonorsClick = { viewModel.selectTab(MainTab.DONORS) },
                                    onSeeAllStatsClick = { viewModel.selectTab(MainTab.STATS) },
                                    onDonorClick = viewModel::openDonorDetail,
                                    onDonateClick = viewModel::recordDonationToday,
                                    onCallClick = ::dialPhone,
                                    onRetryWhatsApp = viewModel::retryWhatsApp
                                )
                                MainTab.DONORS -> DonorsScreen(
                                    uiState = uiState,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onBloodTypeToggle = viewModel::toggleBloodTypeFilter,
                                    onSettingsClick = viewModel::openSettings,
                                    onAddDonorClick = viewModel::openAddDonorForm,
                                    onDonorClick = viewModel::openDonorDetail,
                                    onDonateClick = viewModel::recordDonationToday,
                                    onCallClick = ::dialPhone
                                )
                                MainTab.STATS -> StatsScreen(
                                    uiState = uiState,
                                    onSettingsClick = viewModel::openSettings
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Donation Recorded + WhatsApp Result Dialog
    donationDialogEvent?.let { event ->
        AlertDialog(
            onDismissRequest = { donationDialogEvent = null },
            icon = {
                Icon(
                    imageVector = if (event.success) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = if (event.success) SuccessGreen else ErrorCrimson
                )
            },
            title = {
                Text(
                    text = "Bağış Kaydedildi",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (event.success) {
                        "${event.donorName} (${event.bloodType}) için bugünkü bağış kaydedildi ve WhatsApp teşekkür mesajı gönderildi.\n\n${event.detail}"
                    } else {
                        "${event.donorName} (${event.bloodType}) için bugünkü bağış yerel veritabanına kaydedildi.\n\nWhatsApp teşekkür mesajı gönderilemedi:\n${event.detail}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkPrimary
                )
            },
            confirmButton = {
                Button(
                    onClick = { donationDialogEvent = null },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    Text("Tamam", color = PureWhite)
                }
            },
            dismissButton = if (!event.success) {
                {
                    TextButton(
                        onClick = {
                            val id = event.donationId
                            donationDialogEvent = null
                            viewModel.retryWhatsApp(id)
                        }
                    ) {
                        Text("Tekrar Gönder", color = CrimsonPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            } else null
        )
    }
}

@Composable
private fun AppBottomBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = PureWhite,
        tonalElevation = 2.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = activeTab == MainTab.HOME,
            onClick = { onSelectTab(MainTab.HOME) },
            icon = {
                Icon(
                    imageVector = if (activeTab == MainTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = stringResource(R.string.nav_home)
                )
            },
            label = { Text(stringResource(R.string.nav_home)) },
            colors = navItemColors(),
            modifier = Modifier.testTag("nav_home")
        )
        NavigationBarItem(
            selected = activeTab == MainTab.DONORS,
            onClick = { onSelectTab(MainTab.DONORS) },
            icon = {
                Icon(
                    imageVector = if (activeTab == MainTab.DONORS) Icons.Filled.People else Icons.Outlined.People,
                    contentDescription = stringResource(R.string.nav_donors)
                )
            },
            label = { Text(stringResource(R.string.nav_donors)) },
            colors = navItemColors(),
            modifier = Modifier.testTag("nav_donors")
        )
        NavigationBarItem(
            selected = activeTab == MainTab.STATS,
            onClick = { onSelectTab(MainTab.STATS) },
            icon = {
                Icon(
                    imageVector = if (activeTab == MainTab.STATS) Icons.Filled.BarChart else Icons.Outlined.BarChart,
                    contentDescription = stringResource(R.string.nav_stats)
                )
            },
            label = { Text(stringResource(R.string.nav_stats)) },
            colors = navItemColors(),
            modifier = Modifier.testTag("nav_stats")
        )
    }
}

@Composable
private fun AppNavRail(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationRail(
        containerColor = PureWhite
    ) {
        NavigationRailItem(
            selected = activeTab == MainTab.HOME,
            onClick = { onSelectTab(MainTab.HOME) },
            icon = {
                Icon(
                    imageVector = if (activeTab == MainTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = stringResource(R.string.nav_home)
                )
            },
            label = { Text(stringResource(R.string.nav_home)) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = CrimsonPrimary,
                selectedTextColor = CrimsonPrimary,
                indicatorColor = BlushSoft,
                unselectedIconColor = InkSecondary,
                unselectedTextColor = InkSecondary
            )
        )
        NavigationRailItem(
            selected = activeTab == MainTab.DONORS,
            onClick = { onSelectTab(MainTab.DONORS) },
            icon = {
                Icon(
                    imageVector = if (activeTab == MainTab.DONORS) Icons.Filled.People else Icons.Outlined.People,
                    contentDescription = stringResource(R.string.nav_donors)
                )
            },
            label = { Text(stringResource(R.string.nav_donors)) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = CrimsonPrimary,
                selectedTextColor = CrimsonPrimary,
                indicatorColor = BlushSoft,
                unselectedIconColor = InkSecondary,
                unselectedTextColor = InkSecondary
            )
        )
        NavigationRailItem(
            selected = activeTab == MainTab.STATS,
            onClick = { onSelectTab(MainTab.STATS) },
            icon = {
                Icon(
                    imageVector = if (activeTab == MainTab.STATS) Icons.Filled.BarChart else Icons.Outlined.BarChart,
                    contentDescription = stringResource(R.string.nav_stats)
                )
            },
            label = { Text(stringResource(R.string.nav_stats)) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = CrimsonPrimary,
                selectedTextColor = CrimsonPrimary,
                indicatorColor = BlushSoft,
                unselectedIconColor = InkSecondary,
                unselectedTextColor = InkSecondary
            )
        )
    }
}

@Composable
private fun navItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = CrimsonPrimary,
    selectedTextColor = CrimsonPrimary,
    indicatorColor = BlushSoft,
    unselectedIconColor = InkSecondary,
    unselectedTextColor = InkSecondary
)
