package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DonationWithDonor
import com.example.data.model.DonorEntity
import com.example.data.model.WhatsAppDeliveryStatus
import com.example.ui.components.BloodTypeBarChart
import com.example.ui.components.BloodTypeFilterStrip
import com.example.ui.components.CircularGoalGauge
import com.example.ui.components.CrimsonHeader
import com.example.ui.components.DonorCard
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.BlushBorder
import com.example.ui.theme.BlushCard
import com.example.ui.theme.BlushSoft
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import com.example.ui.viewmodel.BloodDonationUiState
import com.example.ui.viewmodel.BloodTypeStat
import com.example.util.TurkishUtils

@Composable
fun HomeScreen(
    uiState: BloodDonationUiState,
    onSearchChange: (String) -> Unit,
    onBloodTypeToggle: (String?) -> Unit,
    onBloodTypeOpenDonors: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onAddDonorClick: () -> Unit,
    onSeeAllDonorsClick: () -> Unit,
    onSeeAllStatsClick: () -> Unit,
    onDonorClick: (Long) -> Unit,
    onDonateClick: (DonorEntity) -> Unit,
    onCallClick: (String) -> Unit,
    onRetryWhatsApp: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val stats = uiState.stats
    val isFiltering = uiState.searchQuery.isNotBlank() || uiState.selectedBloodType != null
    val bloodDonationCounts = stats.bloodTypeStats.associate { it.bloodType to it.donationCount }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
    ) {
        CrimsonHeader(
            title = stringResource(R.string.app_name),
            subtitle = "Bugün: ${TurkishUtils.formatDateShort(System.currentTimeMillis())}",
            showSearch = true,
            searchQuery = uiState.searchQuery,
            onSearchChange = onSearchChange,
            trailingContent = {
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.testTag("open_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.action_settings),
                        tint = PureWhite
                    )
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Blood type pill strip with live counts
                item {
                    BloodTypeFilterStrip(
                        selectedBloodType = uiState.selectedBloodType,
                        countsByBloodType = bloodDonationCounts,
                        includeAllOption = false,
                        onSelect = onBloodTypeToggle
                    )
                }

                // Live Search / Filter Results section when searching or filtering
                if (isFiltering) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Arama Sonuçları (${uiState.filteredDonors.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            TextButton(
                                onClick = {
                                    onSearchChange("")
                                    onBloodTypeToggle(null)
                                }
                            ) {
                                Text("Temizle", color = CrimsonPrimary)
                            }
                        }
                    }

                    if (uiState.filteredDonors.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = stringResource(R.string.empty_search_title),
                                subtitle = stringResource(R.string.empty_search_subtitle),
                                actionLabel = "Yeni Bağışçı Ekle",
                                onActionClick = onAddDonorClick
                            )
                        }
                    } else {
                        items(uiState.filteredDonors, key = { "home_filter_${it.donor.id}" }) { item ->
                            DonorCard(
                                item = item,
                                todayDayKey = stats.todayDayKey,
                                isProcessing = uiState.isProcessingDonation,
                                onCardClick = { onDonorClick(item.donor.id) },
                                onDonateClick = { onDonateClick(item.donor) },
                                onCallClick = { onCallClick(item.donor.phone) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                // Hero Card: Today's Donation Circular Gauge + KPIs
                item {
                    TodayHeroCard(
                        todayDonations = stats.todayDonations,
                        todayUniqueDonors = stats.todayUniqueDonors,
                        totalDonors = stats.totalDonors,
                        totalDonations = stats.totalDonations,
                        dailyGoal = uiState.settings.dailyGoal,
                        onAddDonorClick = onAddDonorClick,
                        onSettingsClick = onSettingsClick,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // Blood Group Distribution Card (Bar chart + interactive 4x2 grid)
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, BlushBorder),
                        shadowElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(R.string.blood_group_distribution),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Gruba göre toplam bağış sayıları",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                                TextButton(onClick = onSeeAllStatsClick) {
                                    Text(
                                        text = "Detay",
                                        color = CrimsonPrimary,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            BloodTypeBarChart(stats = stats.bloodTypeStats)
                            Spacer(modifier = Modifier.height(14.dp))

                            BloodTypeGrid(
                                stats = stats.bloodTypeStats,
                                onBloodTypeClick = onBloodTypeOpenDonors
                            )
                        }
                    }
                }

                // Recent Donations Section
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.recent_donations),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = InkPrimary
                        )
                        TextButton(onClick = onSeeAllDonorsClick) {
                            Text(
                                text = "Tüm Bağışçılar",
                                color = CrimsonPrimary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                if (stats.recentDonations.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = BlushCard,
                            border = BorderStroke(1.dp, BlushBorder)
                        ) {
                            EmptyStateView(
                                title = if (stats.totalDonors == 0) {
                                    stringResource(R.string.empty_donors_title)
                                } else {
                                    "Henüz bağış kaydı girilmedi"
                                },
                                subtitle = if (stats.totalDonors == 0) {
                                    stringResource(R.string.empty_donors_subtitle)
                                } else {
                                    "Bağışçılar sekmesinden bir kişi seçip + butonuna basarak bugünün bağışını kaydedebilirsiniz."
                                },
                                actionLabel = if (stats.totalDonors == 0) "İlk Bağışçıyı Ekle" else "Bağışçılara Git",
                                onActionClick = if (stats.totalDonors == 0) onAddDonorClick else onSeeAllDonorsClick
                            )
                        }
                    }
                } else {
                    items(stats.recentDonations.take(6), key = { "recent_${it.donation.id}" }) { entry ->
                        RecentDonationRow(
                            entry = entry,
                            onDonorClick = { onDonorClick(entry.donor.id) },
                            onRetryWhatsApp = { onRetryWhatsApp(entry.donation.id) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayHeroCard(
    todayDonations: Int,
    todayUniqueDonors: Int,
    totalDonors: Int,
    totalDonations: Int,
    dailyGoal: Int,
    onAddDonorClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = BlushCard,
        border = BorderStroke(1.dp, BlushBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(BlushSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Today,
                            contentDescription = null,
                            tint = CrimsonPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.today_stats_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                }
                Text(
                    text = "Düzenle",
                    style = MaterialTheme.typography.labelMedium,
                    color = CrimsonPrimary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onSettingsClick)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dribbble Screen #3 Circular Gauge
            CircularGoalGauge(
                currentCount = todayDonations,
                goalCount = dailyGoal,
                size = 152.dp,
                strokeWidth = 12.dp
            )

            Spacer(modifier = Modifier.height(4.dp))
            val remaining = (dailyGoal - todayDonations).coerceAtLeast(0)
            Text(
                text = if (todayDonations >= dailyGoal) {
                    "Günlük hedefe ulaşıldı!"
                } else {
                    "Günlük hedefe $remaining bağış kaldı"
                },
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = if (todayDonations >= dailyGoal) SuccessGreen else InkSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatPill(
                    icon = Icons.Filled.Favorite,
                    label = "Bugün Kişi",
                    value = todayUniqueDonors.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    icon = Icons.Filled.Group,
                    label = "Toplam Kişi",
                    value = totalDonors.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    icon = Icons.Filled.CheckCircle,
                    label = "Toplam Bağış",
                    value = totalDonations.toString(),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onAddDonorClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("home_add_donor_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Yeni Bağışçı Kaydet",
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite
                )
            }
        }
    }
}

@Composable
private fun StatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, BlushBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CrimsonPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                ),
                color = InkPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BloodTypeGrid(
    stats: List<BloodTypeStat>,
    onBloodTypeClick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        stats.chunked(4).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { stat ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onBloodTypeClick(stat.bloodType) }
                            .testTag("grid_blood_${stat.bloodType}"),
                        shape = RoundedCornerShape(12.dp),
                        color = BlushCard,
                        border = BorderStroke(1.dp, BlushBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stat.bloodType,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = CrimsonPrimary
                            )
                            Text(
                                text = "${stat.uniqueDonorCount} kişi",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = "${stat.donationCount} bağış",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = InkSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentDonationRow(
    entry: DonationWithDonor,
    onDonorClick: () -> Unit,
    onRetryWhatsApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = entry.donation.whatsappStatus
    val (statusLabel, statusBg, statusFg, statusIcon) = when (status) {
        WhatsAppDeliveryStatus.SENT -> Quad("Gönderildi", SuccessContainer, SuccessGreen, Icons.Filled.CheckCircle)
        WhatsAppDeliveryStatus.FAILED -> Quad("İletilemedi", ErrorContainer, ErrorCrimson, Icons.Filled.ErrorOutline)
        else -> Quad("Bekliyor", WarningContainer, WarningAmber, Icons.Filled.Schedule)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onDonorClick),
        shape = RoundedCornerShape(16.dp),
        color = BlushCard,
        border = BorderStroke(1.dp, BlushBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CrimsonPrimary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.donor.bloodType,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = PureWhite
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.donor.fullName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.donor.city} • ${TurkishUtils.formatDateTime(entry.donation.donationDateMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = statusFg,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "WhatsApp: $statusLabel",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = statusFg
                        )
                    }
                }
            }
            if (status == WhatsAppDeliveryStatus.FAILED) {
                IconButton(
                    onClick = onRetryWhatsApp,
                    modifier = Modifier.testTag("retry_whatsapp_recent_${entry.donation.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(R.string.action_retry),
                        tint = CrimsonPrimary
                    )
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
