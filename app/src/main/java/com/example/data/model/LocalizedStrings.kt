package com.example.data.model

object LocalizedStrings {
    fun navHome(lang: AppLanguage) = if (lang == AppLanguage.HI) "होम" else "Home"
    fun navServices(lang: AppLanguage) = if (lang == AppLanguage.HI) "सेवाएं" else "Services"
    fun navTrack(lang: AppLanguage) = if (lang == AppLanguage.HI) "ट्रैक" else "Track"
    fun navAi(lang: AppLanguage) = if (lang == AppLanguage.HI) "AI मदद" else "AI Help"
    fun navAdmin(lang: AppLanguage) = if (lang == AppLanguage.HI) "एडमिन" else "Admin"

    fun heroBadge(lang: AppLanguage) =
        if (lang == AppLanguage.HI) "पुणे की विश्वसनीय HVAC सेवा" else "Pune's Trusted HVAC Specialists"

    fun heroTitle(lang: AppLanguage) =
        if (lang == AppLanguage.HI) "तेज़ कूलिंग, भरोसेमंद सेवा" else "Precision Cooling.\nDelivered at Your Door."

    fun heroSubtitle(lang: AppLanguage) =
        if (lang == AppLanguage.HI) "स्प्लिट, विंडो, कैसेट, VRF और कमर्शियल AC के लिए प्रमाणित टेक्नीशियन।"
        else "Certified technicians for Split, Window, Cassette, VRF/VRV & Commercial HVAC across Pune."

    fun bookServiceCta(lang: AppLanguage) =
        if (lang == AppLanguage.HI) "सर्विस बुक करें" else "Book a Service"

    fun trackBookingCta(lang: AppLanguage) =
        if (lang == AppLanguage.HI) "बुकिंग ट्रैक करें" else "Track Booking ID"

    fun ourServicesTitle(lang: AppLanguage) =
        if (lang == AppLanguage.HI) "हमारी मुख्य सेवाएं" else "Our HVAC Services"

    fun amcPackagesTitle(lang: AppLanguage) =
        if (lang == AppLanguage.HI) "वार्षिक रखरखाव पैकेज (AMC)" else "AMC Maintenance Plans"

    fun whyChooseUsTitle(lang: AppLanguage) =
        if (lang == AppLanguage.HI) "AK एयरकंडीशनिंग क्यों चुनें?" else "Why Choose AK Airconditioning"

    fun ourWorkTitle(lang: AppLanguage) =
        if (lang == AppLanguage.HI) "हमारा कार्य और गैलरी" else "Our Work & Field Gallery"

    fun testimonialsTitle(lang: AppLanguage) =
        if (lang == AppLanguage.HI) "ग्राहकों के अनुभव" else "Pune Customer Reviews"

    fun serviceLocationsTitle(lang: AppLanguage) =
        if (lang == AppLanguage.HI) "पुणे में सेवा क्षेत्र" else "Service Locations in Pune"

    fun contactUsTitle(lang: AppLanguage) =
        if (lang == AppLanguage.HI) "संपर्क और सहायता" else "Contact & Support"
}
