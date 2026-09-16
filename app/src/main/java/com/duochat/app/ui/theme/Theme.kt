package com.duochat.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = PrimaryPink,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryPink,
    onPrimaryContainer = InkBlack,
    secondary = AccentYellow,
    onSecondary = InkBlack,
    tertiary = AccentCoral,
    onTertiary = SurfaceCrisp,
    background = BgCanvas,
    onBackground = InkBlack,
    surface = SurfaceCrisp,
    onSurface = InkBlack,
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = TextSecondary,
    outline = InkBlack,
    error = ErrorRed,
    onError = SurfaceCrisp,
    errorContainer = ErrorContainer,
    onErrorContainer = InkBlack
)

@Composable
fun DuoChatTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.let {
                it.statusBarColor = BgCanvas.toArgb()
                it.navigationBarColor = BgCanvas.toArgb()
                val controller = WindowCompat.getInsetsController(it, view)
                controller.isAppearanceLightStatusBars = true
                controller.isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
