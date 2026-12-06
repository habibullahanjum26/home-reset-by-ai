package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ads.AdPlacement
import com.example.ads.AdaptiveBannerSlot
import com.example.ads.NativeAdSlot
import com.example.ads.rememberAdaptiveBannerController
import com.example.data.content.BookCatalog
import com.example.data.local.ChapterProgressEntity
import com.example.data.local.SavedPlanEntity
import com.example.data.local.SessionHistoryEntity
import com.example.data.local.UserPreferences
import com.example.model.ActiveResetSession
import com.example.ui.components.AppIcons
import com.example.ui.components.BotanicalDivider
import com.example.ui.components.EditorialCachedImage
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialEyebrow
import com.example.ui.components.EditorialProgressBar
import com.example.ui.components.ThemeCycleButton
import com.example.ui.components.formatElapsedHuman
import com.example.ui.components.formatHistoryTimestamp
import com.example.ui.theme.LocalHomeResetColors
import java.util.Calendar

@Composable
fun HomeScreen(
    preferences: UserPreferences,
    chapterProgress: Map<Int, ChapterProgressEntity>,
    activeSession: ActiveResetSession?,
    savedPlans: List<SavedPlanEntity>,
    sessionHistory: List<SessionHistoryEntity>,
    onCycleTheme: () -> Unit,
    onStartQuickReset: () -> Unit,
    onResumeActiveSession: () -> Unit,
    onContinueReading: (Int) -> Unit,
    onLaunchSavedPlan: (SavedPlanEntity) -> Unit,
    onOpenProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalHomeResetColors.current

    val greeting = remember { resolveGreeting() }
    val completedChaptersCount = chapterProgress.values.count { it.isCompleted }
    val bookmarkedCount = chapterProgress.values.count { it.isBookmarked }
    val totalChapters = BookCatalog.chapters.size
    val continueChapter = BookCatalog.getChapter(preferences.lastChapterId)

    // Featured chapter highlights the next unread chapter different from Continue Reading, or Ch 03 / Ch 06
    val featuredChapter = remember(chapterProgress, continueChapter.id) {
        BookCatalog.chapters.firstOrNull { ch ->
            ch.id != continueChapter.id && chapterProgress[ch.id]?.isCompleted != true
        } ?: BookCatalog.getChapter(if (continueChapter.id == 3) 6 else 3)
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val viewportWidth = maxWidth
        val viewportHeight = maxHeight
        val feedContentWidth = (viewportWidth.coerceAtMost(760.dp) - 40.dp).coerceAtLeast(0.dp)
        val midBannerController = rememberAdaptiveBannerController(
            placement = AdPlacement.HOME_MID_BANNER,
            availableWidth = feedContentWidth,
            availableHeight = viewportHeight
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Editorial Masthead
            item(key = "masthead") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        EditorialEyebrow(
                            text = "EDITION · HOME RESET",
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    ThemeCycleButton(
                        themeMode = preferences.themeMode,
                        onCycle = onCycleTheme
                    )
                }
            }

            // Dynamic Welcome + Editorial Hero + Immediate Quick Reset Activation
            item(key = "hero_quick_reset") {
                EditorialCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = ext.paperSurface
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    ) {
                        EditorialCachedImage(
                            resId = R.drawable.img_home_hero_1796490946839,
                            contentDescription = stringResource(R.string.cd_home_hero),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EditorialEyebrow(text = greeting)
                        Text(
                            text = stringResource(R.string.tagline),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Start with ten quiet minutes tailored to your room, pace, and real energy today—no schedules or pressure.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedInk
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onStartQuickReset,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("home_quick_reset_button"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = AppIcons.SpaOutlined,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.cta_quick_reset),
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Active Session Recovery Banner (if one is in progress)
            if (activeSession != null) {
                item(key = "active_session_banner") {
                    EditorialCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_resume_active_session_card"),
                        containerColor = ext.sageTint,
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                        onClick = onResumeActiveSession
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                EditorialEyebrow(
                                    text = "IN PROGRESS",
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = activeSession.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${activeSession.completedCount} of ${activeSession.activeTaskCount} steps completed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedInk
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PlayArrow,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Resume",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Continue Reading Card
            item(key = "continue_reading") {
                EditorialCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_continue_reading_card"),
                    onClick = { onContinueReading(continueChapter.id) }
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.AutoStoriesOutlined,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                EditorialEyebrow(
                                    text = if (preferences.hasStartedReading) "CONTINUE READING" else "START THE BOOK",
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "${continueChapter.readMinutes} min read",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.mutedInk
                            )
                        }
                        Text(
                            text = "${continueChapter.numberLabel} — ${continueChapter.title}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = continueChapter.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedInk,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = if (preferences.hasStartedReading) {
                                    stringResource(R.string.cta_continue_reading)
                                } else {
                                    stringResource(R.string.cta_begin_reading)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Reading Progress Strip
            item(key = "reading_progress") {
                EditorialCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = ext.linenSurface,
                    onClick = onOpenProgress
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Reading Progress",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$completedChaptersCount of $totalChapters chapters",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        EditorialProgressBar(
                            progress = completedChaptersCount.toFloat() / totalChapters.toFloat()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = ext.mutedInk,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "$completedChaptersCount completed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedInk
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.BookmarkBorder,
                                    contentDescription = null,
                                    tint = ext.mutedInk,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "$bookmarkedCount bookmarked",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedInk
                                )
                            }
                        }
                    }
                }
            }

            item(key = "divider_home") {
                BotanicalDivider()
            }

            // Mid-feed Inline Adaptive Banner at section boundary between Reading Progress & Featured Chapter
            item(key = "home_mid_inline_banner") {
                AdaptiveBannerSlot(
                    placement = AdPlacement.HOME_MID_BANNER,
                    availableWidth = feedContentWidth,
                    availableHeight = viewportHeight,
                    controller = midBannerController
                )
            }

            // Featured Chapter
            item(key = "featured_chapter") {
                EditorialCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_featured_chapter_card"),
                    onClick = { onContinueReading(featuredChapter.id) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorialCachedImage(
                            resId = featuredChapter.illustrationRes,
                            contentDescription = featuredChapter.botanicalCaption,
                            contentScale = ContentScale.Crop,
                            isThumbnail = true,
                            modifier = Modifier
                                .size(82.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            EditorialEyebrow(text = "FEATURED · ${featuredChapter.numberLabel}")
                            Text(
                                text = featuredChapter.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = featuredChapter.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedInk,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Recent or Saved Reset Session (Truthful — never fabricated!)
            item(key = "recent_or_saved_session") {
                val latestSaved = savedPlans.firstOrNull()
                val latestHistory = sessionHistory.firstOrNull()

                EditorialCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = ext.paperSurface
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EditorialEyebrow(
                            text = when {
                                latestSaved != null -> "SAVED RESET PLAN"
                                latestHistory != null -> "RECENT RESET"
                                else -> "YOUR RESET LOG"
                            }
                        )
                        when {
                            latestSaved != null -> {
                                Text(
                                    text = latestSaved.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${latestSaved.totalEstimatedMinutes} min · ${latestSaved.taskIdsCsv.split(",").count { it.isNotBlank() }} steps ready to reuse",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedInk
                                )
                                OutlinedButton(
                                    onClick = { onLaunchSavedPlan(latestSaved) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("home_launch_saved_plan_button"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Start Saved Plan")
                                }
                            }
                            latestHistory != null -> {
                                Text(
                                    text = latestHistory.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${latestHistory.completedTasks} of ${latestHistory.totalTasks} steps · ${formatElapsedHuman(latestHistory.elapsedSeconds)} · ${formatHistoryTimestamp(latestHistory.completedAtMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedInk
                                )
                                OutlinedButton(
                                    onClick = onOpenProgress,
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("View Full Progress")
                                }
                            }
                            else -> {
                                Text(
                                    text = "Your history starts when you do.",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Completed sessions and saved reset plans will appear here automatically—stored privately on your device.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontStyle = FontStyle.Normal,
                                    color = ext.mutedInk
                                )
                            }
                        }
                    }
                }
            }

            // Sponsored Native Ad placed at the end of the feed (below all app content & actions)
            item(key = "home_feed_native_ad") {
                NativeAdSlot(
                    placement = AdPlacement.HOME_FEED_NATIVE,
                    availableHeight = viewportHeight,
                    releaseOnDispose = false
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

private fun resolveGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "GOOD MORNING"
        in 12..16 -> "GOOD AFTERNOON"
        in 17..21 -> "GOOD EVENING"
        else -> "QUIET HOURS"
    }
}
