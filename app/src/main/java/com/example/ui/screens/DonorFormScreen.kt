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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.BloodType
import com.example.data.model.DonorEntity
import com.example.ui.components.CrimsonHeader
import com.example.ui.theme.BlushBorder
import com.example.ui.theme.BlushCard
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarningAmber
import com.example.util.TurkishUtils
import com.example.util.ValidationUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorFormScreen(
    editingDonor: DonorEntity?,
    externalError: String?,
    isProcessing: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        tckn: String,
        fullName: String,
        age: Int,
        bloodType: String,
        city: String,
        phone: String,
        notes: String,
        recordFirstDonationToday: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)

    val isEditing = editingDonor != null
    var tckn by remember(editingDonor) { mutableStateOf(editingDonor?.tckn.orEmpty()) }
    var fullName by remember(editingDonor) { mutableStateOf(editingDonor?.fullName.orEmpty()) }
    var ageText by remember(editingDonor) { mutableStateOf(editingDonor?.age?.toString().orEmpty()) }
    var bloodType by remember(editingDonor) { mutableStateOf(editingDonor?.bloodType ?: "A+") }
    var city by remember(editingDonor) { mutableStateOf(editingDonor?.city.orEmpty()) }
    var phone by remember(editingDonor) { mutableStateOf(editingDonor?.phone.orEmpty()) }
    var notes by remember(editingDonor) { mutableStateOf(editingDonor?.notes.orEmpty()) }
    var recordFirstDonationToday by remember(editingDonor) { mutableStateOf(editingDonor == null) }
    var cityExpanded by remember { mutableStateOf(false) }

    var validationErrors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    val matchingCities = remember(city) {
        val norm = TurkishUtils.normalizeForSearch(city)
        if (norm.isBlank()) TurkishUtils.turkishCities.take(12)
        else TurkishUtils.turkishCities.filter { TurkishUtils.normalizeForSearch(it).contains(norm) }.take(8)
    }

    val tcknChecksumWarning = remember(tckn) {
        ValidationUtils.isValidTcknFormat(tckn) && !ValidationUtils.matchesTcknChecksum(tckn)
    }

    fun submit() {
        val errs = mutableMapOf<String, String>()
        if (!ValidationUtils.isValidTcknFormat(tckn)) {
            errs["tckn"] = "TCKN 11 haneli olmalı ve 0 ile başlamamalıdır."
        }
        if (fullName.trim().length < 3) {
            errs["fullName"] = "Ad ve soyad en az 3 karakter olmalıdır."
        }
        if (!ValidationUtils.isValidAge(ageText)) {
            errs["age"] = "Yaş 18 ile 75 arasında olmalıdır."
        }
        if (city.trim().length < 2) {
            errs["city"] = "Şehir giriniz."
        }
        if (!ValidationUtils.isValidPhone(phone)) {
            errs["phone"] = "Geçerli bir telefon numarası giriniz (ör: 05XX...)."
        }
        validationErrors = errs
        if (errs.isEmpty()) {
            onSave(
                tckn.trim(),
                fullName.trim(),
                ageText.trim().toInt(),
                bloodType,
                city.trim(),
                phone.trim(),
                notes.trim(),
                !isEditing && recordFirstDonationToday
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .imePadding()
    ) {
        CrimsonHeader(
            title = if (isEditing) "Bağışçıyı Düzenle" else "Yeni Bağışçı Ekle",
            subtitle = if (isEditing) editingDonor?.fullName else "Yerel SQLite veritabanına kaydedilir",
            onBackClick = onDismiss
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!externalError.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ErrorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = externalError,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = ErrorCrimson,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // TCKN
                OutlinedTextField(
                    value = tckn,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }.take(11)
                        tckn = digits
                        if (validationErrors.containsKey("tckn")) {
                            validationErrors = validationErrors - "tckn"
                        }
                    },
                    label = { Text("TC Kimlik No *") },
                    placeholder = { Text("11 haneli TCKN") },
                    leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null, tint = CrimsonPrimary) },
                    isError = validationErrors.containsKey("tckn"),
                    supportingText = {
                        when {
                            validationErrors["tckn"] != null -> Text(validationErrors["tckn"]!!)
                            tcknChecksumWarning -> Text(
                                "Bilgi: Standart TCKN algoritmasıyla uyuşmuyor, yine de kaydedebilirsiniz.",
                                color = WarningAmber
                            )
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    colors = formFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_tckn_input")
                )

                // Full Name
                OutlinedTextField(
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        if (validationErrors.containsKey("fullName")) {
                            validationErrors = validationErrors - "fullName"
                        }
                    },
                    label = { Text("Ad Soyad *") },
                    placeholder = { Text("Ör: Ahmet Yılmaz") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = CrimsonPrimary) },
                    isError = validationErrors.containsKey("fullName"),
                    supportingText = validationErrors["fullName"]?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    colors = formFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_name_input")
                )

                // Age & Phone row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { input ->
                            ageText = input.filter { it.isDigit() }.take(2)
                            if (validationErrors.containsKey("age")) {
                                validationErrors = validationErrors - "age"
                            }
                        },
                        label = { Text("Yaş *") },
                        placeholder = { Text("18-75") },
                        isError = validationErrors.containsKey("age"),
                        supportingText = validationErrors["age"]?.let { msg -> { Text(msg) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = formFieldColors(),
                        modifier = Modifier
                            .weight(0.38f)
                            .testTag("form_age_input")
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { input ->
                            phone = input.filter { it.isDigit() || it == '+' || it == ' ' }.take(15)
                            if (validationErrors.containsKey("phone")) {
                                validationErrors = validationErrors - "phone"
                            }
                        },
                        label = { Text("Telefon *") },
                        placeholder = { Text("05XX XXX XX XX") },
                        leadingIcon = { Icon(Icons.Filled.Call, contentDescription = null, tint = CrimsonPrimary) },
                        isError = validationErrors.containsKey("phone"),
                        supportingText = validationErrors["phone"]?.let { msg -> { Text(msg) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        colors = formFieldColors(),
                        modifier = Modifier
                            .weight(0.62f)
                            .testTag("form_phone_input")
                    )
                }

                // Blood Type 4x2 selector grid
                Column {
                    Text(
                        text = "Kan Grubu *",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    BloodType.allLabels.chunked(4).forEach { rowTypes ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowTypes.forEach { label ->
                                val selected = bloodType == label
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { bloodType = label }
                                        .testTag("form_blood_${label.replace("+", "pos").replace("-", "neg")}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) CrimsonPrimary else BlushCard,
                                    border = BorderStroke(1.dp, if (selected) CrimsonPrimary else BlushBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = if (selected) PureWhite else CrimsonPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // City dropdown with free typing
                ExposedDropdownMenuBox(
                    expanded = cityExpanded && matchingCities.isNotEmpty(),
                    onExpandedChange = { cityExpanded = it }
                ) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = {
                            city = it
                            cityExpanded = true
                            if (validationErrors.containsKey("city")) {
                                validationErrors = validationErrors - "city"
                            }
                        },
                        label = { Text("Şehir *") },
                        placeholder = { Text("Ör: İstanbul") },
                        leadingIcon = { Icon(Icons.Filled.LocationCity, contentDescription = null, tint = CrimsonPrimary) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cityExpanded) },
                        isError = validationErrors.containsKey("city"),
                        supportingText = validationErrors["city"]?.let { msg -> { Text(msg) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(14.dp),
                        colors = formFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryEditable, true)
                            .testTag("form_city_input")
                    )

                    ExposedDropdownMenu(
                        expanded = cityExpanded && matchingCities.isNotEmpty(),
                        onDismissRequest = { cityExpanded = false }
                    ) {
                        matchingCities.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    city = option
                                    cityExpanded = false
                                    validationErrors = validationErrors - "city"
                                }
                            )
                        }
                    }
                }

                // Optional notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Not (İsteğe bağlı)") },
                    placeholder = { Text("Sağlık notu, merkez bilgisi vb.") },
                    leadingIcon = { Icon(Icons.Filled.Notes, contentDescription = null, tint = CrimsonPrimary) },
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = formFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                // Record first donation today toggle (for new donors only)
                if (!isEditing) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = BlushCard,
                        border = BorderStroke(1.dp, BlushBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VolunteerActivism,
                                    contentDescription = null,
                                    tint = CrimsonPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "İlk bağışı bugün kaydet",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Kaydedilince WhatsApp teşekkür mesajı gönderilir.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = recordFirstDonationToday,
                                onCheckedChange = { recordFirstDonationToday = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = PureWhite,
                                    checkedTrackColor = CrimsonPrimary
                                ),
                                modifier = Modifier.testTag("form_first_donation_switch")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = ::submit,
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("form_save_button")
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            color = PureWhite,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Kaydediliyor…", color = PureWhite)
                    } else {
                        Text(
                            text = if (isEditing) "Değişiklikleri Kaydet" else "Bağışçıyı Kaydet",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun formFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CrimsonPrimary,
    focusedLabelColor = CrimsonPrimary,
    cursorColor = CrimsonPrimary,
    unfocusedBorderColor = BlushBorder
)
