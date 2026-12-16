package com.anchor.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Surface
import androidx.compose.ui.window.Dialog
import com.anchor.app.data.local.PsalmReadingEntity
import com.anchor.app.data.settings.AnchorPreferences
import com.anchor.app.domain.PsalmEngine
import com.anchor.app.ui.AnchorViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun FaithScreen(vm: AnchorViewModel, preferences: AnchorPreferences, contentPadding: PaddingValues) {
    val pt = preferences.language == "pt-BR"
    val scope = rememberCoroutineScope()
    val readings by vm.psalms.collectAsState()
    val intentions by vm.prayerIntentions.collectAsState()
    val context = LocalContext.current
    var selectedPsalm by remember { mutableStateOf<Int?>(null) }
    var newIntention by remember { mutableStateOf(false) }
    var intentionText by remember { mutableStateOf("") }
    var startDate by remember(preferences.psalmStartDate) { mutableStateOf(preferences.psalmStartDate.toString()) }
    var month by remember { mutableStateOf(YearMonth.now()) }
    var prayerExpanded by remember { mutableStateOf(false) }
    val today = LocalDate.now()
    val completedSet = readings.filter { it.completedAt != null }.map { it.psalmNumber }.toSet()
    val progress = PsalmEngine.progress(completedSet, today, preferences.psalmStartDate)
    val favoritePassages = readings.filter { it.favoritePassage.isNotBlank() }

    LazyColumn(
        Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        item { PageHeader(t(pt, "Faith", "Fé"), t(pt, "A quiet place for prayer, Scripture, and gratitude.", "Um espaço sereno para oração, Escritura e gratidão.")) }
        item {
            AnchorCard(tint = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .8f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "The 150 Psalms Journey", "A Jornada dos 150 Salmos"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text(t(pt, "One psalm at a time, at your own pace.", "Um salmo por vez, no seu ritmo."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 5.dp))
                    }
                    androidx.compose.material3.Icon(Icons.Outlined.MenuBook, null, tint = MaterialTheme.colorScheme.secondary)
                }
                Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("${progress.completed} / 150", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                        Text(t(pt, "read · ${progress.remaining} remaining", "lidos · ${progress.remaining} restantes"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ProgressRing(progress.percent / 100f, 82.dp, MaterialTheme.colorScheme.secondary, "${progress.percent}%")
                }
                androidx.compose.material3.LinearProgressIndicator(progress = { progress.percent / 100f }, modifier = Modifier.fillMaxWidth().padding(top = 14.dp), color = MaterialTheme.colorScheme.secondary)
                Text(if (progress.estimatedCompletion == null) t(pt, "Journey complete", "Jornada concluída") else t(pt, "Estimated finish: ${progress.estimatedCompletion}", "Conclusão estimada: ${progress.estimatedCompletion}"), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 10.dp))
                if (progress.nextUnreadPsalm != null) {
                    Card(
                        onClick = { selectedPsalm = progress.nextUnreadPsalm },
                        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(t(pt, "Today's Psalm · next unread", "Salmo de hoje · próximo não lido"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                Text(t(pt, "Psalm ${progress.nextUnreadPsalm}", "Salmo ${progress.nextUnreadPsalm}"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 3.dp))
                                Text(t(pt, "Tap to reflect, save a passage, or mark it complete.", "Toque para refletir, salvar um trecho ou marcar como concluído."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Outlined.ChevronRight, null)
                        }
                    }
                } else {
                    Text(t(pt, "You completed all 150 readings. Your progress is saved.", "Você concluiu as 150 leituras. Seu progresso foi salvo."), modifier = Modifier.padding(top = 12.dp), color = MaterialTheme.colorScheme.tertiary)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(t(pt, "Start", "Início"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    OutlinedTextField(startDate, { startDate = it }, label = { Text("YYYY-MM-DD") }, singleLine = true, modifier = Modifier.weight(1.15f))
                    TextButton(onClick = {
                        val parsed = runCatching { LocalDate.parse(startDate) }.getOrNull()
                        if (parsed != null) scope.launch { vm.preferenceStore.setPsalmStartDate(parsed) }
                    }) { Text(t(pt, "Save", "Salvar")) }
                }
                Text(t(pt, "Default Bible: ${preferences.bibleEdition}. Readings are never marked automatically. Missed days do not reset your progress.", "Bíblia padrão: ${preferences.bibleEdition}. As leituras nunca são marcadas automaticamente. Dias perdidos não zeram seu progresso."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                TextButton(onClick = {
                    val n = progress.nextUnreadPsalm ?: 1
                    val url = if (preferences.bibleEdition.contains("Ave Maria", ignoreCase = true) || preferences.bibleEdition.contains("Ave-Maria", ignoreCase = true)) "https://www.bibliaonline.com.br/avm/sl/$n" else "https://www.biblegateway.com/passage/?search=Psalm%20$n&version=RSVCE"
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                }, modifier = Modifier.align(Alignment.End)) { Text(t(pt, "Open reading resource", "Abrir recurso de leitura")); Icon(Icons.Outlined.OpenInNew, null) }
            }
        }
        item {
            AnchorCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    SectionLabel(t(pt, "Reading calendar", "Calendário de leituras"), month.format(DateTimeFormatter.ofPattern("MMMM yyyy", if (pt) Locale.forLanguageTag("pt-BR") else Locale.ENGLISH)).replaceFirstChar(Char::uppercase))
                    Row {
                        IconButton(onClick = { month = month.minusMonths(1) }) { Icon(Icons.Outlined.ChevronLeft, contentDescription = t(pt, "Previous month", "Mês anterior")) }
                        IconButton(onClick = { month = month.plusMonths(1) }) { Icon(Icons.Outlined.ChevronRight, contentDescription = t(pt, "Next month", "Próximo mês")) }
                    }
                }
                CalendarGrid(month, readings.mapNotNull { it.completedAt }.toSet(), pt)
            }
        }
        item {
            AnchorCard {
                SectionLabel(t(pt, "All 150 Psalms", "Os 150 Salmos"), t(pt, "Tap any reading", "Toque em uma leitura"))
                Text(t(pt, "The list follows the chapter numbers shown by the selected Bible edition.", "A lista segue a numeração de capítulos exibida pela edição bíblica escolhida."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
                LazyVerticalGrid(columns = GridCells.Fixed(6), modifier = Modifier.fillMaxWidth().height(460.dp), verticalArrangement = Arrangement.spacedBy(7.dp), horizontalArrangement = Arrangement.spacedBy(7.dp), userScrollEnabled = true) {
                    items((1..150).toList()) { number ->
                        val reading = readings.firstOrNull { it.psalmNumber == number }
                        val isComplete = reading?.completedAt != null
                        val isNext = progress.nextUnreadPsalm == number
                        val color = when {
                            isComplete -> MaterialTheme.colorScheme.tertiary
                            isNext -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        Surface(
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).clickable { selectedPsalm = number },
                            shape = RoundedCornerShape(13.dp),
                            color = color.copy(alpha = if (isComplete || isNext) .22f else 1f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isNext) MaterialTheme.colorScheme.secondary else Color.Transparent),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(number.toString(), style = MaterialTheme.typography.labelMedium, color = if (isComplete || isNext) color else MaterialTheme.colorScheme.onSurfaceVariant)
                                if (reading?.favorite == true) Icon(Icons.Outlined.Star, null, modifier = Modifier.align(Alignment.TopEnd).padding(2.dp).sizeIn(maxWidth = 10.dp, maxHeight = 10.dp), tint = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
                Text(t(pt, "Completed readings remain saved even after a missed day.", "As leituras concluídas permanecem salvas mesmo após um dia perdido."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 9.dp))
            }
        }
        item {
            AnchorCard {
                SectionLabel(t(pt, "Favorite passages", "Trechos favoritos"))
                if (favoritePassages.isEmpty()) Text(t(pt, "Save a passage from any Psalm to find it here.", "Salve um trecho de qualquer Salmo para encontrá-lo aqui."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 5.dp))
                favoritePassages.forEach { item ->
                    Text("Psalm ${item.psalmNumber} · ${item.favoritePassage}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 9.dp))
                }
            }
        }
        item {
            AnchorCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    SectionLabel(t(pt, "Prayer intentions", "Intenções de oração"), intentions.size.toString())
                    IconButton(onClick = { newIntention = true }) { Icon(Icons.Outlined.Add, contentDescription = t(pt, "Add intention", "Adicionar intenção")) }
                }
                Text(t(pt, "Keep intentions private; you can remove them at any time.", "Mantenha suas intenções privadas; você pode removê-las quando quiser."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                intentions.forEach { item ->
                    Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(item.text, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        IconButton(onClick = { vm.deletePrayerIntention(item.id) }) { Icon(Icons.Outlined.DeleteOutline, contentDescription = t(pt, "Delete", "Excluir"), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
            }
        }
        item {
            AnchorCard {
                Row(Modifier.fillMaxWidth().clickable { prayerExpanded = !prayerExpanded }, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Traditional Catholic prayers", "Orações católicas tradicionais"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(t(pt, "Our Father · Hail Mary · Glory Be", "Pai-Nosso · Ave-Maria · Glória"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Outlined.Favorite, null, tint = MaterialTheme.colorScheme.secondary)
                }
                if (prayerExpanded) {
                    PrayerText(t(pt, "Our Father", "Pai-Nosso"), t(pt, "Our Father, who art in heaven, hallowed be thy name; thy kingdom come; thy will be done on earth as it is in heaven. Give us this day our daily bread, and forgive us our trespasses, as we forgive those who trespass against us; and lead us not into temptation, but deliver us from evil. Amen.", "Pai-Nosso que estais no céu, santificado seja o vosso nome; venha a nós o vosso reino, seja feita a vossa vontade, assim na terra como no céu. O pão nosso de cada dia nos dai hoje; perdoai-nos as nossas ofensas, assim como nós perdoamos a quem nos tem ofendido; e não nos deixeis cair em tentação, mas livrai-nos do mal. Amém."))
                    PrayerText(t(pt, "Hail Mary", "Ave-Maria"), t(pt, "Hail Mary, full of grace, the Lord is with thee. Blessed art thou among women, and blessed is the fruit of thy womb, Jesus. Holy Mary, Mother of God, pray for us sinners, now and at the hour of our death. Amen.", "Ave-Maria, cheia de graça, o Senhor é convosco. Bendita sois vós entre as mulheres e bendito é o fruto do vosso ventre, Jesus. Santa Maria, Mãe de Deus, rogai por nós, pecadores, agora e na hora de nossa morte. Amém."))
                    PrayerText(t(pt, "Glory Be", "Glória ao Pai"), t(pt, "Glory be to the Father, and to the Son, and to the Holy Spirit, as it was in the beginning, is now, and ever shall be, world without end. Amen.", "Glória ao Pai, ao Filho e ao Espírito Santo. Como era no princípio, agora e sempre. Amém."))
                }
            }
        }
    }

    selectedPsalm?.let { number ->
        PsalmDetailDialog(number, readings.firstOrNull { it.psalmNumber == number }, pt, onDismiss = { selectedPsalm = null }, onToggleCompleted = { vm.setPsalmCompleted(number, it) }, onFavorite = { vm.setPsalmFavorite(number, it) }, onSaveReflection = { vm.savePsalmReflection(number, it) }, onSavePassage = { vm.saveFavoritePassage(number, it) })
    }
    if (newIntention) AlertDialog(
        onDismissRequest = { newIntention = false },
        title = { Text(t(pt, "Add a prayer intention", "Adicionar intenção de oração")) },
        text = { OutlinedTextField(intentionText, { intentionText = it }, label = { Text(t(pt, "Private intention", "Intenção privada")) }, modifier = Modifier.fillMaxWidth(), minLines = 3) },
        confirmButton = { Button(onClick = { vm.addPrayerIntention(intentionText); intentionText = ""; newIntention = false }) { Text(t(pt, "Save", "Salvar")) } },
        dismissButton = { TextButton(onClick = { newIntention = false }) { Text(t(pt, "Cancel", "Cancelar")) } },
    )
}

@Composable
private fun CalendarGrid(month: YearMonth, completedDates: Set<String>, pt: Boolean) {
    val locale = if (pt) Locale.forLanguageTag("pt-BR") else Locale.ENGLISH
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        (1..7).forEach { day -> Text(LocalDate.of(2024, 1, day).dayOfWeek.getDisplayName(java.time.format.TextStyle.NARROW, locale), style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
    val firstOffset = month.atDay(1).dayOfWeek.value - 1
    val cells = List(firstOffset) { null } + (1..month.lengthOfMonth()).map { it }
    LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.fillMaxWidth().height(250.dp), userScrollEnabled = false) {
        items(cells) { day ->
            if (day == null) Spacer(Modifier.height(34.dp)) else {
                val date = month.atDay(day)
                val completed = date.toString() in completedDates
                Box(Modifier.fillMaxWidth().height(34.dp).padding(2.dp).background(if (completed) MaterialTheme.colorScheme.tertiary.copy(alpha = .25f) else Color.Transparent, CircleShape), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(day.toString(), style = MaterialTheme.typography.labelSmall)
                        if (completed) Box(Modifier.sizeIn(minWidth = 3.dp, minHeight = 3.dp).background(MaterialTheme.colorScheme.tertiary, CircleShape))
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerText(title: String, prayer: String) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 13.dp))
    Text(prayer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun PsalmDetailDialog(number: Int, reading: PsalmReadingEntity?, pt: Boolean, onDismiss: () -> Unit, onToggleCompleted: (Boolean) -> Unit, onFavorite: (Boolean) -> Unit, onSaveReflection: (String) -> Unit, onSavePassage: (String) -> Unit) {
    var reflection by remember(number, reading?.reflection) { mutableStateOf(reading?.reflection ?: "") }
    var passage by remember(number, reading?.favoritePassage) { mutableStateOf(reading?.favoritePassage ?: "") }
    var isFavorite by remember(number, reading?.favorite) { mutableStateOf(reading?.favorite ?: false) }
    val complete = reading?.completedAt != null
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.MenuBook, null, tint = MaterialTheme.colorScheme.secondary) },
        title = { Text(t(pt, "Psalm $number", "Salmo $number")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(t(pt, "Read this Psalm in your selected Bible edition. The app does not include copyrighted Bible text.", "Leia este Salmo na edição bíblica escolhida. O aplicativo não inclui texto bíblico protegido por direitos autorais."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(reflection, { reflection = it }, label = { Text(t(pt, "Private reflection (optional)", "Reflexão privada (opcional)")) }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), minLines = 3)
                OutlinedTextField(passage, { passage = it }, label = { Text(t(pt, "Favorite passage (your own note)", "Trecho favorito (sua anotação)")) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), minLines = 2)
                Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { isFavorite = !isFavorite; onFavorite(isFavorite) }) { Icon(if (isFavorite) Icons.Outlined.Star else Icons.Outlined.StarBorder, contentDescription = t(pt, "Favorite", "Favorito"), tint = MaterialTheme.colorScheme.secondary) }
                    Text(t(pt, "Favorite this Psalm", "Favoritar este Salmo"), style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSaveReflection(reflection); onSavePassage(passage); if (!complete) onToggleCompleted(true); onDismiss() }) { Text(if (complete) t(pt, "Save notes", "Salvar notas") else t(pt, "Mark as read", "Marcar como lido")) }
        },
        dismissButton = {
            Row {
                if (complete) TextButton(onClick = { onToggleCompleted(false); onDismiss() }) { Text(t(pt, "Undo reading", "Desmarcar leitura")) }
                TextButton(onClick = onDismiss) { Text(t(pt, "Close", "Fechar")) }
            }
        },
    )
}
