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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.PendingEnquiryEntity
import com.example.data.model.AdminDashboardSummary
import com.example.data.model.BusinessContactConfig
import com.example.data.model.ProductCategory
import com.example.data.model.ProductItem
import com.example.data.model.ServiceTicketRecord
import com.example.data.model.TicketStatus
import com.example.localization.LocalizedStrings
import com.example.ui.components.AdaptivePageContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminScreen(
    strings: LocalizedStrings,
    contactConfig: BusinessContactConfig,
    analytics: AdminDashboardSummary,
    adminSession: Pair<String?, String?>,
    adminStatusMsg: String?,
    tickets: List<ServiceTicketRecord>,
    enquiries: List<PendingEnquiryEntity>,
    onBack: () -> Unit,
    onAdminLogin: (String, String) -> Unit,
    onAdminLogout: () -> Unit,
    onSaveSettings: (BusinessContactConfig) -> Unit,
    onUpdateTicket: (String, TicketStatus, String, Int?, String, String) -> Unit,
    onAddProduct: (ProductItem) -> Unit
) {
    BackHandler { onBack() }

    var adminTab by remember { mutableIntStateOf(0) } // 0=Overview, 1=Tickets, 2=Products, 3=Contact/API Settings

    // Contact Config Editor state
    var phone by remember(contactConfig) { mutableStateOf(contactConfig.phoneNumber) }
    var whatsapp by remember(contactConfig) { mutableStateOf(contactConfig.whatsappNumber) }
    var email by remember(contactConfig) { mutableStateOf(contactConfig.email) }
    var addressEn by remember(contactConfig) { mutableStateOf(contactConfig.addressEn) }
    var addressKn by remember(contactConfig) { mutableStateOf(contactConfig.addressKn) }
    var hours by remember(contactConfig) { mutableStateOf(contactConfig.workingHours) }
    var apiBaseUrl by remember(contactConfig) { mutableStateOf(contactConfig.apiBaseUrl) }

    // Server login fields
    var loginUser by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    // Add Product fields
    var prodName by remember { mutableStateOf("") }
    var prodBrand by remember { mutableStateOf("") }
    var prodModel by remember { mutableStateOf("") }
    var prodSummary by remember { mutableStateOf("") }
    var prodPriceText by remember { mutableStateOf("") }
    var prodCategory by remember { mutableStateOf(ProductCategory.DESKTOP) }

    AdaptivePageContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(strings.adminPortalTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        val loggedInUser = adminSession.second
                        if (!loggedInUser.isNullOrBlank()) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Authenticated Server Session: $loggedInUser", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                OutlinedButton(onClick = onAdminLogout) { Text("Logout") }
                            }
                        } else {
                            Text(
                                text = "Admin sign-in is required. Dashboard data and controls remain locked until the server authenticates you.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (!adminStatusMsg.isNullOrBlank()) {
                            Text(adminStatusMsg, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            val isAuthenticated = !adminSession.first.isNullOrBlank() && !adminSession.second.isNullOrBlank()

            if (isAuthenticated) {
            item {
                TabRow(selectedTabIndex = adminTab) {
                    Tab(selected = adminTab == 0, onClick = { adminTab = 0 }, text = { Text("Overview") })
                    Tab(selected = adminTab == 1, onClick = { adminTab = 1 }, text = { Text("Tickets") })
                    Tab(selected = adminTab == 2, onClick = { adminTab = 2 }, text = { Text("Catalog") })
                    Tab(selected = adminTab == 3, onClick = { adminTab = 3 }, text = { Text("Settings") })
                }
            }

            when (adminTab) {
                0 -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                MetricCard("Total Enquiries", analytics.newEnquiries.toString(), Modifier.weight(1f))
                                MetricCard("Open Tickets", analytics.openServiceTickets.toString(), Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                MetricCard("Pending Quotes", analytics.pendingQuotations.toString(), Modifier.weight(1f))
                                MetricCard("Jobs In Progress", analytics.jobsInProgress.toString(), Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                MetricCard("Completed Jobs", analytics.completedJobs.toString(), Modifier.weight(1f))
                                MetricCard("App/Web Leads", analytics.digitalDevLeads.toString(), Modifier.weight(1f))
                            }
                        }
                    }
                    item {
                        Text("Recent Enquiries", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    items(enquiries.take(10), key = { it.referenceId }) { enq ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${enq.referenceId} • ${enq.enquiryType}", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall)
                                Text("${enq.customerName} (${enq.village}) — ${enq.title}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(if (enq.syncedToServer) "Synced to Cloudflare D1" else "Local Device Only (Pending Sync)", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                1 -> {
                    if (tickets.isEmpty()) {
                        item {
                            Text("No service tickets recorded on this device yet. Book a service in the Services tab to test the 9-stage repair & approval workflow.", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        items(tickets, key = { it.referenceId }) { ticket ->
                            AdminTicketEditorCard(ticket = ticket, onUpdate = onUpdateTicket)
                        }
                    }
                }

                2 -> {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Add / Update Verified Product", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                OutlinedTextField(value = prodName, onValueChange = { prodName = it }, label = { Text("Product Name *") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = prodBrand, onValueChange = { prodBrand = it }, label = { Text("Brand *") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = prodModel, onValueChange = { prodModel = it }, label = { Text("Model") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = prodSummary, onValueChange = { prodSummary = it }, label = { Text("Simple Description") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(
                                    value = prodPriceText,
                                    onValueChange = { prodPriceText = it.filter { c -> c.isDigit() } },
                                    label = { Text("Verified Price ₹ (Leave blank for Quote Only)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ProductCategory.entries.filter { it != ProductCategory.ALL }.take(6).forEach { cat ->
                                        FilterChip(selected = prodCategory == cat, onClick = { prodCategory = cat }, label = { Text(cat.labelEn) })
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (prodName.isNotBlank() && prodBrand.isNotBlank()) {
                                            onAddProduct(
                                                ProductItem(
                                                    id = "prod_${UUID.randomUUID().toString().take(8)}",
                                                    name = prodName.trim(),
                                                    nameKn = prodName.trim(),
                                                    brand = prodBrand.trim(),
                                                    model = prodModel.ifBlank { "Standard" },
                                                    category = prodCategory,
                                                    simpleSummaryEn = prodSummary.ifBlank { "Verified hardware listing by CYBERTECH Gokak." },
                                                    simpleSummaryKn = prodSummary.ifBlank { "ಸೈಬರ್‌ಟೆಕ್ ಗೋಕಾಕ ಅಧಿಕೃತ ಉತ್ಪನ್ನ." },
                                                    specs = mapOf("Source" to "Admin Verified"),
                                                    priceInr = prodPriceText.toIntOrNull(),
                                                    isEstimate = false,
                                                    availabilityStatus = "Admin Verified",
                                                    isFeatured = true
                                                )
                                            )
                                            prodName = ""; prodBrand = ""; prodModel = ""; prodSummary = ""; prodPriceText = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Save Product to Catalogue")
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Central Contact & API Settings", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("Official Call Number (e.g. +919876543210)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth().testTag("admin_phone_input")
                                )
                                OutlinedTextField(
                                    value = whatsapp,
                                    onValueChange = { whatsapp = it },
                                    label = { Text("Official WhatsApp Number") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth().testTag("admin_whatsapp_input")
                                )
                                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Business Email") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = addressEn, onValueChange = { addressEn = it }, label = { Text("Address (English)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = addressKn, onValueChange = { addressKn = it }, label = { Text("Address (Kannada)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Working Hours") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(
                                    value = apiBaseUrl,
                                    onValueChange = { apiBaseUrl = it },
                                    label = { Text("Cloudflare Workers API URL (https://...)") },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_api_url_input")
                                )
                                Button(
                                    onClick = {
                                        onSaveSettings(
                                            contactConfig.copy(
                                                phoneNumber = phone,
                                                whatsappNumber = whatsapp,
                                                email = email,
                                                addressEn = addressEn,
                                                addressKn = addressKn,
                                                workingHours = hours,
                                                apiBaseUrl = apiBaseUrl
                                            )
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_save_settings_button")
                                ) {
                                    Text("Save Central Settings")
                                }
                            }
                        }
                    }

                }
            }
            } else {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Admin Login Required", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Enter the Cloudflare Worker API URL and your authorized admin credentials. Public app features remain available without admin access.")
                            OutlinedTextField(
                                value = apiBaseUrl,
                                onValueChange = { apiBaseUrl = it },
                                label = { Text("Cloudflare Workers API URL (https://...)") },
                                modifier = Modifier.fillMaxWidth().testTag("admin_api_url_input")
                            )
                            OutlinedButton(
                                onClick = { onSaveSettings(contactConfig.copy(apiBaseUrl = apiBaseUrl)) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Save API URL")
                            }
                            OutlinedTextField(
                                value = loginUser,
                                onValueChange = { loginUser = it },
                                label = { Text("Admin Username") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = loginPassword,
                                onValueChange = { loginPassword = it },
                                label = { Text("Admin Password") },
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = { onAdminLogin(loginUser.trim(), loginPassword) },
                                enabled = loginUser.isNotBlank() && loginPassword.isNotBlank() && apiBaseUrl.startsWith("https://"),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Sign In Securely")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminTicketEditorCard(
    ticket: ServiceTicketRecord,
    onUpdate: (String, TicketStatus, String, Int?, String, String) -> Unit
) {
    var selectedStatus by remember(ticket.status) { mutableStateOf(ticket.status) }
    var diagnosis by remember(ticket.diagnosisNotes) { mutableStateOf(ticket.diagnosisNotes) }
    var quoteText by remember(ticket.quotationAmountInr) { mutableStateOf(ticket.quotationAmountInr?.toString().orEmpty()) }
    var completedNotes by remember(ticket.completedWorkNotes) { mutableStateOf(ticket.completedWorkNotes) }
    var warranty by remember(ticket.warrantyNotes) { mutableStateOf(ticket.warrantyNotes) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${ticket.referenceId} • ${ticket.customerName} (${ticket.village})", fontWeight = FontWeight.Bold)
            Text("${ticket.deviceType} — ${ticket.problemTitle}", style = MaterialTheme.typography.bodySmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TicketStatus.entries.forEach { st ->
                    FilterChip(selected = selectedStatus == st, onClick = { selectedStatus = st }, label = { Text("${st.code}. ${st.labelEn}") })
                }
            }
            OutlinedTextField(value = diagnosis, onValueChange = { diagnosis = it }, label = { Text("Diagnosis Notes") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = quoteText,
                onValueChange = { quoteText = it.filter { c -> c.isDigit() } },
                label = { Text("Quotation Amount ₹") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(value = completedNotes, onValueChange = { completedNotes = it }, label = { Text("Completed Work Notes") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = warranty, onValueChange = { warranty = it }, label = { Text("Confirmed Warranty Notes") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onUpdate(
                        ticket.referenceId,
                        selectedStatus,
                        diagnosis,
                        quoteText.toIntOrNull(),
                        completedNotes,
                        warranty
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Ticket Update")
            }
        }
    }
}
