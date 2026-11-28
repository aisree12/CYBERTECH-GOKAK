package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AssistChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ProductCategory
import com.example.data.model.ProductItem
import com.example.localization.AppLanguage
import com.example.localization.ExperienceMode
import com.example.localization.LocalizedStrings
import com.example.ui.components.AdaptivePageContainer
import com.example.ui.components.CommonsCategoryImage
import com.example.ui.components.HonestQuoteBadge
import com.example.ui.navigation.CybertechRoutes

@Composable
fun ProductsScreen(
    strings: LocalizedStrings,
    language: AppLanguage,
    mode: ExperienceMode,
    products: List<ProductItem>,
    selectedCategory: ProductCategory,
    onSelectCategory: (ProductCategory) -> Unit,
    onNavigate: (String) -> Unit,
    onEnquireProduct: (ProductItem) -> Unit,
    onWhatsAppProduct: (ProductItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(products, selectedCategory, searchQuery) {
        products.filter { item ->
            val matchesCat = selectedCategory == ProductCategory.ALL || item.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.nameKn.lowercase().contains(q) ||
                item.brand.lowercase().contains(q) ||
                item.model.lowercase().contains(q) ||
                item.simpleSummaryEn.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    AdaptivePageContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Specialized Sales Tools Quick Launchers
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        AssistChip(
                            onClick = { onNavigate(CybertechRoutes.ROUTE_PC_BUILDER) },
                            label = { Text(strings.sectionPcBuilderTitle) },
                            leadingIcon = { Icon(Icons.Default.DeveloperBoard, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.testTag("products_open_pc_builder")
                        )
                    }
                    item {
                        AssistChip(
                            onClick = { onNavigate(CybertechRoutes.ROUTE_LAPTOPS) },
                            label = { Text(strings.cardBuyLaptopTitle) },
                            leadingIcon = { Icon(Icons.Default.LaptopMac, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.testTag("products_open_laptops")
                        )
                    }
                    item {
                        AssistChip(
                            onClick = { onNavigate(CybertechRoutes.ROUTE_CCTV) },
                            label = { Text(strings.cardCctvTitle) },
                            leadingIcon = { Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.testTag("products_open_cctv")
                        )
                    }
                }
            }

            // Search Field
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchPlaceholder) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("products_search_input")
                )
            }

            // 12 Category Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ProductCategory.entries) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { onSelectCategory(category) },
                            label = { Text(category.label(language)) },
                            modifier = Modifier.testTag("category_chip_${category.id}")
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(strings.noResultsFound, style = MaterialTheme.typography.bodyMedium)
                            Button(onClick = { onSelectCategory(ProductCategory.ALL); searchQuery = "" }) {
                                Text("Reset Filters")
                            }
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    ProductCard(
                        item = item,
                        language = language,
                        mode = mode,
                        strings = strings,
                        onEnquire = { onEnquireProduct(item) },
                        onWhatsApp = { onWhatsAppProduct(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductCard(
    item: ProductItem,
    language: AppLanguage,
    mode: ExperienceMode,
    strings: LocalizedStrings,
    onEnquire: () -> Unit,
    onWhatsApp: () -> Unit
) {
    var showFullSpecs by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth().testTag("product_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = item.category.label(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = item.availabilityStatus,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Image(
                painter = painterResource(
                    if (item.category == ProductCategory.DESKTOP) R.drawable.desktop_showcase
                    else R.drawable.neon_tech_showcase
                ),
                contentDescription = "Representative product category image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(12.dp))
            )
            Text(
                text = if (language == AppLanguage.KANNADA) item.nameKn else item.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Representative product image — exact model and appearance may differ. Confirm before purchase.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "${item.brand} • ${item.model}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = if (language == AppLanguage.KANNADA) item.simpleSummaryKn else item.simpleSummaryEn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (mode == ExperienceMode.TECHNICAL || showFullSpecs) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        item.specs.forEach { (k, v) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = k, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = v, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Text(
                            text = "Warranty: ${item.warrantyInfo}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HonestQuoteBadge(
                priceInr = item.priceInr,
                discountPriceInr = item.discountPriceInr,
                isEstimate = item.isEstimate,
                strings = strings
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onEnquire,
                    modifier = Modifier.weight(1f).testTag("enquire_product_${item.id}")
                ) {
                    Text(strings.enquireNow)
                }
                OutlinedButton(
                    onClick = onWhatsApp,
                    modifier = Modifier.testTag("whatsapp_product_${item.id}")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = strings.enquireWhatsApp, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.enquireWhatsApp)
                }
            }
            if (mode == ExperienceMode.SIMPLE && item.specs.isNotEmpty()) {
                OutlinedButton(
                    onClick = { showFullSpecs = !showFullSpecs },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (showFullSpecs) strings.hideSpecs else strings.viewSpecs)
                }
            }
        }
    }
}
