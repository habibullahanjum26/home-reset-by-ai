package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.app.Activity
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.example.ads.AdMobManager
import com.example.ads.AdPlacement
import com.example.ads.NativeAdSlot
import com.example.model.ActiveResetSession
import com.example.model.SessionCompletionSummary
import com.example.model.SessionTaskItem
import com.example.model.SessionTaskStatus
import com.example.ui.components.AppIcons
import com.example.ui.components.BotanicalDivider
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialEyebrow
import com.example.ui.components.EditorialProgressBar
import com.example.ui.components.formatDurationTimer
import com.example.ui.components.formatElapsedHuman
import com.example.ui.theme.LocalHomeResetColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ActiveSessionView(
    session: ActiveResetSession,
    onAdjustInputs: () -> Unit,
    onToggleTask: (String) -> Unit,
    onSkipTask: (String) -> Unit,
    onReplaceTask: (String) -> Unit,
    onToggleTimerEnabled: (Boolean) -> Unit,
    onStartResumeTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onRegenerate: () -> Unit,
    onSavePlan: () -> Unit,
    onFinish: () -> Unit,
    onDiscard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalHomeResetColors.current
    val firstPendingId = session.tasks.firstOrNull { it.status == SessionTaskStatus.PENDING }?.task?.id
    var expandedTaskId by remember(session.sessionId, firstPendingId) { mutableStateOf(firstPendingId) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Session Header + Real-time Progress
            item(key = "session_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorialEyebrow(
                            text = "${session.request.displayRoomName} · ${session.request.energyLevel.label} ENERGY",
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(
                            onClick = onAdjustInputs,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("session_adjust_inputs_button")
                        ) {
                            Icon(
                                imageVector = AppIcons.Tune,
                                contentDescription = "Adjust session inputs",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Adjust")
                        }
                    }

                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetaPill(text = "${session.totalEstimatedMinutes} min est.")
                        MetaPill(text = session.request.primaryGoal.label)
                        MetaPill(text = "${session.completedCount}/${session.activeTaskCount} done")
                    }

                    EditorialProgressBar(
                        progress = session.progressFraction,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Calm Timer Completion Banner (when timer reaches 00:00)
            if (session.timerExpired) {
                item(key = "timer_expired_banner") {
                    EditorialCard(
                        containerColor = ext.terracottaTint,
                        borderColor = ext.terracotta.copy(alpha = 0.5f),
                        modifier = Modifier.testTag("timer_completed_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EditorialEyebrow(text = "TIME WINDOW COMPLETE")
                            Text(
                                text = "Your planned window has ended. You can wrap up now with what you finished, or take a few extra moments at your own pace.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Button(
                                onClick = onFinish,
                                modifier = Modifier.heightIn(min = 48.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Finish & View Summary")
                            }
                        }
                    }
                }
            }

            // Optional Countdown Timer Card
            item(key = "session_timer_card") {
                EditorialCard(containerColor = ext.linenSurface) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.Timer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Optional Countdown Timer",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Switch(
                                checked = session.timerEnabled,
                                onCheckedChange = onToggleTimerEnabled,
                                modifier = Modifier.testTag("timer_enable_switch")
                            )
                        }

                        if (session.timerEnabled) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column {
                                    Text(
                                        text = formatDurationTimer(session.timerRemainingSeconds),
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontFeatureSettings = "tnum",
                                            letterSpacing = 1.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("timer_display_text")
                                    )
                                    Text(
                                        text = if (session.timerRunning) "Timer running calmly" else "Paused · elapsed ${formatElapsedHuman(session.elapsedSeconds)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.mutedInk
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = onResetTimer,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("timer_reset_button")
                                    ) {
                                        Icon(
                                            imageVector = AppIcons.Replay,
                                            contentDescription = "Reset timer",
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Button(
                                        onClick = if (session.timerRunning) onPauseTimer else onStartResumeTimer,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("timer_play_pause_button"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (session.timerRunning) AppIcons.Pause else Icons.Outlined.PlayArrow,
                                            contentDescription = if (session.timerRunning) "Pause timer" else "Start timer",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when {
                                                session.timerRunning -> "Pause"
                                                session.elapsedSeconds > 0 && !session.timerExpired -> "Resume"
                                                else -> "Start"
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Empty Guard (if a strict budget yields zero tasks)
            if (session.tasks.isEmpty()) {
                item(key = "empty_session_tasks") {
                    EditorialCard {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "No tasks matched that exact combination.",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Try adding a few more minutes or adjusting your energy or room settings.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.mutedInk
                            )
                        }
                    }
                }
            }

            // Sequential Task Checklist
            itemsIndexed(
                items = session.tasks,
                key = { _, item -> item.task.id }
            ) { index, item ->
                SessionTaskCard(
                    stepNumber = index + 1,
                    item = item,
                    expanded = expandedTaskId == item.task.id,
                    onToggleExpand = {
                        expandedTaskId = if (expandedTaskId == item.task.id) null else item.task.id
                    },
                    onToggleComplete = { onToggleTask(item.task.id) },
                    onSkip = { onSkipTask(item.task.id) },
                    onReplace = { onReplaceTask(item.task.id) }
                )
            }

            // Secondary Session Controls: Regenerate & Save Plan
            item(key = "session_secondary_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRegenerate,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("session_regenerate_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Regenerate")
                    }
                    OutlinedButton(
                        onClick = onSavePlan,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("session_save_plan_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Plan")
                    }
                }
            }

            // Primary Finish CTA + Gentle Discard Link
            item(key = "session_finish_footer") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = onFinish,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("studio_finish_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (session.remainingCount == 0 && session.completedCount > 0) {
                                "Complete Reset Session"
                            } else {
                                "Finish & Save Progress"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    TextButton(
                        onClick = onDiscard,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = ext.mutedInk
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Cancel without logging",
                            color = ext.mutedInk
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun SessionTaskCard(
    stepNumber: Int,
    item: SessionTaskItem,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleComplete: () -> Unit,
    onSkip: () -> Unit,
    onReplace: () -> Unit
) {
    val ext = LocalHomeResetColors.current
    val isDone = item.status == SessionTaskStatus.COMPLETED
    val isSkipped = item.status == SessionTaskStatus.SKIPPED

    EditorialCard(
        containerColor = when {
            isDone -> ext.sageTint
            isSkipped -> ext.linenSurface.copy(alpha = 0.65f)
            else -> ext.paperSurface
        },
        borderColor = if (isDone) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else ext.hairline,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("session_task_card_${item.task.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleComplete,
                    enabled = !isSkipped,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("task_check_${item.task.id}")
                ) {
                    Icon(
                        imageVector = if (isDone) Icons.Outlined.CheckCircle else AppIcons.RadioButtonUnchecked,
                        contentDescription = if (isDone) "Mark step incomplete" else "Mark step complete",
                        tint = when {
                            isDone -> MaterialTheme.colorScheme.primary
                            isSkipped -> ext.mutedInk.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "STEP ${String.format("%02d", stepNumber)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isSkipped) ext.mutedInk else ext.terracotta
                        )
                        Text(
                            text = "${item.task.durationMinutes} min · ${item.task.category.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.mutedInk
                        )
                    }
                    Text(
                        text = item.task.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (isDone || isSkipped) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (isDone || isSkipped) ext.mutedInk else MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (expanded) "Hide step instructions" else "Show step instructions",
                        tint = ext.mutedInk
                    )
                }
            }

            if (expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = item.task.instructions,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (item.task.safetyNote != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ext.linenSurface,
                            border = BorderStroke(1.dp, ext.hairline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = AppIcons.VerifiedUser,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = item.task.safetyNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedInk
                                )
                            }
                        }
                    }

                    // Skip & Replace controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isDone) {
                            TextButton(
                                onClick = onSkip,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("task_skip_${item.task.id}")
                            ) {
                                Icon(
                                    imageVector = if (isSkipped) AppIcons.Undo else AppIcons.SkipNext,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isSkipped) "Restore Step" else "Skip")
                            }
                        }
                        if (item.status == SessionTaskStatus.PENDING) {
                            TextButton(
                                onClick = onReplace,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("task_replace_${item.task.id}")
                            ) {
                                Icon(
                                    imageVector = AppIcons.SwapHoriz,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Replace Step")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SessionSummaryView(
    summary: SessionCompletionSummary,
    onSavePlan: () -> Unit,
    onStartAnother: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    DisposableEffect(Unit) {
        onDispose {
            if (activity?.isChangingConfigurations != true) {
                AdMobManager.releaseNativeAd(AdPlacement.SESSION_SUMMARY_NATIVE)
            }
        }
    }

    val ext = LocalHomeResetColors.current
    val completedCount = summary.completedTasks.size
    val headline = when {
        completedCount == 0 -> "You showed up and checked in."
        summary.remainingTasks.isEmpty() -> "A calmer ${summary.roomLabel}, thoughtfully reset."
        else -> "Meaningful progress in your ${summary.roomLabel}."
    }
    val encouragement = when {
        completedCount == 0 -> "Taking a moment to plan still lowers mental load. Whenever you feel ready, even one two-minute step is plenty."
        summary.remainingTasks.isEmpty() -> "Every active step is complete. Pause for a breath and enjoy the quieter room you just created."
        else -> "You completed $completedCount ${if (completedCount == 1) "step" else "steps"} and left your space calmer than before. Remaining items can wait peacefully for another day."
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val viewportHeight = maxHeight

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "summary_hero") {
                EditorialCard(
                    containerColor = ext.sageTint,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                    modifier = Modifier.testTag("session_summary_card")
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EditorialEyebrow(
                            text = "RESET COMPLETE · ${summary.roomLabel}",
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = headline,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = encouragement,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item(key = "summary_metrics") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryStatBox(
                        label = "Completed",
                        value = "$completedCount",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatBox(
                        label = "Elapsed",
                        value = formatElapsedHuman(summary.elapsedSeconds),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatBox(
                        label = "Saved for Later",
                        value = "${summary.remainingTasks.size}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (summary.completedTasks.isNotEmpty()) {
                item(key = "summary_completed_list") {
                    EditorialCard {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            EditorialEyebrow(
                                text = "WHAT YOU ACCOMPLISHED",
                                color = MaterialTheme.colorScheme.primary
                            )
                            summary.completedTasks.forEach { task ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { BotanicalDivider() }

            item(key = "summary_next_actions") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onSavePlan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("summary_save_plan_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save This Plan for Reuse")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onStartAnother,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("summary_new_reset_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.SpaOutlined,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Reset")
                        }

                        OutlinedButton(
                            onClick = onReturnHome,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("summary_return_home_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Return Home")
                        }
                    }
                }
            }

            // Native Ad below primary completion actions — never shifts buttons on late load
            item(key = "summary_native_ad") {
                NativeAdSlot(
                    placement = AdPlacement.SESSION_SUMMARY_NATIVE,
                    availableHeight = viewportHeight,
                    releaseOnDispose = false
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MetaPill(text: String) {
    val ext = LocalHomeResetColors.current
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ext.linenSurface,
        border = BorderStroke(1.dp, ext.hairline)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun SummaryStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalHomeResetColors.current
    EditorialCard(modifier = modifier, containerColor = ext.paperSurface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedInk
            )
        }
    }
}
