package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Whatsapp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.BookingStatus
import com.example.data.model.CompanySettings
import com.example.data.model.HvacService
import com.example.data.model.LocalizedStrings
import com.example.ui.theme.AmberProgress
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlueBright
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SkyBlueSoft
import com.example.ui.theme.WhatsAppGreen
import com.example.util.dialCompanyPhone
import com.example.util.formatInr
import com.example.util.openWhatsAppInquiry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AkTopBar(
    companyName: String,
    language: AppLanguage,
    isAdmin: Boolean,
    userEmail: String?,
    onToggleLanguage: () -> Unit,
    onSignOut: () -> Unit
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = NavyDeep,
            titleContentColor = PureWhite,
            actionIconContentColor = PureWhite
        ),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_ak_aircon_logo),
                    contentDescription = "$companyName logo",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = companyName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isAdmin) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = SkyBlueBright,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "ADMIN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NavyDeep,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = userEmail ?: "Pune HVAC Care",
                        style = MaterialTheme.typography.bodySmall,
                        color = SkyBlueSoft.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        actions = {
            Surface(
                onClick = onToggleLanguage,
                color = NavyElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SkyBlueBright.copy(alpha = 0.4f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("language_toggle_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Switch Language",
                        tint = SkyBlueBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = language.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            IconButton(
                onClick = onSignOut,
                modifier = Modifier.testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Sign Out",
                    tint = PureWhite
                )
            }
        }
    )
}

@Composable
fun FloatingWhatsAppAndCallFab(
    settings: CompanySettings,
    customWhatsAppMessage: String = "Hello AK Airconditioning, I would like to inquire about AC service in Pune."
) {
    val context = LocalContext.current
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SmallFloatingActionButton(
            onClick = { dialCompanyPhone(context, settings.phone) },
            containerColor = NavyPrimary,
            contentColor = PureWhite,
            modifier = Modifier.testTag("floating_call_button")
        ) {
            Icon(Icons.Default.Call, contentDescription = "Call ${settings.phone}")
        }
        FloatingActionButton(
            onClick = { openWhatsAppInquiry(context, settings.whatsapp, customWhatsAppMessage) },
            containerColor = WhatsAppGreen,
            contentColor = PureWhite,
            modifier = Modifier.testTag("floating_whatsapp_button")
        ) {
            Icon(
                imageVector = Icons.Default.Whatsapp,
                contentDescription = "Chat on WhatsApp ${settings.whatsapp}",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun StatusPill(status: BookingStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        BookingStatus.PENDING -> AmberSoft to AmberProgress
        BookingStatus.CONFIRMED -> SkyBlueSoft to SkyBluePrimary
        BookingStatus.TECHNICIAN_ASSIGNED -> SkyBlueSoft to NavyPrimary
        BookingStatus.IN_PROGRESS -> AmberSoft to AmberProgress
        BookingStatus.COMPLETED -> EmeraldSoft to EmeraldSuccess
        BookingStatus.CANCELLED -> CoralSoft to CoralAlert
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = status.value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun BookingProgressVisualizer(
    currentStatus: BookingStatus,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    if (currentStatus == BookingStatus.CANCELLED) {
        Surface(
            color = CoralSoft,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.4f)),
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Cancel,
                    contentDescription = "Booking Cancelled",
                    tint = CoralAlert,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (language == AppLanguage.HI) "बुकिंग रद्द कर दी गई" else "Booking Cancelled",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CoralAlert
                    )
                    Text(
                        text = if (language == AppLanguage.HI)
                            "यदि आपको पुनः शेड्यूल करना है, तो कृपया नई बुकिंग करें या WhatsApp पर संपर्क करें।"
                        else
                            "This ticket has been cancelled. You can place a new booking or contact us on WhatsApp anytime.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoralAlert.copy(alpha = 0.9f)
                    )
                }
            }
        }
        return
    }

    val steps = BookingStatus.progressSteps
    val currentIndex = steps.indexOf(currentStatus).coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Text(
            text = if (language == AppLanguage.HI) "लाइव सेवा प्रगति" else "Live Service Progress",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(14.dp))

        steps.forEachIndexed { idx, step ->
            val reached = idx <= currentIndex
            val isCurrent = idx == currentIndex
            val circleColor by animateColorAsState(
                targetValue = when {
                    step == BookingStatus.COMPLETED && reached -> EmeraldSuccess
                    reached -> SkyBluePrimary
                    else -> MaterialTheme.colorScheme.outline
                },
                label = "step_color"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(circleColor),
                        contentAlignment = Alignment.Center
                    ) {
                        if (reached) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = step.value,
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (idx < steps.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .height(26.dp)
                                .background(
                                    if (idx < currentIndex) SkyBluePrimary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                )
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.padding(top = 3.dp, bottom = if (idx < steps.lastIndex) 12.dp else 0.dp)) {
                    Text(
                        text = if (language == AppLanguage.HI) step.labelHi else step.value,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                        color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isCurrent) {
                        Text(
                            text = when (step) {
                                BookingStatus.PENDING -> "Ticket received by AK Airconditioning Pune."
                                BookingStatus.CONFIRMED -> "Appointment confirmed. Technician allocation in progress."
                                BookingStatus.TECHNICIAN_ASSIGNED -> "Technician assigned & scheduled for your slot."
                                BookingStatus.IN_PROGRESS -> "Technician is currently working on your AC unit."
                                BookingStatus.COMPLETED -> "Service completed. Thank you for choosing AK Airconditioning!"
                                BookingStatus.CANCELLED -> ""
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SkyBluePrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceCatalogCard(
    service: HvacService,
    settings: CompanySettings,
    language: AppLanguage,
    onViewDetails: () -> Unit,
    onBookNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val breakdown = service.computeBreakdown(1, settings)
    val effectiveDiscount = maxOf(service.discountPercent, settings.promoDiscountPercent)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onViewDetails)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = SkyBlueSoft,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = service.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (effectiveDiscount > 0) {
                    Surface(
                        color = EmeraldSoft,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$effectiveDiscount% OFF",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSuccess,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = service.localizedTitle(language),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = service.localizedDescription(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (service.commercialQuote) "Site Survey / Est." else "Starting at",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatInr(service.basePriceInr),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = SkyBluePrimary
                    )
                    if (breakdown.gstInr > 0) {
                        Text(
                            text = "Est. incl. GST: ${formatInr(breakdown.totalInr)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onViewDetails,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Details", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = onBookNow,
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("book_service_${service.id}")
                    ) {
                        Text(
                            text = if (language == AppLanguage.HI) "बुक करें" else "Book",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PuneLocationsAndFooter(
    settings: CompanySettings,
    language: AppLanguage
) {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Why Choose Us
        Text(
            text = LocalizedStrings.whyChooseUsTitle(language),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        val reasons = listOf(
            Triple(Icons.Default.Verified, "Verified Pune Engineers", "Background-checked HVAC specialists with genuine spares."),
            Triple(Icons.Default.Schedule, "Same-Day Express Slot", "Fast arrival across Kothrud, Baner, Wakad, Viman Nagar & Kharadi."),
            Triple(Icons.Default.Shield, "30-Day Service Warranty", "Transparent INR billing & post-service workmanship guarantee."),
            Triple(Icons.Default.AcUnit, "Residential & VRF Experts", "From 1T Split ACs to multi-floor Commercial VRF & Ductables.")
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            reasons.forEach { (icon, title, sub) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SkyBlueSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = NavyPrimary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Our Work / Gallery
        Text(
            text = LocalizedStrings.ourWorkTitle(language),
            style = MaterialTheme.typography.headlineSmall
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_ac_technician),
                        contentDescription = "AK Airconditioning technician inspecting split AC",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        text = "Split & Inverter Diagnostics",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_commercial_hvac),
                        contentDescription = "Commercial Cassette and VRF HVAC installation in Pune",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        text = "Cassette & VRF Projects",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // Testimonials
        Text(
            text = LocalizedStrings.testimonialsTitle(language),
            style = MaterialTheme.typography.headlineSmall
        )
        val reviews = listOf(
            Triple("Rohan Kulkarni • Baner", "Split AC Foam Jet Cleaning", "Technician arrived on time with waterproof cover, zero mess, and cooling improved immediately."),
            Triple("Sneha Joshi • Kothrud", "R32 Gas Refilling", "Did a proper nitrogen leak test before refilling. Transparent pricing matched what was shown in the app."),
            Triple("Mehta Clinics • Viman Nagar", "Cassette AC AMC", "Reliable quarterly HVAC maintenance for our 4 clinic units with prompt GST invoicing.")
        )
        reviews.forEach { (author, serviceName, quote) ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        repeat(5) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = AmberProgress,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(serviceName, style = MaterialTheme.typography.labelSmall, color = SkyBluePrimary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("\"$quote\"", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(author, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Service Locations
        Text(
            text = LocalizedStrings.serviceLocationsTitle(language),
            style = MaterialTheme.typography.headlineSmall
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            settings.serviceLocations.forEach { area ->
                AssistChip(
                    onClick = {},
                    leadingIcon = {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = SkyBluePrimary)
                    },
                    label = { Text(area, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        // Contact & Dark Navy Footer
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = NavyDeep,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = settings.companyName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = settings.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = SkyBlueBright
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = SkyBlueBright, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(settings.address, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = SkyBlueBright, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(settings.workingHours, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = SkyBlueBright, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(settings.email, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { dialCompanyPhone(context, settings.phone) },
                        colors = ButtonDefaults.buttonColors(containerColor = SkyBluePrimary, contentColor = PureWhite),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call Now")
                    }
                    Button(
                        onClick = {
                            openWhatsAppInquiry(
                                context,
                                settings.whatsapp,
                                "Hello ${settings.companyName}, I need AC service in Pune."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Whatsapp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp")
                    }
                }
            }
        }
    }
}
