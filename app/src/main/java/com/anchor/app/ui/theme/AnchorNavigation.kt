package com.anchor.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AnchorNavigation(
    selected: Int,
    labels: List<String>,
    onSelect: (Int) -> Unit,
    onVictory: () -> Unit,
    victoryLabel: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val largeText = LocalDensity.current.fontScale > 1.3f
    val reduced = LocalAnchorReduceTransparency.current
    val light = colors.background.red + colors.background.green + colors.background.blue > 2f
    val outline = listOf(Icons.Outlined.Home, Icons.Outlined.Flag, Icons.Outlined.Bolt, Icons.Outlined.AutoAwesome, Icons.Outlined.Settings)
    val filled = listOf(Icons.Filled.Home, Icons.Filled.Flag, Icons.Filled.Bolt, Icons.Filled.AutoAwesome, Icons.Filled.Settings)
    val capsule = RoundedCornerShape(38.dp)
    Row(
        modifier.navigationBarsPadding().padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            Modifier.weight(1f).height(if (largeText) 88.dp else 72.dp)
                .shadow(if (reduced) 1.dp else 8.dp, capsule)
                .anchorGlass(capsule, colors.surface, floating = true)
                .selectableGroup()
                .padding(horizontal = 3.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            labels.forEachIndexed { index, label ->
                val active = index == selected
                val ink by animateColorAsState(
                    if (active) colors.primary else colors.onSurfaceVariant,
                    tween(220), label = "tab-ink",
                )
                val selection by animateColorAsState(
                    if (active) colors.primary.copy(alpha = if (light) .13f else .20f) else Color.Transparent,
                    tween(220), label = "tab-selection",
                )
                val shape = RoundedCornerShape(28.dp)
                Column(
                    Modifier.weight(1f).fillMaxHeight().padding(horizontal = 1.dp)
                        .clip(shape).background(selection, shape)
                        .selectable(selected = active, role = Role.Tab, onClick = { onSelect(index) }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(if (active) filled[index] else outline[index], contentDescription = null, tint = ink, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        label, color = ink, fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = if (largeText) 2 else 1, overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        Box(
            Modifier.size(56.dp).shadow(if (reduced) 1.dp else 8.dp, CircleShape)
                .anchorGlass(CircleShape, colors.surface, floating = true)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onVictory)
                .semantics { contentDescription = victoryLabel },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = colors.primary, modifier = Modifier.size(27.dp))
        }
    }
}
