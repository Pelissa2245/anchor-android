package com.anchor.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*

import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

@Composable
fun RefocusDialog(
    pt: Boolean,
    onClose: () -> Unit,
    onRecordVictory: () -> Unit,
    onActivateFocus: () -> Unit,
) {
    val context = LocalContext.current
    var breathing by remember { mutableStateOf(false) }
    var timerActive by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(60) }
    LaunchedEffect(timerActive) {
        if (timerActive) {
            while (seconds > 0) { delay(1_000); seconds-- }
            timerActive = false
        }
    }
    val breathScale = remember { Animatable(1f) }
    LaunchedEffect(breathing) {
        if (breathing) {
            while (true) {
                breathScale.animateTo(1.12f, tween(4_000))
                breathScale.animateTo(.9f, tween(4_000))
            }
        } else breathScale.snapTo(1f)
    }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxWidth(.92f), shape = androidx.compose.foundation.shape.RoundedCornerShape(30.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Refocus", "Retomar o foco"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                        Text(t(pt, "You can pause, change the suggestion, or leave at any time.", "Você pode pausar, mudar a sugestão ou sair quando quiser."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onClose) { Icon(Icons.Outlined.Close, contentDescription = t(pt, "Exit Refocus", "Sair do Retomar o foco")) }
                }
                Spacer(Modifier.size(14.dp))
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = .12f)) {
                    Box(Modifier.size(114.dp).scale(breathScale.value), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.SelfImprovement, null, modifier = Modifier.size(42.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Text(t(pt, "Breathe in gently. Let your shoulders soften. Breathe out at your own pace.", "Inspire com suavidade. Relaxe os ombros. Expire no seu próprio ritmo."), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 14.dp))
                TextButton(onClick = { breathing = !breathing }) { Text(if (breathing) t(pt, "Pause breathing animation", "Pausar animação de respiração") else t(pt, "Start optional breathing animation", "Iniciar animação opcional de respiração")) }
                OutlinedButton(onClick = { timerActive = !timerActive; if (!timerActive) seconds = 60 }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (timerActive) t(pt, "Reflection timer · ${seconds}s · stop", "Temporizador · ${seconds}s · parar") else t(pt, "Start a quiet 60-second reflection", "Iniciar uma reflexão silenciosa de 60 segundos"))
                }
                AnchorCard(modifier = Modifier.padding(top = 12.dp), tint = MaterialTheme.colorScheme.surfaceVariant) {
                    Text(t(pt, "A short prayer", "Uma oração breve"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    Text(t(pt, "God, help me meet this moment with patience. Show me one good next step, and help me accept support.", "Deus, ajuda-me a encontrar este momento com paciência. Mostra-me um bom próximo passo e ajuda-me a aceitar apoio."), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 5.dp))
                }
                Text(t(pt, "A change of place can help: stand up, get a glass of water, or step somewhere calm and safe.", "Mudar de lugar pode ajudar: levante-se, pegue um copo de água ou vá para um espaço tranquilo e seguro."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 12.dp))
                Button(onClick = {
                    val message = t(pt, "Você pode ficar comigo ou conversar um pouco? Não preciso de soluções agora; só de companhia.", "Could you stay with me or talk for a little while? I don't need solutions right now, just company.")
                    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, message), t(pt, "Contact someone you trust", "Procurar alguém de confiança")))
                }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) { Icon(Icons.Outlined.Share, null); Text(t(pt, "Reach out to someone you trust", "Procurar alguém de confiança"), modifier = Modifier.padding(start = 7.dp)) }
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onActivateFocus, modifier = Modifier.weight(1f)) { Text(t(pt, "Focus reminders · 30 min", "Lembretes de foco · 30 min")) }
                    OutlinedButton(onClick = onRecordVictory, modifier = Modifier.weight(1f)) { Icon(Icons.Outlined.FavoriteBorder, null); Text(t(pt, "Record a win", "Registrar conquista"), modifier = Modifier.padding(start = 5.dp)) }
                }
            }
        }
    }
}
