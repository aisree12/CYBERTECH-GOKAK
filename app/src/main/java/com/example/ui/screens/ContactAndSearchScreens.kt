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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp
import com.example.data.local.PendingEnquiryEntity
import com.example.data.model.BusinessContactConfig
import com.example.data.model.ProductItem
import com.example.data.model.TechUpdateItem
import com.example.data.repository.CybertechReferenceData
import com.example.localization.AppLanguage
import com.example.localization.LocalizedStrings
import com.example.ui.components.AdaptivePageContainer
import com.example.ui.navigation.CybertechRoutes
import com.example.ui.theme.CyberAmberContainer
import com.example.ui.theme.CyberAmberOnContainer
import com.example.ui.theme.CyberEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactScreen(
    strings: LocalizedStrings,
    language: AppLanguage,
    contactConfig: BusinessContactConfig,
    pendingEnquiries: List<PendingEnquiryEntity>,
    syncMessage: String?,
    onCallNow: () -> Unit,
    onWhatsAppNow: (String) -> Unit,
    onShareApp: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    val unsyncedCount = pendingEnquiries.count { !it.syncedToServer }

    AdaptivePageContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.centralContactTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(contactConfig.businessName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)

                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (language == AppLanguage.KANNADA) contactConfig.addressKn else contactConfig.addressEn,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(contactConfig.workingHours, style = MaterialTheme.typography.bodySmall)
                        }

                        if (contactConfig.phoneNumber.isBlank()) {
                            Surface(color = CyberAmberContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = strings.contactNotConfiguredMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberAmberOnContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "Phone / WhatsApp: ${contactConfig.phoneNumber}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (contactConfig.email.isNotBlank()) {
                            Text("Email: ${contactConfig.email}", style = MaterialTheme.typography.bodySmall)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(onClick = onCallNow, modifier = Modifier.weight(1f).testTag("contact_call_button")) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.callNow)
                            }
                            Button(
                                onClick = {
                                    onWhatsAppNow("Hello CYBERTECH – GOKAK, I would like to enquire about your products and services.")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald),
                                modifier = Modifier.weight(1f).testTag("contact_whatsapp_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WhatsApp")
                            }
                        }

                        OutlinedButton(onClick = onShareApp, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Refer CYBERTECH – Gokak to Friends")
                        }
                    }
                }
            }

            // Gokak & Villages Coverage
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.gokakServiceAreasTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            CybertechReferenceData.gokakServiceAreas.filter { it != "Other Nearby Village" }.forEach { area ->
                                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                                    Text(area, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Backend Connection & Offline Queue Sync
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Shared Backend & Offline Cache", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (contactConfig.apiBaseUrl.isBlank()) {
                                "Cloudflare Workers API URL: Not configured yet (Operating with offline Room cache)."
                            } else {
                                "API Endpoint: ${contactConfig.apiBaseUrl}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (unsyncedCount > 0) {
                            Text(
                                text = "$unsyncedCount enquiry/enquiries waiting to sync to server.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        if (!syncMessage.isNullOrBlank()) {
                            Text(syncMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        OutlinedButton(onClick = onSyncNow, modifier = Modifier.fillMaxWidth().testTag("contact_sync_button")) {
                            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sync Catalogue & Pending Enquiries")
                        }
                    }
                }
            }

            // Admin Dashboard Access
            item {
                Card(
                    onClick = onOpenAdmin,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth().testTag("open_admin_portal_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(strings.adminPortalTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Manage products, tickets, quotations & contact settings", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UnifiedSearchScreen(
    strings: LocalizedStrings,
    language: AppLanguage,
    products: List<ProductItem>,
    techUpdates: List<TechUpdateItem>,
    onBack: () -> Unit,
    onNavigateRoute: (String) -> Unit
) {
    BackHandler { onBack() }

    var query by remember { mutableStateOf("") }
    val suggestions = listOf("SSD", "Laptop", "Printer", "CCTV", "Slow PC", "Gaming", "Website", "Mobile App")

    val q = query.trim().lowercase()
    val matchedProducts = remember(products, q) {
        if (q.isEmpty()) emptyList() else products.filter {
            it.name.lowercase().contains(q) || it.brand.lowercase().contains(q) || it.simpleSummaryEn.lowercase().contains(q)
        }
    }
    val matchedLaptops = remember(q) {
        if (q.isEmpty()) emptyList() else CybertechReferenceData.referenceLaptops.filter {
            it.model.lowercase().contains(q) || it.brand.lowercase().contains(q) || it.category.labelEn.lowercase().contains(q)
        }
    }
    val matchedServices = remember(q) {
        if (q.isEmpty()) emptyList() else CybertechReferenceData.serviceCategories.filter {
            it.titleEn.lowercase().contains(q) || it.titleKn.lowercase().contains(q) || it.simpleDescEn.lowercase().contains(q)
        }
    }
    val matchedUpdates = remember(techUpdates, q) {
        if (q.isEmpty()) emptyList() else techUpdates.filter {
            it.headlineEn.lowercase().contains(q) || it.topic.lowercase().contains(q)
        }
    }

    AdaptivePageContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(strings.searchPlaceholder) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("unified_search_input")
                )
            }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    suggestions.forEach { sug ->
                        AssistChip(onClick = { query = sug }, label = { Text(sug) })
                    }
                }
            }

            if (q.isNotEmpty()) {
                if (matchedServices.isNotEmpty()) {
                    item { Text("Repair & IT Services", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                    items(matchedServices) { srv ->
                        SearchResultRow(
                            title = if (language == AppLanguage.KANNADA) srv.titleKn else srv.titleEn,
                            subtitle = srv.deviceType,
                            onClick = { onNavigateRoute(CybertechRoutes.ROUTE_SERVICES) }
                        )
                    }
                }
                if (matchedProducts.isNotEmpty()) {
                    item { Text("Products & Hardware", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                    items(matchedProducts) { p ->
                        SearchResultRow(
                            title = if (language == AppLanguage.KANNADA) p.nameKn else p.name,
                            subtitle = "${p.brand} • ${p.category.label(language)}",
                            onClick = { onNavigateRoute(CybertechRoutes.ROUTE_PRODUCTS) }
                        )
                    }
                }
                if (matchedLaptops.isNotEmpty()) {
                    item { Text("Laptops", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                    items(matchedLaptops) { lap ->
                        SearchResultRow(
                            title = lap.model,
                            subtitle = "${lap.brand} • ${lap.processor}",
                            onClick = { onNavigateRoute(CybertechRoutes.ROUTE_LAPTOPS) }
                        )
                    }
                }
                if (matchedUpdates.isNotEmpty()) {
                    item { Text("Technology Updates", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                    items(matchedUpdates) { u ->
                        SearchResultRow(
                            title = if (language == AppLanguage.KANNADA) u.headlineKn else u.headlineEn,
                            subtitle = u.topic,
                            onClick = { onNavigateRoute(CybertechRoutes.ROUTE_TECH_UPDATES) }
                        )
                    }
                }
                if (q.contains("cctv") || q.contains("camera")) {
                    item {
                        SearchResultRow("CCTV Solutions & Enquiry Wizard", "2/4/8 Camera Packages", onClick = { onNavigateRoute(CybertechRoutes.ROUTE_CCTV) })
                    }
                }
                if (q.contains("app") || q.contains("android")) {
                    item {
                        SearchResultRow("Mobile App Development Services", "Android, iOS & Business Apps", onClick = { onNavigateRoute(CybertechRoutes.ROUTE_APP_DEV) })
                    }
                }
                if (q.contains("web") || q.contains("site")) {
                    item {
                        SearchResultRow("Website Development Services", "Business, School & E-Commerce", onClick = { onNavigateRoute(CybertechRoutes.ROUTE_WEB_DEV) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
    }
}
