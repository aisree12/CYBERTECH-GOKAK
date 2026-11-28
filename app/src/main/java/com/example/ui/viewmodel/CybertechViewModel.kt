package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PendingEnquiryEntity
import com.example.data.model.AdminDashboardSummary
import com.example.data.model.BusinessContactConfig
import com.example.data.model.EnquirySubmissionResult
import com.example.data.model.LaptopItem
import com.example.data.model.LaptopUsageCategory
import com.example.data.model.ProductCategory
import com.example.data.model.ProductItem
import com.example.data.model.ServiceTicketRecord
import com.example.data.model.TechUpdateItem
import com.example.data.model.TicketStatus
import com.example.data.repository.CybertechReferenceData
import com.example.data.repository.CybertechRepository
import com.example.localization.AppLanguage
import com.example.localization.ExperienceMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CybertechViewModel(private val repository: CybertechRepository) : ViewModel() {

    val language: StateFlow<AppLanguage> = repository.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.ENGLISH)

    val experienceMode: StateFlow<ExperienceMode> = repository.modeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExperienceMode.SIMPLE)

    val contactConfig: StateFlow<BusinessContactConfig> = repository.contactConfigFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BusinessContactConfig())

    val adminSession: StateFlow<Pair<String?, String?>> = repository.adminSessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null to null)

    val products: StateFlow<List<ProductItem>> = repository.productsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CybertechReferenceData.referenceProducts)

    val techUpdates: StateFlow<List<TechUpdateItem>> = repository.techUpdatesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CybertechReferenceData.referenceTechUpdates)

    val localTickets: StateFlow<List<ServiceTicketRecord>> = repository.localTicketsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingEnquiries: StateFlow<List<PendingEnquiryEntity>> = repository.pendingEnquiriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedProductCategory = MutableStateFlow(ProductCategory.ALL)
    val selectedProductCategory: StateFlow<ProductCategory> = _selectedProductCategory.asStateFlow()

    private val _selectedLaptopCategory = MutableStateFlow<LaptopUsageCategory?>(null)
    val selectedLaptopCategory: StateFlow<LaptopUsageCategory?> = _selectedLaptopCategory.asStateFlow()

    private val _comparedLaptopIds = MutableStateFlow<List<String>>(emptyList())
    val comparedLaptopIds: StateFlow<List<String>> = _comparedLaptopIds.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _lastSubmission = MutableStateFlow<EnquirySubmissionResult?>(null)
    val lastSubmission: StateFlow<EnquirySubmissionResult?> = _lastSubmission.asStateFlow()

    private val _ticketLookupResult = MutableStateFlow<Result<ServiceTicketRecord>?>(null)
    val ticketLookupResult: StateFlow<Result<ServiceTicketRecord>?> = _ticketLookupResult.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    private val _adminAnalytics = MutableStateFlow(
        AdminDashboardSummary(0, 0, 0, 0, 0, 0, 0)
    )
    val adminAnalytics: StateFlow<AdminDashboardSummary> = _adminAnalytics.asStateFlow()

    private val _adminStatusMsg = MutableStateFlow<String?>(null)
    val adminStatusMsg: StateFlow<String?> = _adminStatusMsg.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeededCache()
            refreshAnalytics()
            repository.syncFromBackend()
        }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (language.value == AppLanguage.ENGLISH) AppLanguage.KANNADA else AppLanguage.ENGLISH
            repository.setLanguage(next)
        }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(lang) }
    }

    fun setExperienceMode(mode: ExperienceMode) {
        viewModelScope.launch { repository.setMode(mode) }
    }

    fun selectProductCategory(category: ProductCategory) {
        _selectedProductCategory.value = category
    }

    fun selectLaptopCategory(category: LaptopUsageCategory?) {
        _selectedLaptopCategory.value = category
    }

    fun toggleLaptopCompare(laptop: LaptopItem) {
        val current = _comparedLaptopIds.value.toMutableList()
        if (current.contains(laptop.id)) {
            current.remove(laptop.id)
        } else {
            if (current.size >= 3) current.removeAt(0)
            current.add(laptop.id)
        }
        _comparedLaptopIds.value = current
    }

    fun clearLastSubmission() {
        _lastSubmission.value = null
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    fun clearAdminStatusMessage() {
        _adminStatusMsg.value = null
    }

    fun syncNow() {
        viewModelScope.launch {
            val res = repository.syncFromBackend()
            _syncMessage.value = res.fold(
                onSuccess = { it },
                onFailure = { it.message ?: "Unable to sync backend." }
            )
            val synced = repository.retryPendingEnquiries()
            if (synced > 0) {
                _syncMessage.value = "${_syncMessage.value} • Uploaded $synced pending enquiries."
            }
            refreshAnalytics()
        }
    }

    fun submitEnquiry(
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
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.submitEnquiry(
                enquiryType = enquiryType,
                customerName = customerName.trim(),
                mobileNumber = mobileNumber.trim(),
                village = village.trim(),
                title = title,
                detailsMap = detailsMap,
                whatsappSummary = whatsappSummary,
                isServiceTicket = isServiceTicket,
                deviceType = deviceType,
                problemTitle = problemTitle,
                brandModel = brandModel,
                urgency = urgency,
                servicePreference = servicePreference
            )
            _lastSubmission.value = result
            _isSubmitting.value = false
            refreshAnalytics()
        }
    }

    fun lookupTicket(referenceId: String, verificationCode: String) {
        viewModelScope.launch {
            _ticketLookupResult.value = repository.lookupServiceTicket(referenceId, verificationCode)
        }
    }

    fun approveTicketQuotation(referenceId: String, verificationCode: String) {
        viewModelScope.launch {
            _ticketLookupResult.value = repository.approveTicketQuotation(referenceId, verificationCode)
            refreshAnalytics()
        }
    }

    fun saveContactConfig(config: BusinessContactConfig) {
        viewModelScope.launch {
            repository.adminSaveRemoteSettings(config)
            _adminStatusMsg.value = "Contact & API settings saved."
        }
    }

    fun adminLogin(username: String, password: String) {
        viewModelScope.launch {
            val res = repository.adminLogin(username.trim(), password)
            _adminStatusMsg.value = res.fold(
                onSuccess = { "Logged in as $it" },
                onFailure = { it.message ?: "Login failed" }
            )
        }
    }

    fun adminLogout() {
        viewModelScope.launch {
            repository.adminLogout()
            _adminStatusMsg.value = "Admin logged out."
        }
    }

    fun adminUpdateTicket(
        referenceId: String,
        newStatus: TicketStatus,
        diagnosisNotes: String,
        quotationAmountInr: Int?,
        completedWorkNotes: String,
        warrantyNotes: String
    ) {
        viewModelScope.launch {
            val res = repository.adminUpdateLocalAndRemoteTicket(
                referenceId = referenceId,
                newStatus = newStatus,
                diagnosisNotes = diagnosisNotes,
                quotationAmountInr = quotationAmountInr,
                completedWorkNotes = completedWorkNotes,
                warrantyNotes = warrantyNotes
            )
            _adminStatusMsg.value = res.fold(
                onSuccess = { "Ticket $referenceId updated to ${newStatus.labelEn}." },
                onFailure = { it.message ?: "Ticket updated locally." }
            )
            refreshAnalytics()
        }
    }

    fun adminAddOrUpdateProduct(item: ProductItem) {
        viewModelScope.launch {
            repository.adminUpsertProduct(item)
            _adminStatusMsg.value = "Saved ${item.name} to catalogue."
        }
    }

    fun refreshAnalytics() {
        viewModelScope.launch {
            _adminAnalytics.value = repository.computeLocalAnalytics()
        }
    }

    companion object {
        fun provideFactory(repository: CybertechRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CybertechViewModel(repository) as T
                }
            }
    }
}
