package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import com.example.data.model.CompanySettings
import com.example.data.model.ServiceBooking
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.text.NumberFormat
import java.util.Locale

fun formatInr(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}

fun openWhatsAppInquiry(
    context: Context,
    whatsappNumber: String,
    message: String
) {
    val digits = whatsappNumber.filter { it.isDigit() }
    val normalized = if (digits.length == 10) "91$digits" else digits
    val encoded = URLEncoder.encode(message, "UTF-8")
    val uri = Uri.parse("https://wa.me/$normalized?text=$encoded")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to open WhatsApp on this device.", Toast.LENGTH_SHORT).show()
    }
}

fun dialCompanyPhone(context: Context, phone: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Phone dialer unavailable.", Toast.LENGTH_SHORT).show()
    }
}

fun openExternalUrl(context: Context, url: String) {
    if (url.isBlank()) return
    val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
    } catch (_: Exception) {
        Toast.makeText(context, "No browser available to open link.", Toast.LENGTH_SHORT).show()
    }
}

fun composeBookingEmail(
    context: Context,
    booking: ServiceBooking,
    settings: CompanySettings,
    isStatusUpdate: Boolean = false
) {
    val subject = if (isStatusUpdate) {
        "[AK Airconditioning] Booking ${booking.bookingCode} Status: ${booking.status}"
    } else {
        "[AK Airconditioning] Booking Confirmation - ${booking.bookingCode}"
    }

    val body = buildString {
        appendLine("AK AIRCONDITIONING - PUNE HVAC SERVICES")
        appendLine("=====================================")
        appendLine("Booking ID: ${booking.bookingCode}")
        appendLine("Status: ${booking.status}")
        appendLine("Service: ${booking.serviceTitle} (${booking.acType} x ${booking.quantity})")
        appendLine("Preferred Date: ${booking.preferredDate}")
        appendLine("Time Slot: ${booking.preferredTimeSlot}")
        appendLine("Estimated Total: ${formatInr(booking.totalPriceInr)}")
        appendLine()
        appendLine("Customer Details:")
        appendLine("Name: ${booking.customerName}")
        appendLine("Phone: ${booking.customerPhone}")
        appendLine("Email: ${booking.customerEmail}")
        appendLine("Address: ${booking.serviceAddress}")
        if (booking.problemDescription.isNotBlank()) {
            appendLine("Issue Notes: ${booking.problemDescription}")
        }
        if (booking.technicianName.isNotBlank()) {
            appendLine()
            appendLine("Assigned Technician: ${booking.technicianName} (${booking.technicianPhone})")
        }
        appendLine()
        appendLine("Support: ${settings.phone} | ${settings.email}")
    }

    val recipients = listOf(settings.email, booking.customerEmail)
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()
        .toTypedArray()

    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, recipients)
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    try {
        context.startActivity(Intent.createChooser(intent, "Send Booking Email"))
    } catch (_: Exception) {
        Toast.makeText(context, "No email app found on this device.", Toast.LENGTH_SHORT).show()
    }
}

fun savePickedPhotoLocally(context: Context, uri: Uri, bookingCode: String): String? {
    return try {
        val dir = File(context.filesDir, "booking_photos").apply { mkdirs() }
        val destFile = File(dir, "${bookingCode.replace(Regex("[^A-Za-z0-9_-]"), "_")}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            val bitmap = BitmapFactory.decodeStream(input) ?: return null
            FileOutputStream(destFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
            }
            bitmap.recycle()
        }
        destFile.absolutePath
    } catch (_: Exception) {
        null
    }
}

fun loadScaledBitmapFromUri(context: Context, uri: Uri, maxDim: Int = 1024): Bitmap? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val original = BitmapFactory.decodeStream(input) ?: return null
            val scale = minOf(1f, maxDim.toFloat() / maxOf(original.width, original.height).coerceAtLeast(1))
            if (scale < 1f) {
                val scaled = Bitmap.createScaledBitmap(
                    original,
                    (original.width * scale).toInt().coerceAtLeast(1),
                    (original.height * scale).toInt().coerceAtLeast(1),
                    true
                )
                if (scaled != original) original.recycle()
                scaled
            } else {
                original
            }
        }
    } catch (_: Exception) {
        null
    }
}
