package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettings
import com.example.ui.components.CrimsonHeader
import com.example.ui.theme.BlushBorder
import com.example.ui.theme.BlushCard
import com.example.ui.theme.BlushSoft
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.util.TurkishUtils
import com.example.util.ValidationUtils

@Composable
fun SettingsScreen(
    settings: AppSettings,
    totalDonors: Int,
    totalDonations: Int,
    onBack: () -> Unit,
    onSave: (endpoint: String, template: String, dailyGoal: Int) -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var endpoint by remember(settings) { mutableStateOf(settings.whatsappEndpoint) }
    var template by remember(settings) { mutableStateOf(settings.thankYouTemplate) }
    var dailyGoal by remember(settings) { mutableIntStateOf(settings.dailyGoal) }
    var urlError by remember { mutableStateOf<String?>(null) }

    val previewMessage = remember(template) {
        TurkishUtils.buildThankYouMessage(
            template = template,
            fullName = "Ahmet Yılmaz",
            bloodType = "A+",
            dateMillis = System.currentTimeMillis()
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .imePadding()
    ) {
        CrimsonHeader(
            title = "Ayarlar",
            subtitle = "WhatsApp API & Günlük Hedef",
            onBackClick = onBack,
            trailingContent = {
                IconButton(
                    onClick = {
                        onResetDefaults()
                        endpoint = AppSettings.DEFAULT_WHATSAPP_ENDPOINT
                        template = AppSettings.DEFAULT_THANK_YOU_TEMPLATE
                        dailyGoal = AppSettings.DEFAULT_DAILY_GOAL
                        urlError = null
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Restore,
                        contentDescription = "Varsayılanlara dön",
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // WhatsApp Endpoint
                OutlinedTextField(
                    value = endpoint,
                    onValueChange = {
                        endpoint = it
                        urlError = null
                    },
                    label = { Text("WhatsApp API Endpoint URL") },
                    placeholder = { Text("https://domain.com/api/whatsapp/send") },
                    leadingIcon = { Icon(Icons.Filled.Link, contentDescription = null, tint = CrimsonPrimary) },
                    isError = urlError != null,
                    supportingText = {
                        Text(
                            text = urlError ?: "Bağış kaydedildiğinde bu adrese JSON POST isteği (phone, message) atılır."
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonPrimary,
                        focusedLabelColor = CrimsonPrimary,
                        cursorColor = CrimsonPrimary,
                        unfocusedBorderColor = BlushBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_endpoint_input")
                )

                // Thank-You Template
                OutlinedTextField(
                    value = template,
                    onValueChange = { template = it },
                    label = { Text("Teşekkür Mesajı Şablonu") },
                    leadingIcon = { Icon(Icons.Filled.Message, contentDescription = null, tint = CrimsonPrimary) },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonPrimary,
                        focusedLabelColor = CrimsonPrimary,
                        cursorColor = CrimsonPrimary,
                        unfocusedBorderColor = BlushBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_template_input")
                )

                // Placeholder quick-insert chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("{ad}", "{kan_grubu}", "{tarih}").forEach { token ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { template = "$template $token".trim() },
                            shape = RoundedCornerShape(10.dp),
                            color = BlushSoft,
                            border = BorderStroke(1.dp, BlushBorder)
                        ) {
                            Text(
                                text = "+ $token",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = CrimsonPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                // Live Preview
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = BlushCard,
                    border = BorderStroke(1.dp, BlushBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Örnek Mesaj Önizleme",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = CrimsonPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = previewMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary
                        )
                    }
                }

                // Daily Goal Stepper
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, BlushBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Günlük Bağış Hedefi",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            Text(
                                text = "Ana sayfadaki dairesel gösterge hedefi",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { dailyGoal = (dailyGoal - 5).coerceAtLeast(1) }
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Azalt", tint = CrimsonPrimary)
                            }
                            Text(
                                text = dailyGoal.toString(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = InkPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(
                                onClick = { dailyGoal = (dailyGoal + 5).coerceAtMost(500) }
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Artır", tint = CrimsonPrimary)
                            }
                        }
                    }
                }

                // Local SQLite Info
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = BlushCard,
                    border = BorderStroke(1.dp, BlushBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Yerel SQLite Veritabanı",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tüm bağışçı ve bağış kayıtları yalnızca cihazınızda (kan_bagisi.db) güvenle saklanır. Toplam $totalDonors bağışçı, $totalDonations bağış kaydı.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        if (!ValidationUtils.isValidEndpointUrl(endpoint)) {
                            urlError = "Lütfen http:// veya https:// ile başlayan geçerli bir URL girin."
                        } else {
                            onSave(endpoint.trim(), template.trim(), dailyGoal)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("settings_save_button")
                ) {
                    Text(
                        text = "Ayarları Kaydet",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                }

                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BlushBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Vazgeç", color = InkSecondary)
                }
            }
        }
    }
}
