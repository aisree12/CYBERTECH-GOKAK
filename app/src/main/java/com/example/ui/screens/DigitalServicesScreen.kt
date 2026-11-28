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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.localization.LocalizedStrings
import com.example.ui.components.AdaptivePageContainer
import com.example.ui.components.VillageDropdownField

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DigitalServicesScreen(
    isMobileAppMode: Boolean,
    strings: LocalizedStrings,
    onBack: () -> Unit,
    onSubmitDigitalLead: (
        enquiryType: String,
        name: String,
        phone: String,
        village: String,
        title: String,
        details: Map<String, String>,
        whatsappSummary: String
    ) -> Unit,
    onWhatsAppLead: (String) -> Unit
) {
    BackHandler { onBack() }

    val appTypes = listOf(
        "Android Application",
        "iOS Application",
        "Android + iOS",
        "Business Application",
        "School / Educational App",
        "E-Commerce App",
        "Service Booking App",
        "Custom Application",
        "Existing App Improvement",
        "App Maintenance"
    )
    val websiteTypes = listOf(
        "Business Website",
        "School Website",
        "E-Commerce Website",
        "Portfolio Website",
        "Institutional Website",
        "Service Booking Website",
        "Custom Web Application"
    )
    val featurePool = listOf(
        "Online Enquiry / Booking",
        "Product Catalogue",
        "Admin Dashboard",
        "Payment Gateway",
        "User Login",
        "Kannada + English Support",
        "WhatsApp Integration"
    )
    val budgets = listOf("Discuss & Estimate", "₹15,000 – ₹30,000", "₹30,000 – ₹75,000", "₹75,000+")
    val timelines = listOf("2–4 Weeks", "1–2 Months", "Flexible")

    var selectedType by remember(isMobileAppMode) {
        mutableStateOf(if (isMobileAppMode) appTypes.first() else websiteTypes.first())
    }
    var businessPurpose by remember { mutableStateOf("") }
    var expectedUsersOrPages by remember { mutableStateOf("") }
    var needLogin by remember { mutableStateOf(false) }
    var needPayment by remember { mutableStateOf(false) }
    var needAdmin by remember { mutableStateOf(true) }
    var needDomainHosting by remember { mutableStateOf(true) }
    val chosenFeatures = remember { mutableStateListOf("WhatsApp Integration", "Admin Dashboard") }
    var budget by remember { mutableStateOf(budgets.first()) }
    var timeline by remember { mutableStateOf(timelines.first()) }
    var ideaNotes by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("Gokak Town") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AdaptivePageContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isMobileAppMode) Icons.Default.PhoneAndroid else Icons.Default.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = if (isMobileAppMode) strings.cardMobileAppTitle else strings.cardWebsiteTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isMobileAppMode) {
                                    "Custom Android, iOS & Business apps built by CYBERTECH Gokak."
                                } else {
                                    "Fast, mobile-first SEO websites & web apps for Gokak businesses and institutions."
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isMobileAppMode) "1. Select App Category" else "1. Select Website Category",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            (if (isMobileAppMode) appTypes else websiteTypes).forEach { t ->
                                FilterChip(selected = selectedType == t, onClick = { selectedType = t }, label = { Text(t) })
                            }
                        }

                        OutlinedTextField(
                            value = businessPurpose,
                            onValueChange = { businessPurpose = it; errorMsg = null },
                            label = { Text("2. Business / Organization & Purpose *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("digital_purpose_input")
                        )

                        OutlinedTextField(
                            value = expectedUsersOrPages,
                            onValueChange = { expectedUsersOrPages = it },
                            label = { Text(if (isMobileAppMode) "3. Expected Users & Platform Preference" else "3. Approximate Number of Pages") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("4. Required Features", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            featurePool.forEach { feat ->
                                val active = chosenFeatures.contains(feat)
                                FilterChip(
                                    selected = active,
                                    onClick = { if (active) chosenFeatures.remove(feat) else chosenFeatures.add(feat) },
                                    label = { Text(feat) }
                                )
                            }
                        }

                        ToggleRow("User Login Required", needLogin) { needLogin = it }
                        ToggleRow("Payment Gateway Required", needPayment) { needPayment = it }
                        ToggleRow("Admin Dashboard Required", needAdmin) { needAdmin = it }
                        if (!isMobileAppMode) {
                            ToggleRow("Need Domain & Hosting Setup", needDomainHosting) { needDomainHosting = it }
                        }

                        Text("5. Estimated Budget & Timeline", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            budgets.forEach { b -> FilterChip(selected = budget == b, onClick = { budget = b }, label = { Text(b) }) }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            timelines.forEach { tl -> FilterChip(selected = timeline == tl, onClick = { timeline = tl }, label = { Text(tl) }) }
                        }

                        OutlinedTextField(
                            value = ideaNotes,
                            onValueChange = { ideaNotes = it },
                            label = { Text("6. Describe Your Idea in Your Own Words") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it; errorMsg = null },
                            label = { Text("Your Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("digital_name_input")
                        )
                        OutlinedTextField(
                            value = customerPhone,
                            onValueChange = { customerPhone = it.filter { ch -> ch.isDigit() }.take(10); errorMsg = null },
                            label = { Text("Mobile Number *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("digital_phone_input")
                        )
                        VillageDropdownField(
                            selectedVillage = village,
                            onVillageSelected = { village = it; errorMsg = null },
                            label = "Village / Town *"
                        )

                        if (errorMsg != null) {
                            Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }

                        Button(
                            onClick = {
                                when {
                                    businessPurpose.isBlank() -> errorMsg = strings.errDescribeIssue
                                    customerName.isBlank() -> errorMsg = strings.errEnterName
                                    customerPhone.length != 10 -> errorMsg = strings.errEnterValidPhone
                                    else -> {
                                        val leadType = if (isMobileAppMode) "MOBILE_APP" else "WEBSITE"
                                        val details = mapOf(
                                            "Category" to selectedType,
                                            "Business" to businessPurpose,
                                            "Scope" to expectedUsersOrPages,
                                            "Features" to chosenFeatures.joinToString(", "),
                                            "Login" to needLogin.toString(),
                                            "Payment" to needPayment.toString(),
                                            "AdminPanel" to needAdmin.toString(),
                                            "Budget" to budget,
                                            "Timeline" to timeline,
                                            "Idea" to ideaNotes
                                        )
                                        val waText = if (isMobileAppMode) {
                                            "Hello CYBERTECH, I would like to discuss a mobile application project ($selectedType for $businessPurpose)."
                                        } else {
                                            "Hello CYBERTECH, I need a website ($selectedType for $businessPurpose)."
                                        }
                                        onSubmitDigitalLead(
                                            leadType,
                                            customerName,
                                            customerPhone,
                                            village,
                                            "$selectedType - $businessPurpose",
                                            details,
                                            waText
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("digital_submit_button")
                        ) {
                            Text("Submit Project Enquiry", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val msg = if (isMobileAppMode) {
                                    "Hello CYBERTECH, I would like to discuss a mobile application project."
                                } else {
                                    "Hello CYBERTECH, I need a website for my business."
                                }
                                onWhatsAppLead(msg)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.whatsappNow)
                        }
                    }
                }
            }

            // Honest Portfolio section (no fabricated client names)
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("CYBERTECH Digital Solutions Portfolio", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Verified CYBERTECH client projects and live demos are published by the administrator in the backend portfolio registry. Contact us to request a live walkthrough of relevant solutions.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
