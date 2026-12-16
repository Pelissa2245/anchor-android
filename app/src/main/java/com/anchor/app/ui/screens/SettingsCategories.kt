package com.anchor.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anchor.app.ui.theme.anchorGlass

internal enum class SettingsCategory(
    val english: String,
    val portuguese: String,
    val icon: ImageVector,
) {
    APPEARANCE("Appearance and language", "Aparência e idioma", Icons.Outlined.Palette),
    REMINDERS("Reminders", "Lembretes", Icons.Outlined.NotificationsNone),
    LOCATION("Location", "Localização", Icons.Outlined.LocationOn),
    WATER("Water", "Água", Icons.Outlined.LocalDrink),
    SLEEP("Sleep", "Sono", Icons.Outlined.Bedtime),
    PRIVACY("Privacy", "Privacidade", Icons.Outlined.Security),
    PILLARS("Development pillars", "Pilares de desenvolvimento", Icons.Outlined.Tune),
    PROGRESSION("Progression", "Progressão", Icons.Outlined.StarOutline),
    UPDATES("Updates", "Atualizações", Icons.Outlined.Update),
    DIAGNOSTICS("Diagnostics and HyperOS", "Diagnóstico e HyperOS", Icons.Outlined.BatterySaver),
    SUPPORT("Support", "Apoio", Icons.Outlined.FavoriteBorder);

    fun label(pt: Boolean) = if (pt) portuguese else english
}

@Composable
internal fun SettingsCategoryRow(category: SettingsCategory, pt: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .anchorGlass(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(15.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = .13f),
        ) {
            Icon(
                category.icon, null,
                Modifier.padding(11.dp).size(24.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Text(category.label(pt), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
        Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun SettingsDetailHeader(
    category: SettingsCategory,
    pt: Boolean,
    onBack: () -> Unit,
    onInfo: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, t(pt, "Back to settings", "Voltar aos ajustes"))
        }
        Text(
            category.label(pt), Modifier.weight(1f).padding(horizontal = 4.dp),
            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold,
        )
        if (category in setOf(SettingsCategory.REMINDERS, SettingsCategory.LOCATION, SettingsCategory.WATER,
                SettingsCategory.SLEEP, SettingsCategory.PRIVACY, SettingsCategory.UPDATES, SettingsCategory.DIAGNOSTICS)) {
            IconButton(onClick = onInfo) {
                Icon(Icons.Outlined.Info, t(pt, "Information", "Informações"), tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
internal fun SettingsInfoDialog(category: SettingsCategory, pt: Boolean, onDismiss: () -> Unit) {
    val details = when (category) {
        SettingsCategory.REMINDERS -> t(pt,
            "Android may delay background reminders. Quiet hours and the daily limit apply. Family-style messages are original fictional messages written by Anchor.",
            "O Android pode atrasar lembretes em segundo plano. O horário de silêncio e o limite diário são respeitados. Mensagens em tom familiar são textos fictícios escritos pelo Anchor.")
        SettingsCategory.LOCATION -> t(pt,
            "Home geofencing needs precise and background location permission. The saved home area stays encrypted on this device. Transitions may take a few minutes.",
            "A geocerca de casa precisa de localização precisa e acesso em segundo plano. A área salva fica criptografada neste aparelho. As transições podem levar alguns minutos.")
        SettingsCategory.WATER -> t(pt,
            "Enable the main reminder switch in Reminders to receive water notifications. You can log a glass from the notification. Reminders pause when you reach your personal target.",
            "Ative o controle geral em Lembretes para receber notificações de água. Você pode registrar um copo pela notificação. Os lembretes pausam ao alcançar sua meta pessoal.")
        SettingsCategory.SLEEP -> t(pt,
            "These are personal targets for recording rest. Adjust them to suit your needs.",
            "Estas são metas pessoais para registrar seu descanso. Ajuste-as conforme suas necessidades.")
        SettingsCategory.PRIVACY -> t(pt,
            "Choose how much notification text appears on the lock screen and while the app is closed.",
            "Escolha quanto do texto das notificações aparece na tela bloqueada e enquanto o app está fechado.")
        SettingsCategory.UPDATES -> t(pt,
            "Android asks you to confirm APK installation. If needed, allow Anchor to install unknown apps in system settings.",
            "O Android pede confirmação para instalar um APK. Se necessário, permita que o Anchor instale apps desconhecidos nos ajustes do sistema.")
        SettingsCategory.DIAGNOSTICS -> t(pt,
            "On Xiaomi, Redmi and POCO, check Autostart, set battery usage to No restrictions, and allow lock-screen notifications. Android can delay background work. Force-stop pauses it until Anchor is opened again. Periodic WorkManager jobs have a 15-minute minimum.",
            "Em Xiaomi, Redmi e POCO, confira a Inicialização automática, selecione Sem restrições na bateria e permita notificações na tela bloqueada. O Android pode atrasar tarefas em segundo plano. Forçar parada as pausa até o Anchor ser aberto novamente. Tarefas periódicas do WorkManager têm mínimo de 15 minutos.")
        else -> ""
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.Info, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(category.label(pt)) },
        text = { Text(details) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(t(pt, "Close", "Fechar")) } },
    )
}
