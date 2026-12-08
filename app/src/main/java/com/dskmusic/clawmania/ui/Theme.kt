package com.dskmusic.clawmania.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.content.RARITY_COLORS
import com.dskmusic.clawmania.content.RARITY_COLORS_CB

/** Colores de acento de los temas arcade propios. */
val ARCADE_ACCENTS = listOf(Color(0xFFFF4081), Color(0xFF00B0FF), Color(0xFF76FF03), Color(0xFFFF6E40), Color(0xFFB388FF))

/** Formas "expresivas": esquinas muy redondeadas y variadas. */
val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(topStart = 28.dp, topEnd = 14.dp, bottomEnd = 28.dp, bottomStart = 14.dp),
    large = RoundedCornerShape(topStart = 36.dp, topEnd = 20.dp, bottomEnd = 36.dp, bottomStart = 20.dp),
    extraLarge = RoundedCornerShape(48.dp),
)

private val Base = Typography()
private val ClawTypography = Typography(
    displayLarge = Base.displayLarge.copy(fontWeight = FontWeight.Black),
    displayMedium = Base.displayMedium.copy(fontWeight = FontWeight.Black),
    headlineLarge = Base.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
    headlineMedium = Base.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
    headlineSmall = Base.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.Bold),
    titleSmall = Base.titleSmall.copy(fontWeight = FontWeight.Bold),
    labelLarge = Base.labelLarge.copy(fontWeight = FontWeight.Bold),
)

@Composable
fun rarityColor(r: Int): Color = (if (ClawManiaApp.settings.colorblind) RARITY_COLORS_CB else RARITY_COLORS)[r.coerceIn(0, 4)]

@Composable
fun ClawTheme(content: @Composable () -> Unit) {
    val s = ClawManiaApp.settings
    val dark = when (s.theme) { 1 -> false; 2, 3 -> true; else -> isSystemInDarkTheme() }
    val oled = s.theme == 3
    val ctx = LocalContext.current
    val accent = ARCADE_ACCENTS[s.arcade.coerceIn(0, ARCADE_ACCENTS.lastIndex)]
    val onAccent = if (accent.luminance() > 0.5f) Color.Black else Color.White
    val scheme = if (s.dynamicColor && Build.VERSION.SDK_INT >= 31) {
        val d = if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        if (oled && dark) d.copy(background = Color.Black, surface = Color.Black) else d
    } else if (dark) {
        val bg = if (oled) Color.Black else Color(0xFF120A1F)
        val surf = if (oled) Color(0xFF0B0714) else Color(0xFF1C1230)
        darkColorScheme(
            primary = accent, onPrimary = onAccent, secondary = accent, onSecondary = onAccent, tertiary = Color(0xFF00E5FF),
            primaryContainer = accent.copy(alpha = 0.30f).compositeOver(surf), onPrimaryContainer = Color.White,
            secondaryContainer = accent.copy(alpha = 0.22f).compositeOver(surf), onSecondaryContainer = Color.White,
            background = bg, onBackground = Color(0xFFF0EAFB),
            surface = bg, onSurface = Color(0xFFF0EAFB),
            surfaceVariant = surf, onSurfaceVariant = Color(0xFFC4BAD8),
            surfaceContainer = surf, surfaceContainerHigh = Color(0xFF281A42), surfaceContainerHighest = Color(0xFF32224F),
            surfaceContainerLow = surf, outline = Color(0xFF6A5C86),
        )
    } else {
        val surf = Color(0xFFF6EEFB)
        lightColorScheme(
            primary = accent.copy(alpha = 1f).let { if (it.luminance() > 0.45f) androidx.compose.ui.graphics.lerp(it, Color.Black, 0.35f) else it },
            onPrimary = Color.White, secondary = accent, tertiary = Color(0xFF00B8D4),
            primaryContainer = accent.copy(alpha = 0.22f).compositeOver(Color.White), onPrimaryContainer = Color.Black,
            secondaryContainer = accent.copy(alpha = 0.18f).compositeOver(Color.White), onSecondaryContainer = Color.Black,
            background = Color(0xFFFFF8FD), surface = Color(0xFFFFF8FD),
            surfaceVariant = surf, surfaceContainer = surf, surfaceContainerHigh = Color(0xFFEBDFF5), surfaceContainerHighest = Color(0xFFE2D3F0),
            surfaceContainerLow = surf,
        )
    }
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density, d.fontScale * s.fontScale)) {
        MaterialTheme(colorScheme = scheme, shapes = ExpressiveShapes, typography = ClawTypography, content = content)
    }
}
