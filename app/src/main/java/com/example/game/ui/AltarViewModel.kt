package com.example.game.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.engine.BalanceSimulator
import com.example.game.engine.GameAI
import com.example.game.engine.GameEngine
import com.example.game.engine.SimulationResult
import com.example.game.model.AltarCard
import com.example.game.model.ExternalCard
import com.example.game.model.GameConfig
import com.example.game.model.GameState
import com.example.game.model.PlayMode
import com.example.game.model.TurnPhase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab(val label: String) {
    HOME("Altar"),
    DECKS("Mazos"),
    MATRIX("Matriz"),
    CODEX("Códice"),
    SIMULATOR("Balance"),
}

enum class MultiPickMode { APAGAR_LLANTO, RECONCILIACION, HUIDA_FISICA }

data class MainUiState(
    val activeTab: AppTab = AppTab.HOME,
    val inMatch: Boolean = false,
    val config: GameConfig = GameConfig(),
    val gameState: GameState = GameEngine.newMatch(),
    val aiThinking: Boolean = false,
    val selectedModifierUid: String? = null,
    val showClashBanner: Boolean = false,
    val showLogSheet: Boolean = false,
    val inspectedAltarCard: AltarCard? = null,
    val inspectedExternalCard: ExternalCard? = null,
    val multiPickMode: MultiPickMode? = null,
    val multiPickSelection: Set<String> = emptySet(),
    val simResult: SimulationResult? = null,
    val simRunning: Boolean = false,
)

class AltarViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab, inMatch = false) }
    }

    fun updateConfig(transform: (GameConfig) -> GameConfig) {
        _uiState.update { it.copy(config = transform(it.config)) }
    }

    fun startNewMatch(customConfig: GameConfig? = null) {
        val cfg = customConfig ?: _uiState.value.config
        val match = GameEngine.newMatch(cfg)
        _uiState.update {
            it.copy(
                config = cfg,
                gameState = match,
                inMatch = true,
                aiThinking = false,
                selectedModifierUid = null,
                showClashBanner = false,
                multiPickMode = null,
                multiPickSelection = emptySet(),
            )
        }
        maybeRunAiTurn()
    }

    fun exitMatch() {
        _uiState.update { it.copy(inMatch = false, showClashBanner = false, aiThinking = false) }
    }

    fun dismissClashBanner() {
        _uiState.update { it.copy(showClashBanner = false) }
    }

    fun toggleLogSheet(show: Boolean) {
        _uiState.update { it.copy(showLogSheet = show) }
    }

    fun inspectAltarCard(card: AltarCard?) {
        _uiState.update { it.copy(inspectedAltarCard = card, inspectedExternalCard = null) }
    }

    fun inspectExternalCard(card: ExternalCard?) {
        _uiState.update { it.copy(inspectedExternalCard = card, inspectedAltarCard = null) }
    }

    fun playJ1Card(card: AltarCard) {
        val cur = _uiState.value
        if (cur.aiThinking) return
        val gs = cur.gameState
        if (gs.phase != TurnPhase.ALTAR_ACTION) return
        val updated = if (card.isMask) {
            GameEngine.playMask(gs, card.uid)
        } else {
            GameEngine.playSupport(gs, card.uid)
        }
        if (updated != gs) {
            applyGameState(updated)
            maybeRunAiTurn()
        }
    }

    fun flipChasis() {
        val gs = _uiState.value.gameState
        val updated = GameEngine.flipChasisToCaraB(gs)
        if (updated != gs) applyGameState(updated)
    }

    fun openMultiPick(mode: MultiPickMode) {
        _uiState.update { it.copy(multiPickMode = mode, multiPickSelection = emptySet()) }
    }

    fun cancelMultiPick() {
        _uiState.update { it.copy(multiPickMode = null, multiPickSelection = emptySet()) }
    }

    fun toggleMultiPickCard(uid: String) {
        _uiState.update { st ->
            val max = if (st.multiPickMode == MultiPickMode.HUIDA_FISICA) 1 else 2
            val next = if (uid in st.multiPickSelection) {
                st.multiPickSelection - uid
            } else if (st.multiPickSelection.size < max) {
                st.multiPickSelection + uid
            } else {
                st.multiPickSelection
            }
            st.copy(multiPickSelection = next)
        }
    }

    fun confirmMultiPick() {
        val st = _uiState.value
        val mode = st.multiPickMode ?: return
        val picks = st.multiPickSelection.toList()
        val updated = when (mode) {
            MultiPickMode.APAGAR_LLANTO -> GameEngine.apagarElLlanto(st.gameState, picks)
            MultiPickMode.RECONCILIACION -> GameEngine.reconciliacion(st.gameState, picks)
            MultiPickMode.HUIDA_FISICA -> picks.firstOrNull()?.let { GameEngine.huidaFisica(st.gameState, it) } ?: st.gameState
        }
        _uiState.update { it.copy(multiPickMode = null, multiPickSelection = emptySet()) }
        applyGameState(updated)
    }

    fun skipAltarForReclusion() {
        val updated = GameEngine.releaseReclusionBySkippingAltar(_uiState.value.gameState)
        applyGameState(updated)
        maybeRunAiTurn()
    }

    fun esperaEnElEspejo(discardUid: String?) {
        val updated = GameEngine.esperaEnElEspejo(_uiState.value.gameState, discardUid)
        applyGameState(updated)
        maybeRunAiTurn()
    }

    fun toggleModifier(modUid: String) {
        _uiState.update {
            it.copy(selectedModifierUid = if (it.selectedModifierUid == modUid) null else modUid)
        }
    }

    fun playJ2Mold(card: ExternalCard) {
        val st = _uiState.value
        if (st.aiThinking || st.gameState.phase != TurnPhase.EXTERNAL_CLASH) return
        val updated = GameEngine.j2PlayMold(st.gameState, card.uid, st.selectedModifierUid)
        _uiState.update { it.copy(selectedModifierUid = null) }
        applyGameState(updated)
        maybeRunAiTurn()
    }

    fun j2Pass() {
        val st = _uiState.value
        if (st.aiThinking || st.gameState.phase != TurnPhase.EXTERNAL_CLASH) return
        val updated = GameEngine.j2PassOrKeep(st.gameState)
        applyGameState(updated)
        maybeRunAiTurn()
    }

    fun respondFirewall(sacrificeUid: String?) {
        val updated = GameEngine.respondFirewallPrompt(_uiState.value.gameState, sacrificeUid)
        applyGameState(updated)
        maybeRunAiTurn()
    }

    fun resolveSafeguard(cardUids: List<String>?) {
        val updated = GameEngine.resolveCollapseSafeguard(_uiState.value.gameState, cardUids)
        applyGameState(updated)
        maybeRunAiTurn()
    }

    private fun applyGameState(updated: GameState) {
        val clashChanged = updated.lastClash != null && updated.lastClash != _uiState.value.gameState.lastClash
        _uiState.update {
            it.copy(
                gameState = updated,
                showClashBanner = if (clashChanged) true else it.showClashBanner,
            )
        }
    }

    private fun maybeRunAiTurn() {
        val st = _uiState.value
        if (!st.inMatch || st.gameState.winner != null) return
        val playMode = st.config.playMode
        val shouldRunAi = when (st.gameState.phase) {
            TurnPhase.EXTERNAL_CLASH -> playMode == PlayMode.VS_AI_J1
            TurnPhase.ALTAR_ACTION -> playMode == PlayMode.VS_AI_J2
            TurnPhase.FIREWALL_PROMPT -> playMode == PlayMode.VS_AI_J2
            TurnPhase.RECLAMATION_CHOICE -> playMode == PlayMode.VS_AI_J2
            TurnPhase.GAME_OVER -> false
        }
        if (!shouldRunAi) return

        viewModelScope.launch {
            _uiState.update { it.copy(aiThinking = true) }
            delay(650)
            val current = _uiState.value.gameState
            if (!_uiState.value.inMatch || current.winner != null) {
                _uiState.update { it.copy(aiThinking = false) }
                return@launch
            }
            val next = when (current.phase) {
                TurnPhase.EXTERNAL_CLASH -> GameAI.playJ2Turn(current)
                TurnPhase.ALTAR_ACTION -> GameAI.playJ1Turn(current)
                TurnPhase.FIREWALL_PROMPT -> GameAI.answerFirewallForAI(current)
                TurnPhase.RECLAMATION_CHOICE -> GameAI.answerSafeguardForAI(current)
                TurnPhase.GAME_OVER -> current
            }
            val clashChanged = next.lastClash != null && next.lastClash != current.lastClash
            _uiState.update {
                it.copy(
                    gameState = next,
                    aiThinking = false,
                    showClashBanner = if (clashChanged) true else it.showClashBanner,
                )
            }
            // Chain if next phase is still AI's turn (e.g. VS_AI_J2 after J2 plays!)
            if (next.phase != TurnPhase.GAME_OVER && next.winner == null) {
                val stillAi = when (next.phase) {
                    TurnPhase.EXTERNAL_CLASH -> playMode == PlayMode.VS_AI_J1
                    TurnPhase.ALTAR_ACTION, TurnPhase.FIREWALL_PROMPT, TurnPhase.RECLAMATION_CHOICE -> playMode == PlayMode.VS_AI_J2
                    TurnPhase.GAME_OVER -> false
                }
                if (stillAi) maybeRunAiTurn()
            }
        }
    }

    fun runBalanceSimulation(games: Int = 500) {
        if (_uiState.value.simRunning) return
        val cfg = _uiState.value.config
        _uiState.update { it.copy(simRunning = true) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                BalanceSimulator.run(games = games, config = cfg, seed = System.currentTimeMillis())
            }
            _uiState.update { it.copy(simResult = result, simRunning = false) }
        }
    }
}
