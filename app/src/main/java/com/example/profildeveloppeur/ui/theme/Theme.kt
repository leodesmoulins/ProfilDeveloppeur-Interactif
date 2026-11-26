package com.example.profildeveloppeur.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = Violet40,
    onPrimary = Background99,
    primaryContainer = VioletContainer90,
    onPrimaryContainer = OnVioletContainer10,
    secondary = Orange40,
    onSecondary = Background99,
    secondaryContainer = OrangeContainer90,
    onSecondaryContainer = OnOrangeContainer10,
    tertiary = Teal40,
    onTertiary = Background99,
    tertiaryContainer = TealContainer90,
    onTertiaryContainer = OnTealContainer10,
    background = Background99,
    onBackground = OnSurface10,
    surface = Surface99,
    onSurface = OnSurface10,
    surfaceVariant = SurfaceVariant90,
    onSurfaceVariant = OnSurfaceVariant30,
    outline = Outline50,
    surfaceContainerLow = SurfaceContainerLow96,
    surfaceContainer = SurfaceContainer94,
    surfaceContainerHigh = SurfaceContainerHigh92
)

private val DarkColorScheme = darkColorScheme(
    primary = Violet80,
    onPrimary = OnViolet20,
    primaryContainer = VioletContainer30,
    onPrimaryContainer = VioletContainer90,
    secondary = Orange80,
    onSecondary = OnOrange20,
    secondaryContainer = OrangeContainer30,
    onSecondaryContainer = OrangeContainer90,
    tertiary = Teal80,
    onTertiary = OnTeal20,
    tertiaryContainer = TealContainer30,
    onTertiaryContainer = TealContainer90,
    background = Background6,
    onBackground = OnSurface90,
    surface = Surface6,
    onSurface = OnSurface90,
    surfaceVariant = SurfaceVariant30,
    onSurfaceVariant = OnSurfaceVariant80,
    outline = Outline60,
    surfaceContainerLow = SurfaceContainerLow10,
    surfaceContainer = SurfaceContainer12,
    surfaceContainerHigh = SurfaceContainerHigh17
)

/**
 * Thème de l'application.
 * - darkTheme suit le réglage du système (clair / sombre).
 * - dynamicColor est désactivé par défaut : on garde l'identité visuelle
 *   violet / orange du profil au lieu des couleurs du fond d'écran (Android 12+).
 */
@Composable
fun ProfilDeveloppeurTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
