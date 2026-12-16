package com.anchor.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

val LocalAnchorReduceTransparency = compositionLocalOf { false }

/** A lightweight translucent material. All layers remain crisp on older Android devices. */
@Composable
fun Modifier.anchorGlass(
    shape: Shape = RoundedCornerShape(26.dp),
    tint: Color = MaterialTheme.colorScheme.surface,
    floating: Boolean = false,
): Modifier {
    val colors = MaterialTheme.colorScheme
    val reduced = LocalAnchorReduceTransparency.current
    val light = colors.background.luminance() > .5f
    val base = lerp(tint.copy(alpha = 1f), colors.primary, if (floating) .12f else .045f)
    val edge = if (light) Color.White else colors.primary
    val material = if (reduced) {
        Modifier.background(base, shape)
    } else {
        Modifier.background(
            Brush.linearGradient(
                listOf(
                    lerp(base, edge, if (light) .42f else .12f).copy(alpha = if (floating) .94f else .91f),
                    base.copy(alpha = if (floating) .83f else .84f),
                    lerp(base, colors.primary, .07f).copy(alpha = .90f),
                ),
            ),
            shape,
        )
    }
    val rim = if (reduced) {
        Modifier.border(1.dp, colors.outline, shape)
    } else {
        Modifier.border(
            1.dp,
            Brush.linearGradient(
                listOf(
                    edge.copy(alpha = if (light) .98f else .52f),
                    colors.primary.copy(alpha = if (light) .32f else .19f),
                    edge.copy(alpha = if (light) .75f else .29f),
                ),
            ),
            shape,
        ).drawBehind {
            // A restrained reflection along the upper edge.
            drawLine(
                Brush.horizontalGradient(listOf(edge.copy(alpha = .40f), edge.copy(alpha = 0f))),
                Offset(24.dp.toPx(), 1.dp.toPx()),
                Offset(size.width * .72f, 1.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
            )
        }
    }
    return this.clip(shape).then(material).then(rim)
}

@Composable
fun AnchorBackdrop(content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val reduced = LocalAnchorReduceTransparency.current
    val light = colors.background.luminance() > .5f
    Box(
        Modifier.fillMaxSize().background(colors.background).drawBehind {
            if (!reduced) {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(
                            lerp(colors.background, colors.primary, if (light) .10f else .04f),
                            colors.background,
                        ),
                    ),
                )
                val glow = if (light) Color(0xFF76A8E2) else colors.primary
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(glow.copy(alpha = if (light) .24f else .12f), glow.copy(alpha = 0f)),
                        center = Offset(size.width * .92f, size.height * .18f),
                        radius = size.width * .65f,
                    ),
                    radius = size.width * .65f,
                    center = Offset(size.width * .92f, size.height * .18f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(colors.secondary.copy(alpha = if (light) .09f else .07f), colors.secondary.copy(alpha = 0f)),
                        center = Offset(0f, size.height * .65f),
                        radius = size.width * .62f,
                    ),
                    radius = size.width * .62f,
                    center = Offset(0f, size.height * .65f),
                )
            }
        },
    ) { content() }
}
