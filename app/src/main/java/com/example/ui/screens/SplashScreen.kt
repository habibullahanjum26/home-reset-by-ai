package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.EditorialEyebrow
import com.example.ui.components.EditorialProgressBar
import com.example.ui.theme.LocalHomeResetColors

/**
 * Ultra-lightweight 1-frame Splash Screen for low-RAM devices.
 * Uses the exact same vector emblem as the OS windowBackground for a
 * flicker-free, instant handoff with zero heavy Canvas or scale animations.
 */
@Composable
fun SplashScreen(
    progress: Float,
    statusLabel: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalHomeResetColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 32.dp)
            .testTag("home_reset_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_splash_emblem),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.size(108.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            EditorialEyebrow(
                text = "INTERACTIVE BOOK & STUDIO",
                color = ext.terracotta
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = ext.mutedInk,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            EditorialProgressBar(
                progress = progress.coerceIn(0.15f, 1f),
                modifier = Modifier.width(160.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedInk,
                textAlign = TextAlign.Center
            )
        }
    }
}
