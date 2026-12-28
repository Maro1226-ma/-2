package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.PrayerShadeNotifier
import com.example.data.UserCloudRepository
import com.example.ui.CloudSyncState
import com.example.ui.CloudSyncViewModel
import com.example.ui.NoorTab
import com.example.ui.NoorUiState
import com.example.ui.NoorViewModel
import com.example.ui.SubScreen
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AdhanScreen
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BukhariScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FiqhBookScreen
import com.example.ui.screens.HadithCheckerScreen
import com.example.ui.screens.HijriCalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MuhasabahScreen
import com.example.ui.screens.ParadiseScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuestionsEncyclopediaScreen
import com.example.ui.screens.QuizGameScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.QuranicBooksScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.SeerahScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.TajweedScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.screens.VoiceDhikrScreen
import com.example.ui.screens.getFirebaseAuthOrNull
import com.example.ui.theme.NoorTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: NoorViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val appContext = LocalContext.current.applicationContext
            val firebaseAuth = remember(appContext) { getFirebaseAuthOrNull(appContext) }
            val authUserFlow = remember(firebaseAuth) {
                callbackFlow<FirebaseUser?> {
                    if (firebaseAuth == null) {
                        trySend(null)
                        awaitClose { }
                    } else {
                        trySend(firebaseAuth.currentUser)
                        val listener = FirebaseAuth.AuthStateListener { auth ->
                            trySend(auth.currentUser)
                        }
                        firebaseAuth.addAuthStateListener(listener)
                        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
                    }
                }
            }
            val currentUser by authUserFlow.collectAsStateWithLifecycle(initialValue = firebaseAuth?.currentUser)
            var forceShowAuth by rememberSaveable { mutableStateOf(false) }
            val hasCompletedAuth = state.prefs.authChoiceCompleted

            NoorTheme(themeMode = state.prefs.themeMode) {
                val signedInUser = currentUser
                LaunchedEffect(signedInUser?.uid) {
                    if (signedInUser != null && !hasCompletedAuth) {
                        viewModel.setAuthChoiceCompleted(true)
                    }
                }

                if (!state.prefsLoaded) {
                    Box(modifier = Modifier.fillMaxSize())
                } else if ((signedInUser == null && !hasCompletedAuth) || forceShowAuth) {
                    AuthScreen(
                        onAuthSuccess = {
                            forceShowAuth = false
                            viewModel.setAuthChoiceCompleted(true)
                        },
                        onContinueWithoutSignIn = {
                            forceShowAuth = false
                            viewModel.setAuthChoiceCompleted(true)
                        }
                    )
                } else if (signedInUser != null) {
                    val cloudContext = LocalContext.current.applicationContext
                    key(signedInUser.uid) {
                        val cloudSyncViewModel: CloudSyncViewModel = viewModel(
                            key = signedInUser.uid,
                            factory = viewModelFactory {
                                initializer {
                                    CloudSyncViewModel(
                                        repository = UserCloudRepository(cloudContext),
                                        currentUserId = signedInUser.uid
                                    )
                                }
                            }
                        )
                        val cloudSyncState by cloudSyncViewModel.cloudSyncState.collectAsStateWithLifecycle()

                        LaunchedEffect(signedInUser.uid) {
                            cloudSyncViewModel.syncPrefs(state.prefs)
                        }

                        NoorAppShell(
                            viewModel = viewModel,
                            state = state,
                            currentUser = signedInUser,
                            cloudSyncState = cloudSyncState,
                            onSyncNow = { cloudSyncViewModel.syncPrefs(state.prefs) },
                            onRequestSignIn = {
                                forceShowAuth = true
                                viewModel.closeSubScreen()
                            },
                            onSignOutComplete = {
                                forceShowAuth = true
                                viewModel.setAuthChoiceCompleted(false)
                                viewModel.closeSubScreen()
                            }
                        )
                    }
                } else {
                    NoorAppShell(
                        viewModel = viewModel,
                        state = state,
                        currentUser = null,
                        cloudSyncState = CloudSyncState.Idle,
                        onSyncNow = {},
                        onRequestSignIn = {
                            forceShowAuth = true
                            viewModel.closeSubScreen()
                        },
                        onSignOutComplete = {
                            forceShowAuth = true
                            viewModel.setAuthChoiceCompleted(false)
                            viewModel.closeSubScreen()
                        }
                    )
                }
            }
        }
    }
}

private data class NavDestination(
    val tab: NoorTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navDestinations = listOf(
    NavDestination(
        tab = NoorTab.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    NavDestination(
        tab = NoorTab.QURAN,
        labelRes = R.string.nav_quran,
        selectedIcon = Icons.Rounded.AutoStories,
        unselectedIcon = Icons.Outlined.AutoStories,
        testTag = "nav_quran"
    ),
    NavDestination(
        tab = NoorTab.ADHKAR,
        labelRes = R.string.nav_adhkar,
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_adhkar"
    ),
    NavDestination(
        tab = NoorTab.TASBIH,
        labelRes = R.string.nav_tasbih,
        selectedIcon = Icons.Rounded.TouchApp,
        unselectedIcon = Icons.Outlined.TouchApp,
        testTag = "nav_tasbih"
    ),
    NavDestination(
        tab = NoorTab.EXPLORE,
        labelRes = R.string.nav_explore,
        selectedIcon = Icons.Rounded.GridView,
        unselectedIcon = Icons.Outlined.GridView,
        testTag = "nav_explore"
    )
)

@Composable
private fun NoorAppShell(
    viewModel: NoorViewModel,
    state: NoorUiState,
    currentUser: FirebaseUser?,
    cloudSyncState: CloudSyncState,
    onSyncNow: () -> Unit,
    onRequestSignIn: () -> Unit,
    onSignOutComplete: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val shellContext = LocalContext.current
    var askedNotifOnce by remember { mutableStateOf(false) }

    val shadeNotifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && state.prefs.prayerShadeNotificationEnabled) {
            PrayerShadeNotifier.showOrUpdate(shellContext, scheduleNextTick = true)
        }
    }

    LaunchedEffect(state.prefs.prayerShadeNotificationEnabled) {
        if (state.prefs.prayerShadeNotificationEnabled) {
            if (PrayerShadeNotifier.hasNotificationPermission(shellContext)) {
                PrayerShadeNotifier.showOrUpdate(shellContext, scheduleNextTick = true)
            } else if (!askedNotifOnce && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                askedNotifOnce = true
                shadeNotifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // Back handling: close sub-screen first, then return to Home tab
    if (state.activeSubScreen != SubScreen.NONE) {
        BackHandler { viewModel.closeSubScreen() }
    } else if (state.activeTab != NoorTab.HOME) {
        BackHandler { viewModel.selectTab(NoorTab.HOME) }
    }

    if (state.showSettingsSheet) {
        SettingsBottomSheet(
            state = state,
            onDismiss = { viewModel.setSettingsSheetVisible(false) },
            onSelectCity = { viewModel.selectCity(it) },
            onUseGps = { lat, lon, label -> viewModel.setGpsLocation(lat, lon, label) },
            onSelectMethod = { viewModel.setCalculationMethod(it) },
            onSelectTheme = { viewModel.setThemeMode(it) },
            onToggleHaptics = { viewModel.setHapticsEnabled(it) },
            onTogglePrayerShade = { viewModel.setPrayerShadeNotificationEnabled(it) },
            onSelectVoiceLanguage = { viewModel.setVoiceDhikrLanguage(it) },
            onSaveShareLink = { viewModel.setShareAppLink(it) },
            onOpenAccount = { viewModel.openSubScreen(SubScreen.ACCOUNT) },
            onOpenAbout = { viewModel.openSubScreen(SubScreen.ABOUT) }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = state.activeSubScreen == SubScreen.NONE && state.activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        MainViewport(
                            viewModel = viewModel,
                            state = state,
                            currentUser = currentUser,
                            cloudSyncState = cloudSyncState,
                            onSyncNow = onSyncNow,
                            onRequestSignIn = onRequestSignIn,
                            onSignOutComplete = onSignOutComplete
                        )
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = state.activeSubScreen == SubScreen.NONE && state.activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    MainViewport(
                        viewModel = viewModel,
                        state = state,
                        currentUser = currentUser,
                        cloudSyncState = cloudSyncState,
                        onSyncNow = onSyncNow,
                        onRequestSignIn = onRequestSignIn,
                        onSignOutComplete = onSignOutComplete
                    )
                }
            }
        }
    }
}

@Composable
private fun MainViewport(
    viewModel: NoorViewModel,
    state: NoorUiState,
    currentUser: FirebaseUser?,
    cloudSyncState: CloudSyncState,
    onSyncNow: () -> Unit,
    onRequestSignIn: () -> Unit,
    onSignOutComplete: () -> Unit
) {
    AnimatedContent(
        targetState = state.activeSubScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "subScreenTransition"
    ) { subScreen ->
        if (subScreen != SubScreen.NONE) {
            when (subScreen) {
                SubScreen.QIBLA -> QiblaScreen(
                    state = state,
                    onOpenSettings = { viewModel.setSettingsSheetVisible(true) },
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.PARADISE -> ParadiseScreen(
                    state = state,
                    onBuildItem = { id, cost -> viewModel.buildParadiseItem(id, cost) },
                    onSaveScene = { viewModel.saveParadiseScene(it) },
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.QUIZ_GAME -> QuizGameScreen(
                    state = state,
                    onRecordAnswer = { correct, streak -> viewModel.recordQuizAnswer(correct, streak) },
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.QUESTIONS_ENCYCLOPEDIA -> QuestionsEncyclopediaScreen(
                    state = state,
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.MUHASABAH -> MuhasabahScreen(
                    state = state,
                    onToggleItem = { id, pts -> viewModel.toggleMuhasabahItem(id, pts) },
                    onSaveNote = { viewModel.saveMuhasabahNote(it) },
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.REMINDERS -> RemindersScreen(
                    state = state,
                    onToggleReminder = { item, enabled -> viewModel.toggleReminder(item, enabled) },
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.HADITH_CHECKER -> HadithCheckerScreen(
                    state = state,
                    onDownloadFullBook = { viewModel.downloadFullHadithBook(it) },
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.BUKHARI -> BukhariScreen(
                    state = state,
                    onSelectBook = { viewModel.selectHadithBook(it) },
                    onDownloadFullBook = { viewModel.downloadFullHadithBook(it) },
                    onSelectSection = { section, title -> viewModel.loadBukhariSection(section, title) },
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.SEERAH -> SeerahScreen(
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.TAJWEED -> TajweedScreen(
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.HIJRI_CALENDAR -> HijriCalendarScreen(
                    state = state,
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.QURANIC_BOOKS -> QuranicBooksScreen(
                    onOpenQuran = { viewModel.selectTab(NoorTab.QURAN) },
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.ACHIEVEMENTS -> AchievementsScreen(
                    state = state,
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.STORIES -> StoriesScreen(
                    stories = state.allStories,
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.FIQH_BOOK -> FiqhBookScreen(
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.ABOUT -> AboutScreen(
                    onBack = { viewModel.closeSubScreen() },
                    shareAppLink = state.prefs.shareAppLink
                )
                SubScreen.ADHAN -> AdhanScreen(
                    state = state,
                    onSelectMuezzin = { viewModel.selectMuezzin(it) },
                    onPlayOrStop = { viewModel.playOrStopAdhan(it) },
                    onTogglePrayerAlert = { type, enabled -> viewModel.toggleAdhanPrayer(type, enabled) },
                    onEnableAllPrayers = { viewModel.enableAllAdhanPrayers(it) },
                    onTogglePreAdhan = { viewModel.setPreAdhanAlertEnabled(it) },
                    onSelectPreAdhanMinutes = { viewModel.setPreAdhanMinutesBefore(it) },
                    onTogglePrayerShade = { viewModel.setPrayerShadeNotificationEnabled(it) },
                    onRefreshPrayerShade = { viewModel.refreshPrayerShadeNotification() },
                    onRefreshCatalog = { viewModel.loadAdhanCatalog(forceRefresh = true) },
                    onTestBackgroundAdhan = { viewModel.testBackgroundAdhan() },
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.VOICE_DHIKR -> VoiceDhikrScreen(
                    state = state,
                    onToggleEnabled = { viewModel.setVoiceDhikrEnabled(it) },
                    onSelectInterval = { viewModel.setVoiceDhikrInterval(it) },
                    onSelectRandomMode = { viewModel.setVoiceDhikrRandomMode(it) },
                    onTogglePhrase = { viewModel.toggleVoiceDhikrPhrase(it) },
                    onSaveCustomPhrase = { viewModel.setVoiceDhikrCustomText(it) },
                    onChangeSpeechRate = { viewModel.setVoiceDhikrSpeechRate(it) },
                    onSpeakNow = { viewModel.triggerVoiceDhikrNow(record = false, overrideText = it) },
                    onStopSpeaking = { viewModel.stopVoiceDhikrSpeaking() },
                    onSelectLanguage = { viewModel.setVoiceDhikrLanguage(it) },
                    onSelectReciter = { viewModel.setVoiceDhikrReciter(it) },
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.ACCOUNT -> AccountScreen(
                    user = currentUser,
                    state = state,
                    cloudSyncState = cloudSyncState,
                    onSyncNow = onSyncNow,
                    onRequestSignIn = onRequestSignIn,
                    onSignOutComplete = onSignOutComplete,
                    onBack = { viewModel.closeSubScreen() }
                )
                SubScreen.NONE -> {}
            }
        } else {
            TabContent(viewModel = viewModel, state = state)
        }
    }
}

@Composable
private fun TabContent(
    viewModel: NoorViewModel,
    state: NoorUiState
) {
    AnimatedContent(
        targetState = state.activeTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "tabTransition"
    ) { tab ->
        when (tab) {
            NoorTab.HOME -> HomeScreen(
                state = state,
                onOpenSettings = { viewModel.setSettingsSheetVisible(true) },
                onOpenAccount = { viewModel.openSubScreen(SubScreen.ACCOUNT) },
                onTogglePrayer = { viewModel.togglePrayerCompleted(it) },
                onNavigateTab = { viewModel.selectTab(it) },
                onOpenSubScreen = { viewModel.openSubScreen(it) },
                onUseGps = { lat, lon, label -> viewModel.setGpsLocation(lat, lon, label) },
                onDismissLocationPrompt = { viewModel.dismissLocationPrompt() },
                onOpenAdhkarCategory = { category ->
                    viewModel.selectDhikrCategory(category)
                    viewModel.selectTab(NoorTab.ADHKAR)
                }
            )
            NoorTab.QURAN -> QuranScreen(
                state = state,
                onRetrySurahList = { viewModel.loadSurahList() },
                onOpenSurah = { viewModel.openSurah(it) },
                onCloseSurah = { viewModel.closeSurahDetail() },
                onLoadTafsir = { viewModel.loadTafsirForSurah(it) },
                onAdjustFontScale = { viewModel.adjustQuranFontScale(it) },
                onSelectReciter = { viewModel.selectReciter(it) },
                onPlaySurah = { num, name, repeat -> viewModel.playSurahAudio(num, name, repeat) },
                onTogglePlayPause = { viewModel.toggleAudioPlayPause() },
                onSeekAudio = { viewModel.seekAudio(it) },
                onSetRepeat = { viewModel.setAudioRepeat(it) },
                onSetSpeed = { viewModel.setAudioSpeed(it) },
                onStopAudio = { viewModel.stopAudio() },
                onToggleMemorized = { viewModel.toggleMemorizedSurah(it) },
                onAwardHifzPoints = { viewModel.awardQuickPoints(it) },
                onRefreshReciters = { viewModel.loadRecitersCatalog(forceRefresh = true) }
            )
            NoorTab.ADHKAR -> AdhkarScreen(
                state = state,
                onSelectCategory = { viewModel.selectDhikrCategory(it) },
                onIncrementDhikr = { id, target -> viewModel.incrementDhikr(id, target) },
                onResetCategory = { viewModel.resetDhikrCategory(it) },
                onToggleFavorite = { viewModel.toggleFavoriteDhikr(it) },
                onToggleFavoriteDua = { viewModel.toggleFavoriteDua(it) },
                onAdjustFontScale = { viewModel.adjustAdhkarFontScale(it) }
            )
            NoorTab.TASBIH -> TasbihScreen(
                state = state,
                onSelectPhrase = { viewModel.selectTasbihPhrase(it) },
                onSetGoal = { viewModel.setTasbihGoal(it) },
                onIncrement = { viewModel.incrementTasbih() },
                onReset = { viewModel.resetTasbihCounter() },
                onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                onAddCustomPhrase = { viewModel.addCustomTasbihPhrase(it) },
                onDeleteCustomPhrase = { viewModel.removeCustomTasbihPhrase(it) }
            )
            NoorTab.EXPLORE -> ExploreScreen(
                state = state,
                onOpenSubScreen = { viewModel.openSubScreen(it) }
            )
        }
    }
}
