package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.audio.MusicManager
import com.example.game.audio.MusicUiState
import com.example.game.ui.AltarViewModel
import com.example.game.ui.AppTab
import com.example.game.ui.components.MusicControlDialog
import com.example.game.ui.screens.CodexScreen
import com.example.game.ui.screens.DecksScreen
import com.example.game.ui.screens.GameBoardScreen
import com.example.game.ui.screens.HomeScreen
import com.example.game.ui.screens.MatrixScreen
import com.example.game.ui.screens.SimulatorScreen
import com.example.ui.theme.AltarDeLasBestiasTheme
import com.example.ui.theme.AshText
import com.example.ui.theme.BloodCherry
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrimsonWash
import com.example.ui.theme.NemeanGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.Porcelain

class MainActivity : ComponentActivity() {
    private lateinit var musicManager: MusicManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        musicManager = MusicManager(this)
        enableEdgeToEdge()
        setContent {
            AltarDeLasBestiasTheme {
                AltarRootApp(musicManager = musicManager)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        musicManager.onAppResume()
    }

    override fun onPause() {
        musicManager.onAppPause()
        super.onPause()
    }

    override fun onDestroy() {
        musicManager.release()
        super.onDestroy()
    }
}

@Composable
fun AltarRootApp(
    viewModel: AltarViewModel = viewModel(),
    musicManager: MusicManager? = null,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val fallbackMusicState = remember { MutableMusicStateHolder.empty }
    val musicState by (musicManager?.uiState ?: fallbackMusicState).collectAsStateWithLifecycle()
    var showMusicDialog by remember { mutableStateOf(false) }

    if (uiState.inMatch) {
        GameBoardScreen(
            uiState = uiState,
            musicState = musicState,
            onOpenMusic = { showMusicDialog = true },
            onExit = viewModel::exitMatch,
            onRematch = { viewModel.startNewMatch() },
            onPlayJ1Card = viewModel::playJ1Card,
            onInspectAltarCard = viewModel::inspectAltarCard,
            onInspectExternalCard = viewModel::inspectExternalCard,
            onFlipChasis = viewModel::flipChasis,
            onOpenMultiPick = viewModel::openMultiPick,
            onCancelMultiPick = viewModel::cancelMultiPick,
            onToggleMultiPick = viewModel::toggleMultiPickCard,
            onConfirmMultiPick = viewModel::confirmMultiPick,
            onSkipReclusion = viewModel::skipAltarForReclusion,
            onEsperaEnEspejo = viewModel::esperaEnElEspejo,
            onToggleModifier = viewModel::toggleModifier,
            onPlayJ2Mold = viewModel::playJ2Mold,
            onJ2Pass = viewModel::j2Pass,
            onRespondFirewall = viewModel::respondFirewall,
            onResolveSafeguard = viewModel::resolveSafeguard,
            onDismissClash = viewModel::dismissClashBanner,
            onToggleLog = viewModel::toggleLogSheet,
        )
    } else {
        if (uiState.activeTab != AppTab.HOME) {
            BackHandler { viewModel.selectTab(AppTab.HOME) }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            if (useRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = CardSurface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { Icon(tabIcon(tab, selected), contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f).windowInsetsPadding(WindowInsets.safeDrawing)) {
                        TabContent(
                            uiState = uiState,
                            viewModel = viewModel,
                            musicState = musicState,
                            onOpenMusic = { showMusicDialog = true },
                        )
                    }
                }
            } else {
                Scaffold(
                    containerColor = ObsidianVoid,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        NavigationBar(
                            containerColor = CardSurface,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = uiState.activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { Icon(tabIcon(tab, selected), contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = NemeanGold,
                                        selectedTextColor = Porcelain,
                                        indicatorColor = CrimsonWash,
                                        unselectedIconColor = AshText,
                                        unselectedTextColor = AshText,
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        TabContent(
                            uiState = uiState,
                            viewModel = viewModel,
                            musicState = musicState,
                            onOpenMusic = { showMusicDialog = true },
                        )
                    }
                }
            }
        }
    }

    if (showMusicDialog && musicManager != null) {
        MusicControlDialog(
            musicState = musicState,
            onDismiss = { showMusicDialog = false },
            onTogglePlayPause = musicManager::togglePlayPause,
            onPrevious = musicManager::previousTrack,
            onNext = musicManager::nextTrack,
            onToggleMute = musicManager::toggleMute,
            onVolumeChange = musicManager::setVolume,
            onToggleShuffle = musicManager::toggleShuffle,
            onSelectTrack = musicManager::playTrack,
        )
    }
}

private object MutableMusicStateHolder {
    val empty = kotlinx.coroutines.flow.MutableStateFlow(MusicUiState())
}

@Composable
private fun TabContent(
    uiState: com.example.game.ui.MainUiState,
    viewModel: AltarViewModel,
    musicState: MusicUiState,
    onOpenMusic: () -> Unit,
) {
    Crossfade(targetState = uiState.activeTab, label = "tab_crossfade") { tab ->
        when (tab) {
            AppTab.HOME -> HomeScreen(
                config = uiState.config,
                musicState = musicState,
                onOpenMusic = onOpenMusic,
                onUpdateConfig = viewModel::updateConfig,
                onStartMatch = { viewModel.startNewMatch() },
            )
            AppTab.DECKS -> DecksScreen()
            AppTab.MATRIX -> MatrixScreen()
            AppTab.CODEX -> CodexScreen()
            AppTab.SIMULATOR -> SimulatorScreen(
                config = uiState.config,
                result = uiState.simResult,
                isRunning = uiState.simRunning,
                onRunSimulation = viewModel::runBalanceSimulation,
            )
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.HOME -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
    AppTab.DECKS -> if (selected) Icons.Filled.Style else Icons.Outlined.Style
    AppTab.MATRIX -> if (selected) Icons.Filled.GridOn else Icons.Outlined.GridOn
    AppTab.CODEX -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
    AppTab.SIMULATOR -> if (selected) Icons.Filled.Analytics else Icons.Outlined.Analytics
}
