package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class RemoteSettingsDto(
    val businessName: String? = null,
    val phoneNumber: String? = null,
    val whatsappNumber: String? = null,
    val email: String? = null,
    val addressEn: String? = null,
    val addressKn: String? = null,
    val workingHours: String? = null
)

@JsonClass(generateAdapter = true)
data class RemoteProductDto(
    val id: String,
    val name: String,
    val nameKn: String? = null,
    val brand: String,
    val model: String,
    val categoryId: String,
    val simpleSummaryEn: String,
    val simpleSummaryKn: String? = null,
    val specs: Map<String, String> = emptyMap(),
    val priceInr: Int? = null,
    val discountPriceInr: Int? = null,
    val isEstimate: Boolean = true,
    val availabilityStatus: String = "Confirm with CYBERTECH",
    val warrantyInfo: String = "Manufacturer warranty confirmed on quotation",
    val isFeatured: Boolean = false
)

@JsonClass(generateAdapter = true)
data class RemoteTechUpdateDto(
    val id: String,
    val topic: String,
    val headlineEn: String,
    val headlineKn: String? = null,
    val summaryEn: String,
    val summaryKn: String? = null,
    val technicalDetailEn: String,
    val publishedDate: String,
    val sourceName: String,
    val indiaAvailability: String,
    val linkedActionRoute: String = "products"
)

@JsonClass(generateAdapter = true)
data class BootstrapResponseDto(
    val settings: RemoteSettingsDto? = null,
    val products: List<RemoteProductDto> = emptyList(),
    val techUpdates: List<RemoteTechUpdateDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class CreateEnquiryRequestDto(
    val enquiryType: String,
    val customerName: String,
    val mobileNumber: String,
    val village: String,
    val title: String,
    val detailsJson: String,
    val deviceType: String? = null,
    val problemTitle: String? = null,
    val brandModel: String? = null,
    val urgency: String? = null,
    val servicePreference: String? = null
)

@JsonClass(generateAdapter = true)
data class CreateEnquiryResponseDto(
    val ok: Boolean,
    val referenceId: String,
    val verificationCode: String? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class TicketLookupResponseDto(
    val referenceId: String,
    val customerName: String,
    val deviceType: String,
    val problemTitle: String,
    val brandModel: String,
    val urgency: String,
    val servicePreference: String,
    val village: String,
    val statusCode: Int,
    val diagnosisNotes: String = "",
    val quotationAmountInr: Int? = null,
    val customerApproved: Boolean = false,
    val approvalTimestamp: String? = null,
    val completedWorkNotes: String = "",
    val warrantyNotes: String = "",
    val createdAt: String,
    val updatedAt: String
)

@JsonClass(generateAdapter = true)
data class TicketApprovalRequestDto(
    val referenceId: String,
    val verificationCode: String,
    val approved: Boolean
)

@JsonClass(generateAdapter = true)
data class AdminLoginRequestDto(
    val username: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class AdminLoginResponseDto(
    val ok: Boolean,
    val token: String? = null,
    val username: String? = null,
    val role: String? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class AdminUpdateTicketRequestDto(
    val statusCode: Int,
    val diagnosisNotes: String,
    val quotationAmountInr: Int? = null,
    val completedWorkNotes: String = "",
    val warrantyNotes: String = ""
)

@JsonClass(generateAdapter = true)
data class AdminAnalyticsDto(
    val newEnquiries: Int = 0,
    val pendingQuotations: Int = 0,
    val openServiceTickets: Int = 0,
    val jobsInProgress: Int = 0,
    val completedJobs: Int = 0,
    val productEnquiries: Int = 0,
    val digitalDevLeads: Int = 0
)

interface CybertechApiService {
    @GET("api/bootstrap")
    suspend fun getBootstrap(): Response<BootstrapResponseDto>

    @POST("api/enquiries")
    suspend fun submitEnquiry(@Body request: CreateEnquiryRequestDto): Response<CreateEnquiryResponseDto>

    @GET("api/tickets/lookup")
    suspend fun lookupTicket(
        @Query("ref") referenceId: String,
        @Query("code") verificationCode: String
    ): Response<TicketLookupResponseDto>

    @POST("api/tickets/approve")
    suspend fun approveTicketQuotation(@Body request: TicketApprovalRequestDto): Response<TicketLookupResponseDto>

    @POST("api/admin/login")
    suspend fun adminLogin(@Body request: AdminLoginRequestDto): Response<AdminLoginResponseDto>

    @GET("api/admin/analytics")
    suspend fun getAdminAnalytics(@Header("Authorization") bearerToken: String): Response<AdminAnalyticsDto>

    @POST("api/admin/settings")
    suspend fun updateSettings(
        @Header("Authorization") bearerToken: String,
        @Body settings: RemoteSettingsDto
    ): Response<RemoteSettingsDto>

    @POST("api/admin/products")
    suspend fun upsertProduct(
        @Header("Authorization") bearerToken: String,
        @Body product: RemoteProductDto
    ): Response<RemoteProductDto>

    @PATCH("api/admin/tickets/{ref}")
    suspend fun updateAdminTicket(
        @Header("Authorization") bearerToken: String,
        @Path("ref") referenceId: String,
        @Body payload: AdminUpdateTicketRequestDto
    ): Response<TicketLookupResponseDto>
}
