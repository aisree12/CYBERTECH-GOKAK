package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ServiceTicketRecord
import com.example.data.model.TicketStatus
import com.example.data.repository.CybertechReferenceData
import com.example.localization.AppLanguage
import com.example.localization.LocalizedStrings
import com.example.ui.components.AdaptivePageContainer
import com.example.ui.components.VillageDropdownField
import com.example.ui.navigation.CybertechRoutes
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberEmeraldContainer
import com.example.ui.theme.CyberEmeraldOnContainer
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServicesScreen(
    strings: LocalizedStrings,
    language: AppLanguage,
    localTickets: List<ServiceTicketRecord>,
    lookupResult: Result<ServiceTicketRecord>?,
    onSubmitServiceBooking: (
        deviceType: String,
        problemTitle: String,
        description: String,
        brandModel: String,
        urgency: String,
        preference: String,
        name: String,
        phone: String,
        village: String,
        landmark: String,
        contactTime: String,
        attachmentUri: String?
    ) -> Unit,
    onLookupTicket: (refId: String, verificationCode: String) -> Unit,
    onApproveQuotation: (refId: String, verificationCode: String) -> Unit,
    onNavigate: (String) -> Unit,
    onWhatsAppService: (String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Book Service, 1 = Track Ticket, 2 = All 23 Services

    // 7-Step Wizard State
    var deviceType by remember { mutableStateOf("Laptop") }
    var problemTitle by remember { mutableStateOf(CybertechReferenceData.serviceCategories.first().titleEn) }
    var description by remember { mutableStateOf("") }
    var brandModel by remember { mutableStateOf("") }
    var urgency by remember { mutableStateOf("Normal") }
    var servicePreference by remember { mutableStateOf("Visit CYBERTECH") }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("Gokak Town") }
    var landmark by remember { mutableStateOf("") }
    var preferredTime by remember { mutableStateOf("Anytime (10 AM – 7 PM)") }
    var attachedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Ticket Lookup State
    var lookupRefId by remember { mutableStateOf("") }
    var lookupCode by remember { mutableStateOf("") }

    // Zero-permission Photo Picker (Play Policy Compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> attachedPhotoUri = uri }
    )

    val deviceOptions = listOf("Laptop", "Desktop", "Printer", "CCTV", "Network", "Other")
    val urgencyOptions = listOf("Normal", "Urgent", "Critical")
    val preferenceOptions = listOf(
        "Visit CYBERTECH",
        "Request Pickup Availability",
        "Request Onsite Service",
        "Ask for Technical Guidance"
    )
    val contactTimes = listOf("Morning (9:30–1)", "Afternoon (1–5)", "Evening (5–8:30)", "Anytime (10 AM – 7 PM)")

    AdaptivePageContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Repair Approval Policy Header
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberEmeraldContainer),
                    border = BorderStroke(1.dp, CyberEmerald)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = CyberEmeraldOnContainer)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.serviceCentreTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyberEmeraldOnContainer
                            )
                        }
                        Text(
                            text = strings.repairApprovalNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberEmeraldOnContainer
                        )
                    }
                }
            }

            // Digital Development Shortcuts
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AssistChip(
                        onClick = { onNavigate(CybertechRoutes.ROUTE_APP_DEV) },
                        label = { Text(strings.cardMobileAppTitle) },
                        leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.weight(1f)
                    )
                    AssistChip(
                        onClick = { onNavigate(CybertechRoutes.ROUTE_WEB_DEV) },
                        label = { Text(strings.cardWebsiteTitle) },
                        leadingIcon = { Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Sub-Navigation Tabs
            item {
                TabRow(selectedTabIndex = activeTab) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = { Text("Book Service") },
                        modifier = Modifier.testTag("tab_book_service")
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = { Text("Track Ticket") },
                        modifier = Modifier.testTag("tab_track_ticket")
                    )
                    Tab(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        text = { Text("All Services") },
                        modifier = Modifier.testTag("tab_all_services")
                    )
                }
            }

            when (activeTab) {
                0 -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("7-Step Service & Repair Booking", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                                // Step 1
                                Text("Step 1: Select Device *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    deviceOptions.forEach { dev ->
                                        FilterChip(
                                            selected = deviceType == dev,
                                            onClick = { deviceType = dev },
                                            label = { Text(dev) }
                                        )
                                    }
                                }

                                // Step 2
                                Text("Step 2: Select Problem *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    CybertechReferenceData.serviceCategories.take(12).forEach { cat ->
                                        val label = if (language == AppLanguage.KANNADA) cat.titleKn else cat.titleEn
                                        FilterChip(
                                            selected = problemTitle == cat.titleEn,
                                            onClick = { problemTitle = cat.titleEn },
                                            label = { Text(label) }
                                        )
                                    }
                                }

                                // Step 3 & 4
                                OutlinedTextField(
                                    value = description,
                                    onValueChange = { description = it; errorMsg = null },
                                    label = { Text("Step 3: Describe the Issue *") },
                                    minLines = 2,
                                    maxLines = 4,
                                    modifier = Modifier.fillMaxWidth().testTag("service_issue_input")
                                )
                                OutlinedTextField(
                                    value = brandModel,
                                    onValueChange = { brandModel = it },
                                    label = { Text("Step 4: Brand & Model (if known)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("service_brand_input")
                                )

                                // Step 5
                                Text("Step 5: Urgency", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    urgencyOptions.forEach { u ->
                                        FilterChip(selected = urgency == u, onClick = { urgency = u }, label = { Text(u) })
                                    }
                                }

                                // Step 6
                                Text("Step 6: Service Preference", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    preferenceOptions.forEach { pref ->
                                        FilterChip(
                                            selected = servicePreference == pref,
                                            onClick = { servicePreference = pref },
                                            label = { Text(pref) }
                                        )
                                    }
                                }

                                // Photo Picker attachment (zero storage permission)
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        if (attachedPhotoUri != null) "Photo Attached ✓ (Tap to Change)"
                                        else strings.attachPhotoLabel
                                    )
                                }

                                // Step 7: Customer Details
                                Text("Step 7: Customer Details", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = customerName,
                                    onValueChange = { customerName = it; errorMsg = null },
                                    label = { Text("Your Name *") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("service_name_input")
                                )
                                OutlinedTextField(
                                    value = customerPhone,
                                    onValueChange = { customerPhone = it.filter { ch -> ch.isDigit() }.take(10); errorMsg = null },
                                    label = { Text("Mobile Number *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("service_phone_input")
                                )
                                VillageDropdownField(
                                    selectedVillage = village,
                                    onVillageSelected = { village = it; errorMsg = null },
                                    label = "Village / Town *"
                                )
                                OutlinedTextField(
                                    value = landmark,
                                    onValueChange = { landmark = it },
                                    label = { Text("Address / Landmark (if pickup/onsite)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text("Preferred Contact Time:", style = MaterialTheme.typography.labelSmall)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    contactTimes.forEach { t ->
                                        FilterChip(selected = preferredTime == t, onClick = { preferredTime = t }, label = { Text(t) })
                                    }
                                }

                                AnimatedVisibility(visible = errorMsg != null) {
                                    Text(errorMsg.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                }

                                Button(
                                    onClick = {
                                        when {
                                            description.isBlank() -> errorMsg = strings.errDescribeIssue
                                            customerName.isBlank() -> errorMsg = strings.errEnterName
                                            customerPhone.length != 10 -> errorMsg = strings.errEnterValidPhone
                                            village.isBlank() -> errorMsg = strings.errSelectVillage
                                            else -> onSubmitServiceBooking(
                                                deviceType,
                                                problemTitle,
                                                description,
                                                brandModel,
                                                urgency,
                                                servicePreference,
                                                customerName,
                                                customerPhone,
                                                village,
                                                landmark,
                                                preferredTime,
                                                attachedPhotoUri?.toString()
                                            )
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald),
                                    modifier = Modifier.fillMaxWidth().testTag("service_submit_button")
                                ) {
                                    Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.bookServiceNow, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        onWhatsAppService("Hello CYBERTECH, I need help with a $deviceType ($problemTitle). Please guide me.")
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Quick Help via WhatsApp")
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(strings.trackTicketTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Both Ticket Reference ID and your 6-digit PIN (or last 4 mobile digits) are required to protect your privacy.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = lookupRefId,
                                    onValueChange = { lookupRefId = it.uppercase() },
                                    label = { Text(strings.trackTicketHint) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("ticket_ref_input")
                                )
                                OutlinedTextField(
                                    value = lookupCode,
                                    onValueChange = { lookupCode = it.filter { c -> c.isDigit() }.take(6) },
                                    label = { Text(strings.verificationCodeHint) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("ticket_pin_input")
                                )
                                Button(
                                    onClick = { onLookupTicket(lookupRefId, lookupCode) },
                                    modifier = Modifier.fillMaxWidth().testTag("ticket_lookup_button")
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.checkStatus)
                                }
                            }
                        }
                    }

                    // Show lookup result
                    lookupResult?.let { res ->
                        item {
                            res.fold(
                                onSuccess = { ticket ->
                                    TicketStatusCard(
                                        ticket = ticket,
                                        language = language,
                                        onApproveQuotation = {
                                            onApproveQuotation(ticket.referenceId, lookupCode.ifBlank { ticket.verificationCode })
                                        }
                                    )
                                },
                                onFailure = { err ->
                                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                                        Text(
                                            text = err.message ?: "Ticket not found.",
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            )
                        }
                    }

                    // Recent tickets submitted from this device
                    if (localTickets.isNotEmpty()) {
                        item {
                            Text("Your Recent Tickets on This Device", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        items(localTickets.size) { idx ->
                            val t = localTickets[idx]
                            TicketStatusCard(
                                ticket = t,
                                language = language,
                                onApproveQuotation = { onApproveQuotation(t.referenceId, t.verificationCode) }
                            )
                        }
                    }
                }

                2 -> {
                    items(CybertechReferenceData.serviceCategories.size) { idx ->
                        val cat = CybertechReferenceData.serviceCategories[idx]
                        Card(
                            onClick = {
                                deviceType = cat.deviceType.split(" / ").first()
                                problemTitle = cat.titleEn
                                activeTab = 0
                            },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cat.deviceType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (language == AppLanguage.KANNADA) cat.titleKn else cat.titleEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (language == AppLanguage.KANNADA) cat.simpleDescKn else cat.simpleDescEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp)) {
                                    Text("Book", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TicketStatusCard(
    ticket: ServiceTicketRecord,
    language: AppLanguage,
    onApproveQuotation: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = ticket.referenceId,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = ticket.status.label(language),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { ticket.status.code / 9f },
                modifier = Modifier.fillMaxWidth().height(6.dp)
            )
            Text("${ticket.deviceType} • ${ticket.problemTitle}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            if (ticket.brandModel.isNotBlank()) {
                Text("Model: ${ticket.brandModel}", style = MaterialTheme.typography.bodySmall)
            }
            Text("PIN: ${ticket.verificationCode} • Urgency: ${ticket.urgency} • ${ticket.servicePreference}", style = MaterialTheme.typography.labelSmall)
            if (ticket.diagnosisNotes.isNotBlank()) {
                Text("Diagnosis: ${ticket.diagnosisNotes}", style = MaterialTheme.typography.bodySmall)
            }
            if (ticket.quotationAmountInr != null) {
                Text(
                    text = "Quoted Amount: ₹${ticket.quotationAmountInr}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (!ticket.customerApproved && ticket.status.code <= TicketStatus.AWAITING_APPROVAL.code) {
                    Button(
                        onClick = onApproveQuotation,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald),
                        modifier = Modifier.fillMaxWidth().testTag("approve_quote_${ticket.referenceId}")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Approve Quotation & Start Repair")
                    }
                } else if (ticket.customerApproved) {
                    Text(
                        text = "✓ Customer Approved (${ticket.approvalTimestamp ?: "Recorded"})",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (ticket.completedWorkNotes.isNotBlank()) {
                Text("Completed Work: ${ticket.completedWorkNotes}", style = MaterialTheme.typography.bodySmall)
            }
            if (ticket.warrantyNotes.isNotBlank()) {
                Text("Warranty: ${ticket.warrantyNotes}", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
