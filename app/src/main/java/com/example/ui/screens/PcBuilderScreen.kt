package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.pcbuilder.BudgetOption
import com.example.data.pcbuilder.GraphicsChoice
import com.example.data.pcbuilder.PcCompatibilityEngine
import com.example.data.pcbuilder.PcPerformanceTier
import com.example.data.pcbuilder.ProcessorChoice
import com.example.data.pcbuilder.RamChoice
import com.example.data.pcbuilder.StorageChoice
import com.example.localization.AppLanguage
import com.example.localization.ExperienceMode
import com.example.localization.LocalizedStrings
import com.example.ui.components.AdaptivePageContainer
import com.example.ui.components.VillageDropdownField
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberAmberContainer
import com.example.ui.theme.CyberAmberOnContainer
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberEmeraldContainer
import com.example.ui.theme.CyberEmeraldOnContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PcBuilderScreen(
    strings: LocalizedStrings,
    language: AppLanguage,
    mode: ExperienceMode,
    onBack: () -> Unit,
    onSubmitPcBuild: (
        name: String,
        phone: String,
        village: String,
        notes: String,
        configSummary: String,
        detailsMap: Map<String, String>
    ) -> Unit,
    onWhatsAppBuild: (String) -> Unit
) {
    BackHandler { onBack() }

    var selectedTier by remember { mutableStateOf(PcPerformanceTier.BASIC) }
    var selectedBudget by remember { mutableStateOf(BudgetOption.B_35_50K) }
    var selectedCpu by remember { mutableStateOf(ProcessorChoice.AUTO) }
    var selectedRam by remember { mutableStateOf(RamChoice.AUTO) }
    var selectedStorage by remember { mutableStateOf(StorageChoice.AUTO) }
    var selectedGraphics by remember { mutableStateOf(GraphicsChoice.AUTO) }
    val selectedAccessories = remember { mutableStateListOf<String>() }

    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var customerVillage by remember { mutableStateOf("Gokak Town") }
    var additionalNotes by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val accessoryChoices = listOf(
        "Monitor (22\"/24\")",
        "Keyboard & Mouse",
        "UPS Power Backup",
        "Wi-Fi Adapter",
        "Speakers",
        "Printer"
    )

    val configResult = remember(
        selectedTier,
        selectedBudget,
        selectedCpu,
        selectedRam,
        selectedStorage,
        selectedGraphics,
        selectedAccessories.toList()
    ) {
        PcCompatibilityEngine.buildCompatibleConfiguration(
            tier = selectedTier,
            budget = selectedBudget,
            processorChoice = selectedCpu,
            ramChoice = selectedRam,
            storageChoice = selectedStorage,
            graphicsChoice = selectedGraphics,
            selectedAccessories = selectedAccessories.toList()
        )
    }

    AdaptivePageContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Image(
                    painter = painterResource(R.drawable.pc_builder_showcase),
                    contentDescription = "CYBERTECH custom PC builder showcase",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(205.dp).clip(RoundedCornerShape(18.dp))
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.DeveloperBoard, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text(strings.pcBuilderHeader, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = strings.estimateDisclaimer,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Step 1: Intended Use / Tier
            item {
                BuilderStepCard(stepNumber = 1, title = "Select Intended Use / Tier") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PcPerformanceTier.entries.forEach { tier ->
                            val isSelected = selectedTier == tier
                            Surface(
                                onClick = { selectedTier = tier },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth().testTag("pc_tier_${tier.id}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = if (language == AppLanguage.KANNADA) tier.labelKn else tier.labelEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (language == AppLanguage.KANNADA) tier.targetUseKn else tier.targetUseEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Step 2: Budget
            item {
                BuilderStepCard(stepNumber = 2, title = "Select Budget") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BudgetOption.entries.forEach { opt ->
                            FilterChip(
                                selected = selectedBudget == opt,
                                onClick = { selectedBudget = opt },
                                label = { Text(if (language == AppLanguage.KANNADA) opt.labelKn else opt.labelEn) }
                            )
                        }
                    }
                }
            }

            // Step 3: Processor
            item {
                BuilderStepCard(stepNumber = 3, title = "Select Processor Brand") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProcessorChoice.entries.forEach { cpu ->
                            FilterChip(
                                selected = selectedCpu == cpu,
                                onClick = { selectedCpu = cpu },
                                label = { Text(cpu.labelEn) }
                            )
                        }
                    }
                }
            }

            // Step 4: RAM
            item {
                BuilderStepCard(stepNumber = 4, title = "Select RAM Memory") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RamChoice.entries.forEach { ram ->
                            FilterChip(
                                selected = selectedRam == ram,
                                onClick = { selectedRam = ram },
                                label = { Text(ram.label) }
                            )
                        }
                    }
                }
            }

            // Step 5: Storage
            item {
                BuilderStepCard(stepNumber = 5, title = "Select Storage") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StorageChoice.entries.forEach { st ->
                            FilterChip(
                                selected = selectedStorage == st,
                                onClick = { selectedStorage = st },
                                label = { Text(st.labelEn) }
                            )
                        }
                    }
                }
            }

            // Step 6: Graphics
            item {
                BuilderStepCard(stepNumber = 6, title = "Select Graphics") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        GraphicsChoice.entries.forEach { gfx ->
                            FilterChip(
                                selected = selectedGraphics == gfx,
                                onClick = { selectedGraphics = gfx },
                                label = { Text(if (language == AppLanguage.KANNADA) gfx.labelKn else gfx.labelEn) }
                            )
                        }
                    }
                }
            }

            // Step 7: Accessories
            item {
                BuilderStepCard(stepNumber = 7, title = "Select Accessories (Optional)") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        accessoryChoices.forEach { acc ->
                            val active = selectedAccessories.contains(acc)
                            FilterChip(
                                selected = active,
                                onClick = {
                                    if (active) selectedAccessories.remove(acc) else selectedAccessories.add(acc)
                                },
                                label = { Text(acc) }
                            )
                        }
                    }
                }
            }

            // Live Generated Compatible Configuration & Verification
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, if (configResult.allChecksPassed) CyberEmerald else CyberAmber)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            color = if (configResult.allChecksPassed) CyberEmeraldContainer else CyberAmberContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (configResult.allChecksPassed) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (configResult.allChecksPassed) CyberEmeraldOnContainer else CyberAmberOnContainer
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (configResult.allChecksPassed) strings.compatibilityVerified else strings.compatibilityWarning,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (configResult.allChecksPassed) CyberEmeraldOnContainer else CyberAmberOnContainer
                                )
                            }
                        }

                        Text(
                            text = "Recommended Build (${configResult.tier.labelEn} • ${configResult.resolvedBudgetLabel})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        configResult.parts.forEach { part ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = part.role,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = part.modelName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (mode == ExperienceMode.TECHNICAL) {
                                    Text(
                                        text = part.technicalDetail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (mode == ExperienceMode.TECHNICAL) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Hardware Compatibility Checks:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    configResult.checks.forEach { chk ->
                                        Text(
                                            text = "✓ ${chk.ruleName}: ${chk.detail}",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }

                        Text("Alternative: ${configResult.alternativeOption}", style = MaterialTheme.typography.bodySmall)
                        Text("Upgrade Path: ${configResult.upgradePath}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = configResult.estimatedTotalNotes,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberAmber,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Step 8: Customer Details & Submit
            item {
                BuilderStepCard(stepNumber = 8, title = "Your Details for Official Quotation") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it; validationError = null },
                            label = { Text("Customer Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("pc_builder_name")
                        )
                        OutlinedTextField(
                            value = customerPhone,
                            onValueChange = { customerPhone = it.filter { ch -> ch.isDigit() }.take(10); validationError = null },
                            label = { Text("Mobile Number *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("pc_builder_phone")
                        )
                        VillageDropdownField(
                            selectedVillage = customerVillage,
                            onVillageSelected = { customerVillage = it; validationError = null },
                            label = "Village / Town *"
                        )
                        OutlinedTextField(
                            value = additionalNotes,
                            onValueChange = { additionalNotes = it },
                            label = { Text("Specific Software / Requirements (Optional)") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (validationError != null) {
                            Text(validationError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = {
                                when {
                                    customerName.isBlank() -> validationError = strings.errEnterName
                                    customerPhone.length != 10 -> validationError = strings.errEnterValidPhone
                                    customerVillage.isBlank() -> validationError = strings.errSelectVillage
                                    else -> {
                                        val map = configResult.parts.associate { it.role to it.modelName } +
                                            mapOf("Tier" to configResult.tier.labelEn, "Budget" to configResult.resolvedBudgetLabel, "Notes" to additionalNotes)
                                        onSubmitPcBuild(
                                            customerName,
                                            customerPhone,
                                            customerVillage,
                                            additionalNotes,
                                            configResult.summaryForEnquiry,
                                            map
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("send_pc_config_button")
                        ) {
                            Text(strings.sendConfigToCybertech, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onWhatsAppBuild(configResult.summaryForEnquiry) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberEmerald),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share Configuration on WhatsApp")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BuilderStepCard(
    stepNumber: Int,
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "STEP $stepNumber",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            content()
        }
    }
}
