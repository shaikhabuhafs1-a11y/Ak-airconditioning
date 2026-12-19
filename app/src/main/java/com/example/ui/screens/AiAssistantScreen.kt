package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BuildCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Whatsapp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.CompanySettings
import com.example.data.model.HvacService
import com.example.ui.theme.AmberProgress
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlueBright
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SkyBlueSoft
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.AiChatMessage
import com.example.ui.viewmodel.AiRecommendationState
import com.example.util.formatInr
import com.example.util.loadScaledBitmapFromUri
import com.example.util.openWhatsAppInquiry

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiAssistantScreen(
    services: List<HvacService>,
    settings: CompanySettings,
    language: AppLanguage,
    chatMessages: List<AiChatMessage>,
    streamingReply: String?,
    isAiBusy: Boolean,
    aiError: String?,
    recommendationState: AiRecommendationState,
    initialPrompt: String? = null,
    onConsumeInitialPrompt: () -> Unit = {},
    onSendMessage: (String, Bitmap?) -> Unit,
    onRequestRecommendation: (String, Bitmap?) -> Unit,
    onClearChat: () -> Unit,
    onBookRecommendedService: (HvacService, String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var promptInput by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val chatListState = rememberLazyListState()

    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            selectedTab = 0
            onSendMessage(initialPrompt, null)
            onConsumeInitialPrompt()
        }
    }

    LaunchedEffect(chatMessages.size, streamingReply) {
        if (chatMessages.isNotEmpty() || streamingReply != null) {
            val targetIndex = (chatMessages.size + if (streamingReply != null) 1 else 0).coerceAtLeast(0)
            chatListState.animateScrollToItem(targetIndex)
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            attachedBitmap = uri?.let { loadScaledBitmapFromUri(context, it, 1024) }
        }
    )

    val quickSymptoms = remember(language) {
        if (language == AppLanguage.HI) {
            listOf(
                "AC ठंडा नहीं कर रहा है",
                "AC से अजीब आवाज़ आ रही है",
                "इंडोर यूनिट से पानी टपक रहा है",
                "AC से बदबू आ रही है",
                "जनरल सर्विसिंग और डीप क्लीनिंग में अंतर?"
            )
        } else {
            listOf(
                "AC is not cooling",
                "Making strange noises",
                "Water dripping from indoor unit",
                "Bad smell from AC",
                "General Service vs Deep Cleaning?"
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Safety Disclaimer Banner
        Surface(
            color = AmberSoft.copy(alpha = 0.85f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (language == AppLanguage.HI)
                        "AI केवल सुरक्षित प्राथमिक जांच बताता है — सटीक जांच के लिए टेक्नीशियन विजिट बुक करें।"
                    else
                        "AI shares safe basic checks & service matches only — book an inspection for accurate fault diagnosis.",
                    style = MaterialTheme.typography.labelSmall,
                    color = NavyPrimary
                )
            }
        }

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Text(
                        text = if (language == AppLanguage.HI) "AI समस्या चैट" else "Troubleshoot Chat",
                        fontWeight = FontWeight.Bold
                    )
                },
                modifier = Modifier.testTag("ai_tab_chat")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Text(
                        text = if (language == AppLanguage.HI) "सेवा सुझाव कार्ड" else "Quick Service Match",
                        fontWeight = FontWeight.Bold
                    )
                },
                modifier = Modifier.testTag("ai_tab_recommender")
            )
        }

        if (selectedTab == 0) {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = chatListState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (chatMessages.isEmpty() && streamingReply == null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = NavyDeep,
                                border = BorderStroke(1.dp, SkyBlueBright.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = CircleShape,
                                            color = SkyBluePrimary.copy(alpha = 0.2f),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Default.SmartToy, contentDescription = null, tint = SkyBlueBright, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = if (language == AppLanguage.HI) "AK एयरकंडीशनिंग AI सहायक" else "AK Airconditioning AI Assistant",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = PureWhite
                                            )
                                            Text(
                                                text = if (language == AppLanguage.HI) "सुरक्षित जांच • सही सेवा सुझाव • तुरंत बुकिंग" else "Safe basic checks • Matched service • Direct booking",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SkyBlueBright
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (language == AppLanguage.HI)
                                            "अपनी AC की समस्या लिखें (जैसे 'कूलिंग नहीं हो रही' या 'अजीब आवाज़ आ रही है') या फोटो अपलोड करें।"
                                        else
                                            "Type any AC symptom (like 'not cooling' or 'making strange noises') or attach a photo. Get safe homeowner steps and a direct link to book the right service.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SkyBlueSoft
                                    )
                                }
                            }
                        }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (language == AppLanguage.HI) "आम समस्याएं चुनें:" else "Tap a common AC issue:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(quickSymptoms) { prompt ->
                                        AssistChip(
                                            onClick = { onSendMessage(prompt, null) },
                                            label = { Text(prompt, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(chatMessages) { msg ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (msg.isUser) NavyPrimary else MaterialTheme.colorScheme.surface,
                                border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (msg.isUser) "You${if (msg.hasImage) " (Photo attached)" else ""}" else "AK AI Service Assistant",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (msg.isUser) PureWhite.copy(alpha = 0.78f) else SkyBluePrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (msg.isUser) PureWhite else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            if (!msg.isUser && msg.recommendedServiceIds.isNotEmpty()) {
                                val matched = msg.recommendedServiceIds.mapNotNull { id ->
                                    services.firstOrNull { it.id == id && it.active }
                                }
                                matched.forEach { svc ->
                                    RecommendedServiceBookCard(
                                        service = svc,
                                        settings = settings,
                                        language = language,
                                        onBookClick = { onBookRecommendedService(svc, msg.sourceSymptom) }
                                    )
                                }
                            }
                        }
                    }

                    if (streamingReply != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, SkyBluePrimary.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("AK AI Service Assistant • preparing steps...", style = MaterialTheme.typography.labelSmall, color = SkyBluePrimary, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = streamingReply.ifBlank { "Analyzing your AC issue and matching the right service..." },
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    aiError?.let { err ->
                        item {
                            Surface(color = CoralSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(err, color = CoralAlert, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                            }
                        }
                    }
                }

                // Input Bar
                Surface(
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        if (attachedBitmap != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 4.dp)
                            ) {
                                Text("AC photo ready to inspect", style = MaterialTheme.typography.labelSmall, color = SkyBluePrimary)
                                Spacer(modifier = Modifier.width(6.dp))
                                IconButton(onClick = { attachedBitmap = null }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove photo", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.testTag("ai_attach_photo_button")
                            ) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Attach AC photo", tint = SkyBluePrimary)
                            }
                            OutlinedTextField(
                                value = promptInput,
                                onValueChange = { promptInput = it },
                                placeholder = {
                                    Text(
                                        if (language == AppLanguage.HI) "AC की समस्या लिखें (जैसे 'कूलिंग नहीं हो रही')..."
                                        else "Type AC problem (e.g., not cooling, strange noise)..."
                                    )
                                },
                                maxLines = 3,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_chat_input")
                            )
                            Button(
                                onClick = {
                                    val msg = promptInput
                                    val img = attachedBitmap
                                    promptInput = ""
                                    attachedBitmap = null
                                    onSendMessage(msg, img)
                                },
                                enabled = promptInput.isNotBlank() && !isAiBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite),
                                modifier = Modifier
                                    .height(50.dp)
                                    .testTag("ai_send_button")
                            ) {
                                if (isAiBusy) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = PureWhite, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                                }
                            }
                        }
                        if (chatMessages.isNotEmpty()) {
                            TextButton(onClick = onClearChat, modifier = Modifier.align(Alignment.End)) {
                                Text("Clear Conversation", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        } else {
            var symptomText by remember { mutableStateOf("") }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SkyBluePrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (language == AppLanguage.HI) "स्मार्ट AC समस्या विश्लेषक" else "Smart AC Service Matcher",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.HI)
                                    "समस्या लिखें या नीचे दिए बटन चुनें — सुरक्षित जांच और सही सेवा का सीधा बुकिंग कार्ड पाएं।"
                                else
                                    "Describe your AC problem (or tap a quick symptom). Get safe troubleshooting steps, urgency guidance, and a direct booking button from our live service catalog.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                quickSymptoms.take(4).forEach { symptom ->
                                    AssistChip(
                                        onClick = {
                                            symptomText = symptom
                                            onRequestRecommendation(symptom, attachedBitmap)
                                        },
                                        label = { Text(symptom, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = symptomText,
                                onValueChange = { symptomText = it },
                                label = { Text("Describe AC symptoms (e.g., not cooling, strange noise)") },
                                minLines = 3,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_symptom_input")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (attachedBitmap == null) "Attach Photo" else "Photo Ready")
                                }
                                Button(
                                    onClick = { onRequestRecommendation(symptomText, attachedBitmap) },
                                    enabled = symptomText.isNotBlank() && recommendationState !is AiRecommendationState.Loading,
                                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("ai_recommend_button")
                                ) {
                                    Text("Troubleshoot & Match")
                                }
                            }
                        }
                    }
                }

                item {
                    when (recommendationState) {
                        is AiRecommendationState.Idle -> {}
                        is AiRecommendationState.Loading -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        is AiRecommendationState.Error -> {
                            Surface(color = CoralSoft, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(recommendationState.message, color = CoralAlert, modifier = Modifier.padding(14.dp))
                            }
                        }
                        is AiRecommendationState.Success -> {
                            val res = recommendationState.result
                            val matchedService = services.firstOrNull {
                                it.active && it.title.equals(res.recommendedServiceTitle, ignoreCase = true)
                            } ?: services.firstOrNull {
                                it.active && it.title.contains(res.recommendedServiceTitle, ignoreCase = true)
                            } ?: services.firstOrNull { it.active && it.title.equals("AC Repair", ignoreCase = true) }

                            val urgencyColor = when {
                                res.urgencyLevel.contains("Urgent", ignoreCase = true) -> CoralAlert
                                res.urgencyLevel.contains("Soon", ignoreCase = true) -> AmberProgress
                                else -> EmeraldSuccess
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, SkyBluePrimary),
                                shadowElevation = 2.dp,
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
                                        Text(
                                            text = "RECOMMENDED SERVICE",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SkyBluePrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Surface(
                                            color = urgencyColor.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = res.urgencyLevel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = urgencyColor,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = matchedService?.localizedTitle(language) ?: res.recommendedServiceTitle,
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        matchedService?.let { svc ->
                                            val breakdown = svc.computeBreakdown(1, settings)
                                            Text(
                                                text = formatInr(breakdown.totalInr),
                                                fontFamily = JetBrainsMonoFontFamily,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = SkyBluePrimary
                                            )
                                        }
                                    }

                                    Text(res.reason, style = MaterialTheme.typography.bodyMedium)

                                    if (res.safeChecklist.isNotEmpty()) {
                                        HorizontalDivider()
                                        Text(
                                            text = if (language == AppLanguage.HI) "सुरक्षित प्राथमिक जांच (टेक्नीशियन आने से पहले):" else "Safe Basic Troubleshooting Steps:",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                        res.safeChecklist.forEachIndexed { idx, tip ->
                                            Row(
                                                verticalAlignment = Alignment.Top,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = EmeraldSuccess,
                                                    modifier = Modifier
                                                        .padding(top = 2.dp)
                                                        .size(16.dp)
                                                )
                                                Text(
                                                    text = "${idx + 1}. $tip",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        color = AmberSoft.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = res.technicianNotice,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NavyPrimary,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }

                                    if (matchedService != null) {
                                        Button(
                                            onClick = { onBookRecommendedService(matchedService, recommendationState.sourceSymptom) },
                                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("ai_book_recommended_button")
                                        ) {
                                            Text(
                                                text = "Book ${matchedService.localizedTitle(language)} • ${formatInr(matchedService.basePriceInr)}",
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            openWhatsAppInquiry(
                                                context,
                                                settings.whatsapp,
                                                "Hi AK Airconditioning, my AC issue is: \"${recommendationState.sourceSymptom}\". AI suggested ${res.recommendedServiceTitle}. Please assist."
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Default.Whatsapp, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ask Technician on WhatsApp", color = WhatsAppGreen, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecommendedServiceBookCard(
    service: HvacService,
    settings: CompanySettings,
    language: AppLanguage,
    onBookClick: () -> Unit
) {
    val breakdown = service.computeBreakdown(1, settings)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SkyBlueSoft.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, SkyBluePrimary.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = NavyPrimary,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.BuildCircle, contentDescription = null, tint = SkyBlueBright, modifier = Modifier.size(20.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (language == AppLanguage.HI) "सुझाई गई सेवा" else "Recommended Service",
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyBluePrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = service.localizedTitle(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Est. ${formatInr(breakdown.totalInr)} (incl. GST/charges)",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = NavyPrimary
                )
            }
            Button(
                onClick = onBookClick,
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = PureWhite),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("ai_chat_book_${service.id}")
            ) {
                Text(
                    text = if (language == AppLanguage.HI) "बुक करें" else "Book",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}
