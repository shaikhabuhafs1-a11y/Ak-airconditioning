package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Whatsapp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.BookingStatus
import com.example.data.model.CompanySettings
import com.example.data.model.ServiceBooking
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SkyBlueSoft
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.UiState
import com.example.util.composeBookingEmail
import com.example.util.dialCompanyPhone
import com.example.util.formatInr
import com.example.util.openWhatsAppInquiry

@Composable
fun TrackBookingScreen(
    trackedCode: String,
    trackedState: UiState<ServiceBooking?>,
    customerBookingsState: UiState<List<ServiceBooking>>,
    settings: CompanySettings,
    language: AppLanguage,
    onSearchCode: (String) -> Unit,
    onCancelBooking: (ServiceBooking) -> Unit
) {
    val context = LocalContext.current
    var inputCode by remember(trackedCode) { mutableStateOf(trackedCode) }
    val recentBookings = (customerBookingsState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Search Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationSearching, contentDescription = null, tint = SkyBluePrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == AppLanguage.HI) "मेरी बुकिंग ट्रैक करें" else "Track My Booking",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (language == AppLanguage.HI)
                            "रियल-टाइम स्टेटस देखने के लिए अपनी यूनिक बुकिंग ID दर्ज करें (जैसे AK-847291)।"
                        else
                            "Enter your unique Booking ID (e.g., AK-847291) to view real-time ticket updates directly from Firestore.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputCode,
                            onValueChange = { inputCode = it.uppercase() },
                            label = { Text("Booking ID (e.g. AK-XXXXXX)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(onSearch = { onSearchCode(inputCode) }),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("track_booking_id_input")
                        )
                        Button(
                            onClick = { onSearchCode(inputCode) },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("track_booking_button")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Track")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Track")
                        }
                    }

                    if (recentBookings.isNotEmpty()) {
                        Text(
                            text = if (language == AppLanguage.HI) "आपकी हालिया बुकिंग:" else "Your Recent Bookings (Tap to Track):",
                            style = MaterialTheme.typography.labelMedium,
                            color = SkyBluePrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(recentBookings.take(6), key = { it.id }) { item ->
                                AssistChip(
                                    onClick = {
                                        inputCode = item.bookingCode
                                        onSearchCode(item.bookingCode)
                                    },
                                    label = {
                                        Text(
                                            text = "${item.bookingCode} • ${item.status}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Tracked Ticket Card
        item {
            when (trackedState) {
                is UiState.Loading -> {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Connecting to live Firestore ticket stream...")
                        }
                    }
                }
                is UiState.Error -> {
                    Surface(
                        color = CoralSoft,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = trackedState.message,
                            color = CoralAlert,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                is UiState.Success -> {
                    val booking = trackedState.data
                    if (trackedCode.isBlank()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.LocationSearching,
                                    contentDescription = null,
                                    tint = SkyBluePrimary,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Enter a Booking ID above or select one of your tickets to watch live updates.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else if (booking == null) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CoralSoft.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "No booking found for \"$trackedCode\"",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CoralAlert
                                )
                                Text(
                                    text = "Double-check your Booking ID (format AK-XXXXXX) or make sure you are signed in with the Google account used to place the booking.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                OutlinedButton(
                                    onClick = {
                                        openWhatsAppInquiry(
                                            context,
                                            settings.whatsapp,
                                            "Hello AK Airconditioning, please help me check status for Booking ID: $trackedCode"
                                        )
                                    }
                                ) {
                                    Icon(Icons.Default.Whatsapp, contentDescription = null, tint = WhatsAppGreen)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ask Support on WhatsApp")
                                }
                            }
                        }
                    } else {
                        LiveTicketDetailsCard(
                            booking = booking,
                            settings = settings,
                            language = language,
                            onCancelBooking = { onCancelBooking(booking) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveTicketDetailsCard(
    booking: ServiceBooking,
    settings: CompanySettings,
    language: AppLanguage,
    onCancelBooking: () -> Unit
) {
    val context = LocalContext.current
    val status = booking.parsedStatus

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, SkyBluePrimary.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Ticket ID + Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("BOOKING ID", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = booking.bookingCode,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                }
                StatusPill(status = status)
            }

            // Live 5-Stage Progress Visualizer
            BookingProgressVisualizer(currentStatus = status, language = language)

            // Assigned Technician Card
            if (booking.technicianName.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SkyBlueSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Engineering, contentDescription = null, tint = NavyPrimary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Assigned Technician", style = MaterialTheme.typography.labelSmall, color = SkyBluePrimary)
                                Text(booking.technicianName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)
                                if (booking.technicianPhone.isNotBlank()) {
                                    Text(booking.technicianPhone, style = MaterialTheme.typography.bodySmall, color = NavyPrimary)
                                }
                            }
                        }
                        if (booking.technicianPhone.isNotBlank()) {
                            IconButton(onClick = { dialCompanyPhone(context, booking.technicianPhone) }) {
                                Icon(Icons.Default.Call, contentDescription = "Call technician", tint = NavyPrimary)
                            }
                        }
                    }
                }
            }

            // Service Summary
            HorizontalDivider()
            Text("Appointment & Service Summary", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            PriceRow("Service", booking.serviceTitle)
            PriceRow("Unit & Qty", "${booking.acType} × ${booking.quantity}")
            PriceRow("Date & Slot", "${booking.preferredDate} • ${booking.preferredTimeSlot}")
            PriceRow("Customer", "${booking.customerName} (${booking.customerPhone})")
            PriceRow("Total Estimate", formatInr(booking.totalPriceInr), SkyBluePrimary, bold = true)
            Text("Address: ${booking.serviceAddress}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (booking.problemDescription.isNotBlank()) {
                Text("Notes: ${booking.problemDescription}", style = MaterialTheme.typography.bodySmall)
            }

            // Status History Timeline
            if (booking.statusHistory.isNotEmpty()) {
                HorizontalDivider()
                Text("Ticket Activity Log", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                booking.statusHistory.forEach { entry ->
                    Text("• $entry", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { composeBookingEmail(context, booking, settings, isStatusUpdate = true) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Email Receipt")
                }
                Button(
                    onClick = {
                        openWhatsAppInquiry(
                            context,
                            settings.whatsapp,
                            "Hi AK Airconditioning, checking update for Booking ${booking.bookingCode} (${booking.serviceTitle}, Status: ${booking.status})."
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Whatsapp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp")
                }
            }

            if (status != BookingStatus.COMPLETED && status != BookingStatus.CANCELLED) {
                OutlinedButton(
                    onClick = onCancelBooking,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralAlert),
                    border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cancel_booking_button")
                ) {
                    Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cancel Booking")
                }
            }
        }
    }
}
