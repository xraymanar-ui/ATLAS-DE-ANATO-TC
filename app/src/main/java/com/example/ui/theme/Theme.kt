package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PacsDarkColorScheme = darkColorScheme(
    primary = RadiologyCyan,
    onPrimary = OnRadiologyCyan,
    primaryContainer = RadiologyCyanContainer,
    onPrimaryContainer = Color(0xFFA5F3FC),
    secondary = DiagnosticAmber,
    onSecondary = Color(0xFF271900),
    secondaryContainer = DiagnosticAmberContainer,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = ClinicalEmerald,
    onTertiary = Color(0xFF002116),
    tertiaryContainer = ClinicalEmeraldContainer,
    onTertiaryContainer = Color(0xFFA7F3D0),
    error = AlertRose,
    onError = Color.White,
    errorContainer = AlertRoseContainer,
    onErrorContainer = Color(0xFFFECDD3),
    background = PacsObsidian,
    onBackground = TextPrimaryDark,
    surface = PacsSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = PacsSurfaceElevated,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = PacsObsidian,
    surfaceContainerLow = PacsSurface,
    surfaceContainer = PacsSurfaceElevated,
    surfaceContainerHigh = PacsSurfaceBright,
    outline = PacsOutline,
    outlineVariant = Color(0xFF1E293B)
)

private val ClinicalLightColorScheme = lightColorScheme(
    primary = ClinicalTeal,
    onPrimary = Color.White,
    primaryContainer = ClinicalTealContainer,
    onPrimaryContainer = Color(0xFF042F3B),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF451A03),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF022C22),
    error = Color(0xFFE11D48),
    onError = Color.White,
    background = ClinicalPaper,
    onBackground = TextPrimaryLight,
    surface = ClinicalCardLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = ClinicalCardElevatedLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = ClinicalOutlineLight,
    outlineVariant = Color(0xFFE2E8F0)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ElProfeTcTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PacsDarkColorScheme else ClinicalLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
