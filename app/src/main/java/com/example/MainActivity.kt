package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ads.AdMobManager
import com.example.model.HomeResetTab
import com.example.ui.components.AppIcons
import com.example.ui.components.AppImageCache
import com.example.ui.screens.ChaptersScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ResetStudioScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.HomeResetTheme
import com.example.ui.theme.LocalHomeResetColors
import com.example.viewmodel.HomeResetViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Zero synchronous DB/DataStore work on the main thread:
        // OS windowBackground shows the splash emblem immediately on tap,
        // and HomeResetViewModel boots lazily off the main thread.
        val appContext = applicationContext
        setContent {
            val viewModel: HomeResetViewModel = viewModel(
                factory = HomeResetViewModel.Factory(appContext)
            )
            HomeResetApp(viewModel = viewModel)
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        AppImageCache.trimMemory(level)
        AdMobManager.trimMemory(level)
    }

    override fun onLowMemory() {
        super.onLowMemory()
        AppImageCache.clearAll()
        AdMobManager.destroyAllNativeAds()
    }

    override fun onDestroy() {
        if (isFinishing) {
            AdMobManager.destroyAllNativeAds()
        }
        super.onDestroy()
    }
}

@Composable
fun HomeResetApp(viewModel: HomeResetViewModel) {
    val context = LocalContext.current
    val isLowRam = remember(context) { AppImageCache.isLowRamDevice(context) }

    val startupState by viewModel.startupState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val studioNotice by viewModel.studioNotice.collectAsStateWithLifecycle()
    val hapticPulse by viewModel.hapticPulse.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Defer UMP consent + MobileAds SDK initialization until AFTER Home is visible & settled
    LaunchedEffect(startupState.isReady) {
        if (startupState.isReady) {
            delay(if (isLowRam) 700L else 350L)
            (context as? Activity)?.let { activity ->
                AdMobManager.initializeAfterStartup(activity)
            }
        }
    }

    // Persist active timer state safely on stop and retry ad/consent init on resume if offline at launch
    DisposableEffect(lifecycleOwner, startupState.isReady) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> viewModel.persistTimerSnapshotIfRunning()
                Lifecycle.Event.ON_RESUME -> {
                    if (startupState.isReady && !AdMobManager.canRequestAds.value) {
                        (context as? Activity)?.let { activity ->
                            AdMobManager.initializeAfterStartup(activity)
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(studioNotice) {
        val message = studioNotice
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeNotice()
        }
    }

    LaunchedEffect(hapticPulse) {
        if (hapticPulse > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    HomeResetTheme(themeMode = preferences.themeMode) {
        if (isLowRam || preferences.reducedMotion) {
            // Instant swap on low-RAM / reduced-motion devices: never composes Splash + Home at once
            if (!startupState.isReady) {
                SplashScreen(
                    progress = startupState.progress,
                    statusLabel = startupState.statusLabel
                )
            } else {
                MainAppShell(
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState
                )
            }
        } else {
            Crossfade(
                targetState = startupState.isReady,
                animationSpec = tween(durationMillis = 180),
                label = "home_reset_splash_transition"
            ) { isReady ->
                if (!isReady) {
                    SplashScreen(
                        progress = startupState.progress,
                        statusLabel = startupState.statusLabel
                    )
                } else {
                    MainAppShell(
                        viewModel = viewModel,
                        snackbarHostState = snackbarHostState
                    )
                }
            }
        }
    }
}

@Composable
private fun MainAppShell(
    viewModel: HomeResetViewModel,
    snackbarHostState: SnackbarHostState
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val ext = LocalHomeResetColors.current
    val fontScale = LocalDensity.current.fontScale

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 640.dp
        val useCompactNavLabels = maxWidth < 340.dp || fontScale > 1.2f

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    Column {
                        HorizontalDivider(thickness = 1.dp, color = ext.hairline)
                        NavigationBar(
                            containerColor = ext.paperSurface,
                            tonalElevation = 0.dp,
                            windowInsets = NavigationBarDefaults.windowInsets
                        ) {
                            HomeResetTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                val labelText = if (useCompactNavLabels) tab.shortLabel else tab.label
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = labelText,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp,
                                                letterSpacing = (-0.2).sp,
                                                lineHeight = 13.sp
                                            ),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = ext.sageTint,
                                        unselectedIconColor = ext.mutedInk,
                                        unselectedTextColor = ext.mutedInk
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = ext.paperSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HomeResetTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp,
                                            letterSpacing = 0.sp,
                                            lineHeight = 13.sp
                                        ),
                                        maxLines = 2,
                                        textAlign = TextAlign.Center,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = ext.sageTint,
                                    unselectedIconColor = ext.mutedInk,
                                    unselectedTextColor = ext.mutedInk
                                ),
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                    VerticalDivider(thickness = 1.dp, color = ext.hairline)
                }

                // Direct tab switching (zero dual-screen Crossfade RAM/GPU spike on low-end phones)
                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentTab) {
                        HomeResetTab.HOME -> HomeTabHost(viewModel = viewModel)
                        HomeResetTab.CHAPTERS -> ChaptersTabHost(viewModel = viewModel)
                        HomeResetTab.STUDIO -> StudioTabHost(viewModel = viewModel)
                        HomeResetTab.PROGRESS -> ProgressTabHost(
                            viewModel = viewModel,
                            snackbarHostState = snackbarHostState
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTabHost(viewModel: HomeResetViewModel) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val chapterProgress by viewModel.chapterProgress.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val savedPlans by viewModel.savedPlans.collectAsStateWithLifecycle()
    val sessionHistory by viewModel.sessionHistory.collectAsStateWithLifecycle()

    HomeScreen(
        preferences = preferences,
        chapterProgress = chapterProgress,
        activeSession = activeSession,
        savedPlans = savedPlans,
        sessionHistory = sessionHistory,
        onCycleTheme = viewModel::cycleThemeMode,
        onStartQuickReset = viewModel::openQuickResetFromHome,
        onResumeActiveSession = viewModel::resumeActiveResetFromHome,
        onContinueReading = viewModel::navigateToChapter,
        onLaunchSavedPlan = viewModel::launchSavedPlan,
        onOpenProgress = { viewModel.selectTab(HomeResetTab.PROGRESS) }
    )
}

@Composable
private fun ChaptersTabHost(viewModel: HomeResetViewModel) {
    val activeChapterId by viewModel.activeChapterId.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val chapterProgress by viewModel.chapterProgress.collectAsStateWithLifecycle()

    ChaptersScreen(
        activeChapterId = activeChapterId,
        preferences = preferences,
        chapterProgress = chapterProgress,
        onChapterChanged = viewModel::onChapterVisible,
        onSaveScroll = viewModel::saveChapterScroll,
        onToggleBookmark = viewModel::toggleBookmark,
        onToggleCompleted = viewModel::toggleChapterCompleted,
        onSelectTextSize = viewModel::setReadingTextSize,
        onTrySmallAction = viewModel::openStudioWithPreset,
        onTransitionToStudio = viewModel::openStudioFromFinalChapter,
        onBackToHome = { viewModel.selectTab(HomeResetTab.HOME) }
    )
}

@Composable
private fun StudioTabHost(viewModel: HomeResetViewModel) {
    val studioRequest by viewModel.studioRequest.collectAsStateWithLifecycle()
    val customRoomError by viewModel.customRoomError.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val showConfigurator by viewModel.showConfigurator.collectAsStateWithLifecycle()
    val completionSummary by viewModel.completionSummary.collectAsStateWithLifecycle()

    ResetStudioScreen(
        request = studioRequest,
        customRoomError = customRoomError,
        activeSession = activeSession,
        showConfigurator = showConfigurator,
        completionSummary = completionSummary,
        onSelectRoom = viewModel::updateRoom,
        onCustomRoomChange = viewModel::updateCustomRoomName,
        onSelectMinutes = viewModel::updateAvailableMinutes,
        onSelectEnergy = viewModel::updateEnergyLevel,
        onSelectCondition = viewModel::updateSpaceCondition,
        onSelectGoal = viewModel::updatePrimaryGoal,
        onGenerateSession = viewModel::generateSession,
        onReturnToActiveSession = viewModel::returnToActiveSession,
        onOpenSetup = viewModel::showStudioSetup,
        onToggleTask = viewModel::toggleTaskCompletion,
        onSkipTask = viewModel::skipTask,
        onReplaceTask = viewModel::replaceTask,
        onToggleTimerEnabled = viewModel::toggleTimerEnabled,
        onStartResumeTimer = viewModel::startOrResumeTimer,
        onPauseTimer = viewModel::pauseTimer,
        onResetTimer = viewModel::resetTimer,
        onRegenerateSession = viewModel::regenerateSession,
        onSaveActivePlan = viewModel::saveCurrentSessionAsPlan,
        onFinishSession = viewModel::finishActiveSession,
        onDiscardSession = viewModel::discardActiveSession,
        onSaveSummaryPlan = viewModel::saveCompletedSummaryAsPlan,
        onStartAnotherReset = viewModel::dismissSummaryAndConfigure,
        onReturnHome = {
            viewModel.dismissSummaryAndConfigure()
            viewModel.selectTab(HomeResetTab.HOME)
        }
    )
}

@Composable
private fun ProgressTabHost(
    viewModel: HomeResetViewModel,
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val chapterProgress by viewModel.chapterProgress.collectAsStateWithLifecycle()
    val savedPlans by viewModel.savedPlans.collectAsStateWithLifecycle()
    val sessionHistory by viewModel.sessionHistory.collectAsStateWithLifecycle()
    val isPrivacyOptionsRequired by AdMobManager.isPrivacyOptionsRequired.collectAsStateWithLifecycle()

    ProgressScreen(
        preferences = preferences,
        chapterProgress = chapterProgress,
        savedPlans = savedPlans,
        sessionHistory = sessionHistory,
        onOpenChapter = viewModel::navigateToChapter,
        onRemoveBookmark = viewModel::toggleBookmark,
        onLaunchSavedPlan = viewModel::launchSavedPlan,
        onDeleteSavedPlan = viewModel::deleteSavedPlan,
        onDeleteHistoryItem = viewModel::deleteHistoryItem,
        onSelectThemeMode = viewModel::setThemeMode,
        onSelectTextSize = viewModel::setReadingTextSize,
        onToggleReducedMotion = viewModel::setReducedMotion,
        showPrivacyOptions = isPrivacyOptionsRequired,
        onOpenPrivacyOptions = {
            val activity = context as? Activity ?: return@ProgressScreen
            AdMobManager.showPrivacyOptionsForm(activity) { errorMessage ->
                if (!errorMessage.isNullOrBlank()) {
                    scope.launch { snackbarHostState.showSnackbar(errorMessage) }
                }
            }
        },
        onClearAllData = viewModel::clearAllLocalData,
        onBackToHome = { viewModel.selectTab(HomeResetTab.HOME) }
    )
}

private fun tabIcon(tab: HomeResetTab, selected: Boolean): ImageVector = when (tab) {
    HomeResetTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    HomeResetTab.CHAPTERS -> if (selected) AppIcons.AutoStoriesFilled else AppIcons.AutoStoriesOutlined
    HomeResetTab.STUDIO -> if (selected) AppIcons.SpaFilled else AppIcons.SpaOutlined
    HomeResetTab.PROGRESS -> if (selected) AppIcons.InsightsFilled else AppIcons.InsightsOutlined
}
