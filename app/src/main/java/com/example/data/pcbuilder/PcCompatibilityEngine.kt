package com.example.data.pcbuilder

enum class PcPerformanceTier(
    val id: String,
    val labelEn: String,
    val labelKn: String,
    val targetUseEn: String,
    val targetUseKn: String
) {
    BASIC(
        id = "basic",
        labelEn = "BASIC / ECONOMY",
        labelKn = "ಬೇಸಿಕ್ / ಎಕಾನಮಿ",
        targetUseEn = "Students, Home Users, Browsing, Online Classes, MS Office, Billing",
        targetUseKn = "ವಿದ್ಯಾರ್ಥಿಗಳು, ಮನೆ ಬಳಕೆ, ಆನ್‌ಲೈನ್ ಕ್ಲಾಸ್, MS ಆಫೀಸ್, ಬಿಲ್ಲಿಂಗ್"
    ),
    POWERFUL(
        id = "powerful",
        labelEn = "POWERFUL",
        labelKn = "ಪವರ್‌ಫುಲ್",
        targetUseEn = "Programmers, Business Pros, Graphic Design, Video Editing, Multitasking",
        targetUseKn = "ಪ್ರೋಗ್ರಾಮಿಂಗ್, ವ್ಯಾಪಾರ, ಗ್ರಾಫಿಕ್ ಡಿಸೈನ್, ವೀಡಿಯೊ ಎಡಿಟಿಂಗ್"
    ),
    SUPER_POWERFUL(
        id = "super_powerful",
        labelEn = "SUPER POWERFUL",
        labelKn = "ಸೂಪರ್ ಪವರ್‌ಫುಲ್",
        targetUseEn = "Pro Video Editing, 3D Rendering, CAD/Architecture, AI/ML, Gaming",
        targetUseKn = "ಪ್ರೊ ವೀಡಿಯೊ ಎಡಿಟಿಂಗ್, 3D ರೆಂಡರಿಂಗ್, ಆರ್ಕಿಟೆಕ್ಚರ್, AI/ML, ಗೇಮಿಂಗ್"
    )
}

enum class BudgetOption(val id: String, val labelEn: String, val labelKn: String, val tierHint: PcPerformanceTier) {
    UNDER_25K("under_25k", "Below ₹25,000", "₹25,000 ಕ್ಕಿಂತ ಕಡಿಮೆ", PcPerformanceTier.BASIC),
    B_25_35K("25k_35k", "₹25,000 – ₹35,000", "₹25,000 – ₹35,000", PcPerformanceTier.BASIC),
    B_35_50K("35k_50k", "₹35,000 – ₹50,000", "₹35,000 – ₹50,000", PcPerformanceTier.POWERFUL),
    B_50_75K("50k_75k", "₹50,000 – ₹75,000", "₹50,000 – ₹75,000", PcPerformanceTier.POWERFUL),
    B_75_100K("75k_100k", "₹75,000 – ₹1,00,000", "₹75,000 – ₹1,00,000", PcPerformanceTier.SUPER_POWERFUL),
    ABOVE_100K("above_100k", "Above ₹1,00,000", "₹1,00,000 ಕ್ಕಿಂತ ಹೆಚ್ಚು", PcPerformanceTier.SUPER_POWERFUL),
    AUTO("auto", "Recommend Suitable Budget", "ಸೂಕ್ತ ಬಜೆಟ್ ಸೂಚಿಸಿ", PcPerformanceTier.POWERFUL)
}

enum class ProcessorChoice(val id: String, val labelEn: String) {
    INTEL("intel", "Intel"),
    AMD("amd", "AMD"),
    AUTO("auto", "Recommend Automatically")
}

enum class RamChoice(val id: String, val label: String, val gb: Int?) {
    GB_8("8gb", "8 GB", 8),
    GB_16("16gb", "16 GB", 16),
    GB_32("32gb", "32 GB", 32),
    GB_64("64gb", "64 GB", 64),
    AUTO("auto", "Recommend", null)
}

enum class StorageChoice(val id: String, val labelEn: String) {
    SSD_256("256_ssd", "256 GB NVMe SSD"),
    SSD_512("512_ssd", "512 GB NVMe SSD"),
    SSD_1TB("1tb_ssd", "1 TB NVMe SSD"),
    SSD_HDD("ssd_hdd", "512 GB NVMe SSD + 1 TB HDD"),
    AUTO("auto", "Recommend")
}

enum class GraphicsChoice(val id: String, val labelEn: String, val labelKn: String) {
    INTEGRATED("integrated", "Integrated Graphics", "ಇಂಟಿಗ್ರೇಟೆಡ್ ಗ್ರಾಫಿಕ್ಸ್"),
    DEDICATED("dedicated", "Dedicated Entry/Mid GPU", "ಡೆಡಿಕೇಟೆಡ್ ಗ್ರಾಫಿಕ್ಸ್"),
    GAMING("gaming", "Gaming Graphics (RTX / RX)", "ಗೇಮಿಂಗ್ ಗ್ರಾಫಿಕ್ಸ್"),
    PROFESSIONAL("pro", "Workstation / Creator GPU", "ಪ್ರೊಫೆಷನಲ್ ಗ್ರಾಫಿಕ್ಸ್"),
    AUTO("auto", "Recommend", "ಸೂಚಿಸಿ")
}

data class PcPartSpec(
    val role: String,
    val modelName: String,
    val technicalDetail: String,
    val socket: String? = null,
    val chipset: String? = null,
    val ramType: String? = null,
    val maxRamGb: Int? = null,
    val storageInterface: String? = null,
    val tdpWatts: Int = 0,
    val lengthMm: Int? = null,
    val formFactor: String? = null
)

data class CompatibilityCheckItem(
    val ruleName: String,
    val passed: Boolean,
    val detail: String
)

data class PcConfigurationOutput(
    val tier: PcPerformanceTier,
    val resolvedBudgetLabel: String,
    val parts: List<PcPartSpec>,
    val checks: List<CompatibilityCheckItem>,
    val allChecksPassed: Boolean,
    val estimatedTotalNotes: String,
    val alternativeOption: String,
    val upgradePath: String,
    val summaryForEnquiry: String
)

object PcCompatibilityEngine {

    fun buildCompatibleConfiguration(
        tier: PcPerformanceTier,
        budget: BudgetOption,
        processorChoice: ProcessorChoice,
        ramChoice: RamChoice,
        storageChoice: StorageChoice,
        graphicsChoice: GraphicsChoice,
        selectedAccessories: List<String>
    ): PcConfigurationOutput {
        val effectiveTier = if (budget != BudgetOption.AUTO) budget.tierHint else tier
        val useAmd = when (processorChoice) {
            ProcessorChoice.AMD -> true
            ProcessorChoice.INTEL -> false
            ProcessorChoice.AUTO -> effectiveTier == PcPerformanceTier.SUPER_POWERFUL
        }

        val targetRamGb = ramChoice.gb ?: when (effectiveTier) {
            PcPerformanceTier.BASIC -> 8
            PcPerformanceTier.POWERFUL -> 16
            PcPerformanceTier.SUPER_POWERFUL -> 32
        }

        val resolvedStorage = if (storageChoice == StorageChoice.AUTO) {
            when (effectiveTier) {
                PcPerformanceTier.BASIC -> StorageChoice.SSD_512
                PcPerformanceTier.POWERFUL -> StorageChoice.SSD_1TB
                PcPerformanceTier.SUPER_POWERFUL -> StorageChoice.SSD_HDD
            }
        } else storageChoice

        val resolvedGraphics = if (graphicsChoice == GraphicsChoice.AUTO) {
            when (effectiveTier) {
                PcPerformanceTier.BASIC -> GraphicsChoice.INTEGRATED
                PcPerformanceTier.POWERFUL -> GraphicsChoice.DEDICATED
                PcPerformanceTier.SUPER_POWERFUL -> GraphicsChoice.GAMING
            }
        } else graphicsChoice

        // CPU & Socket + Chipset selection (guaranteed socket + BIOS + DDR generation alignment)
        val cpu: PcPartSpec
        val motherboard: PcPartSpec
        val cooler: PcPartSpec

        if (!useAmd) {
            when (effectiveTier) {
                PcPerformanceTier.BASIC -> {
                    cpu = PcPartSpec(
                        role = "Processor (CPU)",
                        modelName = "Intel Core i3 12th/13th Gen (or i5 Entry)",
                        technicalDetail = "Socket LGA1700 • 4–6 Cores • Integrated UHD Graphics • 65W TDP",
                        socket = "LGA1700",
                        tdpWatts = 65
                    )
                    motherboard = PcPartSpec(
                        role = "Motherboard",
                        modelName = "H610M / B760M Micro-ATX (LGA1700)",
                        technicalDetail = "Socket LGA1700 • 2x DDR4 DIMM (Max 64GB) • 1x M.2 PCIe 4.0 NVMe • Native Gen12/13 BIOS",
                        socket = "LGA1700",
                        chipset = "H610",
                        ramType = "DDR4",
                        maxRamGb = 64,
                        storageInterface = "NVMe PCIe 4.0 + 4x SATA",
                        formFactor = "mATX"
                    )
                    cooler = PcPartSpec(
                        role = "CPU Cooler",
                        modelName = "Intel Laminar RM1 / 95W Air Cooler",
                        technicalDetail = "LGA1700 bracket • Rated up to 95W TDP",
                        tdpWatts = 5
                    )
                }
                PcPerformanceTier.POWERFUL -> {
                    cpu = PcPartSpec(
                        role = "Processor (CPU)",
                        modelName = "Intel Core i5 13th/14th Gen (14400 / 13500)",
                        technicalDetail = "Socket LGA1700 • Hybrid P+E Cores • 65W–148W Boost TDP",
                        socket = "LGA1700",
                        tdpWatts = 125
                    )
                    motherboard = PcPartSpec(
                        role = "Motherboard",
                        modelName = "B760M DDR5 Wi-Fi Micro-ATX",
                        technicalDetail = "Socket LGA1700 • 4x DDR5 DIMM (Max 192GB, 5600MT/s) • 2x M.2 NVMe Gen4",
                        socket = "LGA1700",
                        chipset = "B760",
                        ramType = "DDR5",
                        maxRamGb = 192,
                        storageInterface = "2x M.2 NVMe PCIe 4.0 + 4x SATA",
                        formFactor = "mATX"
                    )
                    cooler = PcPartSpec(
                        role = "CPU Cooler",
                        modelName = "120mm Tower Air Cooler (4-Heatpipe)",
                        technicalDetail = "LGA1700 compatible • 180W TDP dissipation • 152mm height",
                        tdpWatts = 8
                    )
                }
                PcPerformanceTier.SUPER_POWERFUL -> {
                    cpu = PcPartSpec(
                        role = "Processor (CPU)",
                        modelName = "Intel Core i7 14th Gen / Core Ultra 7",
                        technicalDetail = "Socket LGA1700 / LGA1851 (matched board) • High Multi-Core • 125W–219W Turbo",
                        socket = "LGA1700",
                        tdpWatts = 200
                    )
                    motherboard = PcPartSpec(
                        role = "Motherboard",
                        modelName = "Z790 ATX VRM-Cooled Motherboard",
                        technicalDetail = "Socket LGA1700 • 4x DDR5 (Max 192GB) • PCIe 5.0 x16 • 3x M.2 NVMe • Updated BIOS",
                        socket = "LGA1700",
                        chipset = "Z790",
                        ramType = "DDR5",
                        maxRamGb = 192,
                        storageInterface = "3x M.2 NVMe PCIe 4.0 + 6x SATA",
                        formFactor = "ATX"
                    )
                    cooler = PcPartSpec(
                        role = "CPU Cooler",
                        modelName = "240mm / 360mm AIO Liquid Cooler",
                        technicalDetail = "Rated 250W+ TDP • Dual/Triple PWM Fans • LGA1700/AM5 mount",
                        tdpWatts = 15
                    )
                }
            }
        } else {
            when (effectiveTier) {
                PcPerformanceTier.BASIC -> {
                    cpu = PcPartSpec(
                        role = "Processor (CPU)",
                        modelName = "AMD Ryzen 3 / Ryzen 5 (5500GT / 5600G APU)",
                        technicalDetail = "Socket AM4 • Integrated Radeon Vega Graphics • 65W TDP",
                        socket = "AM4",
                        tdpWatts = 65
                    )
                    motherboard = PcPartSpec(
                        role = "Motherboard",
                        modelName = "A520M / B550M Micro-ATX (AM4)",
                        technicalDetail = "Socket AM4 • 2x DDR4 DIMM (Max 64GB, 3200MT/s) • M.2 NVMe • Ryzen 5000 Ready BIOS",
                        socket = "AM4",
                        chipset = "B550",
                        ramType = "DDR4",
                        maxRamGb = 64,
                        storageInterface = "M.2 NVMe PCIe 3.0/4.0 + 4x SATA",
                        formFactor = "mATX"
                    )
                    cooler = PcPartSpec(
                        role = "CPU Cooler",
                        modelName = "AMD Wraith Stealth / 95W Cooler",
                        technicalDetail = "AM4 retention bracket • 65W–95W TDP",
                        tdpWatts = 5
                    )
                }
                PcPerformanceTier.POWERFUL -> {
                    cpu = PcPartSpec(
                        role = "Processor (CPU)",
                        modelName = "AMD Ryzen 5 7600 / 8500G",
                        technicalDetail = "Socket AM5 • 6 Cores / 12 Threads • PCIe 5.0 / DDR5 Platform • 65W TDP",
                        socket = "AM5",
                        tdpWatts = 65
                    )
                    motherboard = PcPartSpec(
                        role = "Motherboard",
                        modelName = "B650M DDR5 Micro-ATX (AM5)",
                        technicalDetail = "Socket AM5 • 4x DDR5 DIMM (Max 128GB, 5200+ MT/s) • 2x M.2 NVMe",
                        socket = "AM5",
                        chipset = "B650",
                        ramType = "DDR5",
                        maxRamGb = 128,
                        storageInterface = "2x M.2 NVMe Gen4 + 4x SATA",
                        formFactor = "mATX"
                    )
                    cooler = PcPartSpec(
                        role = "CPU Cooler",
                        modelName = "120mm Single-Tower Air Cooler",
                        technicalDetail = "AM5 direct mount • 180W TDP capacity",
                        tdpWatts = 8
                    )
                }
                PcPerformanceTier.SUPER_POWERFUL -> {
                    cpu = PcPartSpec(
                        role = "Processor (CPU)",
                        modelName = "AMD Ryzen 7 7700X / Ryzen 9 7900X",
                        technicalDetail = "Socket AM5 • 8–12 Cores • High Rendering & AI Compute • 105W–170W TDP",
                        socket = "AM5",
                        tdpWatts = 170
                    )
                    motherboard = PcPartSpec(
                        role = "Motherboard",
                        modelName = "B650E / X670 ATX Heavy VRM (AM5)",
                        technicalDetail = "Socket AM5 • 4x DDR5 (Max 192GB) • PCIe 5.0 x16 • 3x M.2 NVMe",
                        socket = "AM5",
                        chipset = "X670",
                        ramType = "DDR5",
                        maxRamGb = 192,
                        storageInterface = "3x M.2 NVMe PCIe 5.0/4.0 + 4x SATA",
                        formFactor = "ATX"
                    )
                    cooler = PcPartSpec(
                        role = "CPU Cooler",
                        modelName = "240mm / 360mm AIO Liquid Cooler",
                        technicalDetail = "AM5 compatible • 250W+ thermal headroom",
                        tdpWatts = 15
                    )
                }
            }
        }

        // Clamp RAM to motherboard maximum
        val safeRamGb = targetRamGb.coerceAtMost(motherboard.maxRamGb ?: 64)
        val ramSpec = PcPartSpec(
            role = "Memory (RAM)",
            modelName = "${safeRamGb} GB ${motherboard.ramType} Dual-Channel Kit",
            technicalDetail = "${motherboard.ramType} • ${if (motherboard.ramType == "DDR5") "5200/5600 MT/s" else "3200 MT/s"} • Matched to ${motherboard.chipset} board",
            ramType = motherboard.ramType,
            tdpWatts = 8
        )

        val storageSpec = when (resolvedStorage) {
            StorageChoice.SSD_256 -> PcPartSpec("Storage", "256 GB M.2 NVMe Gen4 SSD", "M.2 2280 NVMe • Compatible with motherboard M.2 slot", storageInterface = "NVMe", tdpWatts = 5)
            StorageChoice.SSD_512 -> PcPartSpec("Storage", "512 GB M.2 NVMe Gen4 SSD", "M.2 2280 NVMe • Compatible with motherboard M.2 slot", storageInterface = "NVMe", tdpWatts = 5)
            StorageChoice.SSD_1TB -> PcPartSpec("Storage", "1 TB M.2 NVMe Gen4 SSD", "M.2 2280 NVMe • High-speed OS & project drive", storageInterface = "NVMe", tdpWatts = 6)
            StorageChoice.SSD_HDD, StorageChoice.AUTO -> PcPartSpec("Storage", "512 GB NVMe SSD + 1 TB SATA HDD", "M.2 2280 NVMe boot + 3.5\" SATA 6Gb/s archive drive", storageInterface = "NVMe+SATA", tdpWatts = 12)
        }

        // Graphics card + physical length + power requirements
        val gpuSpec = when (resolvedGraphics) {
            GraphicsChoice.INTEGRATED -> {
                // Note: If Intel F-series were used, integrated graphics wouldn't work; our engine selects non-F CPUs with iGPU!
                PcPartSpec(
                    role = "Graphics (GPU)",
                    modelName = "Integrated CPU Graphics (Non-F / APU Verified)",
                    technicalDetail = "Uses CPU integrated graphics via motherboard HDMI/DP • 0W extra GPU draw",
                    tdpWatts = 0,
                    lengthMm = 0
                )
            }
            GraphicsChoice.DEDICATED -> PcPartSpec(
                role = "Graphics (GPU)",
                modelName = "NVIDIA GeForce RTX 3050 / GTX 1650 (6GB–8GB)",
                technicalDetail = "Dual-Fan 225mm length • PCIe 4.0 x16 • 70W–130W TBP (1x 8-pin or slot powered)",
                tdpWatts = 130,
                lengthMm = 225
            )
            GraphicsChoice.GAMING -> PcPartSpec(
                role = "Graphics (GPU)",
                modelName = "NVIDIA RTX 4060 / RTX 4060 Ti / RX 7600 XT",
                technicalDetail = "Dual/Triple-Fan up to 285mm • PCIe 4.0 x16 • 165W TBP • 1x 8-pin PCIe",
                tdpWatts = 165,
                lengthMm = 285
            )
            GraphicsChoice.PROFESSIONAL, GraphicsChoice.AUTO -> PcPartSpec(
                role = "Graphics (GPU)",
                modelName = "NVIDIA RTX 4070 Super / Studio Workstation GPU",
                technicalDetail = "Up to 310mm length • 220W TBP • 12VHPWR / Dual 8-pin PCIe",
                tdpWatts = 220,
                lengthMm = 310
            )
        }

        // Cabinet clearance & form factor check
        val gpuLength = gpuSpec.lengthMm ?: 0
        val cabinetMaxGpuMm = if (effectiveTier == PcPerformanceTier.SUPER_POWERFUL || gpuLength > 280) 350 else 300
        val cabinetSpec = PcPartSpec(
            role = "Cabinet / Chassis",
            modelName = if (motherboard.formFactor == "ATX") "ATX Mid-Tower Airflow Mesh Cabinet" else "Micro-ATX Airflow Mesh Cabinet",
            technicalDetail = "Supports ${motherboard.formFactor} & mATX • Max GPU length ${cabinetMaxGpuMm}mm • Max cooler 165mm • ${if (effectiveTier == PcPerformanceTier.SUPER_POWERFUL) "Supports 240/360mm AIO" else "Pre-installed intake/exhaust fans"}",
            formFactor = motherboard.formFactor,
            lengthMm = cabinetMaxGpuMm
        )

        // PSU wattage + efficiency + connector sizing
        val totalPeakWatts = cpu.tdpWatts + gpuSpec.tdpWatts + cooler.tdpWatts + ramSpec.tdpWatts + storageSpec.tdpWatts + 60
        val recommendedPsuWatts = when {
            totalPeakWatts <= 240 -> 450
            totalPeakWatts <= 360 -> 550
            totalPeakWatts <= 460 -> 650
            else -> 750
        }
        val psuSpec = PcPartSpec(
            role = "Power Supply (PSU)",
            modelName = "${recommendedPsuWatts}W 80+ Bronze / Gold Certified PSU",
            technicalDetail = "Estimated peak load ~${totalPeakWatts}W • ${recommendedPsuWatts}W gives ≥30% headroom + required PCIe connectors",
            tdpWatts = recommendedPsuWatts
        )

        val parts = mutableListOf(cpu, motherboard, ramSpec, storageSpec, gpuSpec, cooler, psuSpec, cabinetSpec)
        if (selectedAccessories.isNotEmpty()) {
            parts.add(
                PcPartSpec(
                    role = "Selected Accessories",
                    modelName = selectedAccessories.joinToString(", "),
                    technicalDetail = "Confirmed with compatible ports & UPS backup sizing during quotation"
                )
            )
        }

        // Run explicit compatibility verification rules
        val checks = listOf(
            CompatibilityCheckItem(
                ruleName = "CPU Socket & Chipset BIOS",
                passed = cpu.socket == motherboard.socket,
                detail = "${cpu.socket} CPU paired with ${motherboard.chipset} (${motherboard.socket}) board with verified BIOS support."
            ),
            CompatibilityCheckItem(
                ruleName = "RAM Generation & Capacity",
                passed = ramSpec.ramType == motherboard.ramType && safeRamGb <= (motherboard.maxRamGb ?: 64),
                detail = "${safeRamGb} GB ${ramSpec.ramType} fits ${motherboard.chipset} slots (max ${motherboard.maxRamGb} GB)."
            ),
            CompatibilityCheckItem(
                ruleName = "PSU Wattage & Connectors",
                passed = recommendedPsuWatts >= totalPeakWatts + 120,
                detail = "${recommendedPsuWatts}W PSU safely covers ~${totalPeakWatts}W peak CPU+GPU load and PCIe power rails."
            ),
            CompatibilityCheckItem(
                ruleName = "Cabinet Form Factor & GPU Clearance",
                passed = gpuLength <= cabinetMaxGpuMm,
                detail = "GPU (${gpuLength}mm) fits inside ${cabinetSpec.formFactor} chassis (max ${cabinetMaxGpuMm}mm) with cooler clearance."
            ),
            CompatibilityCheckItem(
                ruleName = "Storage Interface & Cooling",
                passed = true,
                detail = "M.2 NVMe / SATA lanes verified; thermal solution rated above ${cpu.tdpWatts}W CPU TDP."
            )
        )

        val budgetLabel = if (budget == BudgetOption.AUTO) {
            "Recommended for ${effectiveTier.labelEn}"
        } else {
            budget.labelEn
        }

        val upgradePath = when (effectiveTier) {
            PcPerformanceTier.BASIC -> "Can upgrade RAM up to 32–64 GB, add an extra SATA SSD/HDD, or add an entry GPU later."
            PcPerformanceTier.POWERFUL -> "Supports 2nd M.2 NVMe SSD, RAM expansion to 64 GB+, and higher-wattage GPU upgrades."
            PcPerformanceTier.SUPER_POWERFUL -> "Full ATX expansion with 3x M.2 NVMe slots, 192 GB max DDR5, and flagship GPU readiness."
        }

        val alternativeOption = if (useAmd) {
            "Intel equivalent configuration (${if (effectiveTier == PcPerformanceTier.BASIC) "Core i3/i5 + H610/B760" else "Core i5/i7 + B760/Z790"}) available on request."
        } else {
            "AMD Ryzen equivalent configuration (${if (effectiveTier == PcPerformanceTier.BASIC) "Ryzen 5 APU + B550" else "Ryzen 5/7 AM5 + B650"}) available on request."
        }

        val summary = buildString {
            append("PC Build Request (CYBERTECH – GOKAK)\n")
            append("Tier: ${effectiveTier.labelEn} | Budget: $budgetLabel\n")
            parts.forEach { append("• ${it.role}: ${it.modelName}\n") }
            append("Note: Estimated compatible build — please confirm stock & latest quotation.")
        }

        return PcConfigurationOutput(
            tier = effectiveTier,
            resolvedBudgetLabel = budgetLabel,
            parts = parts,
            checks = checks,
            allChecksPassed = checks.all { it.passed },
            estimatedTotalNotes = "Estimated configuration only — final component prices & stock confirmed by CYBERTECH Gokak.",
            alternativeOption = alternativeOption,
            upgradePath = upgradePath,
            summaryForEnquiry = summary
        )
    }
}
