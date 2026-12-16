package com.anchor.app.ui.screens

import androidx.compose.material.icons.outlined.Info
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anchor.app.data.local.PillarEntity
import com.anchor.app.ui.theme.argbColor
import com.anchor.app.ui.theme.anchorGlass
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun t(pt: Boolean, en: String, ptBr: String): String = if (pt) ptBr else en

@Composable
fun AnchorCard(
    modifier: Modifier = Modifier,
    tint: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth()
            .anchorGlass(RoundedCornerShape(26.dp), tint ?: MaterialTheme.colorScheme.surface)
            .padding(20.dp),
        content = content,
    )
}

@Composable
fun PageHeader(title: String, subtitle: String = "", modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(top = 14.dp, bottom = 10.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.4).sp)
        if (subtitle.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SectionLabel(label: String, trailing: String? = null) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        trailing?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
fun ProgressRing(progress: Float, size: Dp = 74.dp, color: Color = MaterialTheme.colorScheme.primary, label: String) {
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val stroke = 7.dp.toPx()
            val inset = stroke / 2f
            drawArc(
                color = color.copy(alpha = .16f), startAngle = -90f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset), size = Size(this.size.width - stroke, this.size.height - stroke),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = color, startAngle = -90f, sweepAngle = 360f * progress.coerceIn(0f, 1f), useCenter = false,
                topLeft = Offset(inset, inset), size = Size(this.size.width - stroke, this.size.height - stroke),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

fun pillarLabel(pillar: PillarEntity, pt: Boolean): String {
    val original = com.anchor.app.data.local.SeedData.pillars.firstOrNull { it.id == pillar.id }
    if (!pt || original?.name != pillar.name) return pillar.name
    return when (pillar.id) {
        "spiritual" -> "Espiritual"
        "mental" -> "Mental"
        "physical" -> "Físico"
        "social" -> "Social"
        "character" -> "Caráter e disciplina"
        else -> pillar.name
    }
}

@Composable
fun PillarTag(pillar: PillarEntity?, fallback: String, pt: Boolean) {
    val color = pillar?.let { argbColor(it.colorHex) } ?: MaterialTheme.colorScheme.primary
    Box(
        Modifier
            .background(color.copy(alpha = .14f), CircleShape)
            .border(1.dp, color.copy(alpha = .3f), CircleShape)
            .padding(horizontal = 11.dp, vertical = 6.dp),
    ) {
        Text(pillar?.let { pillarLabel(it, pt) } ?: fallback, color = color, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

fun LocalDate.localized(pt: Boolean): String {
    val locale = if (pt) Locale.forLanguageTag("pt-BR") else Locale.ENGLISH
    return format(DateTimeFormatter.ofPattern("EEEE, d MMMM", locale))
}

@Composable
fun ContextInfoButton(title: String, details: String, pt: Boolean) {
    var open by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.material3.IconButton(onClick = { open = true }) {
        androidx.compose.material3.Icon(
            androidx.compose.material.icons.Icons.Outlined.Info,
            contentDescription = t(pt, "Information", "Informações"),
            tint = MaterialTheme.colorScheme.primary,
        )
    }
    if (open) androidx.compose.material3.AlertDialog(
        onDismissRequest = { open = false },
        title = { Text(title) },
        text = { Text(details) },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = { open = false }) { Text(t(pt, "Close", "Fechar")) }
        },
    )
}
