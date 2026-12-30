package tn.loukious.facebookappadsremover.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import tn.loukious.facebookappadsremover.R

/** Spacing and shape tokens shared by every settings screen. */
object Tokens {
    val ScreenMargin = 10.dp
    val RowGap = 6.dp
    val RowPadding = 16.dp
    val RowMinHeight = 72.dp
    val OuterCorner = 10.dp
    val InnerCorner = 4.dp
    val HeaderCardCorner = 12.dp
}

/**
 * Google Sans Flex (SIL OFL 1.1, see OFL-GoogleSansFlex.txt), subset to
 * Latin + Cyrillic. The variable weight axis is driven per FontWeight.
 */
@OptIn(ExperimentalTextApi::class)
private val GoogleSansFlex = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font(
            resId = R.font.google_sans_flex,
            weight = weight,
            variationSettings = FontVariation.Settings(
                FontVariation.weight(weight.weight),
                FontVariation.Setting("ROND", 0f),
            ),
        )
    },
)

private val SettingsTypography = Typography().let { base ->
    Typography(
        displayLarge = base.displayLarge.copy(fontFamily = GoogleSansFlex),
        displayMedium = base.displayMedium.copy(fontFamily = GoogleSansFlex),
        displaySmall = base.displaySmall.copy(fontFamily = GoogleSansFlex),
        headlineLarge = base.headlineLarge.copy(fontFamily = GoogleSansFlex),
        headlineMedium = base.headlineMedium.copy(fontFamily = GoogleSansFlex),
        headlineSmall = base.headlineSmall.copy(fontFamily = GoogleSansFlex),
        titleLarge = base.titleLarge.copy(fontFamily = GoogleSansFlex),
        titleMedium = base.titleMedium.copy(fontFamily = GoogleSansFlex),
        titleSmall = base.titleSmall.copy(fontFamily = GoogleSansFlex),
        bodyLarge = base.bodyLarge.copy(fontFamily = GoogleSansFlex),
        bodyMedium = base.bodyMedium.copy(fontFamily = GoogleSansFlex),
        bodySmall = base.bodySmall.copy(fontFamily = GoogleSansFlex),
        labelLarge = base.labelLarge.copy(fontFamily = GoogleSansFlex),
        labelMedium = base.labelMedium.copy(fontFamily = GoogleSansFlex),
        labelSmall = base.labelSmall.copy(fontFamily = GoogleSansFlex),
    )
}

/** Cyberpunk HUD palette (CLEAN style). */
private val CyberDark: ColorScheme = darkColorScheme(
    primary = Color(0xFF00F0FF), onPrimary = Color(0xFF001418),
    secondary = Color(0xFF1AFF64), onSecondary = Color(0xFF001A08),
    secondaryContainer = Color(0xFF0F2A1A), onSecondaryContainer = Color(0xFF9AF0B8),
    tertiary = Color(0xFFFF5E2B), onTertiary = Color(0xFF1A0600),
    background = Color(0xFF05080D), onBackground = Color(0xFFE8F4F8),
    surface = Color(0xFF05080D), onSurface = Color(0xFFE8F4F8),
    surfaceContainer = Color(0xFF0A121A), surfaceContainerLow = Color(0xFF080E14),
    surfaceContainerHigh = Color(0xFF0C141E), surfaceContainerHighest = Color(0xFF121D29),
    onSurfaceVariant = Color(0xFF8FA3B3), outline = Color(0xFF35505E),
    outlineVariant = Color(0xFF1E3440),
    error = Color(0xFFFF5E5E),
)

/** Status card palette: green = working, amber = connecting. */
data class StatusColors(val container: Color, val badge: Color, val onContainer: Color)

fun okColors(dark: Boolean) = StatusColors(
    container = Color(0xFF0A1F12),
    badge = Color(0xFF1AFF64),
    onContainer = Color(0xFFB8F5CC),
)

fun waitColors(dark: Boolean) = StatusColors(
    container = Color(0xFF1E1608),
    badge = Color(0xFFFFB020),
    onContainer = Color(0xFFFBE7B0),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsTheme(content: @Composable () -> Unit) {
    MaterialExpressiveTheme(
        colorScheme = CyberDark,
        motionScheme = MotionScheme.expressive(),
        typography = SettingsTypography,
        content = content,
    )
}
