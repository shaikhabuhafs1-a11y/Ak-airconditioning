package com.example.ui.screens

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Whatsapp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AmcPlan
import com.example.data.model.AppLanguage
import com.example.data.model.CompanySettings
import com.example.data.model.DefaultCatalogSeed
import com.example.data.model.HvacService
import com.example.data.model.PriceBreakdown
import com.example.data.model.ServiceBooking
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SkyBlueSoft
import com.example.ui.theme.WhatsAppGreen
import com.example.util.composeBookingEmail
import com.example.util.formatInr
import com.example.util.openWhatsAppInquiry
import com.example.util.savePickedPhotoLocally
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookServiceScreen(
    services: List<HvacService>,
    settings: CompanySettings,
    language: AppLanguage,
    preselectedService: HvacService?,
    preselectedAmc: AmcPlan?,
    preselectedProblem: String = "",
    defaultUserName: String?,
    defaultUserEmail: String?,
    isSubmitting: Boolean,
    lastCreatedBooking: ServiceBooking?,
    onBack: () -> Unit,
    onSubmitBooking: (ServiceBooking) -> Unit,
    onDismissConfirmation: () -> Unit,
    onTrackCreatedBooking: (String) -> Unit
) {
    val context = LocalContext.current
    val activeServices = remember(services) { services.filter { it.active } }

    var isAmcMode by remember(preselectedAmc) { mutableStateOf(preselectedAmc != null) }
    var selectedService by remember(preselectedService, activeServices) {
        mutableStateOf(preselectedService ?: activeServices.firstOrNull() ?: DefaultCatalogSeed.defaultServices.first())
    }
    var serviceDropdownExpanded by remember { mutableStateOf(false) }

    var acType by remember(preselectedAmc) {
        mutableStateOf(if (preselectedAmc != null) "AMC Plan" else DefaultCatalogSeed.acTypes.first())
    }
    var acTypeDropdownExpanded by remember { mutableStateOf(false) }
    var quantity by remember { mutableIntStateOf(1) }

    val defaultDate = remember {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 1) }
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }
    var preferredDate by remember { mutableStateOf(defaultDate) }
    var selectedTimeSlot by remember { mutableStateOf(DefaultCatalogSeed.timeSlots.first()) }

    var customerName by remember { mutableStateOf(defaultUserName.orEmpty()) }
    var customerPhone by remember { mutableStateOf("") }
    var customerEmail by remember { mutableStateOf(defaultUserEmail.orEmpty()) }
    var serviceAddress by remember { mutableStateOf("") }
    var problemDescription by remember(preselectedProblem) { mutableStateOf(preselectedProblem) }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> pickedPhotoUri = uri }
    )

    val breakdown: PriceBreakdown = remember(isAmcMode, preselectedAmc, selectedService, quantity, settings) {
        if (isAmcMode && preselectedAmc != null) {
            val base = preselectedAmc.priceInr * quantity
            val gst = if (settings.gstEnabled) ((base * settings.defaultGstPercent) / 100.0).toInt() else 0
            PriceBreakdown(base, 0, 0, 0, gst, base + gst)
        } else {
            selectedService.computeBreakdown(quantity, settings)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("book_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = if (language == AppLanguage.HI) "AC टेक्नीशियन बुक करें" else "Book AC Technician",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Pune Same-Day & Scheduled Visits",
                        style = MaterialTheme.typography.bodySmall,
                        color = SkyBluePrimary
                    )
                }
            }
        }

        // Service or AMC selector
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isAmcMode && preselectedAmc != null) {
                        Surface(color = SkyBlueSoft, shape = RoundedCornerShape(12.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Selected AMC Package", style = MaterialTheme.typography.labelSmall, color = SkyBluePrimary)
                                    Text(preselectedAmc.localizedName(language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                TextButton(onClick = { isAmcMode = false }) {
                                    Text("Switch to Service")
                                }
                            }
                        }
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = serviceDropdownExpanded,
                            onExpandedChange = { serviceDropdownExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedService.localizedTitle(language),
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Select HVAC Service") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = serviceDropdownExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("booking_service_dropdown")
                            )
                            ExposedDropdownMenu(
                                expanded = serviceDropdownExpanded,
                                onDismissRequest = { serviceDropdownExpanded = false }
                            ) {
                                activeServices.forEach { svc ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(svc.localizedTitle(language), modifier = Modifier.weight(1f))
                                                Text(formatInr(svc.basePriceInr), fontFamily = JetBrainsMonoFontFamily, color = SkyBluePrimary)
                                            }
                                        },
                                        onClick = {
                                            selectedService = svc
                                            serviceDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = acTypeDropdownExpanded,
                            onExpandedChange = { acTypeDropdownExpanded = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = acType,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("AC Type") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = acTypeDropdownExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = acTypeDropdownExpanded,
                                onDismissRequest = { acTypeDropdownExpanded = false }
                            ) {
                                DefaultCatalogSeed.acTypes.forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(type) },
                                        onClick = {
                                            acType = type
                                            acTypeDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Units", style = MaterialTheme.typography.labelSmall)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { if (quantity > 1) quantity-- },
                                    modifier = Modifier.testTag("qty_minus_button")
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease quantity")
                                }
                                Text(
                                    text = "$quantity",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { if (quantity < 50) quantity++ },
                                    modifier = Modifier.testTag("qty_plus_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase quantity")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Date & Time Slot
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Preferred Date & Time Slot", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedButton(
                        onClick = {
                            val cal = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    preferredDate = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).apply {
                                datePicker.minDate = System.currentTimeMillis() - 1000
                            }.show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("date_picker_button")
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Date: $preferredDate")
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DefaultCatalogSeed.timeSlots.forEach { slot ->
                            FilterChip(
                                selected = selectedTimeSlot == slot,
                                onClick = { selectedTimeSlot = slot },
                                label = { Text(slot, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        }

        // Customer Contact Details (Email Mandatory)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Customer Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Full Name *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_name_input")
                    )
                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { customerPhone = it },
                        label = { Text("Phone / WhatsApp (+91) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_phone_input")
                    )
                    OutlinedTextField(
                        value = customerEmail,
                        onValueChange = { customerEmail = it },
                        label = { Text("Email Address (Mandatory for Confirmation) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_email_input")
                    )
                    OutlinedTextField(
                        value = serviceAddress,
                        onValueChange = { serviceAddress = it },
                        label = { Text("Full Pune Service Address & Landmark *") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_address_input")
                    )
                    OutlinedTextField(
                        value = problemDescription,
                        onValueChange = { problemDescription = it },
                        label = { Text("Describe AC Problem (e.g., low cooling, error code, water leak)") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_problem_input")
                    )

                    // Zero-permission Photo Picker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("upload_problem_photo_button")
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (pickedPhotoUri == null) "Attach AC Photo (Optional)" else "Change Photo")
                        }
                        if (pickedPhotoUri != null) {
                            IconButton(onClick = { pickedPhotoUri = null }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove attached photo")
                            }
                        }
                    }

                    pickedPhotoUri?.let { uri ->
                        AsyncImage(
                            model = uri,
                            contentDescription = "Selected AC issue photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }

        // Live Admin-Synced Price Breakdown & Submit
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SkyBlueSoft.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, SkyBluePrimary.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Live Estimated Charges (INR)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    PriceRow("Base Service ($quantity unit)", formatInr(breakdown.baseSubtotalInr))
                    if (breakdown.visitingChargeInr > 0) PriceRow("Visiting Charge", formatInr(breakdown.visitingChargeInr))
                    if (breakdown.customChargeInr > 0) PriceRow("Additional Charge", formatInr(breakdown.customChargeInr))
                    if (breakdown.discountInr > 0) PriceRow("Promo Discount", "- ${formatInr(breakdown.discountInr)}", EmeraldSuccess)
                    if (breakdown.gstInr > 0) PriceRow("GST", formatInr(breakdown.gstInr))
                    HorizontalDivider()
                    PriceRow("Total Estimate", formatInr(breakdown.totalInr), NavyPrimary, bold = true)

                    validationError?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                            when {
                                customerName.trim().length < 2 ->
                                    validationError = "Please enter your full name."
                                customerPhone.filter { it.isDigit() }.length < 10 ->
                                    validationError = "Please enter a valid 10-digit phone number."
                                !emailRegex.matches(customerEmail.trim()) ->
                                    validationError = "A valid email address is mandatory for booking confirmation."
                                serviceAddress.trim().length < 5 ->
                                    validationError = "Please enter your complete Pune service address."
                                else -> {
                                    validationError = null
                                    val bookingCode = "AK-${Random.nextInt(100000, 999999)}"
                                    val savedPhoto = pickedPhotoUri?.let { uri ->
                                        savePickedPhotoLocally(context, uri, bookingCode)
                                    }
                                    val serviceTitle = if (isAmcMode && preselectedAmc != null) {
                                        "AMC: ${preselectedAmc.name}"
                                    } else {
                                        selectedService.title
                                    }
                                    val serviceId = if (isAmcMode && preselectedAmc != null) {
                                        preselectedAmc.id
                                    } else {
                                        selectedService.id
                                    }
                                    onSubmitBooking(
                                        ServiceBooking(
                                            bookingCode = bookingCode,
                                            serviceId = serviceId,
                                            serviceTitle = serviceTitle,
                                            acType = acType,
                                            quantity = quantity,
                                            preferredDate = preferredDate,
                                            preferredTimeSlot = selectedTimeSlot,
                                            customerName = customerName.trim(),
                                            customerPhone = customerPhone.trim(),
                                            customerEmail = customerEmail.trim(),
                                            serviceAddress = serviceAddress.trim(),
                                            problemDescription = problemDescription.trim(),
                                            hasProblemPhoto = savedPhoto != null,
                                            localPhotoPath = savedPhoto,
                                            basePriceInr = breakdown.baseSubtotalInr,
                                            visitingChargeInr = breakdown.visitingChargeInr,
                                            customChargeInr = breakdown.customChargeInr,
                                            discountInr = breakdown.discountInr,
                                            gstInr = breakdown.gstInr,
                                            totalPriceInr = breakdown.totalInr,
                                            emailDispatchStatus = "Email App Ready"
                                        )
                                    )
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_booking_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = PureWhite, strokeWidth = 2.5.dp)
                        } else {
                            Text("Confirm Service Booking", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    lastCreatedBooking?.let { booking ->
        AlertDialog(
            onDismissRequest = onDismissConfirmation,
            icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(40.dp)) },
            title = { Text("Booking Confirmed!", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your service ticket is saved in Firestore. Save your Booking ID to track real-time technician status:")
                    Surface(color = SkyBlueSoft, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = booking.bookingCode,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Text("${booking.serviceTitle} • ${booking.preferredDate} (${booking.preferredTimeSlot})", style = MaterialTheme.typography.bodySmall)
                    Text("Estimate: ${formatInr(booking.totalPriceInr)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { composeBookingEmail(context, booking, settings, isStatusUpdate = false) },
                        colors = ButtonDefaults.buttonColors(containerColor = SkyBluePrimary, contentColor = PureWhite),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Send Email Confirmation")
                    }
                    Button(
                        onClick = {
                            openWhatsAppInquiry(
                                context,
                                settings.whatsapp,
                                "Hi AK Airconditioning, I booked ${booking.serviceTitle} (Booking ID: ${booking.bookingCode}) for ${booking.preferredDate} at ${booking.serviceAddress}."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Whatsapp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share on WhatsApp")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismissConfirmation()
                        onTrackCreatedBooking(booking.bookingCode)
                    }
                ) {
                    Text("Track Status")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissConfirmation) {
                    Text("Close")
                }
            }
        )
    }
}
