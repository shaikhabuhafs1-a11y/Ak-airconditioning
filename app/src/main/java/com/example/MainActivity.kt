package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationSearching
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.ai.AcAiAssistantRepository
import com.example.data.firebase.HvacRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.configureAppCheck
import com.example.data.firebase.signOutUser
import com.example.data.model.AmcPlan
import com.example.data.model.DefaultCatalogSeed
import com.example.data.model.HvacService
import com.example.data.model.LocalizedStrings
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookServiceScreen
import com.example.ui.screens.FloatingWhatsAppAndCallFab
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ServicesAndAmcScreen
import com.example.ui.screens.TrackBookingScreen
import com.example.ui.screens.AkTopBar
import com.example.ui.theme.AkAirconditionerTheme
import com.example.ui.viewmodel.HvacViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_SERVICES = "services"
const val ROUTE_TRACK = "track"
const val ROUTE_AI = "ai_assistant"
const val ROUTE_BOOK = "book_service"
const val ROUTE_ADMIN = "admin_dashboard"

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure App Check with launch intent before any UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            AkAirconditionerTheme {
                AkAirconditionerRoot()
            }
        }
    }
}

@Composable
fun AkAirconditionerRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            val viewModel: HvacViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        HvacViewModel(
                            repository = HvacRepository(db),
                            aiRepository = AcAiAssistantRepository(),
                            currentUserId = user.uid,
                            userEmail = user.email,
                            isEmailVerified = user.isEmailVerified,
                            userDisplayName = user.displayName
                        )
                    }
                }
            )
            MainAuthenticatedShell(
                viewModel = viewModel,
                onSignOut = {
                    signOutUser(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

@Composable
private fun MainAuthenticatedShell(
    viewModel: HvacViewModel,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    val language by viewModel.language.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val servicesState by viewModel.servicesState.collectAsStateWithLifecycle()
    val amcState by viewModel.amcPlansState.collectAsStateWithLifecycle()
    val settings by viewModel.companySettingsState.collectAsStateWithLifecycle()
    val customerBookingsState by viewModel.customerBookingsState.collectAsStateWithLifecycle()
    val adminBookingsState by viewModel.adminBookingsState.collectAsStateWithLifecycle()
    val trackedCode by viewModel.trackedBookingCode.collectAsStateWithLifecycle()
    val trackedState by viewModel.trackedBookingState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val isSubmittingBooking by viewModel.isSubmittingBooking.collectAsStateWithLifecycle()
    val lastCreatedBooking by viewModel.lastCreatedBooking.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingReply.collectAsStateWithLifecycle()
    val isAiBusy by viewModel.isAiBusy.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val recommendationState by viewModel.recommendationState.collectAsStateWithLifecycle()

    val services = remember(servicesState) {
        (servicesState as? UiState.Success)?.data?.takeIf { it.isNotEmpty() }
            ?: DefaultCatalogSeed.defaultServices
    }
    val amcPlans = remember(amcState) {
        (amcState as? UiState.Success)?.data?.takeIf { it.isNotEmpty() }
            ?: DefaultCatalogSeed.defaultAmcPlans
    }
    val adminBookings = remember(adminBookingsState) {
        (adminBookingsState as? UiState.Success)?.data.orEmpty()
    }

    var preselectedService by remember { mutableStateOf<HvacService?>(null) }
    var preselectedAmc by remember { mutableStateOf<AmcPlan?>(null) }
    var preselectedProblem by remember { mutableStateOf("") }
    var pendingAiPrompt by remember { mutableStateOf<String?>(null) }
    var servicesInitialTab by remember { mutableIntStateOf(0) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    val navItems = remember(language, isAdmin) {
        buildList {
            add(NavTabItem(ROUTE_HOME, LocalizedStrings.navHome(language), Icons.Filled.Home, Icons.Outlined.Home, "nav_home"))
            add(NavTabItem(ROUTE_SERVICES, LocalizedStrings.navServices(language), Icons.Filled.Build, Icons.Outlined.Build, "nav_services"))
            add(NavTabItem(ROUTE_TRACK, LocalizedStrings.navTrack(language), Icons.Filled.LocationSearching, Icons.Outlined.LocationSearching, "nav_track"))
            add(NavTabItem(ROUTE_AI, LocalizedStrings.navAi(language), Icons.Filled.SmartToy, Icons.Outlined.SmartToy, "nav_ai"))
            if (isAdmin) {
                add(NavTabItem(ROUTE_ADMIN, LocalizedStrings.navAdmin(language), Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, "nav_admin"))
            }
        }
    }

    val isExpandedWidth = LocalConfiguration.current.screenWidthDp >= 720

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(ROUTE_HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openBookingForService: (HvacService?, String) -> Unit = { svc, symptom ->
        preselectedService = svc
        preselectedAmc = null
        preselectedProblem = symptom
        navController.navigate(ROUTE_BOOK)
    }

    val openBookingForAmc: (AmcPlan) -> Unit = { plan ->
        preselectedAmc = plan
        preselectedService = null
        preselectedProblem = ""
        navController.navigate(ROUTE_BOOK)
    }

    Scaffold(
        topBar = {
            AkTopBar(
                companyName = settings.companyName,
                language = language,
                isAdmin = isAdmin,
                userEmail = viewModel.userEmail,
                onToggleLanguage = { viewModel.toggleLanguage() },
                onSignOut = onSignOut
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (currentRoute != ROUTE_AI) {
                FloatingWhatsAppAndCallFab(settings = settings)
            }
        },
        bottomBar = {
            if (!isExpandedWidth && currentRoute != ROUTE_BOOK) {
                NavigationBar {
                    navItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTab(item.route) },
                            icon = { Icon(if (selected) item.selectedIcon else item.unselectedIcon, contentDescription = item.label) },
                            label = { Text(item.label, maxLines = 1) },
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isExpandedWidth && currentRoute != ROUTE_BOOK) {
                NavigationRail {
                    navItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTab(item.route) },
                            icon = { Icon(if (selected) item.selectedIcon else item.unselectedIcon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            services = services,
                            amcPlans = amcPlans,
                            settings = settings,
                            language = language,
                            onBookServiceClick = { svc -> openBookingForService(svc, "") },
                            onBrowseServicesClick = {
                                servicesInitialTab = 0
                                navigateTab(ROUTE_SERVICES)
                            },
                            onTrackBookingClick = { navigateTab(ROUTE_TRACK) },
                            onOpenAiClick = { symptom ->
                                if (!symptom.isNullOrBlank()) {
                                    pendingAiPrompt = symptom
                                }
                                navigateTab(ROUTE_AI)
                            },
                            onRequestAmcClick = openBookingForAmc
                        )
                    }
                    composable(ROUTE_SERVICES) {
                        ServicesAndAmcScreen(
                            services = services,
                            amcPlans = amcPlans,
                            settings = settings,
                            language = language,
                            initialTab = servicesInitialTab,
                            onBookService = { svc -> openBookingForService(svc, "") },
                            onRequestAmc = openBookingForAmc
                        )
                    }
                    composable(ROUTE_TRACK) {
                        TrackBookingScreen(
                            trackedCode = trackedCode,
                            trackedState = trackedState,
                            customerBookingsState = customerBookingsState,
                            settings = settings,
                            language = language,
                            onSearchCode = { viewModel.setTrackedBookingCode(it) },
                            onCancelBooking = { viewModel.cancelMyBooking(it) }
                        )
                    }
                    composable(ROUTE_AI) {
                        AiAssistantScreen(
                            services = services,
                            settings = settings,
                            language = language,
                            chatMessages = chatMessages,
                            streamingReply = streamingReply,
                            isAiBusy = isAiBusy,
                            aiError = aiError,
                            recommendationState = recommendationState,
                            initialPrompt = pendingAiPrompt,
                            onConsumeInitialPrompt = { pendingAiPrompt = null },
                            onSendMessage = { text, bmp -> viewModel.sendAiMessage(text, bmp) },
                            onRequestRecommendation = { symptom, bmp -> viewModel.requestServiceRecommendation(symptom, bmp) },
                            onClearChat = { viewModel.clearChat() },
                            onBookRecommendedService = { svc, symptom -> openBookingForService(svc, symptom) }
                        )
                    }
                    composable(ROUTE_BOOK) {
                        BookServiceScreen(
                            services = services,
                            settings = settings,
                            language = language,
                            preselectedService = preselectedService,
                            preselectedAmc = preselectedAmc,
                            preselectedProblem = preselectedProblem,
                            defaultUserName = viewModel.userDisplayName,
                            defaultUserEmail = viewModel.userEmail,
                            isSubmitting = isSubmittingBooking,
                            lastCreatedBooking = lastCreatedBooking,
                            onBack = { navController.popBackStack() },
                            onSubmitBooking = { viewModel.submitBooking(it) },
                            onDismissConfirmation = { viewModel.clearLastCreatedBooking() },
                            onTrackCreatedBooking = { code ->
                                viewModel.setTrackedBookingCode(code)
                                navController.popBackStack()
                                navigateTab(ROUTE_TRACK)
                            }
                        )
                    }
                    composable(ROUTE_ADMIN) {
                        AdminDashboardScreen(
                            isAdmin = isAdmin,
                            services = services,
                            amcPlans = amcPlans,
                            bookings = adminBookings,
                            settings = settings,
                            onSeedCatalog = { viewModel.seedCatalogNow() },
                            onUpdateBooking = { bk, status, techName, techPhone, notes, adjustedPrice ->
                                viewModel.updateBookingAsAdmin(bk, status, techName, techPhone, notes, adjustedPrice)
                            },
                            onSaveService = { viewModel.saveService(it) },
                            onToggleServiceActive = { viewModel.toggleServiceActive(it) },
                            onDeleteService = { viewModel.deleteService(it) },
                            onSaveAmcPlan = { viewModel.saveAmcPlan(it) },
                            onDeleteAmcPlan = { viewModel.deleteAmcPlan(it) },
                            onSaveCompanySettings = { viewModel.saveCompanySettings(it) }
                        )
                    }
                }
            }
        }
    }
}
