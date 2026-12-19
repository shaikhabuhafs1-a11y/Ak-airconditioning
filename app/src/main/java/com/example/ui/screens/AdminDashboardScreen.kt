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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AmcPlan
import com.example.data.model.BookingStatus
import com.example.data.model.CompanySettings
import com.example.data.model.HvacService
import com.example.data.model.ServiceBooking
import com.example.ui.theme.AmberProgress
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SkyBlueSoft
import com.example.util.formatInr
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    services: List<HvacService>,
    amcPlans: List<AmcPlan>,
    bookings: List<ServiceBooking>,
    settings: CompanySettings,
    onSeedCatalog: () -> Unit,
    onUpdateBooking: (ServiceBooking, BookingStatus, String, String, String, Int?) -> Unit,
    onSaveService: (HvacService) -> Unit,
    onToggleServiceActive: (HvacService) -> Unit,
    onDeleteService: (String) -> Unit,
    onSaveAmcPlan: (AmcPlan) -> Unit,
    onDeleteAmcPlan: (String) -> Unit,
    onSaveCompanySettings: (CompanySettings) -> Unit
) {
    if (!isAdmin) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.errorContainer
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Restricted Admin Area", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Only authorized AK Airconditioning administrators can access pricing, ticket dispatch, and analytics.")
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingBooking by remember { mutableStateOf<ServiceBooking?>(null) }
    var editingService by remember { mutableStateOf<HvacService?>(null) }
    var showNewServiceDialog by remember { mutableStateOf(false) }
    var editingAmc by remember { mutableStateOf<AmcPlan?>(null) }
    var showNewAmcDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Analytics") }, modifier = Modifier.testTag("admin_tab_analytics"))
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Bookings (${bookings.size})") }, modifier = Modifier.testTag("admin_tab_bookings"))
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Prices & Services") }, modifier = Modifier.testTag("admin_tab_prices"))
            Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("AMC & Settings") }, modifier = Modifier.testTag("admin_tab_settings"))
        }

        when (selectedTab) {
            0 -> AdminAnalyticsTab(
                bookings = bookings,
                services = services,
                amcPlans = amcPlans,
                onSeedCatalog = onSeedCatalog
            )
            1 -> AdminBookingsTab(
                bookings = bookings,
                onSelectBooking = { editingBooking = it }
            )
            2 -> AdminPricingTab(
                services = services,
                onAddNew = { showNewServiceDialog = true },
                onEdit = { editingService = it },
                onToggleActive = onToggleServiceActive,
                onDelete = onDeleteService
            )
            3 -> AdminAmcAndSettingsTab(
                amcPlans = amcPlans,
                settings = settings,
                onAddAmc = { showNewAmcDialog = true },
                onEditAmc = { editingAmc = it },
                onDeleteAmc = onDeleteAmcPlan,
                onSaveSettings = onSaveCompanySettings
            )
        }
    }

    editingBooking?.let { bk ->
        AdminBookingEditorDialog(
            booking = bk,
            settings = settings,
            onDismiss = { editingBooking = null },
            onSave = { status, techName, techPhone, notes, adjustedPrice ->
                onUpdateBooking(bk, status, techName, techPhone, notes, adjustedPrice)
                editingBooking = null
            }
        )
    }

    if (showNewServiceDialog || editingService != null) {
        AdminServiceEditorDialog(
            initial = editingService,
            onDismiss = {
                showNewServiceDialog = false
                editingService = null
            },
            onSave = { svc ->
                onSaveService(svc)
                showNewServiceDialog = false
                editingService = null
            }
        )
    }

    if (showNewAmcDialog || editingAmc != null) {
        AdminAmcEditorDialog(
            initial = editingAmc,
            onDismiss = {
                showNewAmcDialog = false
                editingAmc = null
            },
            onSave = { plan ->
                onSaveAmcPlan(plan)
                showNewAmcDialog = false
                editingAmc = null
            }
        )
    }
}

@Composable
private fun AdminAnalyticsTab(
    bookings: List<ServiceBooking>,
    services: List<HvacService>,
    amcPlans: List<AmcPlan>,
    onSeedCatalog: () -> Unit
) {
    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val monthPrefix = remember { SimpleDateFormat("yyyy-MM", Locale.US).format(Date()) }

    val totalBookings = bookings.size
    val todaysBookings = bookings.count { it.preferredDate == todayStr }
    val pendingBookings = bookings.count { it.parsedStatus == BookingStatus.PENDING }
    val completedBookings = bookings.count { it.parsedStatus == BookingStatus.COMPLETED }
    val activeBookings = bookings.filter { it.parsedStatus != BookingStatus.CANCELLED }
    val totalRevenue = bookings.filter { it.parsedStatus == BookingStatus.COMPLETED }.sumOf { it.totalPriceInr }
    val monthlyRevenue = activeBookings
        .filter { it.preferredDate.startsWith(monthPrefix) }
        .sumOf { it.totalPriceInr }
    val amcCustomers = bookings.count {
        it.acType.contains("AMC", ignoreCase = true) || it.serviceTitle.contains("AMC", ignoreCase = true)
    }
    val popularServices = remember(bookings) {
        bookings.groupingBy { it.serviceTitle }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(5)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedButton(
                onClick = onSeedCatalog,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_seed_catalog_button")
            ) {
                Icon(Icons.Default.CloudUpload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sync Default 15 Services & ${amcPlans.size} AMC Plans to Firestore")
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard("Total Bookings", "$totalBookings", NavyPrimary, Modifier.weight(1f))
                KpiCard("Today's Jobs", "$todaysBookings", SkyBluePrimary, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard("Pending Tickets", "$pendingBookings", AmberProgress, Modifier.weight(1f))
                KpiCard("Completed", "$completedBookings", EmeraldSuccess, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard("Completed Rev.", formatInr(totalRevenue), EmeraldSuccess, Modifier.weight(1f))
                KpiCard("Monthly Pipeline", formatInr(monthlyRevenue), SkyBluePrimary, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard("AMC Customers", "$amcCustomers", NavyPrimary, Modifier.weight(1f))
                KpiCard("Active Services", "${services.count { it.active }} / ${services.size}", SkyBluePrimary, Modifier.weight(1f))
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Popular Services Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (popularServices.isEmpty()) {
                        Text("No bookings recorded yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        val maxCount = popularServices.first().value.coerceAtLeast(1)
                        popularServices.forEach { (svcName, count) ->
                            Column {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(svcName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text("$count", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { count.toFloat() / maxCount.toFloat() },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(title: String, value: String, accent: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = accent)
        }
    }
}

@Composable
private fun AdminBookingsTab(
    bookings: List<ServiceBooking>,
    onSelectBooking: (ServiceBooking) -> Unit
) {
    var statusFilter by remember { mutableStateOf("All") }
    var dateFilter by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }

    val filtered = remember(bookings, statusFilter, dateFilter, search) {
        bookings.filter { bk ->
            val matchesStatus = statusFilter == "All" || bk.status.equals(statusFilter, ignoreCase = true)
            val matchesDate = dateFilter.isBlank() || bk.preferredDate.contains(dateFilter.trim(), ignoreCase = true)
            val matchesSearch = search.isBlank() ||
                bk.bookingCode.contains(search, ignoreCase = true) ||
                bk.customerName.contains(search, ignoreCase = true) ||
                bk.customerPhone.contains(search, ignoreCase = true) ||
                bk.serviceTitle.contains(search, ignoreCase = true)
            matchesStatus && matchesDate && matchesSearch
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text("ID, name, phone, service") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f)
                )
                OutlinedTextField(
                    value = dateFilter,
                    onValueChange = { dateFilter = it },
                    placeholder = { Text("YYYY-MM-DD") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(selected = statusFilter == "All", onClick = { statusFilter = "All" }, label = { Text("All") })
                }
                items(BookingStatus.entries) { st ->
                    FilterChip(selected = statusFilter == st.value, onClick = { statusFilter = st.value }, label = { Text(st.value) })
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { bk ->
                Card(
                    onClick = { onSelectBooking(bk) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(bk.bookingCode, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = NavyPrimary)
                            StatusPill(status = bk.parsedStatus)
                        }
                        Text("${bk.serviceTitle} (${bk.acType} × ${bk.quantity})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${bk.customerName} • ${bk.customerPhone}", style = MaterialTheme.typography.bodySmall)
                        Text("${bk.preferredDate} • ${bk.preferredTimeSlot}", style = MaterialTheme.typography.bodySmall, color = SkyBluePrimary)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (bk.technicianName.isNotBlank()) "Tech: ${bk.technicianName}" else "Tech: Unassigned", style = MaterialTheme.typography.labelSmall)
                            Text(formatInr(bk.totalPriceInr), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = SkyBluePrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPricingTab(
    services: List<HvacService>,
    onAddNew: () -> Unit,
    onEdit: (HvacService) -> Unit,
    onToggleActive: (HvacService) -> Unit,
    onDelete: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = onAddNew,
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_add_service_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add New Service & Price")
            }
        }
        items(services, key = { it.id }) { svc ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(svc.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${formatInr(svc.basePriceInr)} • Visit: ${formatInr(svc.visitingChargeInr)} • Disc: ${svc.discountPercent}% • GST: ${svc.gstPercent}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = SkyBluePrimary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = svc.active, onCheckedChange = { onToggleActive(svc) })
                        IconButton(onClick = { onEdit(svc) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit ${svc.title}")
                        }
                        IconButton(onClick = { onDelete(svc.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete ${svc.title}", tint = CoralAlert)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAmcAndSettingsTab(
    amcPlans: List<AmcPlan>,
    settings: CompanySettings,
    onAddAmc: () -> Unit,
    onEditAmc: (AmcPlan) -> Unit,
    onDeleteAmc: (String) -> Unit,
    onSaveSettings: (CompanySettings) -> Unit
) {
    var companyName by remember(settings) { mutableStateOf(settings.companyName) }
    var tagline by remember(settings) { mutableStateOf(settings.tagline) }
    var phone by remember(settings) { mutableStateOf(settings.phone) }
    var whatsapp by remember(settings) { mutableStateOf(settings.whatsapp) }
    var email by remember(settings) { mutableStateOf(settings.email) }
    var address by remember(settings) { mutableStateOf(settings.address) }
    var workingHours by remember(settings) { mutableStateOf(settings.workingHours) }
    var locationsCsv by remember(settings) { mutableStateOf(settings.serviceLocations.joinToString(", ")) }
    var defaultVisiting by remember(settings) { mutableStateOf(settings.defaultVisitingChargeInr.toString()) }
    var defaultInstall by remember(settings) { mutableStateOf(settings.defaultInstallationChargeInr.toString()) }
    var defaultGas by remember(settings) { mutableStateOf(settings.defaultGasRefillChargeInr.toString()) }
    var gstEnabled by remember(settings) { mutableStateOf(settings.gstEnabled) }
    var gstPct by remember(settings) { mutableStateOf(settings.defaultGstPercent.toString()) }
    var promoPct by remember(settings) { mutableStateOf(settings.promoDiscountPercent.toString()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("AMC Plans (${amcPlans.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Button(onClick = onAddAmc, colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite)) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New AMC")
                }
            }
        }
        items(amcPlans, key = { it.id }) { plan ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(plan.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${formatInr(plan.priceInr)} • ${plan.durationMonths}m • ${plan.servicesIncluded} visits", style = MaterialTheme.typography.bodySmall, color = SkyBluePrimary)
                    }
                    Row {
                        IconButton(onClick = { onEditAmc(plan) }) { Icon(Icons.Default.Edit, contentDescription = "Edit AMC") }
                        IconButton(onClick = { onDeleteAmc(plan.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete AMC", tint = CoralAlert) }
                    }
                }
            }
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text("Global Pricing & Company Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = companyName, onValueChange = { companyName = it }, label = { Text("Company Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("WhatsApp Number") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Business Email") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Business Address") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = workingHours, onValueChange = { workingHours = it }, label = { Text("Working Hours") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = locationsCsv, onValueChange = { locationsCsv = it }, label = { Text("Pune Service Locations (comma separated)") }, minLines = 2, modifier = Modifier.fillMaxWidth())

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = defaultVisiting,
                            onValueChange = { defaultVisiting = it.filter { c -> c.isDigit() } },
                            label = { Text("Visit ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = defaultInstall,
                            onValueChange = { defaultInstall = it.filter { c -> c.isDigit() } },
                            label = { Text("Install ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = defaultGas,
                            onValueChange = { defaultGas = it.filter { c -> c.isDigit() } },
                            label = { Text("Gas ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = gstPct,
                            onValueChange = { gstPct = it.filter { c -> c.isDigit() } },
                            label = { Text("Default GST %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = promoPct,
                            onValueChange = { promoPct = it.filter { c -> c.isDigit() } },
                            label = { Text("Global Promo %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Apply GST on Estimates")
                        Switch(checked = gstEnabled, onCheckedChange = { gstEnabled = it })
                    }
                    Button(
                        onClick = {
                            onSaveSettings(
                                settings.copy(
                                    companyName = companyName.trim(),
                                    tagline = tagline.trim(),
                                    phone = phone.trim(),
                                    whatsapp = whatsapp.trim(),
                                    email = email.trim(),
                                    address = address.trim(),
                                    workingHours = workingHours.trim(),
                                    serviceLocations = locationsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(30),
                                    defaultVisitingChargeInr = defaultVisiting.toIntOrNull() ?: 249,
                                    defaultInstallationChargeInr = defaultInstall.toIntOrNull() ?: 1499,
                                    defaultGasRefillChargeInr = defaultGas.toIntOrNull() ?: 2499,
                                    gstEnabled = gstEnabled,
                                    defaultGstPercent = (gstPct.toIntOrNull() ?: 18).coerceIn(0, 28),
                                    promoDiscountPercent = (promoPct.toIntOrNull() ?: 0).coerceIn(0, 90)
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_save_settings_button")
                    ) {
                        Text("Save Company Settings", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
