package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

enum class AppLanguage(val label: String) {
    EN("EN"),
    HI("हिंदी")
}

enum class BookingStatus(val value: String, val labelHi: String) {
    PENDING("Pending", "लंबित (Pending)"),
    CONFIRMED("Confirmed", "पुष्ट (Confirmed)"),
    TECHNICIAN_ASSIGNED("Technician Assigned", "टेक्नीशियन नियुक्त"),
    IN_PROGRESS("In Progress", "कार्य प्रगति पर"),
    COMPLETED("Completed", "पूर्ण (Completed)"),
    CANCELLED("Cancelled", "रद्द (Cancelled)");

    companion object {
        fun fromRaw(raw: String?): BookingStatus =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: PENDING

        val progressSteps: List<BookingStatus> = listOf(
            PENDING,
            CONFIRMED,
            TECHNICIAN_ASSIGNED,
            IN_PROGRESS,
            COMPLETED
        )
    }
}

data class PriceBreakdown(
    val baseSubtotalInr: Int,
    val visitingChargeInr: Int,
    val customChargeInr: Int,
    val discountInr: Int,
    val gstInr: Int,
    val totalInr: Int
)

@Keep
@IgnoreExtraProperties
data class HvacService(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleHi: String = "",
    val category: String = "",
    val description: String = "",
    val descriptionHi: String = "",
    val basePriceInr: Int = 0,
    val visitingChargeInr: Int = 0,
    val discountPercent: Int = 0,
    val gstPercent: Int = 18,
    val customChargeLabel: String = "",
    val customChargeInr: Int = 0,
    val active: Boolean = true,
    val commercialQuote: Boolean = false,
    val displayOrder: Int = 1,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.HI && titleHi.isNotBlank()) titleHi else title

    fun localizedDescription(lang: AppLanguage): String =
        if (lang == AppLanguage.HI && descriptionHi.isNotBlank()) descriptionHi else description

    fun computeBreakdown(quantity: Int, settings: CompanySettings): PriceBreakdown {
        val safeQty = quantity.coerceIn(1, 50)
        val baseTotal = basePriceInr.coerceAtLeast(0) * safeQty
        val visiting = if (visitingChargeInr > 0) visitingChargeInr else 0
        val custom = customChargeInr.coerceAtLeast(0)
        val effectiveDiscountPct = maxOf(discountPercent, settings.promoDiscountPercent).coerceIn(0, 90)
        val discount = ((baseTotal * effectiveDiscountPct) / 100.0).toInt()
        val taxable = (baseTotal + visiting + custom - discount).coerceAtLeast(0)
        val effectiveGstPct = if (settings.gstEnabled) {
            (if (gstPercent > 0) gstPercent else settings.defaultGstPercent).coerceIn(0, 28)
        } else 0
        val gst = ((taxable * effectiveGstPct) / 100.0).toInt()
        val total = (taxable + gst).coerceAtLeast(0)
        return PriceBreakdown(
            baseSubtotalInr = baseTotal,
            visitingChargeInr = visiting,
            customChargeInr = custom,
            discountInr = discount,
            gstInr = gst,
            totalInr = total
        )
    }

    fun toCreateMap(): Map<String, Any> = mapOf(
        "title" to title.trim().take(80),
        "titleHi" to titleHi.trim().ifBlank { title.trim() }.take(100),
        "category" to category.trim().ifBlank { "General" }.take(50),
        "description" to description.trim().take(500),
        "descriptionHi" to descriptionHi.trim().ifBlank { description.trim() }.take(500),
        "basePriceInr" to basePriceInr.coerceIn(0, 500000),
        "visitingChargeInr" to visitingChargeInr.coerceIn(0, 50000),
        "discountPercent" to discountPercent.coerceIn(0, 90),
        "gstPercent" to gstPercent.coerceIn(0, 28),
        "customChargeLabel" to customChargeLabel.trim().take(60),
        "customChargeInr" to customChargeInr.coerceIn(0, 100000),
        "active" to active,
        "commercialQuote" to commercialQuote,
        "displayOrder" to displayOrder.coerceIn(0, 500),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "title" to title.trim().take(80),
        "titleHi" to titleHi.trim().ifBlank { title.trim() }.take(100),
        "category" to category.trim().ifBlank { "General" }.take(50),
        "description" to description.trim().take(500),
        "descriptionHi" to descriptionHi.trim().ifBlank { description.trim() }.take(500),
        "basePriceInr" to basePriceInr.coerceIn(0, 500000),
        "visitingChargeInr" to visitingChargeInr.coerceIn(0, 50000),
        "discountPercent" to discountPercent.coerceIn(0, 90),
        "gstPercent" to gstPercent.coerceIn(0, 28),
        "customChargeLabel" to customChargeLabel.trim().take(60),
        "customChargeInr" to customChargeInr.coerceIn(0, 100000),
        "active" to active,
        "commercialQuote" to commercialQuote,
        "displayOrder" to displayOrder.coerceIn(0, 500),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class AmcPlan(
    @DocumentId val id: String = "",
    val name: String = "",
    val nameHi: String = "",
    val priceInr: Int = 0,
    val durationMonths: Int = 12,
    val servicesIncluded: Int = 2,
    val benefits: List<String> = emptyList(),
    val terms: String = "",
    val active: Boolean = true,
    val displayOrder: Int = 1,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun localizedName(lang: AppLanguage): String =
        if (lang == AppLanguage.HI && nameHi.isNotBlank()) nameHi else name

    fun toCreateMap(): Map<String, Any> = mapOf(
        "name" to name.trim().take(80),
        "nameHi" to nameHi.trim().ifBlank { name.trim() }.take(100),
        "priceInr" to priceInr.coerceIn(0, 500000),
        "durationMonths" to durationMonths.coerceIn(1, 60),
        "servicesIncluded" to servicesIncluded.coerceIn(1, 24),
        "benefits" to benefits.map { it.trim() }.filter { it.isNotEmpty() }.take(15),
        "terms" to terms.trim().ifBlank { "Standard AK Airconditioning Pune AMC terms apply." }.take(800),
        "active" to active,
        "displayOrder" to displayOrder.coerceIn(0, 100),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "name" to name.trim().take(80),
        "nameHi" to nameHi.trim().ifBlank { name.trim() }.take(100),
        "priceInr" to priceInr.coerceIn(0, 500000),
        "durationMonths" to durationMonths.coerceIn(1, 60),
        "servicesIncluded" to servicesIncluded.coerceIn(1, 24),
        "benefits" to benefits.map { it.trim() }.filter { it.isNotEmpty() }.take(15),
        "terms" to terms.trim().ifBlank { "Standard AK Airconditioning Pune AMC terms apply." }.take(800),
        "active" to active,
        "displayOrder" to displayOrder.coerceIn(0, 100),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class CompanySettings(
    @DocumentId val id: String = "main",
    val companyName: String = "AK Airconditioning",
    val tagline: String = "Precision HVAC & Cooling Care Across Pune",
    val phone: String = "+91 7057055877",
    val whatsapp: String = "+91 7057055877",
    val email: String = "shaikhabuhafs1@gmail.com",
    val address: String = "Pune, Maharashtra, India",
    val workingHours: String = "Mon – Sun: 8:00 AM – 9:00 PM",
    val serviceLocations: List<String> = listOf(
        "Kothrud", "Baner", "Wakad", "Hinjewadi", "Viman Nagar",
        "Kharadi", "Hadapsar", "Koregaon Park", "Aundh", "Pimpri-Chinchwad",
        "Camp", "Kondhwa"
    ),
    val instagramUrl: String = "https://instagram.com/akairconditioner",
    val facebookUrl: String = "https://facebook.com/akairconditioner",
    val websiteUrl: String = "https://akairconditioner.in",
    val defaultVisitingChargeInr: Int = 249,
    val defaultInstallationChargeInr: Int = 1499,
    val defaultGasRefillChargeInr: Int = 2499,
    val gstEnabled: Boolean = true,
    val defaultGstPercent: Int = 18,
    val promoDiscountPercent: Int = 0,
    val updatedAt: Timestamp? = null
) {
    fun toMap(): Map<String, Any> = mapOf(
        "companyName" to companyName.trim().take(80),
        "tagline" to tagline.trim().take(140),
        "phone" to phone.trim().take(20),
        "whatsapp" to whatsapp.trim().take(20),
        "email" to email.trim().take(100),
        "address" to address.trim().take(200),
        "workingHours" to workingHours.trim().take(100),
        "serviceLocations" to serviceLocations.map { it.trim() }.filter { it.isNotEmpty() }.take(30),
        "instagramUrl" to instagramUrl.trim().take(200),
        "facebookUrl" to facebookUrl.trim().take(200),
        "websiteUrl" to websiteUrl.trim().take(200),
        "defaultVisitingChargeInr" to defaultVisitingChargeInr.coerceIn(0, 50000),
        "defaultInstallationChargeInr" to defaultInstallationChargeInr.coerceIn(0, 100000),
        "defaultGasRefillChargeInr" to defaultGasRefillChargeInr.coerceIn(0, 50000),
        "gstEnabled" to gstEnabled,
        "defaultGstPercent" to defaultGstPercent.coerceIn(0, 28),
        "promoDiscountPercent" to promoDiscountPercent.coerceIn(0, 90),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ServiceBooking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookingCode: String = "",
    val serviceId: String = "",
    val serviceTitle: String = "",
    val acType: String = "Split AC",
    val quantity: Int = 1,
    val preferredDate: String = "",
    val preferredTimeSlot: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val serviceAddress: String = "",
    val problemDescription: String = "",
    val hasProblemPhoto: Boolean = false,
    val localPhotoPath: String? = null,
    val basePriceInr: Int = 0,
    val visitingChargeInr: Int = 0,
    val customChargeInr: Int = 0,
    val discountInr: Int = 0,
    val gstInr: Int = 0,
    val totalPriceInr: Int = 0,
    val status: String = BookingStatus.PENDING.value,
    val technicianName: String = "",
    val technicianPhone: String = "",
    val adminNotes: String = "",
    val emailDispatchStatus: String = "Email App Ready",
    val statusHistory: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val parsedStatus: BookingStatus
        get() = BookingStatus.fromRaw(status)

    fun toCreateMap(): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to userId,
            "bookingCode" to bookingCode.trim().take(24),
            "serviceId" to serviceId.trim().take(128),
            "serviceTitle" to serviceTitle.trim().take(100),
            "acType" to acType.trim().take(40),
            "quantity" to quantity.coerceIn(1, 50),
            "preferredDate" to preferredDate.trim().take(30),
            "preferredTimeSlot" to preferredTimeSlot.trim().take(40),
            "customerName" to customerName.trim().take(80),
            "customerPhone" to customerPhone.trim().take(20),
            "customerEmail" to customerEmail.trim().take(120),
            "serviceAddress" to serviceAddress.trim().take(300),
            "problemDescription" to problemDescription.trim().take(1000),
            "hasProblemPhoto" to hasProblemPhoto,
            "localPhotoPath" to localPhotoPath?.take(300),
            "basePriceInr" to basePriceInr.coerceIn(0, 1000000),
            "visitingChargeInr" to visitingChargeInr.coerceIn(0, 100000),
            "customChargeInr" to customChargeInr.coerceIn(0, 100000),
            "discountInr" to discountInr.coerceIn(0, 500000),
            "gstInr" to gstInr.coerceIn(0, 200000),
            "totalPriceInr" to totalPriceInr.coerceIn(0, 2000000),
            "status" to BookingStatus.PENDING.value,
            "technicianName" to "",
            "technicianPhone" to "",
            "adminNotes" to "",
            "emailDispatchStatus" to emailDispatchStatus.take(80),
            "statusHistory" to statusHistory.take(20),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}
