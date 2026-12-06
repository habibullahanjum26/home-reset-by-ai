package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ads.AdMobManager
import com.example.ads.AdPlacement
import com.example.ads.AdaptiveBannerSlot
import com.example.ads.NativeAdSlot
import com.example.data.content.BookCatalog
import com.example.data.local.ChapterProgressEntity
import com.example.data.local.SavedPlanEntity
import com.example.data.local.SessionHistoryEntity
import com.example.data.local.UserPreferences
import com.example.model.ReadingTextSize
import com.example.model.ThemeMode
import com.example.ui.components.AppIcons
import com.example.ui.components.BotanicalDivider
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialEyebrow
import com.example.ui.components.EditorialProgressBar
import com.example.ui.components.formatElapsedHuman
import com.example.ui.components.formatHistoryTimestamp
import com.example.ui.theme.LocalHomeResetColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
    preferences: UserPreferences,
    chapterProgress: Map<Int, ChapterProgressEntity>,
    savedPlans: List<SavedPlanEntity>,
    sessionHistory: List<SessionHistoryEntity>,
    onOpenChapter: (Int) -> Unit,
    onRemoveBookmark: (Int) -> Unit,
    onLaunchSavedPlan: (SavedPlanEntity) -> Unit,
    onDeleteSavedPlan: (Long) -> Unit,
    onDeleteHistoryItem: (Long) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectTextSize: (ReadingTextSize) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    showPrivacyOptions: Boolean,
    onOpenPrivacyOptions: () -> Unit,
    onClearAllData: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToHome() }

    val ext = LocalHomeResetColors.current
    var showClearDialog by remember { mutableStateOf(false) }

    val completedChapters = chapterProgress.values.count { it.isCompleted }
    val bookmarkedChapters = BookCatalog.chapters.filter { chapterProgress[it.id]?.isBookmarked == true }
    val totalResetsCompleted = sessionHistory.size
    val totalTasksCompleted = sessionHistory.sumOf { it.completedTasks }
    val isJournalPopulated = (bookmarkedChapters.size + savedPlans.size + sessionHistory.size) >= 2

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val viewportWidth = maxWidth
        val viewportHeight = maxHeight

        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
            item(key = "progress_header") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    EditorialEyebrow(text = "LOCAL JOURNAL · PRIVATE TO YOUR DEVICE")
                    Text(
                        text = "My Progress",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Your chapters read, saved plans, bookmarks, and completed resets—with no streaks or pressure.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedInk
                    )
                }
            }

            // Truthful Summary Metrics (2x2 clean grid)
            item(key = "progress_metrics") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProgressMetricCard(
                            value = "$completedChapters / ${BookCatalog.chapters.size}",
                            label = "Chapters Read",
                            modifier = Modifier.weight(1f)
                        )
                        ProgressMetricCard(
                            value = "${bookmarkedChapters.size}",
                            label = "Bookmarks",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProgressMetricCard(
                            value = "$totalResetsCompleted",
                            label = "Resets Completed",
                            modifier = Modifier.weight(1f)
                        )
                        ProgressMetricCard(
                            value = "$totalTasksCompleted",
                            label = "Steps Finished",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    EditorialProgressBar(
                        progress = completedChapters.toFloat() / BookCatalog.chapters.size.toFloat(),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Bookmarks Section
            item(key = "bookmarks_title") {
                EditorialEyebrow(
                    text = "BOOKMARKED CHAPTERS (${bookmarkedChapters.size})",
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (bookmarkedChapters.isEmpty()) {
                item(key = "bookmarks_empty") {
                    EditorialCard(containerColor = ext.linenSurface) {
                        Text(
                            text = "No bookmarks yet. Tap the bookmark icon inside any chapter to keep favorite techniques within quick reach.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedInk,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(bookmarkedChapters, key = { "bm_${it.id}" }) { chapter ->
                    EditorialCard(
                        onClick = { onOpenChapter(chapter.id) },
                        modifier = Modifier.testTag("bookmark_item_${chapter.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = chapter.numberLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.terracotta
                                )
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { onRemoveBookmark(chapter.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.BookmarkRemove,
                                    contentDescription = "Remove bookmark for ${chapter.title}",
                                    tint = ext.mutedInk
                                )
                            }
                        }
                    }
                }
            }

            // Saved Reset Plans Section
            item(key = "saved_plans_title") {
                EditorialEyebrow(
                    text = "SAVED RESET PLANS (${savedPlans.size})",
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (savedPlans.isEmpty()) {
                item(key = "saved_plans_empty") {
                    EditorialCard(containerColor = ext.linenSurface) {
                        Text(
                            text = "No saved plans yet. Whenever a Reset Studio plan feels effortless, tap Save Plan to reuse it in one tap.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedInk,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(savedPlans, key = { "plan_${it.id}" }) { plan ->
                    val taskCount = plan.taskIdsCsv.split(",").count { it.isNotBlank() }
                    EditorialCard(modifier = Modifier.testTag("saved_plan_card_${plan.id}")) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = plan.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${plan.totalEstimatedMinutes} min · $taskCount steps",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedInk
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Button(
                                    onClick = { onLaunchSavedPlan(plan) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("launch_saved_plan_${plan.id}"),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Start")
                                }
                                IconButton(
                                    onClick = { onDeleteSavedPlan(plan.id) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("delete_saved_plan_${plan.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = "Delete saved plan ${plan.title}",
                                        tint = ext.mutedInk
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Session History Section
            item(key = "history_title") {
                EditorialEyebrow(
                    text = "RECENT SESSION HISTORY (${sessionHistory.size})",
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (sessionHistory.isEmpty()) {
                item(key = "history_empty") {
                    EditorialCard(containerColor = ext.linenSurface) {
                        Text(
                            text = "Completed reset sessions will be logged here with their time and completed steps.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedInk,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(sessionHistory, key = { "hist_${it.id}" }) { record ->
                    EditorialCard(modifier = Modifier.testTag("history_item_${record.id}")) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = record.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${record.completedTasks}/${record.totalTasks} steps · ${formatElapsedHuman(record.elapsedSeconds)} · ${formatHistoryTimestamp(record.completedAtMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedInk
                                )
                            }
                            IconButton(
                                onClick = { onDeleteHistoryItem(record.id) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("delete_history_${record.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Delete history record ${record.title}",
                                    tint = ext.mutedInk
                                )
                            }
                        }
                    }
                }
            }

            item { BotanicalDivider() }

            if (isJournalPopulated) {
                item(key = "progress_journal_native_ad") {
                    val ctx = LocalContext.current
                    val canReq by AdMobManager.canRequestAds.collectAsStateWithLifecycle()
                    val sdkReady by AdMobManager.isSdkInitialized.collectAsStateWithLifecycle()
                    val nativeAds by AdMobManager.nativeAds.collectAsStateWithLifecycle()
                    val failedPlacements by AdMobManager.failedNativePlacements.collectAsStateWithLifecycle()
                    val showTrailingDivider = nativeAds[AdPlacement.PROGRESS_JOURNAL_NATIVE] != null || (
                        AdPlacement.PROGRESS_JOURNAL_NATIVE !in failedPlacements &&
                            canReq &&
                            sdkReady &&
                            AdMobManager.isNetworkAvailable(ctx)
                        )
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        NativeAdSlot(
                            placement = AdPlacement.PROGRESS_JOURNAL_NATIVE,
                            availableHeight = viewportHeight,
                            releaseOnDispose = false,
                            reserveSpaceWhileLoading = true
                        )
                        if (showTrailingDivider) {
                            BotanicalDivider()
                        }
                    }
                }
            }

            // Reading & Appearance Preferences + Data Control
            item(key = "preferences_card") {
                EditorialCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        EditorialEyebrow(text = "PREFERENCES & LOCAL DATA", color = MaterialTheme.colorScheme.primary)

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Appearance",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ThemeMode.entries.forEach { mode ->
                                    PrefOptionPill(
                                        label = mode.label,
                                        selected = preferences.themeMode == mode,
                                        onClick = { onSelectThemeMode(mode) },
                                        testTag = "pref_theme_${mode.name.lowercase()}"
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Reading Text Size",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ReadingTextSize.entries.forEach { size ->
                                    PrefOptionPill(
                                        label = size.label,
                                        selected = preferences.readingTextSize == size,
                                        onClick = { onSelectTextSize(size) },
                                        testTag = "pref_size_${size.name.lowercase()}"
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Reduce Motion",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Switch chapters and screens instantly without animated transitions.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedInk
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = preferences.reducedMotion,
                                onCheckedChange = onToggleReducedMotion,
                                modifier = Modifier.testTag("pref_reduced_motion_switch")
                            )
                        }

                        if (showPrivacyOptions) {
                            OutlinedButton(
                                onClick = onOpenPrivacyOptions,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("pref_ad_privacy_options_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.VerifiedUser,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.pref_ad_privacy_options))
                            }
                        }

                        OutlinedButton(
                            onClick = { showClearDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("clear_all_data_button"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Clear All Saved Data")
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
            }

            // Dedicated Anchored Adaptive Banner separated from scroll list above and bottom nav below
            AdaptiveBannerSlot(
                placement = AdPlacement.PROGRESS_BOTTOM_BANNER,
                availableWidth = viewportWidth,
                availableHeight = viewportHeight
            )
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear saved progress?") },
            text = {
                Text("This removes your locally stored reading progress, bookmarks, active session, saved plans, and reset history from this device.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearAllData()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_clear_data_button")
                ) {
                    Text("Clear Data")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProgressMetricCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalHomeResetColors.current
    EditorialCard(modifier = modifier, containerColor = ext.paperSurface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = ext.mutedInk
            )
        }
    }
}

@Composable
private fun PrefOptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = LocalHomeResetColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else ext.linenSurface,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else ext.hairline
        ),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
