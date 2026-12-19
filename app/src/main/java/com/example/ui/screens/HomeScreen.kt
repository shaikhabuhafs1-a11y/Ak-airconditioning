package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AmcPlan
import com.example.data.model.AppLanguage
import com.example.data.model.CompanySettings
import com.example.data.model.HvacService
import com.example.data.model.LocalizedStrings
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlueBright
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SkyBlueSoft
import com.example.util.formatInr

@Composable
fun HomeScreen(
    services: List<HvacService>,
    amcPlans: List<AmcPlan>,
    settings: CompanySettings,
    language: AppLanguage,
    onBookServiceClick: (HvacService?) -> Unit,
    onBrowseServicesClick: () -> Unit,
    onTrackBookingClick: () -> Unit,
    onOpenAiClick: (String?) -> Unit,
    onRequestAmcClick: (AmcPlan) -> Unit
) {
    val activeServices = services.filter { it.active }
    val activeAmcs = amcPlans.filter { it.active }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = NavyDeep,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hvac_hero),
                            contentDescription = "AK Airconditioning Pune HVAC Service Hero",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            NavyDeep.copy(alpha = 0.15f),
                                            NavyDeep.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        Surface(
                            color = SkyBlueBright,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = LocalizedStrings.heroBadge(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = NavyDeep,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = LocalizedStrings.heroTitle(language),
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = LocalizedStrings.heroSubtitle(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SkyBlueSoft
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onBookServiceClick(activeServices.firstOrNull()) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SkyBluePrimary,
                                    contentColor = PureWhite
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("hero_book_service_button")
                            ) {
                                Text(
                                    text = LocalizedStrings.bookServiceCta(language),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            OutlinedButton(
                                onClick = onTrackBookingClick,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                                border = BorderStroke(1.dp, SkyBlueBright.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("hero_track_booking_button")
                            ) {
                                Text(
                                    text = LocalizedStrings.trackBookingCta(language),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Quick Actions Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Default.CalendarMonth,
                    label = if (language == AppLanguage.HI) "बुक करें" else "Book Now",
                    onClick = { onBookServiceClick(null) },
                    modifier = Modifier.weight(1f).testTag("quick_book_tile")
                )
                QuickActionTile(
                    icon = Icons.Default.LocationSearching,
                    label = if (language == AppLanguage.HI) "ID ट्रैक" else "Track ID",
                    onClick = onTrackBookingClick,
                    modifier = Modifier.weight(1f).testTag("quick_track_tile")
                )
                QuickActionTile(
                    icon = Icons.Default.Build,
                    label = if (language == AppLanguage.HI) "15+ सेवाएं" else "Services",
                    onClick = onBrowseServicesClick,
                    modifier = Modifier.weight(1f).testTag("quick_services_tile")
                )
                QuickActionTile(
                    icon = Icons.Default.SmartToy,
                    label = if (language == AppLanguage.HI) "AI सलाह" else "Ask AI",
                    onClick = { onOpenAiClick(null) },
                    modifier = Modifier.weight(1f).testTag("quick_ai_tile")
                )
            }
        }

        // 2b. AI Service Assistant Quick Troubleshooter Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SkyBlueSoft.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, SkyBluePrimary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = NavyPrimary,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.SmartToy,
                                        contentDescription = null,
                                        tint = SkyBlueBright,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (language == AppLanguage.HI) "AI AC समस्या सहायक" else "AI AC Service Assistant",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = if (language == AppLanguage.HI)
                                        "सुरक्षित जांच स्टेप्स और सही सेवा तुरंत चुनें"
                                    else
                                        "Safe troubleshooting steps & instant service match",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        TextButton(
                            onClick = { onOpenAiClick(null) },
                            modifier = Modifier.testTag("home_ai_open_button")
                        ) {
                            Text(if (language == AppLanguage.HI) "खोलें" else "Open", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val homeSymptoms = if (language == AppLanguage.HI) {
                            listOf("AC ठंडा नहीं कर रहा", "अजीब आवाज़ आ रही है", "पानी टपक रहा है")
                        } else {
                            listOf("AC is not cooling", "Making strange noises", "Water dripping inside")
                        }
                        items(homeSymptoms) { symptom ->
                            OutlinedButton(
                                onClick = { onOpenAiClick(symptom) },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.3f)),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(
                                    text = symptom,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NavyPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Featured Services Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = LocalizedStrings.ourServicesTitle(language),
                    style = MaterialTheme.typography.headlineSmall
                )
                TextButton(onClick = onBrowseServicesClick) {
                    Text(if (language == AppLanguage.HI) "सभी देखें" else "View All (${activeServices.size})")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(activeServices.take(6), key = { it.id }) { svc ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .width(230.dp)
                            .clickable { onBookServiceClick(svc) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Surface(color = SkyBlueSoft, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = svc.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = svc.localizedTitle(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = svc.localizedDescription(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatInr(svc.basePriceInr),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SkyBluePrimary
                                )
                                Text(
                                    text = if (language == AppLanguage.HI) "बुक करें →" else "Book →",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. AMC Packages Showcase
        item {
            Text(
                text = LocalizedStrings.amcPackagesTitle(language),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                activeAmcs.forEach { plan ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = NavyElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = plan.localizedName(language),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${plan.durationMonths} Months • ${plan.servicesIncluded} Scheduled Visits",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SkyBlueBright
                                    )
                                }
                                Text(
                                    text = formatInr(plan.priceInr),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            plan.benefits.take(3).forEach { benefit ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                ) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = SkyBlueBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = benefit,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite.copy(alpha = 0.92f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onRequestAmcClick(plan) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SkyBlueBright,
                                    contentColor = NavyDeep
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("home_amc_request_${plan.id}")
                            ) {
                                Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (language == AppLanguage.HI) "AMC प्लान चुनें" else "Request AMC Plan",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Why Choose Us, Gallery, Reviews, Pune Locations & Contact Footer
        item {
            PuneLocationsAndFooter(settings = settings, language = language)
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SkyBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = NavyPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
