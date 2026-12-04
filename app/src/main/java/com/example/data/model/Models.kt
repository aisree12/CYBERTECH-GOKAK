package com.example.data.model

import com.example.localization.AppLanguage

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val canRetry: Boolean = true) : UiState<Nothing>
}

enum class ProductCategory(
    val id: String,
    val labelEn: String,
    val labelKn: String
) {
    ALL("all", "All", "ಎಲ್ಲಾ"),
    DESKTOP("desktop", "Desktop PCs", "ಡೆಸ್ಕ್‌ಟಾಪ್"),
    LAPTOP("laptop", "Laptops", "ಲ್ಯಾಪ್‌ಟಾಪ್"),
    COMPONENTS("components", "Components", "ಭಾಗಗಳು"),
    MONITORS("monitors", "Monitors", "ಮಾನಿಟರ್"),
    PERIPHERALS("peripherals", "Keyboards & Mice", "ಕೀಬೋರ್ಡ್ ಮತ್ತು ಮೌಸ್"),
    PRINTERS("printers", "Printers", "ಪ್ರಿಂಟರ್"),
    STORAGE("storage", "Storage & SSD", "ಸ್ಟೋರೇಜ್ ಮತ್ತು SSD"),
    RAM("ram", "RAM Upgrades", "RAM ಅಪ್‌ಗ್ರೇಡ್"),
    GPU("gpu", "Graphics Cards", "ಗ್ರಾಫಿಕ್ಸ್ ಕಾರ್ಡ್"),
    NETWORKING("networking", "Networking & Wi-Fi", "ನೆಟ್‌ವರ್ಕಿಂಗ್"),
    CCTV("cctv", "CCTV Equipment", "CCTV ಉಪಕರಣಗಳು"),
    ACCESSORIES("accessories", "Accessories", "ಆಕ್ಸೆಸರೀಸ್");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.KANNADA) labelKn else labelEn
}

data class ProductItem(
    val id: String,
    val name: String,
    val nameKn: String,
    val brand: String,
    val model: String,
    val category: ProductCategory,
    val simpleSummaryEn: String,
    val simpleSummaryKn: String,
    val specs: Map<String, String>,
    val priceInr: Int? = null,
    val discountPriceInr: Int? = null,
    val isEstimate: Boolean = true,
    val availabilityStatus: String = "Confirm with CYBERTECH",
    val warrantyInfo: String = "Manufacturer warranty confirmed on quotation",
    val isFeatured: Boolean = false
)

enum class LaptopUsageCategory(
    val id: String,
    val labelEn: String,
    val labelKn: String
) {
    STUDENT("student", "Student & Study", "ವಿದ್ಯಾರ್ಥಿ ಮತ್ತು ಅಧ್ಯಯನ"),
    HOME("home", "Home Use", "ಮನೆ ಬಳಕೆ"),
    OFFICE("office", "Office & Billing", "ಆಫೀಸ್ ಮತ್ತು ಬಿಲ್ಲಿಂಗ್"),
    BUSINESS("business", "Business Pro", "ವ್ಯಾಪಾರ ಪ್ರೊ"),
    PROGRAMMING("programming", "Programming", "ಪ್ರೋಗ್ರಾಮಿಂಗ್"),
    DESIGN("design", "Graphic Design", "ಗ್ರಾಫಿಕ್ ಡಿಸೈನ್"),
    GAMING("gaming", "Gaming", "ಗೇಮಿಂಗ್"),
    WORKSTATION("workstation", "Workstation", "ವರ್ಕ್‌ಸ್ಟೇಷನ್");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.KANNADA) labelKn else labelEn
}

data class LaptopItem(
    val id: String,
    val brand: String,
    val model: String,
    val category: LaptopUsageCategory,
    val processor: String,
    val generation: String,
    val ram: String,
    val ssd: String,
    val display: String,
    val graphics: String,
    val os: String,
    val battery: String,
    val priceInr: Int? = null,
    val isEstimate: Boolean = true,
    val availability: String = "Check store availability",
    val warranty: String = "Official brand warranty details on quote",
    val simpleTipEn: String,
    val simpleTipKn: String
)

enum class CctvCategory(val id: String, val labelEn: String, val labelKn: String) {
    INDOOR("indoor", "Indoor", "ಒಳಾಂಗಣ"),
    OUTDOOR("outdoor", "Outdoor", "ಹೊರಾಂಗಣ"),
    DOME("dome", "Dome", "ಡೋಮ್"),
    BULLET("bullet", "Bullet", "ಬುಲೆಟ್"),
    PTZ("ptz", "PTZ 360°", "PTZ 360°"),
    WIFI("wifi", "Wi-Fi Smart", "ವೈ-ಫೈ ಸ್ಮಾರ್ಟ್"),
    IP("ip", "IP Network", "IP ನೆಟ್‌ವರ್ಕ್"),
    HD_ANALOG("hd_analog", "HD Analog", "HD ಅನಲಾಗ್"),
    NIGHT_VISION("night_vision", "Color Night Vision", "ನೈಟ್ ವಿಷನ್"),
    SMART("smart", "Smart AI Alert", "ಸ್ಮಾರ್ಟ್ ಅಲರ್ಟ್");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.KANNADA) labelKn else labelEn
}

data class CctvPackageItem(
    val id: String,
    val titleEn: String,
    val titleKn: String,
    val cameraCountLabel: String,
    val category: CctvCategory,
    val resolution: String,
    val audioSupport: String,
    val motionDetection: String,
    val nightVision: String,
    val storageSupport: String,
    val mobileViewing: String,
    val suitability: String,
    val installationNotes: String,
    val priceInr: Int? = null,
    val warranty: String = "Manufacturer & installation warranty confirmed on site survey"
)

data class ServiceCategoryItem(
    val id: String,
    val deviceType: String,
    val titleEn: String,
    val titleKn: String,
    val simpleDescEn: String,
    val simpleDescKn: String,
    val isHighDemand: Boolean = false
)

enum class TicketStatus(
    val code: Int,
    val labelEn: String,
    val labelKn: String
) {
    NEW_ENQUIRY(1, "New Enquiry", "ಹೊಸ ವಿಚಾರಣೆ"),
    DEVICE_RECEIVED(2, "Device Received / Requested", "ಸಾಧನ ಸ್ವೀಕರಿಸಲಾಗಿದೆ"),
    DIAGNOSIS_IN_PROGRESS(3, "Diagnosis in Progress", "ತಪಾಸಣೆ ನಡೆಯುತ್ತಿದೆ"),
    QUOTATION_PENDING(4, "Quotation Pending", "ದರ ಪಟ್ಟಿ ಸಿದ್ಧವಾಗುತ್ತಿದೆ"),
    AWAITING_APPROVAL(5, "Awaiting Customer Approval", "ಗ್ರಾಹಕರ ಅನುಮತಿಗಾಗಿ ಕಾಯುತ್ತಿದೆ"),
    REPAIR_IN_PROGRESS(6, "Repair in Progress", "ರಿಪೇರಿ ನಡೆಯುತ್ತಿದೆ"),
    TESTING(7, "Testing & QC", "ಪರೀಕ್ಷೆ ನಡೆಯುತ್ತಿದೆ"),
    COMPLETED(8, "Completed", "ಪೂರ್ಣಗೊಂಡಿದೆ"),
    DELIVERED_CLOSED(9, "Delivered / Closed", "ವಿತರಿಸಲಾಗಿದೆ / ಮುಕ್ತಾಯ");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.KANNADA) labelKn else labelEn

    companion object {
        fun fromCode(code: Int): TicketStatus = entries.firstOrNull { it.code == code } ?: NEW_ENQUIRY
    }
}

data class ServiceTicketRecord(
    val referenceId: String,
    val verificationCode: String,
    val customerName: String,
    val mobileMasked: String,
    val deviceType: String,
    val problemTitle: String,
    val brandModel: String,
    val urgency: String,
    val servicePreference: String,
    val village: String,
    val status: TicketStatus,
    val diagnosisNotes: String = "",
    val quotationAmountInr: Int? = null,
    val customerApproved: Boolean = false,
    val approvalTimestamp: String? = null,
    val completedWorkNotes: String = "",
    val warrantyNotes: String = "",
    val createdAt: String,
    val updatedAt: String,
    val syncedToServer: Boolean
)

data class EnquirySubmissionResult(
    val referenceId: String,
    val verificationCode: String?,
    val syncedToServer: Boolean,
    val serverMessage: String,
    val whatsappSummary: String
)

data class TechUpdateItem(
    val id: String,
    val topic: String,
    val headlineEn: String,
    val headlineKn: String,
    val summaryEn: String,
    val summaryKn: String,
    val technicalDetailEn: String,
    val publishedDate: String,
    val sourceName: String,
    val indiaAvailability: String,
    val linkedActionRoute: String
)

data class BusinessContactConfig(
    val businessName: String = "CYBERTECH – GOKAK",
    val phoneNumber: String = "+919342149369",
    val whatsappNumber: String = "+919342149369",
    val email: String = "",
    val addressEn: String = "Gokak, Belagavi District, Karnataka - 591307",
    val addressKn: String = "ಗೋಕಾಕ, ಬೆಳಗಾವಿ ಜಿಲ್ಲೆ, ಕರ್ನಾಟಕ - 591307",
    val workingHours: String = "Mon–Sat: 9:30 AM – 8:30 PM",
    val apiBaseUrl: String = "https://cybertech-gokak-api.ezygames123.workers.dev"
)

data class PromotionBanner(
    val id: String,
    val titleEn: String,
    val titleKn: String,
    val subtitleEn: String,
    val subtitleKn: String,
    val badge: String,
    val actionRoute: String
)

data class AdminDashboardSummary(
    val newEnquiries: Int,
    val pendingQuotations: Int,
    val openServiceTickets: Int,
    val jobsInProgress: Int,
    val completedJobs: Int,
    val productEnquiries: Int,
    val digitalDevLeads: Int
)
