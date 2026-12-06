package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.ThemeMode

@Immutable
data class HomeResetExtendedColors(
    val hairline: Color,
    val linenSurface: Color,
    val paperSurface: Color,
    val sageTint: Color,
    val terracotta: Color,
    val terracottaTint: Color,
    val mutedInk: Color,
    val isDark: Boolean
)

val LocalHomeResetColors = staticCompositionLocalOf {
    HomeResetExtendedColors(
        hairline = HairlineLight,
        linenSurface = WarmLinen,
        paperSurface = WarmPaper,
        sageTint = SoftSageTint,
        terracotta = MutedTerracotta,
        terracottaTint = TerracottaTint,
        mutedInk = CharcoalMuted,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = WarmIvory,
    primaryContainer = SoftSageTint,
    onPrimaryContainer = ForestGreenDark,
    secondary = SoftSage,
    onSecondary = Charcoal,
    secondaryContainer = WarmLinen,
    onSecondaryContainer = Charcoal,
    tertiary = MutedTerracotta,
    onTertiary = WarmIvory,
    tertiaryContainer = TerracottaTint,
    onTertiaryContainer = Charcoal,
    background = WarmIvory,
    onBackground = Charcoal,
    surface = WarmIvory,
    onSurface = Charcoal,
    surfaceVariant = WarmLinen,
    onSurfaceVariant = CharcoalMuted,
    surfaceContainerLowest = WarmPaper,
    surfaceContainerLow = Color(0xFFF4F1E8),
    surfaceContainer = WarmLinen,
    surfaceContainerHigh = Color(0xFFE9E4D8),
    outline = HairlineLight,
    outlineVariant = Color(0xFFE7E2D7),
    error = ErrorLight,
    onError = WarmIvory
)

private val DarkColorScheme = darkColorScheme(
    primary = SageBright,
    onPrimary = DeepMossBg,
    primaryContainer = ForestTintDark,
    onPrimaryContainer = WarmParchment,
    secondary = SoftSage,
    onSecondary = DeepMossBg,
    secondaryContainer = DeepMossSurfaceHigh,
    onSecondaryContainer = WarmParchment,
    tertiary = TerracottaWarm,
    onTertiary = DeepMossBg,
    tertiaryContainer = TerracottaTintDark,
    onTertiaryContainer = WarmParchment,
    background = DeepMossBg,
    onBackground = WarmParchment,
    surface = DeepMossBg,
    onSurface = WarmParchment,
    surfaceVariant = DeepMossSurface,
    onSurfaceVariant = WarmParchmentMuted,
    surfaceContainerLowest = Color(0xFF111412),
    surfaceContainerLow = DeepMossSurface,
    surfaceContainer = DeepMossCard,
    surfaceContainerHigh = DeepMossSurfaceHigh,
    outline = HairlineDark,
    outlineVariant = Color(0xFF2A322C),
    error = ErrorDark,
    onError = DeepMossBg
)

private val HomeResetShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun HomeResetTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val extendedColors = if (useDark) {
        HomeResetExtendedColors(
            hairline = HairlineDark,
            linenSurface = DeepMossSurface,
            paperSurface = DeepMossCard,
            sageTint = ForestTintDark,
            terracotta = TerracottaWarm,
            terracottaTint = TerracottaTintDark,
            mutedInk = WarmParchmentMuted,
            isDark = true
        )
    } else {
        HomeResetExtendedColors(
            hairline = HairlineLight,
            linenSurface = WarmLinen,
            paperSurface = WarmPaper,
            sageTint = SoftSageTint,
            terracotta = MutedTerracotta,
            terracottaTint = TerracottaTint,
            mutedInk = CharcoalMuted,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalHomeResetColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HomeResetTypography,
            shapes = HomeResetShapes,
            content = content
        )
    }
}
