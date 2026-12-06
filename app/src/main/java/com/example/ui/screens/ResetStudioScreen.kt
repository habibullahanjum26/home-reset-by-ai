package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ActiveResetSession
import com.example.model.EnergyLevel
import com.example.model.ResetGoal
import com.example.model.ResetRequest
import com.example.model.RoomType
import com.example.model.SessionCompletionSummary
import com.example.model.SpaceCondition
import com.example.ui.components.AppIcons
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialEyebrow
import com.example.ui.theme.LocalHomeResetColors

private val availableTimeOptions = listOf(5, 10, 15, 20, 30)

@Composable
fun ResetStudioScreen(
    request: ResetRequest,
    customRoomError: String?,
    activeSession: ActiveResetSession?,
    showConfigurator: Boolean,
    completionSummary: SessionCompletionSummary?,
    onSelectRoom: (RoomType) -> Unit,
    onCustomRoomChange: (String) -> Unit,
    onSelectMinutes: (Int) -> Unit,
    onSelectEnergy: (EnergyLevel) -> Unit,
    onSelectCondition: (SpaceCondition) -> Unit,
    onSelectGoal: (ResetGoal) -> Unit,
    onGenerateSession: () -> Unit,
    onReturnToActiveSession: () -> Unit,
    onOpenSetup: () -> Unit,
    onToggleTask: (String) -> Unit,
    onSkipTask: (String) -> Unit,
    onReplaceTask: (String) -> Unit,
    onToggleTimerEnabled: (Boolean) -> Unit,
    onStartResumeTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onRegenerateSession: () -> Unit,
    onSaveActivePlan: () -> Unit,
    onFinishSession: () -> Unit,
    onDiscardSession: () -> Unit,
    onSaveSummaryPlan: () -> Unit,
    onStartAnotherReset: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        when {
            completionSummary != null -> onStartAnotherReset()
            !showConfigurator && activeSession != null -> onOpenSetup()
            else -> onReturnHome()
        }
    }

    when {
        completionSummary != null -> {
            SessionSummaryView(
                summary = completionSummary,
                onSavePlan = onSaveSummaryPlan,
                onStartAnother = onStartAnotherReset,
                onReturnHome = onReturnHome,
                modifier = modifier
            )
        }
        !showConfigurator && activeSession != null -> {
            ActiveSessionView(
                session = activeSession,
                onAdjustInputs = onOpenSetup,
                onToggleTask = onToggleTask,
                onSkipTask = onSkipTask,
                onReplaceTask = onReplaceTask,
                onToggleTimerEnabled = onToggleTimerEnabled,
                onStartResumeTimer = onStartResumeTimer,
                onPauseTimer = onPauseTimer,
                onResetTimer = onResetTimer,
                onRegenerate = onRegenerateSession,
                onSavePlan = onSaveActivePlan,
                onFinish = onFinishSession,
                onDiscard = onDiscardSession,
                modifier = modifier
            )
        }
        else -> {
            ResetStudioConfigurator(
                request = request,
                customRoomError = customRoomError,
                hasBackgroundSession = activeSession != null,
                backgroundSessionTitle = activeSession?.title,
                onReturnToActiveSession = onReturnToActiveSession,
                onSelectRoom = onSelectRoom,
                onCustomRoomChange = onCustomRoomChange,
                onSelectMinutes = onSelectMinutes,
                onSelectEnergy = onSelectEnergy,
                onSelectCondition = onSelectCondition,
                onSelectGoal = onSelectGoal,
                onGenerateSession = onGenerateSession,
                modifier = modifier
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResetStudioConfigurator(
    request: ResetRequest,
    customRoomError: String?,
    hasBackgroundSession: Boolean,
    backgroundSessionTitle: String?,
    onReturnToActiveSession: () -> Unit,
    onSelectRoom: (RoomType) -> Unit,
    onCustomRoomChange: (String) -> Unit,
    onSelectMinutes: (Int) -> Unit,
    onSelectEnergy: (EnergyLevel) -> Unit,
    onSelectCondition: (SpaceCondition) -> Unit,
    onSelectGoal: (ResetGoal) -> Unit,
    onGenerateSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalHomeResetColors.current
    var showAdvancedOptions by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "studio_header") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    EditorialEyebrow(text = "PERSONALIZED ACTION PLANNER")
                    Text(
                        text = "Reset Studio",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Choose your room, time, and energy. We will sequence manageable steps that fit your exact window.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedInk
                    )
                }
            }

            if (hasBackgroundSession && backgroundSessionTitle != null) {
                item(key = "return_active_banner") {
                    EditorialCard(
                        containerColor = ext.sageTint,
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        onClick = onReturnToActiveSession
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                EditorialEyebrow(
                                    text = "ACTIVE SESSION PAUSED",
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = backgroundSessionTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            TextButton(
                                onClick = onReturnToActiveSession,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Resume")
                            }
                        }
                    }
                }
            }

            // 1. Room Selection
            item(key = "input_room") {
                EditorialCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EditorialEyebrow(text = "01 · CHOOSE A SPACE", color = MaterialTheme.colorScheme.primary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RoomType.entries.forEach { room ->
                                SelectableEditorialChip(
                                    label = room.label,
                                    selected = request.room == room,
                                    onClick = { onSelectRoom(room) },
                                    testTag = "room_chip_${room.name.lowercase()}"
                                )
                            }
                        }

                        if (request.room == RoomType.CUSTOM_SPACE) {
                            Column(
                                modifier = Modifier.padding(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedTextField(
                                    value = request.customRoomName,
                                    onValueChange = onCustomRoomChange,
                                    label = { Text("Name your space") },
                                    placeholder = { Text("e.g., Entryway, Pantry, Balcony") },
                                    singleLine = true,
                                    isError = customRoomError != null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("custom_room_input")
                                )
                                if (customRoomError != null) {
                                    Text(
                                        text = customRoomError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Time Budget Selection
            item(key = "input_time") {
                EditorialCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EditorialEyebrow(text = "02 · AVAILABLE TIME", color = MaterialTheme.colorScheme.primary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableTimeOptions.forEach { mins ->
                                SelectableEditorialChip(
                                    label = "$mins min",
                                    selected = request.availableMinutes == mins,
                                    onClick = { onSelectMinutes(mins) },
                                    testTag = "time_chip_$mins"
                                )
                            }
                        }
                    }
                }
            }

            // 3. Energy Level Selection
            item(key = "input_energy") {
                EditorialCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EditorialEyebrow(text = "03 · REAL ENERGY TODAY", color = MaterialTheme.colorScheme.primary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EnergyLevel.entries.forEach { energy ->
                                val selected = request.energyLevel == energy
                                Surface(
                                    onClick = { onSelectEnergy(energy) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) ext.sageTint else ext.linenSurface,
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else ext.hairline
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .heightIn(min = 76.dp)
                                        .testTag("energy_chip_${energy.name.lowercase()}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = energy.label,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                            ),
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = energy.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.mutedInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4 & 5. Progressive Disclosure for Space Condition & Primary Goal
            item(key = "input_refine") {
                EditorialCard(containerColor = ext.linenSurface) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Surface(
                            onClick = { showAdvancedOptions = !showAdvancedOptions },
                            color = ext.linenSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("studio_refine_toggle")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = AppIcons.Tune,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Space Condition & Primary Goal",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${request.spaceCondition.label} · ${request.primaryGoal.label}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.mutedInk
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (showAdvancedOptions) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                    contentDescription = if (showAdvancedOptions) "Collapse options" else "Expand options",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (showAdvancedOptions) {
                            Column(
                                modifier = Modifier.padding(top = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    EditorialEyebrow(text = "04 · SPACE CONDITION", color = MaterialTheme.colorScheme.primary)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SpaceCondition.entries.forEach { condition ->
                                            SelectableEditorialChip(
                                                label = condition.label,
                                                selected = request.spaceCondition == condition,
                                                onClick = { onSelectCondition(condition) },
                                                testTag = "condition_chip_${condition.name.lowercase()}"
                                            )
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    EditorialEyebrow(text = "05 · PRIMARY GOAL", color = MaterialTheme.colorScheme.primary)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ResetGoal.entries.forEach { goal ->
                                            SelectableEditorialChip(
                                                label = goal.label,
                                                selected = request.primaryGoal == goal,
                                                onClick = { onSelectGoal(goal) },
                                                testTag = "goal_chip_${goal.name.lowercase()}"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Generate CTA
            item(key = "generate_cta") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onGenerateSession,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("studio_generate_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = AppIcons.SpaOutlined,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Build ${request.availableMinutes}-Min ${request.displayRoomName} Plan",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.VerifiedUser,
                            contentDescription = null,
                            tint = ext.mutedInk,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Safe cleaning guidance: use plain water, mild soap, or one surface-safe cleaner at a time. Never mix cleaning chemicals.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedInk
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SelectableEditorialChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = LocalHomeResetColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else ext.paperSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else ext.hairline
        ),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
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
