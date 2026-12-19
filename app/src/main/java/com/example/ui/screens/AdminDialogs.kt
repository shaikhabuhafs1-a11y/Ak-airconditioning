package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Whatsapp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AmcPlan
import com.example.data.model.BookingStatus
import com.example.data.model.CompanySettings
import com.example.data.model.DefaultCatalogSeed
import com.example.data.model.HvacService
import com.example.data.model.ServiceBooking
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.WhatsAppGreen
import com.example.util.composeBookingEmail
import com.example.util.formatInr
import com.example.util.openWhatsAppInquiry

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminBookingEditorDialog(
    booking: ServiceBooking,
    settings: CompanySettings,
    onDismiss: () -> Unit,
    onSave: (BookingStatus, String, String, String, Int?) -> Unit
) {
    val context = LocalContext.current
    var selectedStatus by remember(booking) { mutableStateOf(booking.parsedStatus) }
    var techName by remember(booking) { mutableStateOf(booking.technicianName) }
    var techPhone by remember(booking) { mutableStateOf(booking.technicianPhone) }
    var adminNotes by remember(booking) { mutableStateOf(booking.adminNotes) }
    var totalOverrideText by remember(booking) { mutableStateOf(booking.totalPriceInr.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Manage Ticket ${booking.bookingCode}", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold)
                Text("${booking.serviceTitle} • ${booking.acType} × ${booking.quantity}", style = MaterialTheme.typography.bodySmall)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Customer: ${booking.customerName}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text("Phone: ${booking.customerPhone} • Email: ${booking.customerEmail}", style = MaterialTheme.typography.bodySmall)
                Text("Address: ${booking.serviceAddress}", style = MaterialTheme.typography.bodySmall)
                Text("Schedule: ${booking.preferredDate} (${booking.preferredTimeSlot})", style = MaterialTheme.typography.bodySmall, color = SkyBluePrimary)
                if (booking.problemDescription.isNotBlank()) {
                    Text("Issue: ${booking.problemDescription}", style = MaterialTheme.typography.bodySmall)
                }

                Text("Update Booking Status", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BookingStatus.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.value, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = techName,
                    onValueChange = { techName = it },
                    label = { Text("Assigned Technician Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = techPhone,
                    onValueChange = { techPhone = it },
                    label = { Text("Technician Phone") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = totalOverrideText,
                    onValueChange = { totalOverrideText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Final Quote / Total (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = adminNotes,
                    onValueChange = { adminNotes = it },
                    label = { Text("Internal Admin Notes") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val updatedPreview = booking.copy(
                                status = selectedStatus.value,
                                technicianName = techName,
                                technicianPhone = techPhone,
                                totalPriceInr = totalOverrideText.toIntOrNull() ?: booking.totalPriceInr
                            )
                            composeBookingEmail(context, updatedPreview, settings, isStatusUpdate = true)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Email", style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        onClick = {
                            openWhatsAppInquiry(
                                context,
                                booking.customerPhone,
                                "Hello ${booking.customerName}, update from AK Airconditioning for Booking ${booking.bookingCode}: Status is now ${selectedStatus.value}. ${if (techName.isNotBlank()) "Technician: $techName ($techPhone). " else ""}Total: ${formatInr(totalOverrideText.toIntOrNull() ?: booking.totalPriceInr)}."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Whatsapp, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        selectedStatus,
                        techName,
                        techPhone,
                        adminNotes,
                        totalOverrideText.toIntOrNull()
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite)
            ) {
                Text("Save Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminServiceEditorDialog(
    initial: HvacService?,
    onDismiss: () -> Unit,
    onSave: (HvacService) -> Unit
) {
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var titleHi by remember(initial) { mutableStateOf(initial?.titleHi.orEmpty()) }
    var category by remember(initial) { mutableStateOf(initial?.category ?: "Cleaning & Servicing") }
    var description by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }
    var descriptionHi by remember(initial) { mutableStateOf(initial?.descriptionHi.orEmpty()) }
    var basePrice by remember(initial) { mutableStateOf((initial?.basePriceInr ?: 599).toString()) }
    var visitingCharge by remember(initial) { mutableStateOf((initial?.visitingChargeInr ?: 0).toString()) }
    var discountPct by remember(initial) { mutableStateOf((initial?.discountPercent ?: 0).toString()) }
    var gstPct by remember(initial) { mutableStateOf((initial?.gstPercent ?: 18).toString()) }
    var customLabel by remember(initial) { mutableStateOf(initial?.customChargeLabel.orEmpty()) }
    var customCharge by remember(initial) { mutableStateOf((initial?.customChargeInr ?: 0).toString()) }
    var active by remember(initial) { mutableStateOf(initial?.active ?: true) }
    var commercialQuote by remember(initial) { mutableStateOf(initial?.commercialQuote ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add HVAC Service" else "Edit ${initial.title}", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Service Title (EN) *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("Service Title (Hindi)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Category", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DefaultCatalogSeed.serviceCategories.filter { it != "All" }.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description (EN) *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = descriptionHi, onValueChange = { descriptionHi = it }, label = { Text("Description (Hindi)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = basePrice,
                        onValueChange = { basePrice = it.filter { c -> c.isDigit() } },
                        label = { Text("Base ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = visitingCharge,
                        onValueChange = { visitingCharge = it.filter { c -> c.isDigit() } },
                        label = { Text("Visiting ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = discountPct,
                        onValueChange = { discountPct = it.filter { c -> c.isDigit() } },
                        label = { Text("Discount %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = gstPct,
                        onValueChange = { gstPct = it.filter { c -> c.isDigit() } },
                        label = { Text("GST %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(value = customLabel, onValueChange = { customLabel = it }, label = { Text("Custom Charge Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = customCharge,
                    onValueChange = { customCharge = it.filter { c -> c.isDigit() } },
                    label = { Text("Custom Charge ₹") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Visible to Customers")
                    Switch(checked = active, onCheckedChange = { active = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Commercial Quotation Mode")
                    Switch(checked = commercialQuote, onCheckedChange = { commercialQuote = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val saved = (initial ?: HvacService()).copy(
                        title = title.trim(),
                        titleHi = titleHi.trim().ifBlank { title.trim() },
                        category = category,
                        description = description.trim(),
                        descriptionHi = descriptionHi.trim().ifBlank { description.trim() },
                        basePriceInr = basePrice.toIntOrNull() ?: 0,
                        visitingChargeInr = visitingCharge.toIntOrNull() ?: 0,
                        discountPercent = (discountPct.toIntOrNull() ?: 0).coerceIn(0, 90),
                        gstPercent = (gstPct.toIntOrNull() ?: 18).coerceIn(0, 28),
                        customChargeLabel = customLabel.trim(),
                        customChargeInr = customCharge.toIntOrNull() ?: 0,
                        active = active,
                        commercialQuote = commercialQuote,
                        displayOrder = initial?.displayOrder ?: 20
                    )
                    onSave(saved)
                },
                enabled = title.trim().length >= 3 && description.trim().length >= 5
            ) {
                Text("Save Service")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AdminAmcEditorDialog(
    initial: AmcPlan?,
    onDismiss: () -> Unit,
    onSave: (AmcPlan) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var nameHi by remember(initial) { mutableStateOf(initial?.nameHi.orEmpty()) }
    var price by remember(initial) { mutableStateOf((initial?.priceInr ?: 2499).toString()) }
    var duration by remember(initial) { mutableStateOf((initial?.durationMonths ?: 12).toString()) }
    var visits by remember(initial) { mutableStateOf((initial?.servicesIncluded ?: 2).toString()) }
    var benefitsRaw by remember(initial) { mutableStateOf(initial?.benefits?.joinToString("\n").orEmpty()) }
    var terms by remember(initial) { mutableStateOf(initial?.terms ?: "Standard Pune AMC terms apply.") }
    var active by remember(initial) { mutableStateOf(initial?.active ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add AMC Plan" else "Edit ${initial.name}", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Package Name (EN) *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nameHi, onValueChange = { nameHi = it }, label = { Text("Package Name (Hindi)") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it.filter { c -> c.isDigit() } },
                        label = { Text("Price ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it.filter { c -> c.isDigit() } },
                        label = { Text("Months") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = visits,
                        onValueChange = { visits = it.filter { c -> c.isDigit() } },
                        label = { Text("Visits") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = benefitsRaw,
                    onValueChange = { benefitsRaw = it },
                    label = { Text("Benefits (one per line)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = terms,
                    onValueChange = { terms = it },
                    label = { Text("Terms & Conditions") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Plan Active")
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val saved = (initial ?: AmcPlan()).copy(
                        name = name.trim(),
                        nameHi = nameHi.trim().ifBlank { name.trim() },
                        priceInr = price.toIntOrNull() ?: 0,
                        durationMonths = (duration.toIntOrNull() ?: 12).coerceIn(1, 60),
                        servicesIncluded = (visits.toIntOrNull() ?: 2).coerceIn(1, 24),
                        benefits = benefitsRaw.lines().map { it.trim() }.filter { it.isNotEmpty() }.take(15),
                        terms = terms.trim(),
                        active = active,
                        displayOrder = initial?.displayOrder ?: 10
                    )
                    onSave(saved)
                },
                enabled = name.trim().length >= 3
            ) {
                Text("Save AMC Plan")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
