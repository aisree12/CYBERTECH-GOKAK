package com.example.ui.screens

// CYBERTECH bundled showcase artwork

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BusinessContactConfig
import com.example.data.model.ProductItem
import com.example.data.model.TechUpdateItem
import com.example.data.repository.CybertechReferenceData
import com.example.localization.AppLanguage
import com.example.localization.ExperienceMode
import com.example.localization.LocalizedStrings
import com.example.ui.components.AdaptivePageContainer
import com.example.ui.components.CommonsCategoryImage
import com.example.ui.components.HonestQuoteBadge
import com.example.ui.navigation.CybertechRoutes
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBluePrimary
import com.example.ui.theme.CyberCobalt
import com.example.ui.theme.CyberCobaltDeep
import com.example.ui.theme.CyberCobaltMid
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberViolet

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    strings: LocalizedStrings,
    language: AppLanguage,
    mode: ExperienceMode,
    contactConfig: BusinessContactConfig,
    featuredProducts: List<ProductItem>,
    techUpdates: List<TechUpdateItem>,
    onCallNow: () -> Unit,
    onWhatsAppNow: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onEnquireProduct: (ProductItem) -> Unit,
    onShareApp: () -> Unit = {}
) {
    val shareTransition = rememberInfiniteTransition(label = "share_button_pulse")
    val shareScale = shareTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(animation = tween(1100), repeatMode = RepeatMode.Reverse),
        label = "share_button_scale"
    )
    AdaptivePageContainer {
        Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Locally bundled CYBERTECH visual banner (works offline)
            item {
                Image(
                    painter = painterResource(R.drawable.smart_tech_showcase),
                    contentDescription = "CYBERTECH GOKAK smart technology showcase",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(20.dp))
                )
            }

            // 1. Main Hero Banner with Custom Circuit Canvas Art
            item {
                HeroBannerCard(
                    strings = strings,
                    onCallNow = onCallNow,
                    onWhatsAppNow = {
                        onWhatsAppNow("Hello CYBERTECH – GOKAK, I need technology assistance. Please guide me.")
                    },
                    onExploreServices = { onNavigate(CybertechRoutes.ROUTE_SERVICES) }
                )
            }

            // 2. Unified Search Bar Shortcut
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigate(CybertechRoutes.ROUTE_SEARCH) }
                        .testTag("home_search_bar")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = strings.searchPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 3. Prominent Service Centre Priority Banner (Rule 13: Never hide service booking!)
            item {
                ServiceCentreHighlightCard(
                    strings = strings,
                    onBookService = { onNavigate(CybertechRoutes.ROUTE_SERVICES) }
                )
            }

            // 4. Main 6 Service & Sales Cards
            item {
                Text(
                    text = strings.sectionMainServices,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        HomeActionCard(
                            title = strings.cardBuyComputerTitle,
                            subtitle = strings.cardBuyComputerSub,
                            icon = Icons.Default.Computer,
                            accentColor = CyberBluePrimary,
                            badge = null,
                            testTag = "home_card_buy_pc",
                            imageRes = R.drawable.desktop_showcase,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(CybertechRoutes.ROUTE_PRODUCTS) }
                        )
                        HomeActionCard(
                            title = strings.cardBuyLaptopTitle,
                            subtitle = strings.cardBuyLaptopSub,
                            icon = Icons.Default.LaptopMac,
                            accentColor = Color(0xFF0284C7),
                            badge = null,
                            testTag = "home_card_buy_laptop",
                            imageRes = R.drawable.neon_tech_showcase,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(CybertechRoutes.ROUTE_LAPTOPS) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        HomeActionCard(
                            title = strings.cardCctvTitle,
                            subtitle = strings.cardCctvSub,
                            icon = Icons.Default.Videocam,
                            accentColor = CyberAmber,
                            badge = null,
                            testTag = "home_card_cctv",
                            imageRes = R.drawable.smart_tech_showcase,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(CybertechRoutes.ROUTE_CCTV) }
                        )
                        HomeActionCard(
                            title = strings.cardServiceTitle,
                            subtitle = strings.cardServiceSub,
                            icon = Icons.Default.Build,
                            accentColor = CyberEmerald,
                            badge = strings.cardServicePriorityBadge,
                            testTag = "home_card_service",
                            imageRes = R.drawable.smart_tech_showcase,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(CybertechRoutes.ROUTE_SERVICES) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        HomeActionCard(
                            title = strings.cardMobileAppTitle,
                            subtitle = strings.cardMobileAppSub,
                            icon = Icons.Default.PhoneAndroid,
                            accentColor = CyberViolet,
                            badge = null,
                            testTag = "home_card_mobile_app",
                            imageRes = R.drawable.neon_tech_showcase,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(CybertechRoutes.ROUTE_APP_DEV) }
                        )
                        HomeActionCard(
                            title = strings.cardWebsiteTitle,
                            subtitle = strings.cardWebsiteSub,
                            icon = Icons.Default.Language,
                            accentColor = Color(0xFF0F766E),
                            badge = null,
                            testTag = "home_card_website",
                            imageRes = R.drawable.neon_tech_showcase,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(CybertechRoutes.ROUTE_WEB_DEV) }
                        )
                    }
                }
            }

            // 5. PC Configuration Builder + Guided Laptop Finder
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeatureSpotlightCard(
                        title = strings.sectionPcBuilderTitle,
                        subtitle = strings.sectionPcBuilderSub,
                        ctaText = strings.openPcBuilder,
                        icon = Icons.Default.DeveloperBoard,
                        gradientColors = listOf(CyberCobalt, Color(0xFF1A3E78)),
                        testTag = "home_pc_builder_cta",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(CybertechRoutes.ROUTE_PC_BUILDER) }
                    )
                    FeatureSpotlightCard(
                        title = strings.sectionLaptopFinderTitle,
                        subtitle = strings.sectionLaptopFinderSub,
                        ctaText = strings.openLaptopFinder,
                        icon = Icons.Default.LaptopMac,
                        gradientColors = listOf(Color(0xFF0F3D3E), Color(0xFF136F63)),
                        testTag = "home_laptop_finder_cta",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(CybertechRoutes.ROUTE_LAPTOPS) }
                    )
                }
            }

            // 6. Most Requested Repairs (quick tap directly to Service Centre)
            item {
                SectionHeaderRow(
                    title = strings.sectionMostRequestedRepairs,
                    actionLabel = strings.exploreServices,
                    onAction = { onNavigate(CybertechRoutes.ROUTE_SERVICES) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CybertechReferenceData.serviceCategories.filter { it.isHighDemand }.forEach { srv ->
                        AssistChip(
                            onClick = { onNavigate(CybertechRoutes.ROUTE_SERVICES) },
                            label = {
                                Text(if (language == AppLanguage.KANNADA) srv.titleKn else srv.titleEn)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                }
            }

            // 7. Featured Hardware & Computers
            item {
                SectionHeaderRow(
                    title = strings.navProducts,
                    actionLabel = "View All",
                    onAction = { onNavigate(CybertechRoutes.ROUTE_PRODUCTS) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(featuredProducts.take(5), key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.width(265.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = item.category.label(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (language == AppLanguage.KANNADA) item.nameKn else item.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (language == AppLanguage.KANNADA) item.simpleSummaryKn else item.simpleSummaryEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (mode == ExperienceMode.TECHNICAL) {
                                    item.specs.entries.take(2).forEach { (k, v) ->
                                        Text(
                                            text = "$k: $v",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                HonestQuoteBadge(
                                    priceInr = item.priceInr,
                                    discountPriceInr = item.discountPriceInr,
                                    isEstimate = item.isEstimate,
                                    strings = strings
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onEnquireProduct(item) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(strings.enquireNow, style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            onWhatsAppNow("Hello CYBERTECH, I am interested in ${item.name} (${item.model}). Please share details and the latest quotation.")
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = strings.whatsappNow, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 8. Latest Technology Updates Preview
            item {
                SectionHeaderRow(
                    title = strings.sectionUpdatesTitle,
                    actionLabel = "Read All",
                    onAction = { onNavigate(CybertechRoutes.ROUTE_TECH_UPDATES) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    techUpdates.take(2).forEach { update ->
                        Card(
                            onClick = { onNavigate(CybertechRoutes.ROUTE_TECH_UPDATES) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${update.topic} • ${update.publishedDate}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (language == AppLanguage.KANNADA) update.headlineKn else update.headlineEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (language == AppLanguage.KANNADA) update.summaryKn else update.summaryEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 9. Why Choose CYBERTECH + Service Coverage Around Gokak
            item {
                WhyChooseCybertechCard(strings = strings, language = language)
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = CyberEmerald)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.sectionCoverageTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = strings.sectionCoverageSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CybertechReferenceData.gokakServiceAreas.filter { it != "Other Nearby Village" }.forEach { village ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = village,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (language == AppLanguage.KANNADA) contactConfig.addressKn else contactConfig.addressEn,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = onShareApp,
            icon = { Icon(Icons.Default.Share, contentDescription = "Share app") },
            text = { Text("Share App", fontWeight = FontWeight.Bold) },
            containerColor = CyberCobalt,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, bottom = 18.dp)
                .scale(shareScale.value)
                .testTag("home_share_app_button")
        )
        }
    }
}

@Composable
private fun HeroBannerCard(
    strings: LocalizedStrings,
    onCallNow: () -> Unit,
    onWhatsAppNow: () -> Unit,
    onExploreServices: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(CyberCobaltDeep, CyberCobalt, Color(0xFF15427E))
                )
            )
    ) {
        // Subtle geometric circuit pattern on Canvas
        Canvas(modifier = Modifier.matchParentSize()) {
            val lineColor = Color(0xFF00D4FF).copy(alpha = 0.14f)
            drawLine(lineColor, Offset(size.width * 0.65f, 0f), Offset(size.width * 0.85f, size.height * 0.45f), strokeWidth = 2f)
            drawLine(lineColor, Offset(size.width * 0.85f, size.height * 0.45f), Offset(size.width, size.height * 0.45f), strokeWidth = 2f)
            drawCircle(lineColor, radius = 48f, center = Offset(size.width * 0.9f, size.height * 0.22f))
            drawCircle(Color(0xFF00D08A).copy(alpha = 0.14f), radius = 10f, center = Offset(size.width * 0.85f, size.height * 0.45f))
        }

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = CyberCyan.copy(alpha = 0.16f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f))
            ) {
                Text(
                    text = "CYBERTECH – GOKAK",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = strings.tagline,
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = strings.heroSubtext,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFD5E4F7)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCallNow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan,
                        contentColor = CyberCobaltDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("hero_call_now_button")
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.callNow, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Button(
                    onClick = onWhatsAppNow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberEmerald,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("hero_whatsapp_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WHATSAPP", fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            OutlinedButton(
                onClick = onExploreServices,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("hero_explore_services_button")
            ) {
                Text(strings.exploreServices, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun ServiceCentreHighlightCard(
    strings: LocalizedStrings,
    onBookService: () -> Unit
) {
    Card(
        onClick = onBookService,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        border = BorderStroke(1.5.dp, CyberEmerald),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_service_priority_banner")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = CyberEmerald,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = strings.cardServicePriorityBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberEmerald,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.serviceCentreTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = strings.serviceCentreSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = strings.bookServiceNow,
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun HomeActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    badge: String?,
    testTag: String,
    modifier: Modifier = Modifier,
    imageRes: Int,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(\n                painter = painterResource(imageRes),\n                contentDescription = title,\n                contentScale = ContentScale.Crop,\n                modifier = Modifier.fillMaxWidth().height(156.dp).clip(RoundedCornerShape(12.dp))\n            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = accentColor)
                    }
                }
                if (badge != null) {
                    Surface(
                        color = accentColor,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeatureSpotlightCard(
    title: String,
    subtitle: String,
    ctaText: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(gradientColors))
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag(testTag)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(28.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFD5E4F7),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                color = Color.White.copy(alpha = 0.18f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = ctaText,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun WhyChooseCybertechCard(strings: LocalizedStrings, language: AppLanguage) {
    val points = if (language == AppLanguage.KANNADA) {
        listOf(
            "ಪಾರದರ್ಶಕ ತಪಾಸಣೆ — ಗ್ರಾಹಕರ ಅನುಮತಿಯ ನಂತರವೇ ಶುಲ್ಕದ ರಿಪೇರಿ",
            "ಸಂಪೂರ್ಣ ಹೊಂದಾಣಿಕೆ ಪರೀಕ್ಷಿಸಿದ ಕಸ್ಟಮ್ ಪಿಸಿ ಮತ್ತು ಲ್ಯಾಪ್‌ಟಾಪ್ ಸಲಹೆ",
            "ಗೋಕಾಕ ಮತ್ತು ಸುತ್ತಲಿನ ಗ್ರಾಮಗಳಿಗೆ ಭರವಸೆಯ CCTV ಮತ್ತು IT ಸೇವೆ",
            "ಅನಗತ್ಯ ಲಾಗಿನ್ ಇಲ್ಲದೆ ಸರಳ ವಿಚಾರಣೆ ಮತ್ತು ವಾಟ್ಸಾಪ್ ಬೆಂಬಲ"
        )
    } else {
        listOf(
            "Diagnosis first — transparent quotation & customer approval before chargeable repairs",
            "Verified PC hardware compatibility checks — no mismatched parts",
            "Complete local support in Gokak for sales, repairs, CCTV, apps & websites",
            "Zero mandatory customer login — instant enquiry, ticket tracking & WhatsApp help"
        )
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.sectionWhyChooseTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            points.forEach { pt ->
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = CyberEmerald,
                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                    )
                    Text(text = pt, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onAction)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        )
    }
}
