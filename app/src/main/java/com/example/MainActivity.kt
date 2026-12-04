package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.ProductItem
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.ExperienceMode
import com.example.ui.components.CybertechTopHeader
import com.example.ui.components.EnquiryResultDialog
import com.example.ui.components.FloatingContactButtons
import com.example.ui.components.QuickEnquiryDialog
import com.example.ui.navigation.CybertechRoutes
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CctvSolutionsScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.DigitalServicesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LaptopCatalogScreen
import com.example.ui.screens.PcBuilderScreen
import com.example.ui.screens.ProductsScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.TechUpdatesScreen
import com.example.ui.screens.UnifiedSearchScreen
import com.example.ui.theme.CyberCobalt
import com.example.ui.theme.CybertechGokakTheme
import com.example.ui.utils.ContactActions
import com.example.ui.viewmodel.CybertechViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as CybertechApplication
        setContent {
            val viewModel: CybertechViewModel = viewModel(
                factory = CybertechViewModel.provideFactory(app.repository)
            )
            CybertechAppRoot(viewModel = viewModel)
        }
    }
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun CybertechAppRoot(viewModel: CybertechViewModel) {
    val context = LocalContext.current
    var showSplash by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val language by viewModel.language.collectAsStateWithLifecycle()
    val mode by viewModel.experienceMode.collectAsStateWithLifecycle()
    val contactConfig by viewModel.contactConfig.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val techUpdates by viewModel.techUpdates.collectAsStateWithLifecycle()
    val selectedProductCategory by viewModel.selectedProductCategory.collectAsStateWithLifecycle()
    val selectedLaptopCategory by viewModel.selectedLaptopCategory.collectAsStateWithLifecycle()
    val comparedLaptopIds by viewModel.comparedLaptopIds.collectAsStateWithLifecycle()
    val lastSubmission by viewModel.lastSubmission.collectAsStateWithLifecycle()
    val ticketLookupResult by viewModel.ticketLookupResult.collectAsStateWithLifecycle()
    val localTickets by viewModel.localTickets.collectAsStateWithLifecycle()
    val pendingEnquiries by viewModel.pendingEnquiries.collectAsStateWithLifecycle()
    val syncMessage by viewModel.syncMessage.collectAsStateWithLifecycle()
    val adminSession by viewModel.adminSession.collectAsStateWithLifecycle()
    val adminAnalytics by viewModel.adminAnalytics.collectAsStateWithLifecycle()
    val adminStatusMsg by viewModel.adminStatusMsg.collectAsStateWithLifecycle()

    val strings = remember(language) { AppStrings.forLanguage(language) }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: CybertechRoutes.ROUTE_HOME

    var quickEnquireProduct by remember { mutableStateOf<ProductItem?>(null) }

    fun navigateTo(route: String) {
        if (currentRoute == route) return
        if (route in CybertechRoutes.bottomNavRoutes) {
            navController.navigate(route) {
                popUpTo(CybertechRoutes.ROUTE_HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(route) { launchSingleTop = true }
        }
    }

    fun showContactNotConfigured() {
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = strings.contactNotConfiguredMsg,
                actionLabel = "Settings",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                navigateTo(CybertechRoutes.ROUTE_ADMIN)
            }
        }
    }

    val navTabs = listOf(
        BottomNavTab(CybertechRoutes.ROUTE_HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        BottomNavTab(CybertechRoutes.ROUTE_PRODUCTS, strings.navProducts, Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag, "nav_products"),
        BottomNavTab(CybertechRoutes.ROUTE_SERVICES, strings.navServices, Icons.Filled.Build, Icons.Outlined.Build, "nav_services"),
        BottomNavTab(CybertechRoutes.ROUTE_TECH_UPDATES, strings.navTechUpdates, Icons.Filled.Newspaper, Icons.Outlined.Newspaper, "nav_tech_updates"),
        BottomNavTab(CybertechRoutes.ROUTE_CONTACT, strings.navContact, Icons.Filled.Call, Icons.Outlined.Call, "nav_contact")
    )

    val subScreenTitle = when (currentRoute) {
        CybertechRoutes.ROUTE_PC_BUILDER -> strings.sectionPcBuilderTitle
        CybertechRoutes.ROUTE_LAPTOPS -> strings.cardBuyLaptopTitle
        CybertechRoutes.ROUTE_CCTV -> strings.cardCctvTitle
        CybertechRoutes.ROUTE_APP_DEV -> strings.cardMobileAppTitle
        CybertechRoutes.ROUTE_WEB_DEV -> strings.cardWebsiteTitle
        CybertechRoutes.ROUTE_SEARCH -> strings.searchTitle
        CybertechRoutes.ROUTE_ADMIN -> strings.adminPortalTitle
        else -> null
    }

    CybertechGokakTheme(
        isKannada = language == AppLanguage.KANNADA,
        isSimpleMode = mode == ExperienceMode.SIMPLE
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 720.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    Box(modifier = Modifier.statusBarsPadding()) {
                        CybertechTopHeader(
                            strings = strings,
                            language = language,
                            mode = mode,
                            onToggleLanguage = { viewModel.toggleLanguage() },
                            onToggleMode = {
                                viewModel.setExperienceMode(
                                    if (mode == ExperienceMode.SIMPLE) ExperienceMode.TECHNICAL else ExperienceMode.SIMPLE
                                )
                            },
                            onSearchClick = { navigateTo(CybertechRoutes.ROUTE_SEARCH) },
                            onBackClick = if (subScreenTitle != null) {
                                { navController.popBackStack() }
                            } else null,
                            subTitle = subScreenTitle
                        )
                    }
                },
                bottomBar = {
                    if (!useNavigationRail && currentRoute in CybertechRoutes.bottomNavRoutes) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            navTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (currentRoute != CybertechRoutes.ROUTE_ADMIN) {
                        FloatingContactButtons(
                            strings = strings,
                            onCallClick = {
                                ContactActions.launchCall(context, contactConfig, ::showContactNotConfigured)
                            },
                            onWhatsAppClick = {
                                ContactActions.launchWhatsApp(
                                    context,
                                    contactConfig,
                                    "Hello CYBERTECH – GOKAK, I would like assistance.",
                                    ::showContactNotConfigured
                                )
                            }
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail && currentRoute in CybertechRoutes.bottomNavRoutes) {
                        NavigationRail(containerColor = CyberCobalt.copy(alpha = 0.06f)) {
                            navTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = CybertechRoutes.ROUTE_HOME,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(CybertechRoutes.ROUTE_HOME) {
                            HomeScreen(
                                strings = strings,
                                language = language,
                                mode = mode,
                                contactConfig = contactConfig,
                                featuredProducts = products.filter { it.isFeatured }.ifEmpty { products },
                                techUpdates = techUpdates,
                                onCallNow = {
                                    ContactActions.launchCall(context, contactConfig, ::showContactNotConfigured)
                                },
                                onWhatsAppNow = { msg ->
                                    ContactActions.launchWhatsApp(context, contactConfig, msg, ::showContactNotConfigured)
                                },
                                onNavigate = ::navigateTo,
                                onEnquireProduct = { quickEnquireProduct = it },
                                onShareApp = {
                                    ContactActions.shareText(
                                        context,
                                        "CYBERTECH – GOKAK",
                                        "Explore CYBERTECH – GOKAK: Computers, laptops, PC building, CCTV, repairs, websites and mobile apps. Visit https://cybertech-gokak.pages.dev"
                                    )
                                }
                            )
                        }

                        composable(CybertechRoutes.ROUTE_PRODUCTS) {
                            ProductsScreen(
                                strings = strings,
                                language = language,
                                mode = mode,
                                products = products,
                                selectedCategory = selectedProductCategory,
                                onSelectCategory = viewModel::selectProductCategory,
                                onNavigate = ::navigateTo,
                                onEnquireProduct = { quickEnquireProduct = it },
                                onWhatsAppProduct = { item ->
                                    ContactActions.launchWhatsApp(
                                        context,
                                        contactConfig,
                                        "Hello CYBERTECH, I am interested in ${item.name} (${item.model}). Please share details and the latest quotation.",
                                        ::showContactNotConfigured
                                    )
                                }
                            )
                        }

                        composable(CybertechRoutes.ROUTE_SERVICES) {
                            ServicesScreen(
                                strings = strings,
                                language = language,
                                localTickets = localTickets,
                                lookupResult = ticketLookupResult,
                                onSubmitServiceBooking = { deviceType, problemTitle, description, brandModel, urgency, preference, name, phone, village, landmark, contactTime, attachmentUri ->
                                    val details = mapOf(
                                        "Description" to description,
                                        "Landmark" to landmark,
                                        "PreferredTime" to contactTime,
                                        "Attachment" to (attachmentUri ?: "None")
                                    )
                                    val waSummary = "Hello CYBERTECH, I booked a service request:\n" +
                                        "• Device: $deviceType ($brandModel)\n" +
                                        "• Problem: $problemTitle\n" +
                                        "• Issue: $description\n" +
                                        "• Urgency: $urgency | $preference\n" +
                                        "• Location: $village"
                                    viewModel.submitEnquiry(
                                        enquiryType = "SERVICE_TICKET",
                                        customerName = name,
                                        mobileNumber = phone,
                                        village = village,
                                        title = "$deviceType - $problemTitle",
                                        detailsMap = details,
                                        whatsappSummary = waSummary,
                                        isServiceTicket = true,
                                        deviceType = deviceType,
                                        problemTitle = problemTitle,
                                        brandModel = brandModel,
                                        urgency = urgency,
                                        servicePreference = preference
                                    )
                                },
                                onLookupTicket = viewModel::lookupTicket,
                                onApproveQuotation = viewModel::approveTicketQuotation,
                                onNavigate = ::navigateTo,
                                onWhatsAppService = { msg ->
                                    ContactActions.launchWhatsApp(context, contactConfig, msg, ::showContactNotConfigured)
                                }
                            )
                        }

                        composable(CybertechRoutes.ROUTE_TECH_UPDATES) {
                            TechUpdatesScreen(
                                strings = strings,
                                language = language,
                                mode = mode,
                                updates = techUpdates,
                                onSyncUpdates = viewModel::syncNow,
                                onNavigateRoute = ::navigateTo
                            )
                        }

                        composable(CybertechRoutes.ROUTE_CONTACT) {
                            ContactScreen(
                                strings = strings,
                                language = language,
                                contactConfig = contactConfig,
                                pendingEnquiries = pendingEnquiries,
                                syncMessage = syncMessage,
                                onCallNow = {
                                    ContactActions.launchCall(context, contactConfig, ::showContactNotConfigured)
                                },
                                onWhatsAppNow = { msg ->
                                    ContactActions.launchWhatsApp(context, contactConfig, msg, ::showContactNotConfigured)
                                },
                                onShareApp = {
                                    ContactActions.shareText(
                                        context,
                                        "CYBERTECH – GOKAK",
                                        "CYBERTECH – GOKAK: Your Complete Technology Partner for Computers, Laptops, Repairs, CCTV, Websites & Mobile Apps in Gokak."
                                    )
                                },
                                onSyncNow = viewModel::syncNow,
                                onOpenAdmin = { navigateTo(CybertechRoutes.ROUTE_ADMIN) }
                            )
                        }

                        composable(CybertechRoutes.ROUTE_PC_BUILDER) {
                            PcBuilderScreen(
                                strings = strings,
                                language = language,
                                mode = mode,
                                onBack = { navController.popBackStack() },
                                onSubmitPcBuild = { name, phone, village, _, summary, details ->
                                    viewModel.submitEnquiry(
                                        enquiryType = "PC_BUILD",
                                        customerName = name,
                                        mobileNumber = phone,
                                        village = village,
                                        title = "Custom PC Build (${details["Tier"]})",
                                        detailsMap = details,
                                        whatsappSummary = summary
                                    )
                                },
                                onWhatsAppBuild = { msg ->
                                    ContactActions.launchWhatsApp(context, contactConfig, msg, ::showContactNotConfigured)
                                }
                            )
                        }

                        composable(CybertechRoutes.ROUTE_LAPTOPS) {
                            LaptopCatalogScreen(
                                strings = strings,
                                language = language,
                                mode = mode,
                                selectedCategory = selectedLaptopCategory,
                                comparedIds = comparedLaptopIds,
                                onSelectCategory = viewModel::selectLaptopCategory,
                                onToggleCompare = viewModel::toggleLaptopCompare,
                                onBack = { navController.popBackStack() },
                                onSubmitLaptopEnquiry = { laptop, name, phone, village, notes ->
                                    val summary = "Hello CYBERTECH, I am enquiring about ${laptop.model} (${laptop.brand}). Notes: $notes"
                                    viewModel.submitEnquiry(
                                        enquiryType = "LAPTOP",
                                        customerName = name,
                                        mobileNumber = phone,
                                        village = village,
                                        title = laptop.model,
                                        detailsMap = mapOf(
                                            "Brand" to laptop.brand,
                                            "Category" to laptop.category.labelEn,
                                            "Processor" to laptop.processor,
                                            "RAM_SSD" to "${laptop.ram} / ${laptop.ssd}",
                                            "Notes" to notes
                                        ),
                                        whatsappSummary = summary
                                    )
                                },
                                onWhatsAppLaptop = { msg ->
                                    ContactActions.launchWhatsApp(context, contactConfig, msg, ::showContactNotConfigured)
                                }
                            )
                        }

                        composable(CybertechRoutes.ROUTE_CCTV) {
                            CctvSolutionsScreen(
                                strings = strings,
                                language = language,
                                mode = mode,
                                onBack = { navController.popBackStack() },
                                onSubmitCctvEnquiry = { name, phone, village, summary, details ->
                                    viewModel.submitEnquiry(
                                        enquiryType = "CCTV",
                                        customerName = name,
                                        mobileNumber = phone,
                                        village = village,
                                        title = "CCTV Enquiry (${details["Cameras"]})",
                                        detailsMap = details,
                                        whatsappSummary = summary
                                    )
                                },
                                onWhatsAppCctv = { msg ->
                                    ContactActions.launchWhatsApp(context, contactConfig, msg, ::showContactNotConfigured)
                                }
                            )
                        }

                        composable(CybertechRoutes.ROUTE_APP_DEV) {
                            DigitalServicesScreen(
                                isMobileAppMode = true,
                                strings = strings,
                                onBack = { navController.popBackStack() },
                                onSubmitDigitalLead = { type, name, phone, village, title, details, wa ->
                                    viewModel.submitEnquiry(
                                        enquiryType = type,
                                        customerName = name,
                                        mobileNumber = phone,
                                        village = village,
                                        title = title,
                                        detailsMap = details,
                                        whatsappSummary = wa
                                    )
                                },
                                onWhatsAppLead = { msg ->
                                    ContactActions.launchWhatsApp(context, contactConfig, msg, ::showContactNotConfigured)
                                }
                            )
                        }

                        composable(CybertechRoutes.ROUTE_WEB_DEV) {
                            DigitalServicesScreen(
                                isMobileAppMode = false,
                                strings = strings,
                                onBack = { navController.popBackStack() },
                                onSubmitDigitalLead = { type, name, phone, village, title, details, wa ->
                                    viewModel.submitEnquiry(
                                        enquiryType = type,
                                        customerName = name,
                                        mobileNumber = phone,
                                        village = village,
                                        title = title,
                                        detailsMap = details,
                                        whatsappSummary = wa
                                    )
                                },
                                onWhatsAppLead = { msg ->
                                    ContactActions.launchWhatsApp(context, contactConfig, msg, ::showContactNotConfigured)
                                }
                            )
                        }

                        composable(CybertechRoutes.ROUTE_SEARCH) {
                            UnifiedSearchScreen(
                                strings = strings,
                                language = language,
                                products = products,
                                techUpdates = techUpdates,
                                onBack = { navController.popBackStack() },
                                onNavigateRoute = ::navigateTo
                            )
                        }

                        composable(CybertechRoutes.ROUTE_ADMIN) {
                            AdminScreen(
                                strings = strings,
                                contactConfig = contactConfig,
                                analytics = adminAnalytics,
                                adminSession = adminSession,
                                adminStatusMsg = adminStatusMsg,
                                tickets = localTickets,
                                enquiries = pendingEnquiries,
                                onBack = { navController.popBackStack() },
                                onAdminLogin = viewModel::adminLogin,
                                onAdminLogout = viewModel::adminLogout,
                                onSaveSettings = viewModel::saveContactConfig,
                                onUpdateTicket = viewModel::adminUpdateTicket,
                                onAddProduct = viewModel::adminAddOrUpdateProduct
                            )
                        }
                    }
                }
            }

            // Product quick enquiry dialog
            quickEnquireProduct?.let { prod ->
                QuickEnquiryDialog(
                    title = prod.name,
                    subtitle = "${prod.brand} • ${prod.model}",
                    strings = strings,
                    onDismiss = { quickEnquireProduct = null },
                    onSubmit = { name, phone, village, notes ->
                        val wa = "Hello CYBERTECH, I am interested in ${prod.name} (${prod.model}). Please share details and latest quotation. Notes: $notes"
                        viewModel.submitEnquiry(
                            enquiryType = "PRODUCT",
                            customerName = name,
                            mobileNumber = phone,
                            village = village,
                            title = prod.name,
                            detailsMap = mapOf("ProductId" to prod.id, "Model" to prod.model, "Notes" to notes),
                            whatsappSummary = wa
                        )
                        quickEnquireProduct = null
                    }
                )
            }

            // Enquiry Confirmation / Honest Offline Dialog
            lastSubmission?.let { res ->
                EnquiryResultDialog(
                    result = res,
                    strings = strings,
                    onDismiss = viewModel::clearLastSubmission,
                    onRetrySync = {
                        viewModel.syncNow()
                        viewModel.clearLastSubmission()
                    },
                    onWhatsAppFollowUp = { msg ->
                        ContactActions.launchWhatsApp(context, contactConfig, msg, ::showContactNotConfigured)
                    }
                )
            }

            if (showSplash) {
                CybertechSplashOverlay(onFinished = { showSplash = false })
            }
        }
    }
}
