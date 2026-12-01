package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOutFromFirebase
import com.example.data.SiteRepository
import com.example.model.AppPage
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.utils.SmkUtils
import com.example.viewmodel.SmkViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmkTheme {
                SmkAuthenticatedGate()
            }
        }
    }
}

@Composable
fun SmkAuthenticatedGate(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    val uid = user?.uid.orEmpty()
    val email = user?.email.orEmpty()
    val isVerifiedOwner = user != null &&
        email.equals(SiteRepository.OWNER_EMAIL, ignoreCase = true) &&
        user.isEmailVerified

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var activePage by remember { mutableStateOf(AppPage.HOME) }
    var activeAdminUnlocked by remember { mutableStateOf(false) }

    key(uid) {
        val viewModel: SmkViewModel = viewModel(
            key = uid.ifBlank { "public_guest" },
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY]) {
                        "APPLICATION_KEY missing from CreationExtras"
                    }
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    val repo = SiteRepository(db = db, auth = Firebase.auth, context = app)
                    SmkViewModel(
                        repository = repo,
                        currentUserId = uid,
                        currentUserEmail = email,
                        isVerifiedOwner = isVerifiedOwner,
                        initialPage = activePage,
                        initialAdminUnlocked = activeAdminUnlocked
                    )
                }
            }
        )
        val uiStateForSync by viewModel.uiState.collectAsStateWithLifecycle()
        LaunchedEffect(uiStateForSync.currentPage, uiStateForSync.isAdminAuthenticated) {
            activePage = uiStateForSync.currentPage
            activeAdminUnlocked = uiStateForSync.isAdminAuthenticated
        }
        SmkAppRoot(
            viewModel = viewModel,
            onPrepareOwnerSignIn = { isUnlocked ->
                activePage = AppPage.ADMIN
                activeAdminUnlocked = isUnlocked
            },
            onSignOut = {
                activePage = AppPage.HOME
                activeAdminUnlocked = false
                signOutFromFirebase(credentialManager, scope)
            }
        )
    }
}

@Composable
fun SmkAppRoot(
    viewModel: SmkViewModel,
    onPrepareOwnerSignIn: (Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val storedState by viewModel.storedState.collectAsStateWithLifecycle()
    val siteData by viewModel.activeSiteData.collectAsStateWithLifecycle()
    val userBookingsState by viewModel.userBookingsState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val homeListState = rememberLazyListState()
    val aboutListState = rememberLazyListState()
    val servicesListState = rememberLazyListState()
    val partsListState = rememberLazyListState()
    val reviewsListState = rememberLazyListState()
    val contactListState = rememberLazyListState()

    val currentListState = when (uiState.currentPage) {
        AppPage.HOME -> homeListState
        AppPage.ABOUT -> aboutListState
        AppPage.SERVICES -> servicesListState
        AppPage.PARTS -> partsListState
        AppPage.REVIEWS -> reviewsListState
        AppPage.CONTACT -> contactListState
        AppPage.ADMIN -> homeListState
    }

    LaunchedEffect(uiState.currentPage) {
        if (uiState.currentPage != AppPage.ADMIN) {
            currentListState.scrollToItem(0)
        }
    }

    val showBackToTop by remember {
        derivedStateOf { currentListState.firstVisibleItemIndex > 1 }
    }

    BackHandler(
        enabled = drawerState.isOpen ||
            uiState.currentPage != AppPage.HOME ||
            uiState.selectedProductId != null ||
            uiState.lightboxImage != null ||
            uiState.showImageCredits
    ) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            viewModel.navigateBack()
        }
    }

    if (uiState.currentPage == AppPage.ADMIN) {
        Box(modifier = Modifier.fillMaxSize()) {
            AdminScreen(
                uiState = uiState,
                storedState = storedState,
                viewModel = viewModel,
                onPrepareOwnerSignIn = { onPrepareOwnerSignIn(uiState.isAdminAuthenticated) },
                onSignOut = onSignOut,
                onExitAdmin = { viewModel.navigateTo(AppPage.HOME) }
            )
            SmkToastHost(
                message = uiState.toastMessage,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp)
            )
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(SmkWhite)) {
        val isWideScreen = maxWidth >= 600.dp

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                SmkDrawerContent(
                    currentPage = uiState.currentPage,
                    site = siteData.site,
                    userEmail = uiState.userEmail,
                    onNavigate = { viewModel.navigateTo(it) },
                    onSignOut = onSignOut,
                    onClose = { scope.launch { drawerState.close() } }
                )
            }
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (isWideScreen) {
                    SmkNavigationRail(
                        currentPage = uiState.currentPage,
                        onSelectPage = { viewModel.navigateTo(it) }
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Scaffold(
                        containerColor = SmkWhite,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        topBar = {
                            SmkTopBar(
                                site = siteData.site,
                                isPreviewMode = storedState.previewMode,
                                hasDraftChanges = storedState.hasUnsavedChanges,
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onLogoClick = { viewModel.navigateTo(AppPage.HOME) },
                                onWhatsAppClick = {
                                    SmkUtils.openDirectWhatsAppLink(
                                        context,
                                        siteData.site.directWhatsappUrl,
                                        siteData.site.whatsapp,
                                        ""
                                    )
                                },
                                onTogglePreview = viewModel::setPreviewMode
                            )
                        },
                        bottomBar = {
                            if (!isWideScreen) {
                                SmkBottomNavBar(
                                    currentPage = uiState.currentPage,
                                    onSelectPage = { viewModel.navigateTo(it) }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (uiState.currentPage) {
                                AppPage.HOME -> HomeScreen(
                                    data = siteData,
                                    listState = homeListState,
                                    onNavigate = { viewModel.navigateTo(it) },
                                    onNavigateByLink = viewModel::navigateByLink,
                                    onBookService = viewModel::bookService,
                                    onOpenProduct = viewModel::openProductDetail,
                                    onOpenCredits = { viewModel.toggleImageCredits(true) }
                                )
                                AppPage.ABOUT -> AboutScreen(
                                    data = siteData,
                                    listState = aboutListState,
                                    onNavigate = { viewModel.navigateTo(it) },
                                    onOpenCredits = { viewModel.toggleImageCredits(true) }
                                )
                                AppPage.SERVICES -> ServicesScreen(
                                    data = siteData,
                                    listState = servicesListState,
                                    onNavigate = { viewModel.navigateTo(it) },
                                    onBookService = viewModel::bookService,
                                    onOpenCredits = { viewModel.toggleImageCredits(true) }
                                )
                                AppPage.PARTS -> PartsShopScreen(
                                    data = siteData,
                                    filterState = uiState.partsFilter,
                                    selectedProductId = uiState.selectedProductId,
                                    listState = partsListState,
                                    onSearchChange = viewModel::updatePartsSearch,
                                    onCategorySelect = viewModel::selectPartsCategory,
                                    onModelToggle = viewModel::togglePartsModel,
                                    onMaxPriceChange = viewModel::updatePartsMaxPrice,
                                    onInStockToggle = viewModel::toggleInStockOnly,
                                    onSortChange = viewModel::updatePartsSort,
                                    onPageChange = viewModel::setPartsPage,
                                    onClearFilters = viewModel::clearPartsFilters,
                                    onOpenProduct = viewModel::openProductDetail,
                                    onCloseProduct = viewModel::closeProductDetail,
                                    onOpenLightbox = viewModel::openLightbox,
                                    onNavigate = { viewModel.navigateTo(it) },
                                    onOpenCredits = { viewModel.toggleImageCredits(true) }
                                )
                                AppPage.REVIEWS -> ReviewsGalleryScreen(
                                    data = siteData,
                                    listState = reviewsListState,
                                    onOpenLightbox = viewModel::openLightbox,
                                    onNavigate = { viewModel.navigateTo(it) },
                                    onOpenCredits = { viewModel.toggleImageCredits(true) }
                                )
                                AppPage.CONTACT -> ContactBookingScreen(
                                    data = siteData,
                                    preselectedService = uiState.preselectedServiceTitle,
                                    userBookingsState = userBookingsState,
                                    listState = contactListState,
                                    onSaveBooking = viewModel::submitBookingRecord,
                                    onClearPreselectedService = viewModel::clearPreselectedService,
                                    onNavigate = { viewModel.navigateTo(it) },
                                    onOpenCredits = { viewModel.toggleImageCredits(true) }
                                )
                                AppPage.ADMIN -> Unit
                            }

                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AnimatedVisibility(
                                    visible = showBackToTop,
                                    enter = fadeIn(),
                                    exit = fadeOut()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .smkShadow(elevation = 10.dp, shape = CircleShape, isDarkSurface = true)
                                            .clip(CircleShape)
                                            .background(SmkBlack)
                                            .clickable {
                                                scope.launch { currentListState.animateScrollToItem(0) }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.KeyboardArrowUp,
                                            contentDescription = "Back to top",
                                            tint = SmkWhite
                                        )
                                    }
                                }
                                FloatingWhatsAppButton(
                                    onClick = {
                                        SmkUtils.openDirectWhatsAppLink(
                                            context,
                                            siteData.site.directWhatsappUrl,
                                            siteData.site.whatsapp,
                                            ""
                                        )
                                    }
                                )
                            }
                        }
                    }

                    SmkToastHost(
                        message = uiState.toastMessage,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 84.dp)
                    )
                }
            }
        }
    }

    if (uiState.lightboxImage != null) {
        LightboxDialog(
            imageSlotOrPath = uiState.lightboxImage!!,
            caption = uiState.lightboxCaption,
            onDismiss = viewModel::closeLightbox
        )
    }
    if (uiState.showImageCredits) {
        ImageCreditsDialog(onDismiss = { viewModel.toggleImageCredits(false) })
    }
}

@Composable
private fun SmkToastHost(message: String?, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        if (message != null) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .smkShadow(elevation = 16.dp, isDarkSurface = true)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SmkBlack)
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.labelLarge,
                    color = SmkWhite
                )
            }
        }
    }
}
