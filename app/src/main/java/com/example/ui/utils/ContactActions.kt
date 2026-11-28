package com.example.ui.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.BusinessContactConfig

object ContactActions {

    fun normalizePhoneDigits(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.length == 10 -> "91$digits"
            digits.startsWith("0") && digits.length == 11 -> "91${digits.drop(1)}"
            else -> digits
        }
    }

    fun launchCall(
        context: Context,
        config: BusinessContactConfig,
        onNotConfigured: () -> Unit
    ) {
        val clean = config.phoneNumber.trim()
        if (clean.isEmpty()) {
            onNotConfigured()
            return
        }
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$clean")
        }
        runCatching { context.startActivity(intent) }
    }

    fun launchWhatsApp(
        context: Context,
        config: BusinessContactConfig,
        message: String,
        onNotConfigured: () -> Unit
    ) {
        val rawWa = config.whatsappNumber.ifBlank { config.phoneNumber }.trim()
        val waDigits = normalizePhoneDigits(rawWa)
        if (waDigits.length < 10) {
            onNotConfigured()
            return
        }
        val encoded = Uri.encode(message)
        val url = "https://wa.me/$waDigits?text=$encoded"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching { context.startActivity(intent) }
    }

    fun shareText(context: Context, subject: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, subject))
        }
    }
}
