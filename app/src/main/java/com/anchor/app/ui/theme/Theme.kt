package com.anchor.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.anchor.app.data.local.CosmeticSkinEntity

/** Converts stored 0xAARRGGBB values to Compose's packed sRGB Color representation. */
fun argbColor(argb: Long): Color = Color(argb.toInt())

private val AnchorDark = darkColorScheme(
    primary = Color(0xFFADC9EE),
    onPrimary = Color(0xFF14243B),
    primaryContainer = Color(0xFF24354D),
    onPrimaryContainer = Color(0xFFD8E7FA),
    secondary = Color(0xFFDCC99B),
    onSecondary = Color(0xFF332B1A),
    tertiary = Color(0xFF9CBDB5),
    background = Color(0xFF0B0F17),
    onBackground = Color(0xFFF5F7FA),
    surface = Color(0xFF141C2A),
    onSurface = Color(0xFFF5F7FA),
    surfaceVariant = Color(0xFF202A3A),
    onSurfaceVariant = Color(0xFFAAB5C6),
    outline = Color(0xFF576477),
)

private val AnchorLight = lightColorScheme(
    primary = Color(0xFF38597D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD9E8FA),
    onPrimaryContainer = Color(0xFF14243B),
    secondary = Color(0xFF796740),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFF42685F),
    background = Color(0xFFF5F6F8),
    onBackground = Color(0xFF18202B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF18202B),
    surfaceVariant = Color(0xFFE9EDF3),
    onSurfaceVariant = Color(0xFF586477),
    outline = Color(0xFF8791A0),
)

@Composable
fun AnchorTheme(themeChoice: String = "dark", skin: CosmeticSkinEntity? = null, reduceTransparency: Boolean = false, content: @Composable () -> Unit) {
    val useDark = when (themeChoice) {
        "light" -> false
        "system" -> isSystemInDarkTheme()
        else -> true
    }
    val base = if (useDark) AnchorDark else AnchorLight
    val palette = skin?.let {
        base.copy(
            primary = if (useDark) argbColor(it.primaryHex) else lerp(argbColor(it.primaryHex), Color(0xFF18324F), .62f),
            secondary = if (useDark) argbColor(it.secondaryHex) else lerp(argbColor(it.secondaryHex), Color(0xFF3B301B), .62f),
            tertiary = if (useDark) argbColor(it.tertiaryHex) else lerp(argbColor(it.tertiaryHex), Color(0xFF264C42), .62f),
            primaryContainer = argbColor(it.primaryHex).copy(alpha = if (useDark) .25f else .14f),
        )
    } ?: base
    CompositionLocalProvider(LocalAnchorReduceTransparency provides reduceTransparency) {
        MaterialTheme(colorScheme = palette, content = content)
    }
}
