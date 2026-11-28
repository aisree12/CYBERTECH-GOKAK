package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CctvCategory
import com.example.data.repository.CybertechReferenceData
import com.example.localization.AppLanguage
import com.example.localization.ExperienceMode
import com.example.localization.LocalizedStrings
import com.example.ui.components.AdaptivePageContainer
import com.example.ui.components.HonestQuoteBadge
import com.example.ui.components.VillageDropdownField

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CctvSolutionsScreen(
    strings: LocalizedStrings,
    language: AppLanguage,
    mode: ExperienceMode,
    onBack: () -> Unit,
    onSubmitCctvEnquiry: (
        name: String,
        phone: String,
        village: String,
        summary: String,
        details: Map<String, String>
    ) -> Unit,
    onWhatsAppCctv: (String) -> Unit
) {
    BackHandler { onBack() }

    var premises by remember { mutableStateOf("Home") }
    var cameraCount by remember { mutableStateOf("4 Cameras") }
    var placement by remember { mutableStateOf("Indoor + Outdoor") }
    var connectivity by remember { mutableStateOf("Wired (HD / PoE IP)") }
    var nightVision by remember { mutableStateOf("Color Night Vision") }
    var mobileView by remember { mutableStateOf("Yes — Mobile Live View Required") }
    var storageDays by remember { mutableStateOf("15–30 Days Recording") }
    var village by remember { mutableStateOf("Gokak Town") }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val premisesOptions = listOf("Home", "Shop / Showroom", "Office", "School / College", "Warehouse / Godown", "Other Premises")
    val cameraCountOptions = listOf("2 Cameras", "4 Cameras", "8 Cameras", "12–16 Cameras", "Custom Survey Needed")
    val placementOptions = listOf("Indoor Only", "Outdoor Only", "Indoor + Outdoor")
    val connectivityOptions = listOf("Wired (HD / PoE IP)", "Wi-Fi Smart Cameras", "Suggest Best Option")
    val nightOptions = listOf("Color Night Vision", "Standard IR Night Vision", "Not Sure")
    val mobileOptions = listOf("Yes — Mobile Live View Required", "Local Monitor Only")
    val storageOptions = listOf("7–15 Days Recording", "15–30 Days Recording", "30+ Days / High Retention")

    AdaptivePageContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Camera Types Overview
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Videocam, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.cardCctvTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            CctvCategory.entries.forEach { cat ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = cat.label(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Configurable CCTV Packages
            item {
                Text(strings.sectionPopularCctv, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(CybertechReferenceData.cctvPackages, key = { it.id }) { pkg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (language == AppLanguage.KANNADA) pkg.titleKn else pkg.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = pkg.cameraCountLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text("Ideal for: ${pkg.suitability}", style = MaterialTheme.typography.bodySmall)
                        if (mode == ExperienceMode.TECHNICAL) {
                            Text("Resolution: ${pkg.resolution} • Night Vision: ${pkg.nightVision}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Storage: ${pkg.storageSupport} • Audio: ${pkg.audioSupport}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Mobile View: ${pkg.mobileViewing}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HonestQuoteBadge(priceInr = pkg.priceInr, discountPriceInr = null, isEstimate = true, strings = strings)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    cameraCount = pkg.cameraCountLabel
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Select Package")
                            }
                            OutlinedButton(
                                onClick = {
                                    onWhatsAppCctv("Hello CYBERTECH, I need details and installation quotation for the ${pkg.titleEn}.")
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = strings.whatsappNow, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // 9-Step Guided CCTV Enquiry Wizard
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Guided CCTV Installation & Survey Wizard", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        WizardChipGroup("1. Premises Type", premisesOptions, premises) { premises = it }
                        WizardChipGroup("2. Cameras Required", cameraCountOptions, cameraCount) { cameraCount = it }
                        WizardChipGroup("3. Indoor or Outdoor", placementOptions, placement) { placement = it }
                        WizardChipGroup("4. Wired or Wireless", connectivityOptions, connectivity) { connectivity = it }
                        WizardChipGroup("5. Night Vision", nightOptions, nightVision) { nightVision = it }
                        WizardChipGroup("6. Mobile Viewing", mobileOptions, mobileView) { mobileView = it }
                        WizardChipGroup("7. Recording Storage", storageOptions, storageDays) { storageDays = it }

                        Text("8. Location (Gokak & Nearby)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        VillageDropdownField(
                            selectedVillage = village,
                            onVillageSelected = { village = it; errorMsg = null },
                            label = "Village / Town *"
                        )

                        Text("9. Customer Contact Details", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it; errorMsg = null },
                            label = { Text("Your Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("cctv_name_input")
                        )
                        OutlinedTextField(
                            value = customerPhone,
                            onValueChange = { customerPhone = it.filter { ch -> ch.isDigit() }.take(10); errorMsg = null },
                            label = { Text("Mobile Number *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("cctv_phone_input")
                        )

                        if (errorMsg != null) {
                            Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }

                        Button(
                            onClick = {
                                when {
                                    customerName.isBlank() -> errorMsg = strings.errEnterName
                                    customerPhone.length != 10 -> errorMsg = strings.errEnterValidPhone
                                    village.isBlank() -> errorMsg = strings.errSelectVillage
                                    else -> {
                                        val details = mapOf(
                                            "Premises" to premises,
                                            "Cameras" to cameraCount,
                                            "Placement" to placement,
                                            "Connectivity" to connectivity,
                                            "Night Vision" to nightVision,
                                            "Mobile Viewing" to mobileView,
                                            "Storage" to storageDays
                                        )
                                        val summary = "Hello CYBERTECH, I need CCTV installation info:\n" +
                                            "• Premises: $premises\n• Cameras: $cameraCount ($placement)\n" +
                                            "• Type: $connectivity | $nightVision\n• Storage: $storageDays\n• Location: $village"
                                        onSubmitCctvEnquiry(customerName, customerPhone, village, summary, details)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("cctv_submit_button")
                        ) {
                            Text("Request CCTV Survey & Quotation", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WizardChipGroup(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            options.forEach { opt ->
                FilterChip(
                    selected = selected == opt,
                    onClick = { onSelect(opt) },
                    label = { Text(opt) }
                )
            }
        }
    }
}
