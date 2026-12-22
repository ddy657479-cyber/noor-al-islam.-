package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

data class NoorExtendedColors(
    val isDark: Boolean,
    val goldBorder: Color,
    val goldBright: Color,
    val goldMuted: Color,
    val cardGradientStart: Color,
    val cardGradientEnd: Color,
    val parchmentStart: Color,
    val parchmentEnd: Color,
    val parchmentInk: Color,
    val bottomBarBg: Color,
    val headerBg: Color,
    val ayahHighlightBg: Color
)

val LocalNoorColors = staticCompositionLocalOf {
    NoorExtendedColors(
        isDark = true,
        goldBorder = GoldPrimary,
        goldBright = GoldBright,
        goldMuted = GoldMuted,
        cardGradientStart = EmeraldRich,
        cardGradientEnd = EmeraldDeep,
        parchmentStart = ParchmentLight,
        parchmentEnd = ParchmentDeep,
        parchmentInk = ParchmentInk,
        bottomBarBg = EmeraldAbyss,
        headerBg = EmeraldVoid,
        ayahHighlightBg = EmeraldSoftTint
    )
}

private val NoorDarkColorScheme = darkColorScheme(
    primary = GoldLight,
    onPrimary = EmeraldAbyss,
    primaryContainer = EmeraldMid,
    onPrimaryContainer = GoldBright,
    secondary = GoldPrimary,
    onSecondary = EmeraldAbyss,
    secondaryContainer = EmeraldDeep,
    onSecondaryContainer = CreamWhite,
    tertiary = ParchmentMid,
    onTertiary = ParchmentInk,
    background = EmeraldVoid,
    onBackground = CreamWhite,
    surface = EmeraldDeep,
    onSurface = CreamWhite,
    surfaceVariant = EmeraldSoftTint,
    onSurfaceVariant = CreamSoft,
    outline = GoldPrimary,
    outlineVariant = GoldDeep,
    error = Color(0xFFFF8A80),
    onError = Color(0xFF4A0000)
)

private val NoorLightColorScheme = lightColorScheme(
    primary = EmeraldLightPrimary,
    onPrimary = CreamWhite,
    primaryContainer = ParchmentMid,
    onPrimaryContainer = ParchmentInk,
    secondary = GoldRich,
    onSecondary = Color.White,
    secondaryContainer = IvoryVariant,
    onSecondaryContainer = EmeraldLightText,
    tertiary = GoldPrimary,
    onTertiary = EmeraldAbyss,
    background = IvoryBackground,
    onBackground = EmeraldLightText,
    surface = IvorySurface,
    onSurface = EmeraldLightText,
    surfaceVariant = IvoryVariant,
    onSurfaceVariant = EmeraldLightSubtext,
    outline = GoldRich,
    outlineVariant = GoldPrimary,
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val NoorShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NoorAlIslamTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NoorDarkColorScheme else NoorLightColorScheme
    val extendedColors = if (darkTheme) {
        NoorExtendedColors(
            isDark = true,
            goldBorder = GoldPrimary,
            goldBright = GoldBright,
            goldMuted = GoldMuted,
            cardGradientStart = EmeraldRich,
            cardGradientEnd = EmeraldDeep,
            parchmentStart = ParchmentLight,
            parchmentEnd = ParchmentDeep,
            parchmentInk = ParchmentInk,
            bottomBarBg = EmeraldAbyss,
            headerBg = EmeraldVoid,
            ayahHighlightBg = EmeraldSoftTint
        )
    } else {
        NoorExtendedColors(
            isDark = false,
            goldBorder = GoldRich,
            goldBright = GoldPrimary,
            goldMuted = Color(0xFF7D6B3C),
            cardGradientStart = Color(0xFF0E6E3C),
            cardGradientEnd = Color(0xFF084B28),
            parchmentStart = Color(0xFFFFF8DF),
            parchmentEnd = Color(0xFFF3E2AA),
            parchmentInk = ParchmentInk,
            bottomBarBg = Color(0xFF073E21),
            headerBg = Color(0xFF063B20),
            ayahHighlightBg = Color(0xFFEBE1BF)
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalNoorColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = NoorShapes,
            content = content
        )
    }
}
