package com.example.data.repository

import com.example.data.model.CctvCategory
import com.example.data.model.CctvPackageItem
import com.example.data.model.LaptopItem
import com.example.data.model.LaptopUsageCategory
import com.example.data.model.ProductCategory
import com.example.data.model.ProductItem
import com.example.data.model.PromotionBanner
import com.example.data.model.ServiceCategoryItem
import com.example.data.model.TechUpdateItem

object CybertechReferenceData {

    val gokakServiceAreas: List<String> = listOf(
        "Gokak Town",
        "Gokak Falls",
        "Konnur",
        "Ghataprabha",
        "Mudalagi",
        "Arabhavi",
        "Kallolli",
        "Kulgod",
        "Munavalli",
        "Yadwad",
        "Koujalgi",
        "Dhupdal",
        "Naganur",
        "Mallapur",
        "Tavag",
        "Other Nearby Village"
    )

    val serviceCategories: List<ServiceCategoryItem> = listOf(
        ServiceCategoryItem("srv_laptop_no_start", "Laptop", "Laptop Not Starting", "ಲ್ಯಾಪ್‌ಟಾಪ್ ಆನ್ ಆಗುತ್ತಿಲ್ಲ", "Power jack, motherboard, battery or adapter check", "ಪವರ್, ಬ್ಯಾಟರಿ ಅಥವಾ ಮದರ್‌ಬೋರ್ಡ್ ತಪಾಸಣೆ", isHighDemand = true),
        ServiceCategoryItem("srv_desktop_no_start", "Desktop", "Desktop Not Starting", "ಡೆಸ್ಕ್‌ಟಾಪ್ ಆನ್ ಆಗುತ್ತಿಲ್ಲ", "SMPS power supply, RAM & motherboard check", "SMPS, RAM ಮತ್ತು ಮದರ್‌ಬೋರ್ಡ್ ತಪಾಸಣೆ", isHighDemand = true),
        ServiceCategoryItem("srv_slow_pc", "Desktop / Laptop", "Computer Running Slowly", "ಕಂಪ್ಯೂಟರ್ ನಿಧಾನವಾಗಿ ನಡೆಯುತ್ತಿದೆ", "Speed tune-up, SSD & RAM upgrade check", "ವೇಗ ಹೆಚ್ಚಳ, SSD ಮತ್ತು RAM ಅಪ್‌ಗ್ರೇಡ್", isHighDemand = true),
        ServiceCategoryItem("srv_ssd_upgrade", "Desktop / Laptop", "SSD Upgrades", "SSD ಅಪ್‌ಗ್ರೇಡ್", "Make old computers up to 5x faster with NVMe/SATA SSD", "ಹಳೆಯ ಪಿಸಿ/ಲ್ಯಾಪ್‌ಟಾಪ್ ವೇಗ ಹೆಚ್ಚಿಸಲು SSD", isHighDemand = true),
        ServiceCategoryItem("srv_ram_upgrade", "Desktop / Laptop", "RAM Upgrades", "RAM ಅಪ್‌ಗ್ರೇಡ್", "DDR3 / DDR4 / DDR5 memory expansion", "ಹೆಚ್ಚಿನ ಮೆಮೊರಿಗಾಗಿ RAM ಅಪ್‌ಗ್ರೇಡ್", isHighDemand = true),
        ServiceCategoryItem("srv_windows_install", "Desktop / Laptop", "Windows Installation", "ವಿಂಡೋಸ್ ಇನ್‌ಸ್ಟಾಲೇಶನ್", "Clean licensed OS setup & driver configuration", "ಸಂಪೂರ್ಣ ವಿಂಡೋಸ್ ಮತ್ತು ಡ್ರೈವರ್ ಸೆಟಪ್", isHighDemand = true),
        ServiceCategoryItem("srv_os_trouble", "Desktop / Laptop", "OS Troubleshooting", "OS ದೋಷ ಸರಿಪಡಿಸುವಿಕೆ", "Boot errors, blue screen & update recovery", "ಬೂಟ್ ಸಮಸ್ಯೆ ಮತ್ತು ಬ್ಲೂ ಸ್ಕ್ರೀನ್ ಪರಿಹಾರ"),
        ServiceCategoryItem("srv_software_install", "Desktop / Laptop", "Software Installation", "ಸಾಫ್ಟ್‌ವೇರ್ ಇನ್‌ಸ್ಟಾಲೇಶನ್", "Office, billing, Tally & productivity tools", "ಆಫೀಸ್, ಬಿಲ್ಲಿಂಗ್ ಮತ್ತು ಕೆಲಸದ ತಂತ್ರಾಂಶ"),
        ServiceCategoryItem("srv_virus_removal", "Desktop / Laptop", "Virus & Malware Removal", "ವೈರಸ್ ಮತ್ತು ಮಾಲ್‌ವೇರ್ ತೆರವು", "Cleanup, ransomware check & security hardening", "ವೈರಸ್ ಸ್ವಚ್ಛತೆ ಮತ್ತು ಸುರಕ್ಷತಾ ಸೆಟಪ್"),
        ServiceCategoryItem("srv_display", "Laptop / Monitor", "Display Problems", "ಡಿಸ್ಪ್ಲೇ / ಸ್ಕ್ರೀನ್ ಸಮಸ್ಯೆ", "Broken screen replacement, flicker & hinge care", "ಸ್ಕ್ರೀನ್ ಬದಲಾವಣೆ ಮತ್ತು ಡಿಸ್ಪ್ಲೇ ರಿಪೇರಿ"),
        ServiceCategoryItem("srv_keyboard", "Laptop", "Keyboard Problems", "ಕೀಬೋರ್ಡ್ ಸಮಸ್ಯೆ", "Stuck keys or internal laptop keyboard replacement", "ಲ್ಯಾಪ್‌ಟಾಪ್ ಕೀಬೋರ್ಡ್ ಬದಲಾವಣೆ"),
        ServiceCategoryItem("srv_battery", "Laptop", "Battery Replacement", "ಬ್ಯಾಟರಿ ಬದಲಾವಣೆ", "Genuine compatible battery health check & swap", "ಲ್ಯಾಪ್‌ಟಾಪ್ ಬ್ಯಾಟರಿ ಪರೀಕ್ಷೆ ಮತ್ತು ಬದಲಾವಣೆ"),
        ServiceCategoryItem("srv_motherboard", "Desktop / Laptop", "Motherboard Problems", "ಮದರ್‌ಬೋರ್ಡ್ ಸಮಸ್ಯೆ", "Chip-level & board diagnostics with approval quote", "ಮದರ್‌ಬೋರ್ಡ್ ತಪಾಸಣೆ ಮತ್ತು ದರ ಮಾಹಿತಿ"),
        ServiceCategoryItem("srv_hardware_replace", "Desktop / Laptop", "Hardware Replacement", "ಹಾರ್ಡ್‌ವೇರ್ ಬದಲಾವಣೆ", "Fan, thermal paste, SMPS, hinge & ports", "ಫ್ಯಾನ್, SMPS, ಹಿಂಜ್ ಮತ್ತು ಪೋರ್ಟ್ ರಿಪೇರಿ"),
        ServiceCategoryItem("srv_data_recovery", "Storage / PC", "Data Recovery Enquiry", "ಡೇಟಾ ರಿಕವರಿ ವಿಚಾರಣೆ", "Careful assessment for deleted or failing drives", "ಕಳೆದುಹೋದ ಫೈಲ್‌ಗಳ ಮರುಪಡೆಯುವಿಕೆ"),
        ServiceCategoryItem("srv_formatting", "Desktop / Laptop", "Formatting & Backup", "ಫಾರ್ಮ್ಯಾಟಿಂಗ್ ಮತ್ತು ಬ್ಯಾಕಪ್", "Safe data backup before fresh system reset", "ಡೇಟಾ ಬ್ಯಾಕಪ್ ಸಹಿತ ಸಿಸ್ಟಮ್ ಫಾರ್ಮ್ಯಾಟ್"),
        ServiceCategoryItem("srv_printer", "Printer", "Printer Installation & Repair", "ಪ್ರಿಂಟರ್ ಸೆಟಪ್ ಮತ್ತು ರಿಪೇರಿ", "Paper jam, ink tank, Wi-Fi & driver setup", "ಇಂಕ್ ಟ್ಯಾಂಕ್, ವೈ-ಫೈ ಮತ್ತು ಪ್ರಿಂಟರ್ ರಿಪೇರಿ", isHighDemand = true),
        ServiceCategoryItem("srv_networking", "Network", "Networking & LAN Setup", "ನೆಟ್‌ವರ್ಕಿಂಗ್ ಮತ್ತು LAN", "Office cabling, router, switch & file sharing", "ಆಫೀಸ್ LAN ಕೇಬಲ್ ಮತ್ತು ರೂಟರ್ ಸೆಟಪ್"),
        ServiceCategoryItem("srv_wifi", "Network", "Wi-Fi Troubleshooting", "ವೈ-ಫೈ ಸಮಸ್ಯೆ ಪರಿಹಾರ", "Coverage extension, mesh & speed diagnostics", "ವೈ-ಫೈ ಸಿಗ್ನಲ್ ಮತ್ತು ವೇಗದ ಸಮಸ್ಯೆ ಪರಿಹಾರ"),
        ServiceCategoryItem("srv_cctv_repair", "CCTV", "CCTV Service & Maintenance", "CCTV ಸರ್ವೀಸ್ ಮತ್ತು ರಿಪೇರಿ", "Camera offline, DVR/NVR HDD & mobile view fix", "ಕ್ಯಾಮೆರಾ, DVR ಮತ್ತು ಮೊಬೈಲ್ ವ್ಯೂ ರಿಪೇರಿ"),
        ServiceCategoryItem("srv_maintenance", "All", "Preventive Maintenance", "ನಿಯಮಿತ ನಿರ್ವಹಣೆ", "Dust cleaning, thermal check & health report", "ಧೂಳು ಸ್ವಚ್ಛತೆ ಮತ್ತು ಆರೋಗ್ಯ ತಪಾಸಣೆ"),
        ServiceCategoryItem("srv_amc", "Business / School", "Annual Maintenance Contracts (AMC)", "ವಾರ್ಷಿಕ ನಿರ್ವಹಣೆ ಒಪ್ಪಂದ (AMC)", "Dedicated IT support for offices, shops & schools", "ಕಚೇರಿ, ಅಂಗಡಿ ಮತ್ತು ಶಾಲೆಗಳಿಗೆ ವಾರ್ಷಿಕ ಸೇವೆ"),
        ServiceCategoryItem("srv_it_support", "All", "General IT Consultation", "ಸಾಮಾನ್ಯ ತಾಂತ್ರಿಕ ಸಲಹೆ", "Pre-purchase advice, office setup & upgrades", "ಖರೀದಿ ಪೂರ್ವ ಸಲಹೆ ಮತ್ತು ಕಚೇರಿ ಸೆಟಪ್")
    )

    // Reference catalog items without invented prices or fake stock counts (priceInr = null until admin confirms)
    val referenceProducts: List<ProductItem> = listOf(
        ProductItem(
            id = "prod_pc_office",
            name = "CYBERTECH Study & Office Desktop",
            nameKn = "ಸೈಬರ್‌ಟೆಕ್ ಅಧ್ಯಯನ ಮತ್ತು ಆಫೀಸ್ ಡೆಸ್ಕ್‌ಟಾಪ್",
            brand = "Custom Built (Intel / AMD)",
            model = "CT-GOKAK-ECO",
            category = ProductCategory.DESKTOP,
            simpleSummaryEn = "Reliable desktop for online classes, Tally, MS Office, and home use.",
            simpleSummaryKn = "ಆನ್‌ಲೈನ್ ಕ್ಲಾಸ್, ಟ್ಯಾಲಿ, MS ಆಫೀಸ್ ಮತ್ತು ಮನೆ ಬಳಕೆಗೆ ಉತ್ತಮ ಡೆಸ್ಕ್‌ಟಾಪ್.",
            specs = mapOf(
                "Processor" to "Intel Core i3 / AMD Ryzen 3-5 APU",
                "RAM" to "8 GB / 16 GB DDR4",
                "Storage" to "512 GB NVMe SSD",
                "Connectivity" to "Gigabit LAN, HDMI, USB 3.2"
            ),
            isFeatured = true
        ),
        ProductItem(
            id = "prod_pc_pro",
            name = "CYBERTECH Creator & Coding Workstation",
            nameKn = "ಸೈಬರ್‌ಟೆಕ್ ಕ್ರಿಯೇಟರ್ ಮತ್ತು ಕೋಡಿಂಗ್ ಪಿಸಿ",
            brand = "Custom Built",
            model = "CT-GOKAK-PRO",
            category = ProductCategory.DESKTOP,
            simpleSummaryEn = "High-speed PC for programming, design, video editing, and multitasking.",
            simpleSummaryKn = "ಪ್ರೋಗ್ರಾಮಿಂಗ್, ವಿಡಿಯೋ ಎಡಿಟಿಂಗ್ ಮತ್ತು ಗ್ರಾಫಿಕ್ ಡಿಸೈನ್‌ಗೆ ವೇಗದ ಕಂಪ್ಯೂಟರ್.",
            specs = mapOf(
                "Processor" to "Intel Core i5/i7 or AMD Ryzen 5/7",
                "RAM" to "16 GB / 32 GB DDR5",
                "Storage" to "1 TB NVMe Gen4 SSD",
                "Graphics" to "Dedicated NVIDIA RTX Series Option"
            ),
            isFeatured = true
        ),
        ProductItem(
            id = "prod_ssd_nvme",
            name = "NVMe M.2 Gen4 SSD Upgrade Kit",
            nameKn = "NVMe M.2 SSD ಅಪ್‌ಗ್ರೇಡ್",
            brand = "Crucial / WD / Kingston / Samsung",
            model = "256GB / 512GB / 1TB",
            category = ProductCategory.STORAGE,
            simpleSummaryEn = "Dramatically boosts boot time and app speed on older laptops & desktops.",
            simpleSummaryKn = "ನಿಧಾನವಾಗಿರುವ ಲ್ಯಾಪ್‌ಟಾಪ್ ಮತ್ತು ಕಂಪ್ಯೂಟರ್ ವೇಗವನ್ನು ಹಲವು ಪಟ್ಟು ಹೆಚ್ಚಿಸುತ್ತದೆ.",
            specs = mapOf(
                "Form Factor" to "M.2 2280 NVMe / 2.5\" SATA",
                "Capacities" to "256 GB, 512 GB, 1 TB",
                "Service" to "Optional OS & data migration available"
            ),
            isFeatured = true
        ),
        ProductItem(
            id = "prod_ram_ddr",
            name = "Desktop & Laptop RAM Memory Module",
            nameKn = "ಡೆಸ್ಕ್‌ಟಾಪ್ ಮತ್ತು ಲ್ಯಾಪ್‌ಟಾಪ್ RAM",
            brand = "Crucial / Corsair / Kingston",
            model = "DDR4 / DDR5 8GB–32GB",
            category = ProductCategory.RAM,
            simpleSummaryEn = "Smooth multitasking without hanging during browser, Tally, or coding work.",
            simpleSummaryKn = "ಹ್ಯಾಂಗ್ ಆಗದೆ ಹಲವು ಕೆಲಸಗಳನ್ನು ಒಟ್ಟಿಗೆ ಮಾಡಲು RAM ಅಪ್‌ಗ್ರೇಡ್.",
            specs = mapOf(
                "Types" to "DDR4 3200MHz & DDR5 4800/5600MHz",
                "Form Factors" to "UDIMM (Desktop) & SO-DIMM (Laptop)"
            )
        ),
        ProductItem(
            id = "prod_monitor_ips",
            name = "Full HD IPS Monitor (22\" / 24\" / 27\")",
            nameKn = "ಫುಲ್ HD IPS ಮಾನಿಟರ್",
            brand = "Dell / LG / Samsung / BenQ",
            model = "FHD 75Hz–100Hz IPS",
            category = ProductCategory.MONITORS,
            simpleSummaryEn = "Eye-care anti-glare display for office, billing counters, and study.",
            simpleSummaryKn = "ಕಣ್ಣುಗಳಿಗೆ ಹಿತಕರವಾದ ಸ್ಪಷ್ಟ ಡಿಸ್ಪ್ಲೇ — ಕಚೇರಿ ಮತ್ತು ಅಧ್ಯಯನಕ್ಕೆ.",
            specs = mapOf(
                "Panel" to "IPS Full HD (1920x1080)",
                "Ports" to "HDMI + VGA / DisplayPort"
            )
        ),
        ProductItem(
            id = "prod_printer_inktank",
            name = "All-in-One Ink Tank Wi-Fi Printer",
            nameKn = "ಆಲ್-ಇನ್-ಒನ್ ಇಂಕ್ ಟ್ಯಾಂಕ್ ವೈ-ಫೈ ಪ್ರಿಂಟರ್",
            brand = "Epson / HP / Canon",
            model = "Print • Scan • Copy",
            category = ProductCategory.PRINTERS,
            simpleSummaryEn = "Low-cost per page printing for shops, schools, and home offices.",
            simpleSummaryKn = "ಕಡಿಮೆ ವೆಚ್ಚದ ಪ್ರಿಂಟ್, ಸ್ಕ್ಯಾನ್ ಮತ್ತು ಕಾಪಿ ಸೌಲಭ್ಯ.",
            specs = mapOf(
                "Functions" to "Print, Scan, Copy",
                "Connectivity" to "USB + Wi-Fi Direct"
            )
        ),
        ProductItem(
            id = "prod_gpu_rtx",
            name = "Dedicated NVIDIA / AMD Graphics Card",
            nameKn = "ಡೆಡಿಕೇಟೆಡ್ ಗ್ರಾಫಿಕ್ಸ್ ಕಾರ್ಡ್",
            brand = "NVIDIA GeForce / AMD Radeon",
            model = "RTX 3050 / 4060 / 4070 Series",
            category = ProductCategory.GPU,
            simpleSummaryEn = "For 3D rendering, CAD, video editing, AI workloads, and gaming.",
            simpleSummaryKn = "ವೀಡಿಯೊ ಎಡಿಟಿಂಗ್, 3D ಡಿಸೈನ್ ಮತ್ತು ಗೇಮಿಂಗ್‌ಗಾಗಿ ಗ್ರಾಫಿಕ್ಸ್ ಕಾರ್ಡ್.",
            specs = mapOf(
                "Interface" to "PCIe 4.0 x16",
                "Note" to "PSU wattage & cabinet clearance checked before installation"
            )
        ),
        ProductItem(
            id = "prod_router_wifi",
            name = "Dual-Band Wi-Fi Router & Mesh System",
            nameKn = "ಡ್ಯುಯಲ್-ಬ್ಯಾಂಡ್ ವೈ-ಫೈ ರೂಟರ್",
            brand = "TP-Link / D-Link / Asus",
            model = "AC1200 / AX1800 Wi-Fi 6",
            category = ProductCategory.NETWORKING,
            simpleSummaryEn = "Strong wireless coverage for multi-room homes, shops, and offices.",
            simpleSummaryKn = "ಮನೆ ಮತ್ತು ಕಚೇರಿಗೆ ವೇಗದ ಮತ್ತು ಸ್ಥಿರ ವೈ-ಫೈ ಸಂಪರ್ಕ.",
            specs = mapOf(
                "Bands" to "2.4 GHz + 5 GHz Dual-Band",
                "Setup" to "On-site router & range configuration available"
            )
        ),
        ProductItem(
            id = "prod_kb_mouse",
            name = "Wired & Wireless Keyboard + Mouse Combo",
            nameKn = "ಕೀಬೋರ್ಡ್ ಮತ್ತು ಮೌಸ್ ಸೆಟ್",
            brand = "Logitech / Dell / HP",
            model = "Office & Ergonomic Series",
            category = ProductCategory.PERIPHERALS,
            simpleSummaryEn = "Durable spill-resistant keyboard and smooth optical mouse.",
            simpleSummaryKn = "ದೀರ್ಘ ಬಾಳಿಕೆಯ ಕೀಬೋರ್ಡ್ ಮತ್ತು ಮೌಸ್.",
            specs = mapOf("Interface" to "USB / 2.4GHz Wireless Receiver")
        ),
        ProductItem(
            id = "prod_ups_backup",
            name = "Desktop UPS Power Backup & Surge Guard",
            nameKn = "ಡೆಸ್ಕ್‌ಟೆಕ್ UPS ಪವರ್ ಬ್ಯಾಕಪ್",
            brand = "APC / Microtek / Zebronics",
            model = "600VA / 1000VA",
            category = ProductCategory.ACCESSORIES,
            simpleSummaryEn = "Protects your PC & data during sudden power cuts in Gokak.",
            simpleSummaryKn = "ವಿದ್ಯುತ್ ಕಡಿತದ ಸಮಯದಲ್ಲಿ ಕಂಪ್ಯೂಟರ್ ಮತ್ತು ಡೇಟಾ ರಕ್ಷಣೆಗೆ UPS.",
            specs = mapOf("Capacity" to "600VA (Basic PC) / 1000VA+ (Workstation)")
        ),
        ProductItem(
            id = "prod_cpu_comp",
            name = "Motherboard, Processor & SMPS Components",
            nameKn = "ಮದರ್‌ಬೋರ್ಡ್, ಪ್ರೊಸೆಸರ್ ಮತ್ತು SMPS",
            brand = "Intel / AMD / ASUS / Gigabyte / MSI",
            model = "Genuine Box-Pack Components",
            category = ProductCategory.COMPONENTS,
            simpleSummaryEn = "Individual compatible PC parts for upgrades or custom builds.",
            simpleSummaryKn = "ಕಂಪ್ಯೂಟರ್ ಅಪ್‌ಗ್ರೇಡ್ ಮತ್ತು ಕಸ್ಟಮ್ ಬಿಲ್ಡ್‌ಗೆ ಅಸಲಿ ಭಾಗಗಳು.",
            specs = mapOf("Verification" to "Socket, chipset & warranty verified prior to billing")
        ),
        ProductItem(
            id = "prod_cctv_kit",
            name = "HD & IP Surveillance Camera Units",
            nameKn = "HD ಮತ್ತು IP ಸಿಸಿಟಿವಿ ಕ್ಯಾಮೆರಾಗಳು",
            brand = "Hikvision / CP Plus / Dahua",
            model = "Dome / Bullet / PTZ / Wi-Fi",
            category = ProductCategory.CCTV,
            simpleSummaryEn = "Clear day & night monitoring with mobile app viewing setup.",
            simpleSummaryKn = "ಮೊಬೈಲ್ ಫೋನ್‌ನಲ್ಲಿ ನೇರವಾಗಿ ನೋಡುವ ಸೌಲಭ್ಯವಿರುವ ಕ್ಯಾಮೆರಾಗಳು.",
            specs = mapOf("Options" to "2MP, 4MP, 5MP • Color Night Vision • Audio")
        )
    )

    val referenceLaptops: List<LaptopItem> = listOf(
        LaptopItem(
            id = "lap_student_1",
            brand = "HP / Lenovo / Dell",
            model = "Student Everyday 15.6\" (i3 / Ryzen 3)",
            category = LaptopUsageCategory.STUDENT,
            processor = "Intel Core i3 / AMD Ryzen 3",
            generation = "12th / 13th Gen or Ryzen 7000 Series",
            ram = "8 GB DDR4/LPDDR5",
            ssd = "512 GB NVMe SSD",
            display = "15.6\" Full HD Anti-Glare",
            graphics = "Integrated Graphics",
            os = "Windows 11 Home",
            battery = "Multi-hour study battery + fast charge",
            simpleTipEn = "Ideal for school/college notes, online classes, projects, and browsing.",
            simpleTipKn = "ಶಾಲೆ/ಕಾಲೇಜು ಅಧ್ಯಯನ, ಆನ್‌ಲೈನ್ ಕ್ಲಾಸ್ ಮತ್ತು ಪ್ರಾಜೆಕ್ಟ್‌ಗಳಿಗೆ ಉತ್ತಮ."
        ),
        LaptopItem(
            id = "lap_office_1",
            brand = "Dell / HP / Asus",
            model = "Office & Tally Essential (i5 / Ryzen 5)",
            category = LaptopUsageCategory.OFFICE,
            processor = "Intel Core i5 / AMD Ryzen 5",
            generation = "13th Gen / Ryzen 5000–7000",
            ram = "16 GB RAM",
            ssd = "512 GB NVMe SSD",
            display = "15.6\" FHD IPS",
            graphics = "Integrated Intel Iris Xe / Radeon",
            os = "Windows 11 + Office Options",
            battery = "Full-day business portability",
            simpleTipEn = "Smooth for Tally Prime, billing, Excel sheets, and office multitasking.",
            simpleTipKn = "ಟ್ಯಾಲಿ, ಬಿಲ್ಲಿಂಗ್, ಎಕ್ಸೆಲ್ ಮತ್ತು ಆಫೀಸ್ ಕೆಲಸಗಳಿಗೆ ವೇಗವಾದ ಲ್ಯಾಪ್‌ಟಾಪ್."
        ),
        LaptopItem(
            id = "lap_business_1",
            brand = "Lenovo ThinkPad / Dell Latitude / HP ProBook",
            model = "Business Reliability Series",
            category = LaptopUsageCategory.BUSINESS,
            processor = "Intel Core i5 / Core Ultra 5",
            generation = "13th Gen / Series 1",
            ram = "16 GB Dual-Channel",
            ssd = "512 GB / 1 TB Gen4 SSD",
            display = "14\" FHD IPS Anti-Glare",
            graphics = "Integrated Graphics",
            os = "Windows 11 Pro",
            battery = "Extended travel battery",
            simpleTipEn = "Strong hinges, spill-resistant keyboard, lightweight for business travel.",
            simpleTipKn = "ಬಲವಾದ ಬಾಡಿ, ಪ್ರಯಾಣಕ್ಕೆ ಹಗುರ ಮತ್ತು ವ್ಯಾಪಾರ ಬಳಕೆಗೆ ವಿಶ್ವಾಸಾರ್ಹ."
        ),
        LaptopItem(
            id = "lap_coding_1",
            brand = "ASUS / Lenovo / HP",
            model = "Developer & Engineering Pro",
            category = LaptopUsageCategory.PROGRAMMING,
            processor = "Intel Core i5/i7 H-Series or Ryzen 7",
            generation = "13th / 14th Gen",
            ram = "16 GB – 32 GB RAM",
            ssd = "512 GB / 1 TB NVMe SSD",
            display = "14\" or 15.6\" FHD+ IPS",
            graphics = "Integrated / Entry RTX Option",
            os = "Windows 11 / Dual-Boot Linux Ready",
            battery = "High-capacity battery",
            simpleTipEn = "Runs Android Studio, VS Code, Docker, and heavy compilation smoothly.",
            simpleTipKn = "ಕೋಡಿಂಗ್, ಸಾಫ್ಟ್‌ವೇರ್ ಅಭಿವೃದ್ಧಿ ಮತ್ತು ಎಂಜಿನಿಯರಿಂಗ್ ವಿದ್ಯಾರ್ಥಿಗಳಿಗೆ ಸೂಕ್ತ."
        ),
        LaptopItem(
            id = "lap_design_1",
            brand = "ASUS Vivobook Pro / HP Envy / Lenovo IdeaPad Pro",
            model = "Creator & Graphic Design 100% sRGB",
            category = LaptopUsageCategory.DESIGN,
            processor = "Intel Core i7 / Ryzen 7",
            generation = "13th / 14th Gen",
            ram = "16 GB / 32 GB",
            ssd = "1 TB NVMe SSD",
            display = "15.6\" / 16\" 100% sRGB / OLED",
            graphics = "NVIDIA GeForce RTX 3050 / 4050",
            os = "Windows 11",
            battery = "High-output adapter + battery",
            simpleTipEn = "Color-accurate display for Photoshop, CorelDRAW, Premiere Pro & Canva.",
            simpleTipKn = "ಫೋಟೋಶಾಪ್, ಕೋರಲ್‌ಡ್ರಾ ಮತ್ತು ವಿಡಿಯೋ ಎಡಿಟಿಂಗ್‌ಗೆ ನಿಖರ ಬಣ್ಣದ ಸ್ಕ್ರೀನ್."
        ),
        LaptopItem(
            id = "lap_gaming_1",
            brand = "ASUS TUF / Lenovo LOQ / HP Victus / Acer Nitro",
            model = "Gaming & High-FPS RTX Series",
            category = LaptopUsageCategory.GAMING,
            processor = "Intel Core i5/i7 HX or Ryzen 7 HS",
            generation = "13th / 14th Gen",
            ram = "16 GB DDR5",
            ssd = "512 GB / 1 TB Gen4 SSD",
            display = "15.6\" FHD 144Hz IPS",
            graphics = "NVIDIA GeForce RTX 4050 / 4060",
            os = "Windows 11",
            battery = "Dual-fan thermal cooling system",
            simpleTipEn = "High refresh rate display and dedicated RTX graphics for gaming & 3D.",
            simpleTipKn = "ಹೈ-ಸ್ಪೀಡ್ ಗೇಮಿಂಗ್ ಮತ್ತು 3D ಗ್ರಾಫಿಕ್ಸ್‌ಗಾಗಿ 144Hz ಡಿಸ್ಪ್ಲೇ ಮತ್ತು RTX ಕಾರ್ಡ್."
        ),
        LaptopItem(
            id = "lap_home_1",
            brand = "HP / Dell / Acer",
            model = "Home & Family All-Rounder",
            category = LaptopUsageCategory.HOME,
            processor = "Intel Core i3 / Ryzen 3",
            generation = "12th / 13th Gen",
            ram = "8 GB RAM",
            ssd = "512 GB SSD",
            display = "15.6\" FHD Clear View",
            graphics = "Integrated Graphics",
            os = "Windows 11",
            battery = "Everyday home battery",
            simpleTipEn = "Easy and dependable for family browsing, banking, bills, and learning.",
            simpleTipKn = "ಮನೆಯ ಎಲ್ಲರ ಬಳಕೆಗೆ, ಬ್ಯಾಂಕಿಂಗ್ ಮತ್ತು ಆನ್‌ಲೈನ್ ಕೆಲಸಗಳಿಗೆ ಸರಳ ಲ್ಯಾಪ್‌ಟಾಪ್."
        ),
        LaptopItem(
            id = "lap_workstation_1",
            brand = "Dell Precision / Lenovo ThinkPad P / HP ZBook",
            model = "CAD, Architecture & AI Workstation",
            category = LaptopUsageCategory.WORKSTATION,
            processor = "Intel Core i7/i9 or Ultra 7/9",
            generation = "Latest Pro Platform",
            ram = "32 GB / 64 GB DDR5",
            ssd = "1 TB / 2 TB PCIe Gen4 SSD",
            display = "16\" QHD+ Color Calibrated",
            graphics = "NVIDIA RTX Ada / RTX 4070",
            os = "Windows 11 Pro",
            battery = "Workstation thermal chassis",
            simpleTipEn = "Built for AutoCAD, Revit, SolidWorks, 4K rendering & AI workflows.",
            simpleTipKn = "ಆಟೋಕ್ಯಾಡ್, 3D ಆರ್ಕಿಟೆಕ್ಚರ್ ಮತ್ತು ಭಾರೀ ಎಂಜಿನಿಯರಿಂಗ್ ಕೆಲಸಗಳಿಗೆ."
        )
    )

    val cctvPackages: List<CctvPackageItem> = listOf(
        CctvPackageItem(
            id = "cctv_2cam",
            titleEn = "2-Camera Basic Shop / Home Package",
            titleKn = "2-ಕ್ಯಾಮೆರಾ ಬೇಸಿಕ್ ಮನೆ / ಅಂಗಡಿ ಪ್ಯಾಕೇಜ್",
            cameraCountLabel = "2 Cameras",
            category = CctvCategory.INDOOR,
            resolution = "2MP Full HD / 4MP Option",
            audioSupport = "Built-in Mic Option Available",
            motionDetection = "Smart Motion Alerts on Mobile",
            nightVision = "IR / Color Night Vision up to 20–30m",
            storageSupport = "4-Ch DVR/NVR + Surveillance HDD",
            mobileViewing = "Android & iOS Live View App Setup",
            suitability = "Small shops, home entrance, clinic reception",
            installationNotes = "Includes wiring assessment, angle calibration & mobile setup"
        ),
        CctvPackageItem(
            id = "cctv_4cam",
            titleEn = "4-Camera Home & Retail Package",
            titleKn = "4-ಕ್ಯಾಮೆರಾ ಮನೆ ಮತ್ತು ಅಂಗಡಿ ಪ್ಯಾಕೇಜ್",
            cameraCountLabel = "4 Cameras",
            category = CctvCategory.NIGHT_VISION,
            resolution = "2MP / 5MP HD or IP Options",
            audioSupport = "Audio Recording Option",
            motionDetection = "Zone Intrusion & Motion Alert",
            nightVision = "24/7 Color Night Vision / Smart IR",
            storageSupport = "4-Ch DVR/NVR + 1TB/2TB Surveillance Drive",
            mobileViewing = "Multi-phone Live & Playback View",
            suitability = "Independent homes, jewellery/grocery shops, offices",
            installationNotes = "Indoor dome + weatherproof IP67 outdoor bullet mix"
        ),
        CctvPackageItem(
            id = "cctv_8cam",
            titleEn = "8-Camera Business & School Package",
            titleKn = "8-ಕ್ಯಾಮೆರಾ ವ್ಯಾಪಾರ ಮತ್ತು ಶಾಲೆ ಪ್ಯಾಕೇಜ್",
            cameraCountLabel = "8 Cameras",
            category = CctvCategory.IP,
            resolution = "2MP / 4MP / 5MP IP PoE or HD",
            audioSupport = "Two-way / Mic Options",
            motionDetection = "Human / Vehicle Smart Detection",
            nightVision = "Long-Range 30–50m Night Vision",
            storageSupport = "8-Ch NVR/DVR + High-Retention HDD",
            mobileViewing = "Central Monitor + Remote Phone App",
            suitability = "Schools, warehouses, petrol bunks, showrooms, apartments",
            installationNotes = "Structured cabling, rack/box safety & UPS backup option"
        ),
        CctvPackageItem(
            id = "cctv_custom",
            titleEn = "Advanced Custom Surveillance & PTZ",
            titleKn = "ಕಸ್ಟಮ್ ಸಿಸಿಟಿವಿ ಮತ್ತು PTZ 360°",
            cameraCountLabel = "Custom (10–32+)",
            category = CctvCategory.PTZ,
            resolution = "4MP / 4K IP + Optical Zoom PTZ",
            audioSupport = "Full Audio & Siren Deterrence Options",
            motionDetection = "Perimeter AI Alerts & Auto-Tracking",
            nightVision = "Starlight / Dual-Light Night Vision",
            storageSupport = "16/32-Ch NVR + Redundant Storage",
            mobileViewing = "Dedicated Guard Monitor + Owner Mobile App",
            suitability = "Factories, cold storages, large campuses, farmhouses",
            installationNotes = "Site inspection in Gokak & nearby villages before final quote"
        )
    )

    val referenceTechUpdates: List<TechUpdateItem> = listOf(
        TechUpdateItem(
            id = "upd_1",
            topic = "AI PCs & Processors",
            headlineEn = "Intel Core Ultra (Series 2) & AMD Ryzen AI Processors: What Gokak Buyers Should Know",
            headlineKn = "ಹೊಸ Intel Core Ultra ಮತ್ತು AMD Ryzen ಪ್ರೊಸೆಸರ್‌ಗಳು: ಖರೀದಿ ಸಲಹೆ",
            summaryEn = "Modern laptops and desktops now feature dedicated NPUs for faster battery efficiency and local AI tools, while Gen 12/13/14 and Ryzen 5000/7000 remain strong value choices.",
            summaryKn = "ಹೊಸ ಪ್ರೊಸೆಸರ್‌ಗಳು ಕಡಿಮೆ ಬ್ಯಾಟರಿ ಖರ್ಚಿನಲ್ಲಿ ವೇಗದ ಕೆಲಸ ಮಾಡುತ್ತವೆ. ವಿದ್ಯಾರ್ಥಿ ಮತ್ತು ಆಫೀಸ್ ಬಳಕೆಗೆ ಸರಿಯಾದ ಆಯ್ಕೆ ಮಾಡುವುದು ಮುಖ್ಯ.",
            technicalDetailEn = "Key takeaway: Prioritize 16 GB RAM and NVMe SSD before spending extra on top-tier CPUs for everyday office/study tasks.",
            publishedDate = "2026-11-20",
            sourceName = "Intel & AMD Official Product Briefs",
            indiaAvailability = "Available via authorized Indian distributors — ask CYBERTECH for current models.",
            linkedActionRoute = "laptops"
        ),
        TechUpdateItem(
            id = "upd_2",
            topic = "SSD & Storage",
            headlineEn = "Why Upgrading an Old HDD Laptop or PC to NVMe/SATA SSD Makes It Feel New",
            headlineKn = "ಹಳೆಯ ಕಂಪ್ಯೂಟರ್ ವೇಗ ಹೆಚ್ಚಿಸಲು SSD ಅಪ್‌ಗ್ರೇಡ್ ಏಕೆ ಅತ್ಯುತ್ತಮ?",
            summaryEn = "Instead of replacing a slow 4–6 year old desktop or laptop, switching the boot drive to an SSD cuts Windows startup from 90 seconds to under 15 seconds.",
            summaryKn = "ಹಳೆಯ ಕಂಪ್ಯೂಟರ್ ನಿಧಾನವಾಗಿದ್ದರೆ ಹೊಸದು ಕೊಳ್ಳುವ ಬದಲು SSD ಅಳವಡಿಸುವುದರಿಂದ 5 ಪಟ್ಟು ವೇಗ ಸಿಗುತ್ತದೆ.",
            technicalDetailEn = "SATA III SSDs reach ~550 MB/s while PCIe Gen4 NVMe drives exceed 3,500–7,000 MB/s compared to ~100 MB/s on mechanical HDDs.",
            publishedDate = "2026-11-15",
            sourceName = "CYBERTECH Service Centre Advisory",
            indiaAvailability = "Widely available in 256 GB, 512 GB, and 1 TB capacities.",
            linkedActionRoute = "services"
        ),
        TechUpdateItem(
            id = "upd_3",
            topic = "CCTV Technology",
            headlineEn = "Smart Color Night Vision vs Traditional IR Cameras for Shops & Homes",
            headlineKn = "ಅಂಗಡಿ ಮತ್ತು ಮನೆಗೆ ಕಲರ್ ನೈಟ್ ವಿಷನ್ CCTV ಏಕೆ ಉಪಯುಕ್ತ?",
            summaryEn = "Dual-light smart CCTV cameras stay discreet with infrared at night and switch to warm color illumination only when human motion is detected.",
            summaryKn = "ರಾತ್ರಿ ವೇಳೆ ಸ್ಪಷ್ಟ ಬಣ್ಣದ ದೃಶ್ಯ ಮತ್ತು ಚಲನೆ ಪತ್ತೆಯಾದಾಗ ಮೊಬೈಲ್‌ಗೆ ಎಚ್ಚರಿಕೆ ನೀಡುವ ಹೊಸ ಕ್ಯಾಮೆರಾಗಳು.",
            technicalDetailEn = "Compare 2MP/4MP/5MP bitrate, H.265+ storage savings, and PoE IP vs HD-TVI coaxial cabling based on site distance.",
            publishedDate = "2026-11-10",
            sourceName = "Surveillance Standards Guide",
            indiaAvailability = "Available for site survey & installation across Gokak.",
            linkedActionRoute = "cctv"
        ),
        TechUpdateItem(
            id = "upd_4",
            topic = "Cybersecurity & Windows",
            headlineEn = "Protect Business Billing PCs: Essential Backup & Windows Security Checklist",
            headlineKn = "ವ್ಯಾಪಾರ ಮತ್ತು ಬಿಲ್ಲಿಂಗ್ ಕಂಪ್ಯೂಟರ್ ಸುರಕ್ಷತೆಗೆ 4 ಮುಖ್ಯ ಕ್ರಮಗಳು",
            summaryEn = "Regular Tally/billing backups, genuine Windows security updates, UPS surge protection, and avoiding unknown USB drives prevent costly downtime.",
            summaryKn = "ಟ್ಯಾಲಿ ಬ್ಯಾಕಪ್, ವಿಂಡೋಸ್ ಅಪ್‌ಡೇಟ್ ಮತ್ತು UPS ಬಳಕೆಯಿಂದ ಡೇಟಾ ನಷ್ಟ ತಡೆಯಬಹುದು.",
            technicalDetailEn = "Follow 3-2-1 backup rule and schedule periodic SSD health SMART checks at CYBERTECH Service Centre.",
            publishedDate = "2026-11-05",
            sourceName = "CYBERTECH IT Support Desk",
            indiaAvailability = "Book a preventive checkup anytime.",
            linkedActionRoute = "services"
        )
    )

    val defaultBanners: List<PromotionBanner> = listOf(
        PromotionBanner(
            id = "promo_service",
            titleEn = "Same-Day PC & Laptop Diagnosis in Gokak",
            titleKn = "ಗೋಕಾಕದಲ್ಲಿ ವೇಗದ ಕಂಪ್ಯೂಟರ್ ಮತ್ತು ಲ್ಯಾಪ್‌ಟಾಪ್ ತಪಾಸಣೆ",
            subtitleEn = "Transparent quotation before any chargeable repair.",
            subtitleKn = "ನಿಮ್ಮ ಒಪ್ಪಿಗೆಯ ನಂತರವೇ ಯಾವುದೇ ರಿಪೇರಿ ಕೆಲಸ ಪ್ರಾರಂಭ.",
            badge = "SERVICE FIRST",
            actionRoute = "services"
        ),
        PromotionBanner(
            id = "promo_builder",
            titleEn = "Custom PC Builder with Compatibility Check",
            titleKn = "ಹೊಂದಾಣಿಕೆ ಪರೀಕ್ಷೆಯೊಂದಿಗೆ ಕಸ್ಟಮ್ ಪಿಸಿ ಬಿಲ್ಡರ್",
            subtitleEn = "Build for Study, Office, Coding, Editing or Gaming.",
            subtitleKn = "ಅಧ್ಯಯನ, ಆಫೀಸ್, ಕೋಡಿಂಗ್ ಅಥವಾ ಗೇಮಿಂಗ್‌ಗೆ ಪಿಸಿ ವಿನ್ಯಾಸ.",
            badge = "PC BUILDER",
            actionRoute = "pc_builder"
        )
    )
}
