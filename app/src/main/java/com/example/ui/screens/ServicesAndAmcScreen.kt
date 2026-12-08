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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.unit.dp
import com.example.data.model.AmcPlan
import com.example.data.model.AppLanguage
import com.example.data.model.CompanySettings
import com.example.data.model.DefaultCatalogSeed
import com.example.data.model.HvacService
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlueBright
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SkyBlueSoft
import com.example.util.formatInr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesAndAmcScreen(
    services: List<HvacService>,
    amcPlans: List<AmcPlan>,
    settings: CompanySettings,
    language: AppLanguage,
    initialTab: Int = 0,
    onBookService: (HvacService) -> Unit,
    onRequestAmc: (AmcPlan) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedServiceForDetail by remember { mutableStateOf<HvacService?>(null) }

    val activeServices = services.filter { it.active }
    val filteredServices = remember(activeServices, searchQuery, selectedCategory) {
        activeServices.filter { svc ->
            val matchesCat = selectedCategory == "All" || svc.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                svc.title.contains(searchQuery, ignoreCase = true) ||
                svc.titleHi.contains(searchQuery, ignoreCase = true) ||
                svc.description.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    val activeAmcs = amcPlans.filter { it.active }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Text(
                        text = if (language == AppLanguage.HI) "AC सेवाएं (${activeServices.size})"
                        else "All Services (${activeServices.size})",
                        fontWeight = FontWeight.Bold
                    )
                },
                modifier = Modifier.testTag("tab_all_services")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Text(
                        text = if (language == AppLanguage.HI) "AMC पैकेज (${activeAmcs.size})"
                        else "AMC Plans (${activeAmcs.size})",
                        fontWeight = FontWeight.Bold
                    )
                },
                modifier = Modifier.testTag("tab_amc_plans")
            )
        }

        if (selectedTab == 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    placeholder = {
                        Text(
                            if (language == AppLanguage.HI) "सेवा खोजें (जैसे Gas, Split, VRF)..."
                            else "Search 15+ services (Split, Gas, VRF, AMC)..."
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("service_search_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DefaultCatalogSeed.serviceCategories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredServices, key = { it.id }) { svc ->
                    ServiceCatalogCard(
                        service = svc,
                        settings = settings,
                        language = language,
                        onViewDetails = { selectedServiceForDetail = svc },
                        onBookNow = { onBookService(svc) }
                    )
                }
                if (filteredServices.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No matching services found. Try clearing your filter or ask our AI AC Assistant.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(activeAmcs, key = { it.id }) { plan ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, SkyBluePrimary.copy(alpha = 0.45f)),
                        shadowElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(color = SkyBlueSoft, shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            text = "${plan.durationMonths} Months • ${plan.servicesIncluded} Services",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NavyPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = plan.localizedName(language),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatInr(plan.priceInr),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = SkyBluePrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text("Per Plan", style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            plan.benefits.forEach { benefit ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.padding(vertical = 3.dp)
                                ) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(benefit, style = MaterialTheme.typography.bodyMedium)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "Terms: ${plan.terms}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { onRequestAmc(plan) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyPrimary,
                                    contentColor = PureWhite
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("request_amc_${plan.id}")
                            ) {
                                Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (language == AppLanguage.HI) "AMC बुकिंग अनुरोध करें" else "Request AMC Booking",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedServiceForDetail?.let { svc ->
        val breakdown = svc.computeBreakdown(1, settings)
        ModalBottomSheet(
            onDismissRequest = { selectedServiceForDetail = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(color = SkyBlueSoft, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = svc.category,
                        style = MaterialTheme.typography.labelMedium,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = svc.localizedTitle(language),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = svc.localizedDescription(language),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider()
                Text("Live Admin-Synced Pricing (1 Unit)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                PriceRow("Service Base Price", formatInr(breakdown.baseSubtotalInr))
                if (breakdown.visitingChargeInr > 0) PriceRow("Visiting / Inspection Charge", formatInr(breakdown.visitingChargeInr))
                if (breakdown.customChargeInr > 0) PriceRow(svc.customChargeLabel.ifBlank { "Additional Charge" }, formatInr(breakdown.customChargeInr))
                if (breakdown.discountInr > 0) PriceRow("Promo Discount", "- ${formatInr(breakdown.discountInr)}", EmeraldSuccess)
                if (breakdown.gstInr > 0) PriceRow("GST", formatInr(breakdown.gstInr))
                HorizontalDivider()
                PriceRow("Estimated Total", formatInr(breakdown.totalInr), SkyBluePrimary, bold = true)

                if (svc.customChargeLabel.isNotBlank() && svc.customChargeInr == 0) {
                    Text(
                        text = "Note: ${svc.customChargeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = {
                        selectedServiceForDetail = null
                        onBookService(svc)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.HI) "इस सेवा को बुक करें" else "Book ${svc.title}",
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun PriceRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}
