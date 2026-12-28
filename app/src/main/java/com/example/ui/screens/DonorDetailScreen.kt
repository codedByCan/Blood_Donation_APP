package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DonationEntity
import com.example.data.model.DonorEntity
import com.example.data.model.DonorWithDonations
import com.example.data.model.WhatsAppDeliveryStatus
import com.example.ui.components.CrimsonHeader
import com.example.ui.components.MonthlyTrendLineChart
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
import com.example.ui.viewmodel.MonthlyTrendPoint
import com.example.util.TurkishUtils

@Composable
fun DonorDetailScreen(
    item: DonorWithDonations,
    todayDayKey: String,
    isProcessingDonation: Boolean,
    onBack: () -> Unit,
    onEditClick: (DonorEntity) -> Unit,
    onDeleteDonorConfirm: (DonorEntity) -> Unit,
    onDonateTodayClick: (DonorEntity) -> Unit,
    onCallClick: (String) -> Unit,
    onRetryWhatsApp: (Long) -> Unit,
    onDeleteDonation: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val donor = item.donor
    val sortedDonations = remember(item.donations) { item.sortedDonations }
    val donatedToday = item.hasDonatedOn(todayDayKey)
    var showDeleteDonorDialog by remember { mutableStateOf(false) }
    var donationPendingDelete by remember { mutableStateOf<DonationEntity?>(null) }

    val donorTrendPoints = remember(item.donations) {
        val buckets = TurkishUtils.lastSixMonthBuckets()
        val counts = item.donations.groupingBy { TurkishUtils.monthKey(it.donationDateMillis) }.eachCount()
        buckets.map { (key, label) -> MonthlyTrendPoint(key, label, counts[key] ?: 0) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
    ) {
        CrimsonHeader(
            title = "Bağışçı Profili",
            subtitle = "${donor.bloodType} • ${item.totalDonations} bağış",
            onBackClick = onBack,
            trailingContent = {
                IconButton(
                    onClick = { onEditClick(donor) },
                    modifier = Modifier.testTag("detail_edit_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.action_edit),
                        tint = PureWhite
                    )
                }
                IconButton(
                    onClick = { showDeleteDonorDialog = true },
                    modifier = Modifier.testTag("detail_delete_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.action_delete),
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Profile Card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = BlushCard,
                        border = BorderStroke(1.dp, BlushBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(66.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(CrimsonPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = donor.bloodType,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = PureWhite
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = donor.fullName,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp
                                        ),
                                        color = InkPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${donor.city} • ${donor.age} yaş",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkSecondary
                                    )
                                    if (donatedToday) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = SuccessContainer
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = SuccessGreen,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Bugün bağış yapıldı",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.SemiBold
                                                    ),
                                                    color = SuccessGreen
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Prominent "Bağış Yaptı (Bugünün Tarihiyle)" Button
                            Button(
                                onClick = { onDonateTodayClick(donor) },
                                enabled = !isProcessingDonation,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("record_donation_today_button")
                            ) {
                                if (isProcessingDonation) {
                                    CircularProgressIndicator(
                                        color = PureWhite,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Kaydediliyor & Mesaj Gönderiliyor…", color = PureWhite)
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.VolunteerActivism,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Bağış Yaptı (${TurkishUtils.formatDateShort(System.currentTimeMillis())})",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onCallClick(donor.phone) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CrimsonPrimary),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("detail_call_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = null,
                                        tint = CrimsonPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ara", color = CrimsonPrimary)
                                }

                                OutlinedButton(
                                    onClick = { onEditClick(donor) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, BlushBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = null,
                                        tint = InkPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Düzenle", color = InkPrimary)
                                }
                            }
                        }
                    }
                }

                // Personal Information Card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, BlushBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Kişisel Bilgiler",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            InfoRow(
                                icon = Icons.Filled.Badge,
                                label = "TC Kimlik No",
                                value = donor.tckn,
                                trailingAction = {
                                    IconButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("TCKN", donor.tckn))
                                            Toast.makeText(context, "TCKN kopyalandı", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "TCKN kopyala",
                                            tint = CrimsonPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            )
                            InfoRow(
                                icon = Icons.Filled.Person,
                                label = "Yaş",
                                value = "${donor.age} yaşında"
                            )
                            InfoRow(
                                icon = Icons.Filled.LocationOn,
                                label = "Şehir",
                                value = donor.city
                            )
                            InfoRow(
                                icon = Icons.Filled.Call,
                                label = "Telefon",
                                value = TurkishUtils.formatPhoneDisplay(donor.phone)
                            )
                            if (donor.notes.isNotBlank()) {
                                InfoRow(
                                    icon = Icons.Filled.CalendarMonth,
                                    label = "Not",
                                    value = donor.notes
                                )
                            }
                        }
                    }
                }

                // Donor's Personal Donation Chart
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, BlushBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Bağış Geçmişi Grafiği",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            Text(
                                text = "Son 6 ayda toplam ${donorTrendPoints.sumOf { it.count }} bağış",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            MonthlyTrendLineChart(points = donorTrendPoints)
                        }
                    }
                }

                // Donation History Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Geçmiş Bağışlar (${sortedDonations.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                    }
                }

                if (sortedDonations.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = BlushCard,
                            border = BorderStroke(1.dp, BlushBorder)
                        ) {
                            Text(
                                text = "Henüz bağış kaydı yok. Yukarıdaki \"Bağış Yaptı\" butonuna basarak bugünün tarihini kaydedebilirsiniz.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(sortedDonations, key = { "donation_${it.id}" }) { donation ->
                        DonationHistoryItemCard(
                            donation = donation,
                            onRetry = { onRetryWhatsApp(donation.id) },
                            onDeleteClick = { donationPendingDelete = donation }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }

    if (showDeleteDonorDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDonorDialog = false },
            title = { Text("Bağışçıyı Sil", fontWeight = FontWeight.Bold) },
            text = {
                Text("${donor.fullName} kaydı ve tüm geçmiş bağışları kalıcı olarak silinecek. Emin misiniz?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDonorDialog = false
                        onDeleteDonorConfirm(donor)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorCrimson)
                ) {
                    Text("Sil", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDonorDialog = false }) {
                    Text("İptal", color = InkSecondary)
                }
            }
        )
    }

    donationPendingDelete?.let { pending ->
        AlertDialog(
            onDismissRequest = { donationPendingDelete = null },
            title = { Text("Bağış Kaydını Sil", fontWeight = FontWeight.Bold) },
            text = {
                Text("${TurkishUtils.formatDateTime(pending.donationDateMillis)} tarihli bağış kaydı silinecek.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDonation(pending.id)
                        donationPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorCrimson)
                ) {
                    Text("Sil", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { donationPendingDelete = null }) {
                    Text("İptal", color = InkSecondary)
                }
            }
        )
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    trailingAction: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(BlushSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CrimsonPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = InkPrimary
            )
        }
        trailingAction?.invoke()
    }
}

@Composable
private fun DonationHistoryItemCard(
    donation: DonationEntity,
    onRetry: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val (statusText, statusBg, statusFg, icon) = when (donation.whatsappStatus) {
        WhatsAppDeliveryStatus.SENT -> StatusStyle("WhatsApp Gönderildi", SuccessContainer, SuccessGreen, Icons.Filled.CheckCircle)
        WhatsAppDeliveryStatus.FAILED -> StatusStyle("WhatsApp Gönderilemedi", ErrorContainer, ErrorCrimson, Icons.Filled.ErrorOutline)
        else -> StatusStyle("WhatsApp Bekliyor", WarningContainer, WarningAmber, Icons.Filled.Schedule)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = BlushCard,
        border = BorderStroke(1.dp, BlushBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = TurkishUtils.formatDateTime(donation.donationDateMillis),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    if (donation.locationNote.isNotBlank()) {
                        Text(
                            text = donation.locationNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (donation.whatsappStatus == WhatsAppDeliveryStatus.FAILED) {
                        IconButton(
                            onClick = onRetry,
                            modifier = Modifier.testTag("retry_whatsapp_${donation.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = stringResource(R.string.action_retry),
                                tint = CrimsonPrimary
                            )
                        }
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.testTag("delete_donation_${donation.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = InkSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = statusBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = statusFg,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = statusFg
                    )
                }
            }

            if (donation.whatsappResponseDetail.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = donation.whatsappResponseDetail,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = InkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private data class StatusStyle(
    val text: String,
    val bg: androidx.compose.ui.graphics.Color,
    val fg: androidx.compose.ui.graphics.Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
