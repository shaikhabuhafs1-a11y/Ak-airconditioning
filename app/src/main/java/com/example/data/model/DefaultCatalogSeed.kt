package com.example.data.model

object DefaultCatalogSeed {
    val defaultCompanySettings = CompanySettings()

    val acTypes = listOf(
        "Split AC",
        "Window AC",
        "Cassette AC",
        "Tower AC",
        "VRF / VRV",
        "Ductable AC",
        "Commercial HVAC",
        "AMC Plan"
    )

    val timeSlots = listOf(
        "09:00 AM - 11:00 AM",
        "11:00 AM - 01:00 PM",
        "02:00 PM - 04:00 PM",
        "04:00 PM - 07:00 PM",
        "Emergency Express (Same Day)"
    )

    val serviceCategories = listOf(
        "All",
        "Installation",
        "Repair & Gas",
        "Cleaning & Servicing",
        "AMC",
        "Unit Specific",
        "Commercial HVAC"
    )

    val defaultServices: List<HvacService> = listOf(
        HvacService(
            id = "svc_ac_installation",
            title = "AC Installation",
            titleHi = "एसी इंस्टॉलेशन",
            category = "Installation",
            description = "Precision wall mounting, copper piping vacuuming, leak check & test run for Split and Window ACs.",
            descriptionHi = "स्प्लिट और विंडो एसी के लिए सटीक वॉल माउंटिंग, कॉपर पाइपिंग वैक्यूम और लीक टेस्ट।",
            basePriceInr = 1499,
            visitingChargeInr = 0,
            discountPercent = 0,
            gstPercent = 18,
            customChargeLabel = "Core cutting / extra copper pipe if required",
            customChargeInr = 0,
            active = true,
            commercialQuote = false,
            displayOrder = 1
        ),
        HvacService(
            id = "svc_ac_uninstallation",
            title = "AC Uninstallation",
            titleHi = "एसी अनइंस्टॉलेशन",
            category = "Installation",
            description = "Safe refrigerant pump-down, copper coil sealing, and damage-free dismantling for shifting.",
            descriptionHi = "सुरक्षित गैस पंप-डाउन, कॉपर कॉइल सीलिंग और बिना नुकसान के एसी उतारना।",
            basePriceInr = 799,
            visitingChargeInr = 0,
            discountPercent = 0,
            gstPercent = 18,
            active = true,
            commercialQuote = false,
            displayOrder = 2
        ),
        HvacService(
            id = "svc_ac_repair",
            title = "AC Repair",
            titleHi = "एसी रिपेयर",
            category = "Repair & Gas",
            description = "Complete fault diagnosis for cooling loss, water dripping, PCB errors, capacitor & fan motor issues.",
            descriptionHi = "कम कूलिंग, पानी टपकने, पीसीबी एरर, कैपेसिटर और फैन मोटर की जांच व मरम्मत।",
            basePriceInr = 299,
            visitingChargeInr = 249,
            discountPercent = 0,
            gstPercent = 18,
            active = true,
            commercialQuote = false,
            displayOrder = 3
        ),
        HvacService(
            id = "svc_ac_gas_refilling",
            title = "AC Gas Refilling",
            titleHi = "एसी गैस रिफिलिंग",
            category = "Repair & Gas",
            description = "Nitrogen pressure leak test, vacuuming & genuine R32 / R410A / R22 refrigerant top-up.",
            descriptionHi = "नाइट्रोजन लीक टेस्ट, वैक्यूम और असली R32 / R410A / R22 रेफ्रिजरेंट रिफिलिंग।",
            basePriceInr = 2499,
            visitingChargeInr = 0,
            discountPercent = 10,
            gstPercent = 18,
            active = true,
            commercialQuote = false,
            displayOrder = 4
        ),
        HvacService(
            id = "svc_ac_general_servicing",
            title = "AC General Servicing",
            titleHi = "एसी जनरल सर्विसिंग",
            category = "Cleaning & Servicing",
            description = "Filter & blower cleaning, drain tray flush, outdoor condenser wash & ampere check.",
            descriptionHi = "फिल्टर और ब्लोअर सफाई, ड्रेन ट्रे फ्लश, आउटडोर यूनिट धुलाई व एम्पीयर जांच।",
            basePriceInr = 599,
            visitingChargeInr = 0,
            discountPercent = 0,
            gstPercent = 18,
            active = true,
            commercialQuote = false,
            displayOrder = 5
        ),
        HvacService(
            id = "svc_ac_deep_cleaning",
            title = "AC Deep Cleaning",
            titleHi = "एसी डीप क्लीनिंग (फोम जेट)",
            category = "Cleaning & Servicing",
            description = "360° high-pressure foam jet pump wash with anti-drip jacket for cooling coils, fins & drain line.",
            descriptionHi = "वाटरप्रूफ जैकेट के साथ कॉइल, फिन्स और ड्रेन लाइन की 360° हाई-प्रेशर फोम जेट सफाई।",
            basePriceInr = 799,
            visitingChargeInr = 0,
            discountPercent = 10,
            gstPercent = 18,
            active = true,
            commercialQuote = false,
            displayOrder = 6
        ),
        HvacService(
            id = "svc_ac_maintenance",
            title = "AC Maintenance",
            titleHi = "एसी प्रिवेंटिव मेंटेनेंस",
            category = "Cleaning & Servicing",
            description = "Seasonal preventive health check, electrical terminal tightening, coil hygiene & airflow calibration.",
            descriptionHi = "सीजनल प्रिवेंटिव चेकअप, इलेक्ट्रिकल टर्मिनल जांच और एयरफ्लो कैलिब्रेशन।",
            basePriceInr = 699,
            visitingChargeInr = 0,
            discountPercent = 0,
            gstPercent = 18,
            active = true,
            commercialQuote = false,
            displayOrder = 7
        ),
        HvacService(
            id = "svc_amc_contract",
            title = "Annual Maintenance Contract (AMC)",
            titleHi = "वार्षिक रखरखाव अनुबंध (AMC)",
            category = "AMC",
            description = "Year-round scheduled servicing, priority breakdown support & zero inspection fees across Pune.",
            descriptionHi = "पूरे साल नियमित सर्विसिंग, प्राथमिकता ब्रेकडाउन सपोर्ट और शून्य विजिटिंग शुल्क।",
            basePriceInr = 2999,
            visitingChargeInr = 0,
            discountPercent = 0,
            gstPercent = 18,
            active = true,
            commercialQuote = false,
            displayOrder = 8
        ),
        HvacService(
            id = "svc_split_ac",
            title = "Split AC Services",
            titleHi = "स्प्लिट एसी सेवाएं",
            category = "Unit Specific",
            description = "Specialized service for Inverter & Non-Inverter Split ACs (1T, 1.5T, 2T) across all brands.",
            descriptionHi = "सभी ब्रांड के इन्वर्टर और नॉन-इन्वर्टर स्प्लिट एसी की विशेषज्ञ सर्विस व रिपेयर।",
            basePriceInr = 649,
            visitingChargeInr = 0,
            discountPercent = 0,
            gstPercent = 18,
            active = true,
            commercialQuote = false,
            displayOrder = 9
        ),
        HvacService(
            id = "svc_window_ac",
            title = "Window AC Services",
            titleHi = "विंडो एसी सेवाएं",
            category = "Unit Specific",
            description = "Complete pull-out jet wash, chassis rust protection, thermostat & compressor check for Window ACs.",
            descriptionHi = "विंडो एसी की पुल-आउट जेट क्लीनिंग, थर्मोस्टेट व कंप्रेसर जांच।",
            basePriceInr = 549,
            visitingChargeInr = 0,
            discountPercent = 0,
            gstPercent = 18,
            active = true,
            commercialQuote = false,
            displayOrder = 10
        ),
        HvacService(
            id = "svc_cassette_ac",
            title = "Cassette AC Services",
            titleHi = "कैसेट एसी सेवाएं",
            category = "Unit Specific",
            description = "4-way ceiling cassette chemical wash, condensate drain pump servicing & airflow balancing.",
            descriptionHi = "4-वे सीलिंग कैसेट एसी की केमिकल सफाई और कंडेनसेट ड्रेन पंप सर्विसिंग।",
            basePriceInr = 1499,
            visitingChargeInr = 0,
            discountPercent = 0,
            gstPercent = 18,
            active = true,
            commercialQuote = false,
            displayOrder = 11
        ),
        HvacService(
            id = "svc_tower_ac",
            title = "Tower AC Services",
            titleHi = "टावर एसी सेवाएं",
            category = "Unit Specific",
            description = "Floor-standing Tower AC deep coil servicing, blower motor cleaning & 3-phase check.",
            descriptionHi = "फ्लोर-स्टैंडिंग टावर एसी की डीप कॉइल सर्विसिंग, ब्लोअर सफाई और 3-फेज जांच।",
            basePriceInr = 1699,
            visitingChargeInr = 0,
            discountPercent = 0,
            gstPercent = 18,
            active = true,
            commercialQuote = false,
            displayOrder = 12
        ),
        HvacService(
            id = "svc_commercial_hvac",
            title = "Commercial HVAC Services",
            titleHi = "कमर्शियल HVAC सेवाएं",
            category = "Commercial HVAC",
            description = "Office, showroom, clinic & warehouse HVAC site survey, AHU maintenance & custom annual quotes.",
            descriptionHi = "ऑफिस, शोरूम, क्लिनिक और गोदाम के लिए कमर्शियल HVAC सर्वे व कोटेशन।",
            basePriceInr = 3999,
            visitingChargeInr = 499,
            discountPercent = 0,
            gstPercent = 18,
            active = true,
            commercialQuote = true,
            displayOrder = 13
        ),
        HvacService(
            id = "svc_vrf_vrv",
            title = "VRF / VRV Services",
            titleHi = "VRF / VRV सेवाएं",
            category = "Commercial HVAC",
            description = "Multi-zone VRF / VRV outdoor condenser diagnostics, Y-joint brazing & inverter board care.",
            descriptionHi = "मल्टी-जोन VRF / VRV सिस्टम डायग्नोस्टिक्स, Y-जॉइंट ब्रेजिंग और इन्वर्टर बोर्ड केयर।",
            basePriceInr = 4999,
            visitingChargeInr = 499,
            discountPercent = 0,
            gstPercent = 18,
            active = true,
            commercialQuote = true,
            displayOrder = 14
        ),
        HvacService(
            id = "svc_ductable_ac",
            title = "Ductable AC Services",
            titleHi = "डक्टेबल एसी सेवाएं",
            category = "Commercial HVAC",
            description = "Packaged & ducted split AC coil descaling, canvas duct inspection, damper & thermostat tuning.",
            descriptionHi = "डक्टेबल स्प्लिट एसी कॉइल डीस्केलिंग, डक्ट निरीक्षण और थर्मोस्टेट ट्यूनिंग।",
            basePriceInr = 2999,
            visitingChargeInr = 499,
            discountPercent = 0,
            gstPercent = 18,
            active = true,
            commercialQuote = true,
            displayOrder = 15
        )
    )

    val defaultAmcPlans: List<AmcPlan> = listOf(
        AmcPlan(
            id = "amc_silver_care",
            name = "Silver Shield AMC (1 AC)",
            nameHi = "सिल्वर शील्ड AMC (1 एसी)",
            priceInr = 2499,
            durationMonths = 12,
            servicesIncluded = 2,
            benefits = listOf(
                "2 scheduled Foam-Jet Deep Cleanings per year",
                "Zero visiting & inspection charges for breakdowns",
                "Priority 6-hour technician dispatch across Pune",
                "10% discount on spare parts & gas refilling"
            ),
            terms = "Covers labor & preventive maintenance for 1 residential Split or Window AC for 12 months. Spare parts and refrigerant charged separately at discounted rates.",
            active = true,
            displayOrder = 1
        ),
        AmcPlan(
            id = "amc_gold_comprehensive",
            name = "Gold Comprehensive AMC (1 AC)",
            nameHi = "गोल्ड कॉम्प्रिहेंसिव AMC (1 एसी)",
            priceInr = 4499,
            durationMonths = 12,
            servicesIncluded = 3,
            benefits = listOf(
                "3 scheduled Deep Cleanings + Monsoon Checkup",
                "Unlimited free breakdown visits (Zero call-out fee)",
                "Covers minor electricals, capacitors & drain pipe fixes",
                "20% discount on R32 / R410A refrigerant top-up"
            ),
            terms = "Covers 1 unit for 12 months including minor electrical parts (capacitor, sensors). Compressor & main inverter PCB replacement excluded.",
            active = true,
            displayOrder = 2
        ),
        AmcPlan(
            id = "amc_commercial_pro",
            name = "Commercial HVAC & VRF AMC",
            nameHi = "कमर्शियल HVAC व VRF AMC",
            priceInr = 12999,
            durationMonths = 12,
            servicesIncluded = 4,
            benefits = listOf(
                "Quarterly preventive maintenance for Offices & Showrooms",
                "Dedicated HVAC engineer & 4-hour SLA support",
                "Includes Cassette, Ductable & VRF/VRV health reports",
                "GST tax invoice & compliance logs included"
            ),
            terms = "Base starting package per commercial zone/unit cluster. Final contract customized after Pune site audit.",
            active = true,
            displayOrder = 3
        )
    )
}
