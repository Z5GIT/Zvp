package studio.cluvex.aether.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import studio.cluvex.aether.data.LanguagePrefs

private val ZoomJoDarkColorScheme = darkColorScheme(
    primary = AetherBlue,
    onPrimary = Color(0xFF00122E),
    primaryContainer = AetherBlueDim,
    onPrimaryContainer = AetherBlue,
    secondary = AetherBlue,
    onSecondary = Color(0xFF00122E),
    secondaryContainer = AetherBlueDim,
    onSecondaryContainer = AetherBlue,
    tertiary = AetherGlowCyan,
    onTertiary = Color(0xFF00232B),
    background = Navy950,
    onBackground = OnDark,
    surface = Navy900,
    onSurface = OnDark,
    surfaceVariant = Navy850,
    onSurfaceVariant = OnDarkMuted,
    surfaceContainerLowest = Navy950,
    surfaceContainerLow = Navy900,
    surfaceContainer = Navy850,
    surfaceContainerHigh = Navy800,
    surfaceContainerHighest = Navy750,
    surfaceBright = Navy750,
    surfaceDim = Navy950,
    inverseSurface = OnDark,
    inverseOnSurface = Navy950,
    outline = Navy700,
    outlineVariant = Navy700,
    error = AetherError,
    onError = Color.White,
    errorContainer = AetherErrorDim,
    onErrorContainer = AetherError,
    scrim = Color(0xCC03060C),
)

@Composable
fun AetherTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val rtl = remember(configuration) { LanguagePrefs.isRtl(context) }
    val persian = remember(configuration) { LanguagePrefs.isPersian(context) }

    if (!view.isInEditMode) {
        DisposableEffect(view, rtl) {
            val activity = LanguagePrefs.findActivity(view.context)
            if (activity != null) {
                val window = activity.window
                WindowCompat.setDecorFitsSystemWindows(window, false)
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
                val direction = if (rtl) android.view.View.LAYOUT_DIRECTION_RTL else android.view.View.LAYOUT_DIRECTION_LTR
                window.decorView.layoutDirection = direction
                view.layoutDirection = direction
            }
            onDispose { }
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        MaterialTheme(
            colorScheme = ZoomJoDarkColorScheme,
            typography = aetherTypography(persian),
            content = content,
        )
    }
}
