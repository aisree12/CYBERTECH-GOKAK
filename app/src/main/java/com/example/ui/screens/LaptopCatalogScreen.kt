package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LaptopItem
import com.example.data.model.LaptopUsageCategory
import com.example.data.repository.CybertechReferenceData
import com.example.localization.AppLanguage
import com.example.localization.ExperienceMode
import com.example.localization.LocalizedStrings
import com.example.ui.components.AdaptivePageContainer
import com.example.ui.components.CommonsCategoryImage
import com.example.ui.components.HonestQuoteBadge
import com.example.ui.components.QuickEnquiryDialog

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LaptopCatalogScreen(
    strings: LocalizedStrings,
    language: AppLanguage,
    mode: ExperienceMode,
    selectedCategory: LaptopUsageCategory?,
    comparedIds: List<String>,
    onSelectCategory: (LaptopUsageCategory?) -> Unit,
    onToggleCompare: (LaptopItem) -> Unit,
    onBack: () -> Unit,
    onSubmitLaptopEnquiry: (LaptopItem, String, String, String, String) -> Unit,
    onWhatsAppLaptop: (String) -> Unit
) {
    BackHandler { onBack() }

    var searchQuery by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf("All") }
    var showWizard by remember { mutableStateOf(false) }
    var showCompareDialog by remember { mutableStateOf(false) }
    var enquireLaptop by remember { mutableStateOf<LaptopItem?>(null) }

    val brands = listOf("All", "HP", "Dell", "Lenovo", "ASUS", "Acer")

    val allLaptops = CybertechReferenceData.referenceLaptops
    val filtered = remember(selectedCategory, searchQuery, selectedBrand) {
        allLaptops.filter { laptop ->
            val catOk = selectedCategory == null || laptop.category == selectedCategory
            val brandOk = selectedBrand == "All" || laptop.brand.contains(selectedBrand, ignoreCase = true)
            val q = searchQuery.trim().lowercase()
            val queryOk = q.isEmpty() ||
                laptop.model.lowercase().contains(q) ||
                laptop.brand.lowercase().contains(q) ||
                laptop.processor.lowercase().contains(q) ||
                laptop.simpleTipEn.lowercase().contains(q)
            catOk && brandOk && queryOk
        }
    }

    AdaptivePageContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Guided Recommendation Wizard Banner
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LaptopMac, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.sectionLaptopFinderTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(strings.sectionLaptopFinderSub, style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showWizard = !showWizard },
                                modifier = Modifier.testTag("laptop_wizard_toggle")
                            ) {
                                Text(if (showWizard) "Hide Finder" else strings.openLaptopFinder)
                            }
                            if (comparedIds.size >= 2) {
                                OutlinedButton(
                                    onClick = { showCompareDialog = true },
                                    modifier = Modifier.testTag("laptop_compare_open")
                                ) {
                                    Icon(Icons.Default.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${strings.compareLabel} (${comparedIds.size})")
                                }
                            }
                        }
                        AnimatedVisibility(visible = showWizard) {
                            LaptopFinderWizardCard(
                                language = language,
                                onApplyRecommendation = { cat ->
                                    onSelectCategory(cat)
                                    showWizard = false
                                }
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search laptop brand, i5, Ryzen, RTX...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("laptop_search_input")
                )
            }

            // Category chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { onSelectCategory(null) },
                            label = { Text("All Uses") }
                        )
                    }
                    items(LaptopUsageCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            label = { Text(cat.label(language)) }
                        )
                    }
                }
            }

            // Brand chips
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    brands.forEach { brand ->
                        FilterChip(
                            selected = selectedBrand == brand,
                            onClick = { selectedBrand = brand },
                            label = { Text(brand) }
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { laptop ->
                val isCompared = comparedIds.contains(laptop.id)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (isCompared) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CommonsCategoryImage(query = "${laptop.brand} ${laptop.model} laptop computer")
                        Text(
                            "Representative laptop image — exact model and configuration may differ.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = laptop.category.label(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = laptop.availability,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(laptop.model, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(laptop.brand, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (language == AppLanguage.KANNADA) laptop.simpleTipKn else laptop.simpleTipEn,
                            style = MaterialTheme.typography.bodySmall
                        )

                        if (mode == ExperienceMode.TECHNICAL) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("CPU: ${laptop.processor} (${laptop.generation})", style = MaterialTheme.typography.labelSmall)
                                    Text("RAM / SSD: ${laptop.ram} • ${laptop.ssd}", style = MaterialTheme.typography.labelSmall)
                                    Text("Display: ${laptop.display}", style = MaterialTheme.typography.labelSmall)
                                    Text("Graphics: ${laptop.graphics}", style = MaterialTheme.typography.labelSmall)
                                    Text("OS & Battery: ${laptop.os} • ${laptop.battery}", style = MaterialTheme.typography.labelSmall)
                                    Text("Warranty: ${laptop.warranty}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        HonestQuoteBadge(
                            priceInr = laptop.priceInr,
                            discountPriceInr = null,
                            isEstimate = laptop.isEstimate,
                            strings = strings
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { enquireLaptop = laptop },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(strings.enquireNow)
                            }
                            OutlinedButton(onClick = { onToggleCompare(laptop) }) {
                                Text(if (isCompared) "✓ Compared" else strings.compareLabel)
                            }
                            OutlinedButton(
                                onClick = {
                                    onWhatsAppLaptop("Hello CYBERTECH, I am interested in ${laptop.model} (${laptop.category.labelEn}). Please share models in stock and latest quotation.")
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = strings.whatsappNow, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    enquireLaptop?.let { laptop ->
        QuickEnquiryDialog(
            title = laptop.model,
            subtitle = "${laptop.brand} • ${laptop.processor}",
            strings = strings,
            onDismiss = { enquireLaptop = null },
            onSubmit = { name, phone, village, notes ->
                onSubmitLaptopEnquiry(laptop, name, phone, village, notes)
                enquireLaptop = null
            }
        )
    }

    if (showCompareDialog) {
        val comparedList = allLaptops.filter { comparedIds.contains(it.id) }
        AlertDialog(
            onDismissRequest = { showCompareDialog = false },
            title = { Text("Laptop Comparison") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    comparedList.forEach { lap ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(lap.model, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text("CPU: ${lap.processor}", style = MaterialTheme.typography.labelSmall)
                                Text("RAM/SSD: ${lap.ram} / ${lap.ssd}", style = MaterialTheme.typography.labelSmall)
                                Text("Graphics: ${lap.graphics}", style = MaterialTheme.typography.labelSmall)
                                Text("Display: ${lap.display}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCompareDialog = false }) { Text("Close") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LaptopFinderWizardCard(
    language: AppLanguage,
    onApplyRecommendation: (LaptopUsageCategory) -> Unit
) {
    var chosenUse by remember { mutableStateOf(LaptopUsageCategory.STUDENT) }
    var budgetRange by remember { mutableStateOf("₹35,000 – ₹55,000") }
    val budgets = listOf("Below ₹35,000", "₹35,000 – ₹55,000", "₹55,000 – ₹80,000", "Above ₹80,000")

    Column(
        modifier = Modifier.padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("1. Primary Usage:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            LaptopUsageCategory.entries.forEach { cat ->
                FilterChip(
                    selected = chosenUse == cat,
                    onClick = { chosenUse = cat },
                    label = { Text(cat.label(language)) }
                )
            }
        }
        Text("2. Comfortable Budget:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            budgets.forEach { b ->
                FilterChip(
                    selected = budgetRange == b,
                    onClick = { budgetRange = b },
                    label = { Text(b) }
                )
            }
        }
        Button(onClick = { onApplyRecommendation(chosenUse) }, modifier = Modifier.fillMaxWidth()) {
            Text("Show Recommended Laptops")
        }
    }
}
