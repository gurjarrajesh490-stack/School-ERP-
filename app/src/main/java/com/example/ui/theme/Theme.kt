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

@Immutable
data class EduExtendedColors(
    val cardBorder: Color,
    val successBg: Color,
    val successFg: Color,
    val warningBg: Color,
    val warningFg: Color,
    val dangerBg: Color,
    val dangerFg: Color,
    val infoBg: Color,
    val infoFg: Color,
    val tealBg: Color,
    val tealFg: Color,
    val purpleBg: Color,
    val purpleFg: Color,
    val indigoBg: Color,
    val indigoFg: Color,
    val mutedText: Color,
    val sidebarBg: Color,
    val sidebarActiveBg: Color,
    val sidebarFg: Color,
)

private val LightExtendedColors = EduExtendedColors(
    cardBorder = Slate200,
    successBg = Emerald50,
    successFg = Emerald700,
    warningBg = Amber50,
    warningFg = Amber700,
    dangerBg = Rose50,
    dangerFg = Rose700,
    infoBg = Sky100,
    infoFg = Sky700,
    tealBg = Teal50,
    tealFg = Teal700,
    purpleBg = Purple50,
    purpleFg = Purple700,
    indigoBg = Indigo50,
    indigoFg = Indigo700,
    mutedText = Slate500,
    sidebarBg = Indigo950,
    sidebarActiveBg = Indigo700,
    sidebarFg = Color(0xFFE0E7FF),
)

private val DarkExtendedColors = EduExtendedColors(
    cardBorder = ConsoleBorder,
    successBg = Color(0xFF064E3B),
    successFg = Color(0xFF6EE7B7),
    warningBg = Color(0xFF78350F),
    warningFg = Color(0xFFFCD34D),
    dangerBg = Color(0xFF881337),
    dangerFg = Color(0xFFFDA4AF),
    infoBg = Color(0xFF0C4A6E),
    infoFg = Color(0xFF7DD3FC),
    tealBg = Color(0xFF134E4A),
    tealFg = Color(0xFF5EEAD4),
    purpleBg = Color(0xFF3B0764),
    purpleFg = Color(0xFFD8B4FE),
    indigoBg = Color(0xFF1E1B4B),
    indigoFg = Color(0xFFA5B4FC),
    mutedText = Slate400,
    sidebarBg = Color(0xFF090D16),
    sidebarActiveBg = Indigo600,
    sidebarFg = Color(0xFFE0E7FF),
)

val LocalEduColors = staticCompositionLocalOf { LightExtendedColors }

private val EduLightColorScheme = lightColorScheme(
    primary = Indigo700,
    onPrimary = PureWhite,
    primaryContainer = Indigo100,
    onPrimaryContainer = Indigo950,
    secondary = Teal600,
    onSecondary = PureWhite,
    secondaryContainer = Teal100,
    onSecondaryContainer = Teal700,
    tertiary = Purple600,
    onTertiary = PureWhite,
    tertiaryContainer = Purple100,
    onTertiaryContainer = Purple700,
    background = Slate50,
    onBackground = Slate900,
    surface = PureWhite,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate300,
    outlineVariant = Slate200,
    error = Rose500,
    onError = PureWhite,
    errorContainer = Rose100,
    onErrorContainer = Rose700,
)

private val EduDarkColorScheme = darkColorScheme(
    primary = Indigo500,
    onPrimary = PureWhite,
    primaryContainer = Indigo900,
    onPrimaryContainer = Indigo100,
    secondary = Teal400,
    onSecondary = Slate950,
    secondaryContainer = Color(0xFF134E4A),
    onSecondaryContainer = Teal100,
    tertiary = Color(0xFFA78BFA),
    onTertiary = Slate950,
    tertiaryContainer = Color(0xFF4C1D95),
    onTertiaryContainer = Purple100,
    background = ConsoleBg,
    onBackground = Slate100,
    surface = ConsoleSurface,
    onSurface = Slate100,
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Slate300,
    outline = ConsoleBorder,
    outlineVariant = Color(0xFF1E293B),
    error = Color(0xFFF87171),
    onError = Slate950,
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Rose100,
)

private val EduShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun EduSphereTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) EduDarkColorScheme else EduLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalEduColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = EduSphereTypography,
            shapes = EduShapes,
            content = content
        )
    }
}

object EduTheme {
    val colors: EduExtendedColors
        @Composable get() = LocalEduColors.current
}
