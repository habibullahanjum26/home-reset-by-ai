package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.app.Activity
import com.example.R
import com.example.ads.AdMobManager
import com.example.ads.AdaptiveBannerSlot
import com.example.ads.BookChapterPlacements
import com.example.ads.NativeAdSlot
import com.example.ads.rememberAdaptiveBannerController
import com.example.data.content.BookCatalog
import com.example.data.local.ChapterProgressEntity
import com.example.data.local.UserPreferences
import com.example.model.Chapter
import com.example.model.QuickResetPreset
import com.example.model.ReadingTextSize
import com.example.ui.components.AppIcons
import com.example.ui.components.BotanicalDivider
import com.example.ui.components.EditorialCachedImage
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialEyebrow
import com.example.ui.components.EditorialProgressBar
import com.example.ui.theme.LocalHomeResetColors
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChaptersScreen(
    activeChapterId: Int,
    preferences: UserPreferences,
    chapterProgress: Map<Int, ChapterProgressEntity>,
    onChapterChanged: (Int) -> Unit,
    onSaveScroll: (chapterId: Int, index: Int, offset: Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onToggleCompleted: (Int) -> Unit,
    onSelectTextSize: (ReadingTextSize) -> Unit,
    onTrySmallAction: (QuickResetPreset) -> Unit,
    onTransitionToStudio: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chapters = BookCatalog.chapters
    val ext = LocalHomeResetColors.current
    val scope = rememberCoroutineScope()
    val initialPage = (activeChapterId - 1).coerceIn(0, chapters.lastIndex)
    val pagerState = rememberPagerState(initialPage = initialPage) { chapters.size }

    var showIndexSheet by remember { mutableStateOf(false) }
    var showFontMenu by remember { mutableStateOf(false) }

    BackHandler {
        if (showIndexSheet) {
            showIndexSheet = false
        } else {
            onBackToHome()
        }
    }

    // Sync external chapter jump (from Home or Bookmarks) into pager
    LaunchedEffect(activeChapterId) {
        val target = (activeChapterId - 1).coerceIn(0, chapters.lastIndex)
        if (pagerState.currentPage != target) {
            if (preferences.reducedMotion) {
                pagerState.scrollToPage(target)
            } else {
                pagerState.animateScrollToPage(target)
            }
        }
    }

    // Persist active chapter when user swipes or switches tabs
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled ->
                onChapterChanged(chapters[settled].id)
            }
    }

    fun navigateToPage(targetPage: Int) {
        val clamped = targetPage.coerceIn(0, chapters.lastIndex)
        scope.launch {
            if (preferences.reducedMotion) {
                pagerState.scrollToPage(clamped)
            } else {
                pagerState.animateScrollToPage(clamped)
            }
        }
    }

    val currentChapter = chapters[pagerState.currentPage]
    val currentProgress = chapterProgress[currentChapter.id]
    val isBookmarked = currentProgress?.isBookmarked == true
    val completedCount = chapterProgress.values.count { it.isCompleted }

    Column(
        modifier = modifier
            .fillMaxSize()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.key) {
                        Key.DirectionLeft -> {
                            if (pagerState.currentPage > 0) {
                                navigateToPage(pagerState.currentPage - 1)
                                true
                            } else false
                        }
                        Key.DirectionRight -> {
                            if (pagerState.currentPage < chapters.lastIndex) {
                                navigateToPage(pagerState.currentPage + 1)
                                true
                            } else false
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
    ) {
        // Reader Top Toolbar
        Surface(
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 0.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = { showIndexSheet = true },
                        shape = RoundedCornerShape(10.dp),
                        color = ext.linenSurface,
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("reader_index_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.AutoStoriesOutlined,
                                contentDescription = stringResource(R.string.cd_chapter_index),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Ch ${currentChapter.id} of ${chapters.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box {
                            IconButton(
                                onClick = { showFontMenu = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("reader_text_size_button")
                            ) {
                                Icon(
                                    imageVector = AppIcons.FormatSize,
                                    contentDescription = stringResource(R.string.cd_text_size),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            DropdownMenu(
                                expanded = showFontMenu,
                                onDismissRequest = { showFontMenu = false }
                            ) {
                                ReadingTextSize.entries.forEach { sizeOption ->
                                    val selected = sizeOption == preferences.readingTextSize
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (selected) "${sizeOption.label} ✓" else sizeOption.label,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            onSelectTextSize(sizeOption)
                                            showFontMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { onToggleBookmark(currentChapter.id) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("reader_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) AppIcons.BookmarkFilled else AppIcons.BookmarkBorder,
                                contentDescription = stringResource(R.string.cd_bookmark_chapter),
                                tint = if (isBookmarked) ext.terracotta else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Compact Auto-Scrolling Chapter Tabs (shows 6+ chapters at once on mobile)
                val tabRowState = rememberLazyListState()
                LaunchedEffect(pagerState.currentPage) {
                    val targetIdx = (pagerState.currentPage - 1).coerceAtLeast(0)
                    if (preferences.reducedMotion) {
                        tabRowState.scrollToItem(targetIdx)
                    } else {
                        tabRowState.animateScrollToItem(targetIdx)
                    }
                }
                LazyRow(
                    state = tabRowState,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(chapters, key = { _, ch -> ch.id }) { index, chapter ->
                        val selected = index == pagerState.currentPage
                        val progress = chapterProgress[chapter.id]
                        Surface(
                            onClick = { navigateToPage(index) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else ext.linenSurface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else ext.hairline
                            ),
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .testTag("chapter_tab_${chapter.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = String.format("%02d", chapter.id),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else ext.mutedInk
                                )
                                if (progress?.isCompleted == true) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Chapter completed",
                                        tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                } else if (progress?.isBookmarked == true) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) MaterialTheme.colorScheme.onPrimary else ext.terracotta)
                                    )
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = ext.hairline)

                // Subtle overall book progress bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EditorialProgressBar(
                        progress = completedCount.toFloat() / chapters.size.toFloat(),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$completedCount/${chapters.size} read",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedInk
                    )
                }
            }
        }

        // Independent Chapter Pager — Horizontal swipe switches chapters without interfering with vertical reading
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 0,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("chapters_horizontal_pager")
        ) { pageIndex ->
            val chapter = chapters[pageIndex]
            val progress = chapterProgress[chapter.id]
            ChapterReaderPage(
                chapter = chapter,
                isSettledPage = pagerState.settledPage == pageIndex,
                isCompleted = progress?.isCompleted == true,
                savedScrollIndex = progress?.scrollIndex ?: 0,
                savedScrollOffset = progress?.scrollOffset ?: 0,
                textScale = preferences.readingTextSize.scale,
                hasPrevious = pageIndex > 0,
                nextChapter = chapters.getOrNull(pageIndex + 1),
                onSaveScroll = { idx, offset -> onSaveScroll(chapter.id, idx, offset) },
                onToggleCompleted = { onToggleCompleted(chapter.id) },
                onTrySmallAction = onTrySmallAction,
                onPrevious = { navigateToPage(pageIndex - 1) },
                onNext = { navigateToPage(pageIndex + 1) },
                onTransitionToStudio = onTransitionToStudio
            )
        }
    }

    // Expandable Chapter Index Bottom Sheet
    if (showIndexSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showIndexSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EditorialEyebrow(text = "CONTENTS · EIGHT CHAPTERS")
                Text(
                    text = "Home Reset Index",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 460.dp)
                ) {
                    items(chapters.size) { idx ->
                        val ch = chapters[idx]
                        val prog = chapterProgress[ch.id]
                        val isCurrent = idx == pagerState.currentPage
                        EditorialCard(
                            containerColor = if (isCurrent) ext.sageTint else ext.paperSurface,
                            borderColor = if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else ext.hairline,
                            onClick = {
                                showIndexSheet = false
                                navigateToPage(idx)
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "${ch.numberLabel} · ${ch.readMinutes} min",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCurrent) MaterialTheme.colorScheme.primary else ext.mutedInk
                                    )
                                    Text(
                                        text = ch.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (prog?.isBookmarked == true) {
                                        Icon(
                                            imageVector = AppIcons.BookmarkFilled,
                                            contentDescription = "Bookmarked",
                                            tint = ext.terracotta,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    if (prog?.isCompleted == true) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Completed",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Reset Studio naturally placed after Chapter 08 in the reading journey
                    item(key = "index_reset_studio") {
                        EditorialCard(
                            containerColor = ext.terracottaTint,
                            borderColor = ext.terracotta.copy(alpha = 0.4f),
                            onClick = {
                                showIndexSheet = false
                                onTransitionToStudio()
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    EditorialEyebrow(text = "AFTER CHAPTER 08 · ACTION STUDIO")
                                    Text(
                                        text = "Reset Studio — Build Your Personal Session",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Open Reset Studio",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(FlowPreview::class)
@Composable
private fun ChapterReaderPage(
    chapter: Chapter,
    isSettledPage: Boolean,
    isCompleted: Boolean,
    savedScrollIndex: Int,
    savedScrollOffset: Int,
    textScale: Float,
    hasPrevious: Boolean,
    nextChapter: Chapter?,
    onSaveScroll: (Int, Int) -> Unit,
    onToggleCompleted: () -> Unit,
    onTrySmallAction: (QuickResetPreset) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onTransitionToStudio: () -> Unit
) {
    val ext = LocalHomeResetColors.current
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = savedScrollIndex,
        initialFirstVisibleItemScrollOffset = savedScrollOffset
    )
    var hasRestoredSavedScroll by remember(chapter.id) {
        mutableStateOf(savedScrollIndex > 0 || savedScrollOffset > 0)
    }

    val context = LocalContext.current
    val activity = context as? Activity
    val canRequestAds by AdMobManager.canRequestAds.collectAsStateWithLifecycle()
    val isSdkInitialized by AdMobManager.isSdkInitialized.collectAsStateWithLifecycle()
    val nativeAds by AdMobManager.nativeAds.collectAsStateWithLifecycle()
    val endPlacement = BookChapterPlacements.endNativeFor(chapter.id)

    // Release chapter-end NativeAd only when leaving this chapter page (not during vertical scroll)
    if (endPlacement != null) {
        DisposableEffect(endPlacement) {
            onDispose {
                if (activity?.isChangingConfigurations != true) {
                    AdMobManager.releaseNativeAd(endPlacement)
                }
            }
        }
    }

    // Prevent rapid horizontal chapter swipes from triggering wasted ad requests on skipped chapters
    var settledForAds by remember(chapter.id) { mutableStateOf(false) }
    LaunchedEffect(isSettledPage, chapter.id) {
        if (isSettledPage) {
            delay(350L)
            settledForAds = true
        } else {
            settledForAds = false
        }
    }

    // Restore saved reading position once Room emits after cold launch
    LaunchedEffect(chapter.id, savedScrollIndex, savedScrollOffset) {
        if (!hasRestoredSavedScroll && (savedScrollIndex > 0 || savedScrollOffset > 0)) {
            if (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0) {
                listState.scrollToItem(savedScrollIndex, savedScrollOffset)
            }
            hasRestoredSavedScroll = true
        }
    }

    // Auto-save reading scroll position cleanly without overwriting saved state on initial composition
    LaunchedEffect(listState, chapter.id) {
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .distinctUntilChanged()
            .drop(1)
            .debounce(450L)
            .collect { (index, offset) ->
                onSaveScroll(index, offset)
            }
    }

    val bodyStyle = MaterialTheme.typography.bodyLarge.copy(
        fontSize = (16f * textScale).sp,
        lineHeight = (27f * textScale).sp
    )
    val leadStyle = MaterialTheme.typography.bodyLarge.copy(
        fontSize = (17.5f * textScale).sp,
        lineHeight = (29f * textScale).sp
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val viewportWidth = maxWidth
        val viewportHeight = maxHeight
        val readerContentWidth = (viewportWidth.coerceAtMost(720.dp) - 48.dp).coerceAtLeast(0.dp)
        val midPlacement = BookChapterPlacements.midBannerFor(chapter.id)
        val midBannerController = midPlacement?.let { placement ->
            rememberAdaptiveBannerController(
                placement = placement,
                availableWidth = readerContentWidth,
                availableHeight = viewportHeight,
                canLoad = settledForAds
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Chapter Header
            item(key = "header_${chapter.id}") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialEyebrow(
                        text = "${chapter.numberLabel} · ${chapter.readMinutes} MIN READ",
                        color = ext.terracotta
                    )
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = chapter.subtitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                        color = ext.mutedInk
                    )
                }
            }

            // Editorial Botanical Illustration
            item(key = "art_${chapter.id}") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ext.hairline),
                        color = ext.paperSurface
                    ) {
                        EditorialCachedImage(
                            resId = chapter.illustrationRes,
                            contentDescription = chapter.botanicalCaption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        )
                    }
                    Text(
                        text = chapter.botanicalCaption,
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = ext.mutedInk
                    )
                }
            }

            // Editorial Introduction
            item(key = "intro_${chapter.id}") {
                Text(
                    text = chapter.introduction,
                    style = leadStyle,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item(key = "div_top_${chapter.id}") {
                BotanicalDivider()
            }

            // Structured Sections
            chapter.sections.forEachIndexed { idx, section ->
                item(key = "sec_${chapter.id}_$idx") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = section.heading,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        section.paragraphs.forEach { paragraph ->
                            Text(
                                text = paragraph,
                                style = bodyStyle,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        if (section.practicalExampleTitle != null && section.practicalExampleBody != null) {
                            EditorialCard(
                                containerColor = ext.linenSurface,
                                borderColor = ext.hairline,
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    EditorialEyebrow(
                                        text = section.practicalExampleTitle,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = section.practicalExampleBody,
                                        style = bodyStyle.copy(
                                            fontSize = (15f * textScale).sp,
                                            lineHeight = (24f * textScale).sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        if (section.techniqueBullets.isNotEmpty()) {
                            EditorialCard(
                                containerColor = ext.paperSurface,
                                borderColor = ext.hairline,
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    EditorialEyebrow(
                                        text = "PRACTICAL TECHNIQUES",
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    section.techniqueBullets.forEach { bullet ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 9.dp)
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(ext.terracotta)
                                            )
                                            Text(
                                                text = bullet,
                                                style = bodyStyle.copy(
                                                    fontSize = (15f * textScale).sp,
                                                    lineHeight = (24f * textScale).sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Natural section-break Inline Adaptive Banner for longer 3-section chapters (Ch 01-05, 07)
                if (idx == 1 && chapter.sections.size >= 3 && midPlacement != null) {
                    item(key = "mid_ad_${chapter.id}") {
                        val showBottomDivider = midBannerController != null &&
                            !midBannerController.failedToLoad &&
                            canRequestAds &&
                            isSdkInitialized &&
                            (midBannerController.isLoaded ||
                                (!midBannerController.waitingForCooldown && AdMobManager.isNetworkAvailable(context)))
                        Column(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            BotanicalDivider()
                            AdaptiveBannerSlot(
                                placement = midPlacement,
                                availableWidth = readerContentWidth,
                                availableHeight = viewportHeight,
                                canLoad = settledForAds,
                                controller = midBannerController
                            )
                            if (showBottomDivider) {
                                BotanicalDivider()
                            }
                        }
                    }
                }
            }

            item(key = "div_bottom_${chapter.id}") {
                BotanicalDivider()
            }

            // Key Takeaway Box
            item(key = "takeaway_${chapter.id}") {
                EditorialCard(
                    containerColor = ext.sageTint,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EditorialEyebrow(
                            text = "KEY TAKEAWAY",
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = chapter.keyTakeaway,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = (19f * textScale).sp,
                                lineHeight = (28f * textScale).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // One Small Practical Action Card
            item(key = "action_${chapter.id}") {
                EditorialCard(
                    containerColor = ext.terracottaTint,
                    borderColor = ext.terracotta.copy(alpha = 0.35f)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EditorialEyebrow(text = "ONE SMALL PRACTICAL ACTION")
                        Text(
                            text = chapter.smallActionTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = chapter.smallActionDescription,
                            style = bodyStyle.copy(
                                fontSize = (15f * textScale).sp,
                                lineHeight = (24f * textScale).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Button(
                            onClick = { onTrySmallAction(chapter.smallActionPreset) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chapter_${chapter.id}_try_action_button"),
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
                                text = "Open in Reset Studio (${chapter.smallActionPreset.durationMinutes} min)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Mark Chapter Complete Toggle
            item(key = "complete_toggle_${chapter.id}") {
                Surface(
                    onClick = onToggleCompleted,
                    shape = RoundedCornerShape(10.dp),
                    color = if (isCompleted) ext.sageTint else ext.paperSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isCompleted) MaterialTheme.colorScheme.primary else ext.hairline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("chapter_${chapter.id}_complete_toggle")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = if (isCompleted) MaterialTheme.colorScheme.primary else ext.mutedInk,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isCompleted) "Chapter Completed" else "Mark Chapter as Read",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Previous / Next Navigation Controls (with Chapter 08 -> Reset Studio transition)
            item(key = "footer_nav_${chapter.id}") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (hasPrevious) {
                        OutlinedButton(
                            onClick = onPrevious,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .testTag("reader_prev_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_previous_chapter),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Previous")
                        }
                    }

                    if (nextChapter != null) {
                        Button(
                            onClick = onNext,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .testTag("reader_next_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Ch ${String.format("%02d", nextChapter.id)}",
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = stringResource(R.string.cd_next_chapter),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        Button(
                            onClick = onTransitionToStudio,
                            modifier = Modifier
                                .weight(1.4f)
                                .heightIn(min = 52.dp)
                                .testTag("chapter8_to_studio_button"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text("Enter Reset Studio")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Transition into Reset Studio",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Chapter-ending Native Ad clearly separated below Previous / Next / Reset Studio controls
            if (endPlacement != null) {
                item(key = "end_ad_${chapter.id}") {
                    Column(
                        modifier = Modifier.padding(top = 8.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        if (nativeAds[endPlacement] != null) {
                            BotanicalDivider()
                        }
                        NativeAdSlot(
                            placement = endPlacement,
                            availableHeight = viewportHeight,
                            canLoad = settledForAds,
                            releaseOnDispose = false
                        )
                    }
                }
            }
        }
    }
}
