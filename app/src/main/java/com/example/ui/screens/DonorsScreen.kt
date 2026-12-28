package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DonorEntity
import com.example.ui.components.BloodTypeFilterStrip
import com.example.ui.components.CrimsonHeader
import com.example.ui.components.DonorCard
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.BloodDonationUiState

@Composable
fun DonorsScreen(
    uiState: BloodDonationUiState,
    onSearchChange: (String) -> Unit,
    onBloodTypeToggle: (String?) -> Unit,
    onSettingsClick: () -> Unit,
    onAddDonorClick: () -> Unit,
    onDonorClick: (Long) -> Unit,
    onDonateClick: (DonorEntity) -> Unit,
    onCallClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isFiltering = uiState.searchQuery.isNotBlank() || uiState.selectedBloodType != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
    ) {
        CrimsonHeader(
            title = stringResource(R.string.nav_donors),
            subtitle = "${uiState.allDonors.size} kayıtlı bağışçı",
            showSearch = true,
            searchQuery = uiState.searchQuery,
            onSearchChange = onSearchChange,
            trailingContent = {
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.testTag("donors_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.action_settings),
                        tint = PureWhite
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                BloodTypeFilterStrip(
                    selectedBloodType = uiState.selectedBloodType,
                    countsByBloodType = null,
                    includeAllOption = true,
                    onSelect = onBloodTypeToggle
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isFiltering) {
                            "Eşleşen: ${uiState.filteredDonors.size} kişi"
                        } else {
                            "Hızlı bağış için + butonuna basın"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = if (isFiltering) InkPrimary else InkSecondary
                    )
                    if (isFiltering) {
                        TextButton(
                            onClick = {
                                onSearchChange("")
                                onBloodTypeToggle(null)
                            }
                        ) {
                            Text("Filtreyi Temizle", color = CrimsonPrimary)
                        }
                    }
                }

                if (uiState.filteredDonors.isEmpty()) {
                    EmptyStateView(
                        title = if (uiState.allDonors.isEmpty()) {
                            stringResource(R.string.empty_donors_title)
                        } else {
                            stringResource(R.string.empty_search_title)
                        },
                        subtitle = if (uiState.allDonors.isEmpty()) {
                            stringResource(R.string.empty_donors_subtitle)
                        } else {
                            stringResource(R.string.empty_search_subtitle)
                        },
                        actionLabel = stringResource(R.string.action_add_donor),
                        onActionClick = onAddDonorClick
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 104.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.filteredDonors, key = { it.donor.id }) { item ->
                            DonorCard(
                                item = item,
                                todayDayKey = uiState.stats.todayDayKey,
                                isProcessing = uiState.isProcessingDonation,
                                onCardClick = { onDonorClick(item.donor.id) },
                                onDonateClick = { onDonateClick(item.donor) },
                                onCallClick = { onCallClick(item.donor.phone) }
                            )
                        }
                    }
                }
            }
        }
    }
}
