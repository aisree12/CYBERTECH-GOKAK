package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.BusinessContactConfig
import com.example.localization.AppLanguage
import com.example.localization.ExperienceMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cybertechDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cybertech_gokak_prefs"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val MODE = stringPreferencesKey("experience_mode")
        val PHONE_NUMBER = stringPreferencesKey("contact_phone")
        val WHATSAPP_NUMBER = stringPreferencesKey("contact_whatsapp")
        val EMAIL = stringPreferencesKey("contact_email")
        val ADDRESS_EN = stringPreferencesKey("contact_address_en")
        val ADDRESS_KN = stringPreferencesKey("contact_address_kn")
        val WORKING_HOURS = stringPreferencesKey("working_hours")
        val API_BASE_URL = stringPreferencesKey("api_base_url")
        val ADMIN_TOKEN = stringPreferencesKey("admin_session_token")
        val ADMIN_USER = stringPreferencesKey("admin_username")
    }

    val languageFlow: Flow<AppLanguage> = context.cybertechDataStore.data.map { prefs ->
        if (prefs[Keys.LANGUAGE] == AppLanguage.KANNADA.code) AppLanguage.KANNADA else AppLanguage.ENGLISH
    }

    val modeFlow: Flow<ExperienceMode> = context.cybertechDataStore.data.map { prefs ->
        if (prefs[Keys.MODE] == ExperienceMode.TECHNICAL.code) ExperienceMode.TECHNICAL else ExperienceMode.SIMPLE
    }

    val contactConfigFlow: Flow<BusinessContactConfig> = context.cybertechDataStore.data.map { prefs ->
        BusinessContactConfig(
            phoneNumber = prefs[Keys.PHONE_NUMBER] ?: "+919342149369",
            whatsappNumber = prefs[Keys.WHATSAPP_NUMBER] ?: "+919342149369",
            email = prefs[Keys.EMAIL].orEmpty(),
            addressEn = prefs[Keys.ADDRESS_EN] ?: "Gokak, Belagavi District, Karnataka - 591307",
            addressKn = prefs[Keys.ADDRESS_KN] ?: "ಗೋಕಾಕ, ಬೆಳಗಾವಿ ಜಿಲ್ಲೆ, ಕರ್ನಾಟಕ - 591307",
            workingHours = prefs[Keys.WORKING_HOURS] ?: "Mon–Sat: 9:30 AM – 8:30 PM",
            apiBaseUrl = prefs[Keys.API_BASE_URL]?.takeIf { it.isNotBlank() } ?: "https://cybertech-gokak-api.ezygames123.workers.dev"
        )
    }

    val adminSessionFlow: Flow<Pair<String?, String?>> = context.cybertechDataStore.data.map { prefs ->
        prefs[Keys.ADMIN_TOKEN] to prefs[Keys.ADMIN_USER]
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.cybertechDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setMode(mode: ExperienceMode) {
        context.cybertechDataStore.edit { it[Keys.MODE] = mode.code }
    }

    suspend fun updateContactConfig(config: BusinessContactConfig) {
        context.cybertechDataStore.edit { prefs ->
            prefs[Keys.PHONE_NUMBER] = config.phoneNumber.trim()
            prefs[Keys.WHATSAPP_NUMBER] = config.whatsappNumber.trim()
            prefs[Keys.EMAIL] = config.email.trim()
            prefs[Keys.ADDRESS_EN] = config.addressEn.trim()
            prefs[Keys.ADDRESS_KN] = config.addressKn.trim()
            prefs[Keys.WORKING_HOURS] = config.workingHours.trim()
            prefs[Keys.API_BASE_URL] = config.apiBaseUrl.trim().trimEnd('/')
        }
    }

    suspend fun saveAdminSession(token: String?, username: String?) {
        context.cybertechDataStore.edit { prefs ->
            if (token.isNullOrBlank()) {
                prefs.remove(Keys.ADMIN_TOKEN)
                prefs.remove(Keys.ADMIN_USER)
            } else {
                prefs[Keys.ADMIN_TOKEN] = token
                prefs[Keys.ADMIN_USER] = username.orEmpty()
            }
        }
    }
}
