package com.anchor.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.anchor.app.data.local.GoalEntity
import com.anchor.app.data.settings.AnchorPreferences
import com.anchor.app.ui.AnchorViewModel
import com.anchor.app.ui.theme.AnchorTheme
import com.anchor.app.ui.screens.FaithScreen
import com.anchor.app.ui.screens.GoalEditorDialog
import com.anchor.app.ui.screens.GoalLogDialog
import com.anchor.app.ui.screens.GoalsScreen
import com.anchor.app.ui.screens.GrowthScreen
import com.anchor.app.ui.screens.JournalDialog
import com.anchor.app.ui.screens.QuickVictoryDialog
import com.anchor.app.ui.screens.RefocusDialog
import com.anchor.app.ui.screens.SettingsScreen
import com.anchor.app.ui.screens.SleepLogDialog
import com.anchor.app.ui.screens.TodayScreen
import com.anchor.app.ui.screens.t

class MainActivity : ComponentActivity() {
    private val factory by lazy {
        val app = application as AnchorApplication
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AnchorViewModel(app.repository, app.preferences) as T
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility = 0
        setContent {
            val vm: AnchorViewModel = viewModel(factory = factory)
            val preferences by vm.preferences.collectAsState()
            val skins by vm.skins.collectAsState()
            val currentSkin = skins.firstOrNull { it.id == preferences.equippedSkinId }
            AnchorTheme(preferences.theme, currentSkin) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AnchorRoot(vm, preferences)
                }
            }
        }
    }
}

private enum class Destination { TODAY, GOALS, GROWTH, FAITH, SETTINGS }

@Composable
private fun AnchorRoot(vm: AnchorViewModel, preferences: AnchorPreferences) {
    var selected by rememberSaveable { mutableStateOf(Destination.TODAY.name) }
    var showVictory by remember { mutableStateOf(false) }
    var showRefocus by remember { mutableStateOf(false) }
    var showJournal by remember { mutableStateOf(false) }
    var showGoalEditor by remember { mutableStateOf(false) }
    var showSleepLog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<GoalEntity?>(null) }
    var loggingGoal by remember { mutableStateOf<GoalEntity?>(null) }
    val pillars by vm.pillars.collectAsState()
    val pt = preferences.language == "pt-BR"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (preferences.reduceTransparency) 1f else 0.92f)) {
                val current = Destination.valueOf(selected)
                listOf(
                    Triple(Destination.TODAY, Icons.Outlined.Home, t(pt, "Today", "Hoje")),
                    Triple(Destination.GOALS, Icons.Outlined.Flag, t(pt, "Goals", "Metas")),
                    Triple(Destination.GROWTH, Icons.Outlined.Bolt, t(pt, "Growth", "Crescimento")),
                    Triple(Destination.FAITH, Icons.Outlined.AutoAwesome, t(pt, "Faith", "Fé")),
                    Triple(Destination.SETTINGS, Icons.Outlined.Settings, t(pt, "Settings", "Ajustes")),
                ).forEach { (destination, icon, label) ->
                    NavigationBarItem(
                        selected = current == destination,
                        onClick = { selected = destination.name },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, maxLines = 1) },
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showVictory = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Outlined.Bolt, contentDescription = t(pt, "Record a personal victory", "Registrar uma conquista pessoal"))
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = Destination.valueOf(selected),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "anchor-navigation",
            ) { page ->
                when (page) {
                    Destination.TODAY -> TodayScreen(
                        vm = vm, preferences = preferences, contentPadding = padding,
                        onOpenFaith = { selected = Destination.FAITH.name },
                        onLogGoal = { loggingGoal = it },
                        onRefocus = { showRefocus = true },
                        onSleepLog = { showSleepLog = true },
                    )
                    Destination.GOALS -> GoalsScreen(
                        vm = vm, contentPadding = padding,
                        onCreate = { editingGoal = null; showGoalEditor = true },
                        onEdit = { editingGoal = it },
                        onLog = { loggingGoal = it },
                    )
                    Destination.GROWTH -> GrowthScreen(vm, preferences, padding, onJournal = { showJournal = true })
                    Destination.FAITH -> FaithScreen(vm, preferences, padding)
                    Destination.SETTINGS -> SettingsScreen(vm, preferences, padding)
                }
            }
        }
    }

    if (showVictory) QuickVictoryDialog(
        pillars = pillars,
        onDismiss = { showVictory = false },
        onSave = { title, pillarId, note -> vm.addVictory(title, pillarId, java.time.LocalDate.now(), note); showVictory = false },
    )
    if (showRefocus) RefocusDialog(
        pt = pt,
        onClose = { showRefocus = false },
        onRecordVictory = { showRefocus = false; showVictory = true },
        onActivateFocus = { vm.activateFocusMode(30); showRefocus = false },
    )
    if (showJournal) JournalDialog(vm, onDismiss = { showJournal = false })
    if (showSleepLog) SleepLogDialog(vm, onDismiss = { showSleepLog = false })
    if (showGoalEditor || editingGoal != null) GoalEditorDialog(
        initial = editingGoal,
        pillars = pillars,
        pt = pt,
        onDismiss = { showGoalEditor = false; editingGoal = null },
        onSave = { draft -> vm.saveGoal(draft); showGoalEditor = false; editingGoal = null },
    )
    loggingGoal?.let { goal ->
        GoalLogDialog(goal, pt, onDismiss = { loggingGoal = null }, onSave = { date, value, note -> vm.recordGoal(goal, date, value, note); loggingGoal = null })
    }
}
