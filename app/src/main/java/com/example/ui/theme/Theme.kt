package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val CybertechLightColorScheme = lightColorScheme(
    primary = CyberBluePrimary,
    onPrimary = Color.White,
    primaryContainer = CyberBlueContainer,
    onPrimaryContainer = CyberBlueOnContainer,
    secondary = CyberEmerald,
    onSecondary = Color.White,
    secondaryContainer = CyberEmeraldContainer,
    onSecondaryContainer = CyberEmeraldOnContainer,
    tertiary = CyberAmber,
    onTertiary = Color.White,
    tertiaryContainer = CyberAmberContainer,
    onTertiaryContainer = CyberAmberOnContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = CyberCrimson,
    onError = Color.White,
    errorContainer = CyberCrimsonContainer,
    onErrorContainer = CyberCrimsonOnContainer
)

private val CybertechDarkColorScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = CyberCobaltDeep,
    primaryContainer = CyberCobaltLight,
    onPrimaryContainer = CyberCyanSoft,
    secondary = CyberEmeraldBright,
    onSecondary = CyberCobaltDeep,
    secondaryContainer = Color(0xFF053B28),
    onSecondaryContainer = CyberEmeraldContainer,
    tertiary = CyberAmberBright,
    onTertiary = CyberCobaltDeep,
    tertiaryContainer = Color(0xFF4B2D05),
    onTertiaryContainer = CyberAmberContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = Color(0xFFF87171),
    onError = CyberCobaltDeep,
    errorContainer = Color(0xFF5C1111),
    onErrorContainer = CyberCrimsonContainer
)

val CybertechShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CybertechGokakTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    isKannada: Boolean = false,
    isSimpleMode: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> CybertechDarkColorScheme
        else -> CybertechLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildCybertechTypography(isKannada = isKannada, isSimpleMode = isSimpleMode),
        shapes = CybertechShapes,
        content = content
    )
}
