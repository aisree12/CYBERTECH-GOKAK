package com.example.data.repository

import android.content.Context
import com.example.data.local.CachedProductEntity
import com.example.data.local.CachedTechUpdateEntity
import com.example.data.local.CybertechDao
import com.example.data.local.LocalServiceTicketEntity
import com.example.data.local.PendingEnquiryEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.AdminDashboardSummary
import com.example.data.model.BusinessContactConfig
import com.example.data.model.EnquirySubmissionResult
import com.example.data.model.ProductCategory
import com.example.data.model.ProductItem
import com.example.data.model.ServiceTicketRecord
import com.example.data.model.TechUpdateItem
import com.example.data.model.TicketStatus
import com.example.data.remote.AdminLoginRequestDto
import com.example.data.remote.AdminUpdateTicketRequestDto
import com.example.data.remote.CreateEnquiryRequestDto
import com.example.data.remote.CybertechApiService
import com.example.data.remote.RemoteProductDto
import com.example.data.remote.RemoteSettingsDto
import com.example.localization.AppLanguage
import com.example.localization.ExperienceMode
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class CybertechRepository(
    private val context: Context,
    private val dao: CybertechDao,
    private val prefs: UserPreferencesRepository
) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val mapAdapter = moshi.adapter<Map<String, String>>(
        Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
    )

    val languageFlow: Flow<AppLanguage> = prefs.languageFlow
    val modeFlow: Flow<ExperienceMode> = prefs.modeFlow
    val contactConfigFlow: Flow<BusinessContactConfig> = prefs.contactConfigFlow
    val adminSessionFlow: Flow<Pair<String?, String?>> = prefs.adminSessionFlow

    val productsFlow: Flow<List<ProductItem>> = dao.observeProducts().map { entities ->
        if (entities.isEmpty()) {
            CybertechReferenceData.referenceProducts
        } else {
            entities.map { entity ->
                val specsMap = runCatching { mapAdapter.fromJson(entity.specsJson) }.getOrNull().orEmpty()
                ProductItem(
                    id = entity.id,
                    name = entity.name,
                    nameKn = entity.nameKn,
                    brand = entity.brand,
                    model = entity.model,
                    category = ProductCategory.entries.firstOrNull { it.id == entity.categoryId }
                        ?: ProductCategory.ACCESSORIES,
                    simpleSummaryEn = entity.simpleSummaryEn,
                    simpleSummaryKn = entity.simpleSummaryKn,
                    specs = specsMap,
                    priceInr = entity.priceInr,
                    discountPriceInr = entity.discountPriceInr,
                    isEstimate = entity.isEstimate,
                    availabilityStatus = entity.availabilityStatus,
                    warrantyInfo = entity.warrantyInfo,
                    isFeatured = entity.isFeatured
                )
            }
        }
    }

    val techUpdatesFlow: Flow<List<TechUpdateItem>> = dao.observeTechUpdates().map { entities ->
        if (entities.isEmpty()) {
            CybertechReferenceData.referenceTechUpdates
        } else {
            entities.map {
                TechUpdateItem(
                    id = it.id,
                    topic = it.topic,
                    headlineEn = it.headlineEn,
                    headlineKn = it.headlineKn,
                    summaryEn = it.summaryEn,
                    summaryKn = it.summaryKn,
                    technicalDetailEn = it.technicalDetailEn,
                    publishedDate = it.publishedDate,
                    sourceName = it.sourceName,
                    indiaAvailability = it.indiaAvailability,
                    linkedActionRoute = it.linkedActionRoute
                )
            }
        }
    }

    val localTicketsFlow: Flow<List<ServiceTicketRecord>> = dao.observeServiceTickets().map { list ->
        list.map { it.toDomain() }
    }

    val pendingEnquiriesFlow: Flow<List<PendingEnquiryEntity>> = dao.observePendingEnquiries()

    suspend fun ensureSeededCache() {
        val currentProducts = dao.observeProducts().first()
        if (currentProducts.isEmpty()) {
            dao.upsertProducts(
                CybertechReferenceData.referenceProducts.map { item ->
                    CachedProductEntity(
                        id = item.id,
                        name = item.name,
                        nameKn = item.nameKn,
                        brand = item.brand,
                        model = item.model,
                        categoryId = item.category.id,
                        simpleSummaryEn = item.simpleSummaryEn,
                        simpleSummaryKn = item.simpleSummaryKn,
                        specsJson = mapAdapter.toJson(item.specs),
                        priceInr = item.priceInr,
                        discountPriceInr = item.discountPriceInr,
                        isEstimate = item.isEstimate,
                        availabilityStatus = item.availabilityStatus,
                        warrantyInfo = item.warrantyInfo,
                        isFeatured = item.isFeatured
                    )
                }
            )
        }
        val currentUpdates = dao.observeTechUpdates().first()
        if (currentUpdates.isEmpty()) {
            dao.upsertTechUpdates(
                CybertechReferenceData.referenceTechUpdates.map {
                    CachedTechUpdateEntity(
                        id = it.id,
                        topic = it.topic,
                        headlineEn = it.headlineEn,
                        headlineKn = it.headlineKn,
                        summaryEn = it.summaryEn,
                        summaryKn = it.summaryKn,
                        technicalDetailEn = it.technicalDetailEn,
                        publishedDate = it.publishedDate,
                        sourceName = it.sourceName,
                        indiaAvailability = it.indiaAvailability,
                        linkedActionRoute = it.linkedActionRoute
                    )
                }
            )
        }
    }

    suspend fun setLanguage(language: AppLanguage) = prefs.setLanguage(language)
    suspend fun setMode(mode: ExperienceMode) = prefs.setMode(mode)
    suspend fun saveContactConfig(config: BusinessContactConfig) = prefs.updateContactConfig(config)

    private fun buildApiService(baseUrl: String): CybertechApiService? {
        val clean = baseUrl.trim()
        if (!clean.startsWith("http://") && !clean.startsWith("https://")) return null
        val normalized = if (clean.endsWith("/")) clean else "$clean/"
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
        return runCatching {
            Retrofit.Builder()
                .baseUrl(normalized)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(CybertechApiService::class.java)
        }.getOrNull()
    }

    suspend fun syncFromBackend(): Result<String> {
        val config = contactConfigFlow.first()
        val api = buildApiService(config.apiBaseUrl)
            ?: return Result.failure(IllegalStateException("Cloudflare API URL not configured yet."))
        return runCatching {
            val response = api.getBootstrap()
            if (!response.isSuccessful || response.body() == null) {
                error("Backend returned HTTP ${response.code()}")
            }
            val body = response.body()!!
            body.settings?.let { remote ->
                prefs.updateContactConfig(
                    config.copy(
                        businessName = remote.businessName ?: config.businessName,
                        phoneNumber = remote.phoneNumber ?: config.phoneNumber,
                        whatsappNumber = remote.whatsappNumber ?: config.whatsappNumber,
                        email = remote.email ?: config.email,
                        addressEn = remote.addressEn ?: config.addressEn,
                        addressKn = remote.addressKn ?: config.addressKn,
                        workingHours = remote.workingHours ?: config.workingHours
                    )
                )
            }
            if (body.products.isNotEmpty()) {
                dao.upsertProducts(
                    body.products.map { p ->
                        CachedProductEntity(
                            id = p.id,
                            name = p.name,
                            nameKn = p.nameKn ?: p.name,
                            brand = p.brand,
                            model = p.model,
                            categoryId = p.categoryId,
                            simpleSummaryEn = p.simpleSummaryEn,
                            simpleSummaryKn = p.simpleSummaryKn ?: p.simpleSummaryEn,
                            specsJson = mapAdapter.toJson(p.specs),
                            priceInr = p.priceInr,
                            discountPriceInr = p.discountPriceInr,
                            isEstimate = p.isEstimate,
                            availabilityStatus = p.availabilityStatus,
                            warrantyInfo = p.warrantyInfo,
                            isFeatured = p.isFeatured
                        )
                    }
                )
            }
            if (body.techUpdates.isNotEmpty()) {
                dao.upsertTechUpdates(
                    body.techUpdates.map { u ->
                        CachedTechUpdateEntity(
                            id = u.id,
                            topic = u.topic,
                            headlineEn = u.headlineEn,
                            headlineKn = u.headlineKn ?: u.headlineEn,
                            summaryEn = u.summaryEn,
                            summaryKn = u.summaryKn ?: u.summaryEn,
                            technicalDetailEn = u.technicalDetailEn,
                            publishedDate = u.publishedDate,
                            sourceName = u.sourceName,
                            indiaAvailability = u.indiaAvailability,
                            linkedActionRoute = u.linkedActionRoute
                        )
                    }
                )
            }
            "Synced ${body.products.size} products and ${body.techUpdates.size} updates."
        }
    }

    suspend fun submitEnquiry(
        enquiryType: String,
        customerName: String,
        mobileNumber: String,
        village: String,
        title: String,
        detailsMap: Map<String, String>,
        whatsappSummary: String,
        isServiceTicket: Boolean = false,
        deviceType: String? = null,
        problemTitle: String? = null,
        brandModel: String? = null,
        urgency: String? = null,
        servicePreference: String? = null
    ): EnquirySubmissionResult {
        val nowIso = isoNow()
        val detailsJson = mapAdapter.toJson(detailsMap)
        val config = contactConfigFlow.first()
        val api = buildApiService(config.apiBaseUrl)

        val localRefPrefix = if (isServiceTicket) "CTG-SRV-2026" else "CTG-ENQ-2026"
        val fallbackRef = "$localRefPrefix-${Random.nextInt(10000, 99999)}"
        val fallbackPin = Random.nextInt(100000, 999999).toString()

        if (api != null) {
            val remoteResult = runCatching {
                api.submitEnquiry(
                    CreateEnquiryRequestDto(
                        enquiryType = enquiryType,
                        customerName = customerName,
                        mobileNumber = mobileNumber,
                        village = village,
                        title = title,
                        detailsJson = detailsJson,
                        deviceType = deviceType,
                        problemTitle = problemTitle,
                        brandModel = brandModel,
                        urgency = urgency,
                        servicePreference = servicePreference
                    )
                )
            }.getOrNull()

            if (remoteResult != null && remoteResult.isSuccessful && remoteResult.body()?.ok == true) {
                val resp = remoteResult.body()!!
                val pin = resp.verificationCode ?: fallbackPin
                dao.upsertEnquiry(
                    PendingEnquiryEntity(
                        referenceId = resp.referenceId,
                        verificationCode = pin,
                        enquiryType = enquiryType,
                        customerName = customerName,
                        mobileNumber = mobileNumber,
                        village = village,
                        title = title,
                        payloadJson = detailsJson,
                        whatsappSummary = whatsappSummary,
                        syncedToServer = true,
                        createdAtIso = nowIso
                    )
                )
                if (isServiceTicket) {
                    dao.upsertServiceTicket(
                        LocalServiceTicketEntity(
                            referenceId = resp.referenceId,
                            verificationCode = pin,
                            customerName = customerName,
                            mobileLast4 = mobileNumber.takeLast(4),
                            deviceType = deviceType ?: "Device",
                            problemTitle = problemTitle ?: title,
                            brandModel = brandModel.orEmpty(),
                            urgency = urgency ?: "Normal",
                            servicePreference = servicePreference ?: "Visit CYBERTECH",
                            village = village,
                            statusCode = TicketStatus.NEW_ENQUIRY.code,
                            diagnosisNotes = "",
                            quotationAmountInr = null,
                            customerApproved = false,
                            approvalTimestamp = null,
                            completedWorkNotes = "",
                            warrantyNotes = "",
                            createdAt = nowIso,
                            updatedAt = nowIso,
                            syncedToServer = true
                        )
                    )
                }
                return EnquirySubmissionResult(
                    referenceId = resp.referenceId,
                    verificationCode = pin,
                    syncedToServer = true,
                    serverMessage = resp.message ?: "Saved securely on CYBERTECH server.",
                    whatsappSummary = "$whatsappSummary\nRef ID: ${resp.referenceId}"
                )
            }
        }

        // Honest offline / unconfigured handling: explicitly mark syncedToServer = false
        dao.upsertEnquiry(
            PendingEnquiryEntity(
                referenceId = fallbackRef,
                verificationCode = fallbackPin,
                enquiryType = enquiryType,
                customerName = customerName,
                mobileNumber = mobileNumber,
                village = village,
                title = title,
                payloadJson = detailsJson,
                whatsappSummary = whatsappSummary,
                syncedToServer = false,
                createdAtIso = nowIso
            )
        )
        if (isServiceTicket) {
            dao.upsertServiceTicket(
                LocalServiceTicketEntity(
                    referenceId = fallbackRef,
                    verificationCode = fallbackPin,
                    customerName = customerName,
                    mobileLast4 = mobileNumber.takeLast(4),
                    deviceType = deviceType ?: "Device",
                    problemTitle = problemTitle ?: title,
                    brandModel = brandModel.orEmpty(),
                    urgency = urgency ?: "Normal",
                    servicePreference = servicePreference ?: "Visit CYBERTECH",
                    village = village,
                    statusCode = TicketStatus.NEW_ENQUIRY.code,
                    diagnosisNotes = "Pending server sync — saved locally on device.",
                    quotationAmountInr = null,
                    customerApproved = false,
                    approvalTimestamp = null,
                    completedWorkNotes = "",
                    warrantyNotes = "",
                    createdAt = nowIso,
                    updatedAt = nowIso,
                    syncedToServer = false
                )
            )
        }
        return EnquirySubmissionResult(
            referenceId = fallbackRef,
            verificationCode = fallbackPin,
            syncedToServer = false,
            serverMessage = "Backend unavailable or not yet configured. Saved locally for retry or WhatsApp.",
            whatsappSummary = "$whatsappSummary\nDraft Ref: $fallbackRef"
        )
    }

    suspend fun retryPendingEnquiries(): Int {
        val config = contactConfigFlow.first()
        val api = buildApiService(config.apiBaseUrl) ?: return 0
        val pending = dao.getUnsyncedEnquiries()
        var syncedCount = 0
        for (item in pending) {
            val res = runCatching {
                api.submitEnquiry(
                    CreateEnquiryRequestDto(
                        enquiryType = item.enquiryType,
                        customerName = item.customerName,
                        mobileNumber = item.mobileNumber,
                        village = item.village,
                        title = item.title,
                        detailsJson = item.payloadJson
                    )
                )
            }.getOrNull()
            if (res != null && res.isSuccessful && res.body()?.ok == true) {
                dao.markEnquirySynced(item.referenceId)
                syncedCount++
            }
        }
        return syncedCount
    }

    suspend fun lookupServiceTicket(referenceId: String, verificationCode: String): Result<ServiceTicketRecord> {
        val cleanRef = referenceId.trim()
        val cleanCode = verificationCode.trim()
        if (cleanRef.isBlank() || cleanCode.length < 4) {
            return Result.failure(IllegalArgumentException("Enter valid Ticket ID and verification PIN / last 4 mobile digits."))
        }
        val config = contactConfigFlow.first()
        val api = buildApiService(config.apiBaseUrl)
        if (api != null) {
            val remote = runCatching { api.lookupTicket(cleanRef, cleanCode) }.getOrNull()
            if (remote != null && remote.isSuccessful && remote.body() != null) {
                val dto = remote.body()!!
                val record = ServiceTicketRecord(
                    referenceId = dto.referenceId,
                    verificationCode = cleanCode,
                    customerName = dto.customerName,
                    mobileMasked = "••••$cleanCode",
                    deviceType = dto.deviceType,
                    problemTitle = dto.problemTitle,
                    brandModel = dto.brandModel,
                    urgency = dto.urgency,
                    servicePreference = dto.servicePreference,
                    village = dto.village,
                    status = TicketStatus.fromCode(dto.statusCode),
                    diagnosisNotes = dto.diagnosisNotes,
                    quotationAmountInr = dto.quotationAmountInr,
                    customerApproved = dto.customerApproved,
                    approvalTimestamp = dto.approvalTimestamp,
                    completedWorkNotes = dto.completedWorkNotes,
                    warrantyNotes = dto.warrantyNotes,
                    createdAt = dto.createdAt,
                    updatedAt = dto.updatedAt,
                    syncedToServer = true
                )
                return Result.success(record)
            }
        }
        val local = dao.lookupTicket(cleanRef, cleanCode)
        return if (local != null) {
            Result.success(local.toDomain())
        } else {
            Result.failure(IllegalStateException("Ticket not found or verification code did not match."))
        }
    }

    suspend fun approveTicketQuotation(referenceId: String, verificationCode: String): Result<ServiceTicketRecord> {
        val config = contactConfigFlow.first()
        val api = buildApiService(config.apiBaseUrl)
        val now = isoNow()
        if (api != null) {
            val res = runCatching {
                api.approveTicketQuotation(
                    com.example.data.remote.TicketApprovalRequestDto(
                        referenceId = referenceId,
                        verificationCode = verificationCode,
                        approved = true
                    )
                )
            }.getOrNull()
            if (res != null && res.isSuccessful && res.body() != null) {
                val dto = res.body()!!
                return Result.success(
                    ServiceTicketRecord(
                        referenceId = dto.referenceId,
                        verificationCode = verificationCode,
                        customerName = dto.customerName,
                        mobileMasked = "Verified",
                        deviceType = dto.deviceType,
                        problemTitle = dto.problemTitle,
                        brandModel = dto.brandModel,
                        urgency = dto.urgency,
                        servicePreference = dto.servicePreference,
                        village = dto.village,
                        status = TicketStatus.fromCode(dto.statusCode),
                        diagnosisNotes = dto.diagnosisNotes,
                        quotationAmountInr = dto.quotationAmountInr,
                        customerApproved = dto.customerApproved,
                        approvalTimestamp = dto.approvalTimestamp,
                        completedWorkNotes = dto.completedWorkNotes,
                        warrantyNotes = dto.warrantyNotes,
                        createdAt = dto.createdAt,
                        updatedAt = dto.updatedAt,
                        syncedToServer = true
                    )
                )
            }
        }
        val existing = dao.lookupTicket(referenceId, verificationCode)
            ?: return Result.failure(IllegalStateException("Unable to verify ticket for approval."))
        val updated = existing.copy(
            customerApproved = true,
            approvalTimestamp = now,
            statusCode = TicketStatus.REPAIR_IN_PROGRESS.code,
            updatedAt = now
        )
        dao.upsertServiceTicket(updated)
        return Result.success(updated.toDomain())
    }

    suspend fun adminLogin(username: String, password: String): Result<String> {
        val config = contactConfigFlow.first()
        val api = buildApiService(config.apiBaseUrl)
            ?: return Result.failure(IllegalStateException("Configure your Cloudflare Workers API URL in Settings first to use live server login."))
        return runCatching {
            val res = api.adminLogin(AdminLoginRequestDto(username, password))
            val body = res.body()
            if (res.isSuccessful && body?.ok == true && !body.token.isNullOrBlank()) {
                prefs.saveAdminSession(body.token, body.username ?: username)
                body.username ?: username
            } else {
                error(body?.message ?: "Invalid admin credentials (HTTP ${res.code()})")
            }
        }
    }

    suspend fun adminLogout() = prefs.saveAdminSession(null, null)

    suspend fun adminUpdateLocalAndRemoteTicket(
        referenceId: String,
        newStatus: TicketStatus,
        diagnosisNotes: String,
        quotationAmountInr: Int?,
        completedWorkNotes: String,
        warrantyNotes: String
    ): Result<Unit> {
        val existingList = dao.observeServiceTickets().first()
        val local = existingList.firstOrNull { it.referenceId == referenceId }
        val now = isoNow()
        if (local != null) {
            dao.upsertServiceTicket(
                local.copy(
                    statusCode = newStatus.code,
                    diagnosisNotes = diagnosisNotes,
                    quotationAmountInr = quotationAmountInr,
                    completedWorkNotes = completedWorkNotes,
                    warrantyNotes = warrantyNotes,
                    updatedAt = now
                )
            )
        }
        val (token, _) = adminSessionFlow.first()
        val config = contactConfigFlow.first()
        val api = buildApiService(config.apiBaseUrl)
        if (!token.isNullOrBlank() && api != null) {
            val res = runCatching {
                api.updateAdminTicket(
                    bearerToken = "Bearer $token",
                    referenceId = referenceId,
                    payload = AdminUpdateTicketRequestDto(
                        statusCode = newStatus.code,
                        diagnosisNotes = diagnosisNotes,
                        quotationAmountInr = quotationAmountInr,
                        completedWorkNotes = completedWorkNotes,
                        warrantyNotes = warrantyNotes
                    )
                )
            }.getOrNull()
            if (res == null || !res.isSuccessful) {
                return Result.failure(IllegalStateException("Updated locally; server sync failed."))
            }
        }
        return Result.success(Unit)
    }

    suspend fun adminUpsertProduct(item: ProductItem): Result<Unit> {
        dao.upsertProduct(
            CachedProductEntity(
                id = item.id,
                name = item.name,
                nameKn = item.nameKn,
                brand = item.brand,
                model = item.model,
                categoryId = item.category.id,
                simpleSummaryEn = item.simpleSummaryEn,
                simpleSummaryKn = item.simpleSummaryKn,
                specsJson = mapAdapter.toJson(item.specs),
                priceInr = item.priceInr,
                discountPriceInr = item.discountPriceInr,
                isEstimate = item.isEstimate,
                availabilityStatus = item.availabilityStatus,
                warrantyInfo = item.warrantyInfo,
                isFeatured = item.isFeatured
            )
        )
        val (token, _) = adminSessionFlow.first()
        val config = contactConfigFlow.first()
        val api = buildApiService(config.apiBaseUrl)
        if (!token.isNullOrBlank() && api != null) {
            runCatching {
                api.upsertProduct(
                    "Bearer $token",
                    RemoteProductDto(
                        id = item.id,
                        name = item.name,
                        nameKn = item.nameKn,
                        brand = item.brand,
                        model = item.model,
                        categoryId = item.category.id,
                        simpleSummaryEn = item.simpleSummaryEn,
                        simpleSummaryKn = item.simpleSummaryKn,
                        specs = item.specs,
                        priceInr = item.priceInr,
                        discountPriceInr = item.discountPriceInr,
                        isEstimate = item.isEstimate,
                        availabilityStatus = item.availabilityStatus,
                        warrantyInfo = item.warrantyInfo,
                        isFeatured = item.isFeatured
                    )
                )
            }
        }
        return Result.success(Unit)
    }

    suspend fun adminSaveRemoteSettings(config: BusinessContactConfig): Result<Unit> {
        prefs.updateContactConfig(config)
        val (token, _) = adminSessionFlow.first()
        val api = buildApiService(config.apiBaseUrl)
        if (!token.isNullOrBlank() && api != null) {
            runCatching {
                api.updateSettings(
                    "Bearer $token",
                    RemoteSettingsDto(
                        businessName = config.businessName,
                        phoneNumber = config.phoneNumber,
                        whatsappNumber = config.whatsappNumber,
                        email = config.email,
                        addressEn = config.addressEn,
                        addressKn = config.addressKn,
                        workingHours = config.workingHours
                    )
                )
            }
        }
        return Result.success(Unit)
    }

    suspend fun computeLocalAnalytics(): AdminDashboardSummary {
        val enquiries = dao.observePendingEnquiries().first()
        val tickets = dao.observeServiceTickets().first()
        return AdminDashboardSummary(
            newEnquiries = enquiries.size,
            pendingQuotations = tickets.count { it.statusCode == TicketStatus.QUOTATION_PENDING.code || it.statusCode == TicketStatus.AWAITING_APPROVAL.code },
            openServiceTickets = tickets.count { it.statusCode < TicketStatus.COMPLETED.code },
            jobsInProgress = tickets.count { it.statusCode == TicketStatus.REPAIR_IN_PROGRESS.code || it.statusCode == TicketStatus.TESTING.code },
            completedJobs = tickets.count { it.statusCode >= TicketStatus.COMPLETED.code },
            productEnquiries = enquiries.count { it.enquiryType == "PRODUCT" || it.enquiryType == "PC_BUILD" || it.enquiryType == "LAPTOP" },
            digitalDevLeads = enquiries.count { it.enquiryType == "MOBILE_APP" || it.enquiryType == "WEBSITE" }
        )
    }

    private fun LocalServiceTicketEntity.toDomain() = ServiceTicketRecord(
        referenceId = referenceId,
        verificationCode = verificationCode,
        customerName = customerName,
        mobileMasked = "••••$mobileLast4",
        deviceType = deviceType,
        problemTitle = problemTitle,
        brandModel = brandModel,
        urgency = urgency,
        servicePreference = servicePreference,
        village = village,
        status = TicketStatus.fromCode(statusCode),
        diagnosisNotes = diagnosisNotes,
        quotationAmountInr = quotationAmountInr,
        customerApproved = customerApproved,
        approvalTimestamp = approvalTimestamp,
        completedWorkNotes = completedWorkNotes,
        warrantyNotes = warrantyNotes,
        createdAt = createdAt,
        updatedAt = updatedAt,
        syncedToServer = syncedToServer
    )

    private fun isoNow(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        return sdf.format(Date())
    }
}
