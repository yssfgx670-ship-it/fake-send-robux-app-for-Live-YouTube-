package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VaultDarkColorScheme = darkColorScheme(
    primary = EmeraldNeon,
    onPrimary = VaultObsidian,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = CoinGold,
    onSecondary = VaultObsidian,
    secondaryContainer = CoinGoldContainer,
    onSecondaryContainer = CoinGold,
    tertiary = CyberCyan,
    onTertiary = VaultObsidian,
    tertiaryContainer = CyberCyanContainer,
    onTertiaryContainer = CyberCyan,
    background = VaultObsidian,
    onBackground = TextPrimaryDark,
    surface = VaultSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = VaultSurfaceElevated,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerHigh = VaultSurfaceElevated,
    surfaceContainerHighest = VaultSurfaceBright,
    outline = OutlineDark,
    outlineVariant = Color(0xFF1E293B),
    error = CoralAlert,
    onError = VaultObsidian,
    errorContainer = CoralContainer,
    onErrorContainer = CoralAlert
)

private val VaultLightColorScheme = lightColorScheme(
    primary = EmeraldLightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = GoldLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = CyanLightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF0C4A6E),
    background = MintLightBg,
    onBackground = TextPrimaryLight,
    surface = MintLightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = MintLightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight,
    error = Color(0xFFE11D48),
    onError = Color.White
)

val VaultShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun BuxPrankTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) VaultDarkColorScheme else VaultLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = VaultShapes,
        content = content
    )
}
