package com.example

import com.example.data.pcbuilder.BudgetOption
import com.example.data.pcbuilder.GraphicsChoice
import com.example.data.pcbuilder.PcCompatibilityEngine
import com.example.data.pcbuilder.PcPerformanceTier
import com.example.data.pcbuilder.ProcessorChoice
import com.example.data.pcbuilder.RamChoice
import com.example.data.pcbuilder.StorageChoice
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.ui.utils.ContactActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PcCompatibilityAndLocalizationTest {

    @Test
    fun pcBuilder_allTiersAndCpuVendors_produceCompatibleConfigurations() {
        for (tier in PcPerformanceTier.entries) {
            for (cpu in ProcessorChoice.entries) {
                val output = PcCompatibilityEngine.buildCompatibleConfiguration(
                    tier = tier,
                    budget = BudgetOption.AUTO,
                    processorChoice = cpu,
                    ramChoice = RamChoice.AUTO,
                    storageChoice = StorageChoice.AUTO,
                    graphicsChoice = GraphicsChoice.AUTO,
                    selectedAccessories = listOf("UPS Power Backup")
                )
                assertTrue("Expected all compatibility checks to pass for $tier / $cpu", output.allChecksPassed)
                assertTrue(output.checks.all { it.passed })
                assertTrue(output.parts.isNotEmpty())
            }
        }
    }

    @Test
    fun localization_englishAndKannadaStringsAreNonEmpty() {
        val en = AppStrings.forLanguage(AppLanguage.ENGLISH)
        val kn = AppStrings.forLanguage(AppLanguage.KANNADA)
        assertTrue(en.tagline.isNotBlank())
        assertTrue(kn.tagline.isNotBlank())
        assertTrue(en.cardServiceTitle.isNotBlank())
        assertTrue(kn.cardServiceTitle.isNotBlank())
        assertTrue(kn.sendConfigToCybertech.isNotBlank())
    }

    @Test
    fun contactPhoneNormalization_formatsIndianNumbersProperly() {
        assertEquals("919876543210", ContactActions.normalizePhoneDigits("9876543210"))
        assertEquals("919876543210", ContactActions.normalizePhoneDigits("09876543210"))
        assertEquals("919876543210", ContactActions.normalizePhoneDigits("+91 98765-43210"))
    }
}
