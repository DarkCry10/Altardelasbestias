package com.example.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.audio.MusicUiState
import com.example.game.data.ResolutionMatrix
import com.example.game.engine.GameEngine
import com.example.game.model.AltarCard
import com.example.game.model.Avatar
import com.example.game.model.ExternalCard
import com.example.game.model.LadderMode
import com.example.game.model.MaskSpecies
import com.example.game.model.MoldId
import com.example.game.model.PlayMode
import com.example.game.model.TimeRegime
import com.example.game.model.TurnPhase
import com.example.game.ui.MainUiState
import com.example.game.ui.MultiPickMode
import com.example.game.ui.components.AltarHandCardView
import com.example.game.ui.components.ArchetypeSigil
import com.example.game.ui.components.CardInspectDialog
import com.example.game.ui.components.ChasisKitsuneBadge
import com.example.game.ui.components.ClashBannerOverlay
import com.example.game.ui.components.CombatLogSheet
import com.example.game.ui.components.ExternalMoldCardView
import com.example.game.ui.components.FirewallPromptDialog
import com.example.game.ui.components.ImageInspectDialog
import com.example.game.ui.components.MultiPickDialog
import com.example.game.ui.components.MusicIconButton
import com.example.game.ui.components.SmallCounterPill
import com.example.game.ui.components.VictoryOverlay
import com.example.game.ui.components.avatarAccent
import com.example.game.ui.components.maskCardDrawableRes
import com.example.game.ui.components.moldAccent
import com.example.game.ui.components.moldCardDrawableRes
import com.example.ui.theme.AltarGold
import com.example.ui.theme.AshText
import com.example.ui.theme.BloodCherry
import com.example.ui.theme.BronzeWash
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CrimsonWash
import com.example.ui.theme.DeepBlueWash
import com.example.ui.theme.EmberRose
import com.example.ui.theme.FireIceBlue
import com.example.ui.theme.GlacialCyan
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MonoFamily
import com.example.ui.theme.NemeanGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.Porcelain
import com.example.ui.theme.ReclusionAmber
import com.example.ui.theme.SanctuaryEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameBoardScreen(
    uiState: MainUiState,
    onExit: () -> Unit,
    onRematch: () -> Unit,
    onPlayJ1Card: (AltarCard) -> Unit,
    onInspectAltarCard: (AltarCard?) -> Unit,
    onInspectExternalCard: (ExternalCard?) -> Unit,
    onFlipChasis: () -> Unit,
    onOpenMultiPick: (MultiPickMode) -> Unit,
    onCancelMultiPick: () -> Unit,
    onToggleMultiPick: (String) -> Unit,
    onConfirmMultiPick: () -> Unit,
    onSkipReclusion: () -> Unit,
    onEsperaEnEspejo: (String?) -> Unit,
    onToggleModifier: (String) -> Unit,
    onPlayJ2Mold: (ExternalCard) -> Unit,
    onJ2Pass: () -> Unit,
    onRespondFirewall: (String?) -> Unit,
    onResolveSafeguard: (List<String>?) -> Unit,
    onDismissClash: () -> Unit,
    onToggleLog: (Boolean) -> Unit,
    musicState: MusicUiState = MusicUiState(),
    onOpenMusic: () -> Unit = {},
) {
    BackHandler { onExit() }

    val gs = uiState.gameState
    var inspectChasis by remember { mutableStateOf(false) }
    val flat = gs.config.ladderMode == LadderMode.V1_FLAT
    val humanControlsJ1 = gs.phase == TurnPhase.ALTAR_ACTION &&
        (gs.config.playMode == PlayMode.VS_AI_J1 || gs.config.playMode == PlayMode.PASS_AND_PLAY)
    val humanControlsJ2 = gs.phase == TurnPhase.EXTERNAL_CLASH &&
        (gs.config.playMode == PlayMode.VS_AI_J2 || gs.config.playMode == PlayMode.PASS_AND_PLAY)

    val regimeColor = when (gs.activeTimeRegime) {
        TimeRegime.FREEZE -> GlacialCyan
        TimeRegime.SLOW -> NemeanGold
        TimeRegime.BPM_130_155 -> EmberRose
        TimeRegime.NONE -> AshText
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (gs.isCaraB) Color(0xFF1F0A14) else Color(0xFF0D111E),
                        ObsidianVoid,
                        Color(0xFF120C17),
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
        ) {
            // Top Tabletop Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onExit, modifier = Modifier.testTag("exit_match_button")) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Salir al menú", tint = Porcelain)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "RONDA ${gs.round} / 12",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = MonoFamily,
                            color = NemeanGold,
                            letterSpacing = 1.sp,
                        ),
                    )
                    Text(
                        text = gs.activeTimeRegime.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall.copy(color = regimeColor),
                    )
                }
                Row {
                    MusicIconButton(musicState = musicState, onClick = onOpenMusic)
                    IconButton(onClick = onRematch, modifier = Modifier.testTag("restart_match_button")) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Reiniciar partida", tint = AshText)
                    }
                    IconButton(onClick = { onToggleLog(true) }, modifier = Modifier.testTag("open_log_button")) {
                        Icon(Icons.Outlined.Article, contentDescription = "Ver registro", tint = Porcelain)
                    }
                }
            }

            // Scrollable Tabletop Middle
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // J2 Status Strip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, EmberRose.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("MUNDO EXTERNO (J2)", style = MaterialTheme.typography.labelSmall.copy(color = EmberRose, fontWeight = FontWeight.Bold))
                            Text(
                                "Mazo ${gs.j2Deck.size} · Mano ${gs.j2Hand.size} · Desc. ${gs.j2Discard.size}",
                                style = MaterialTheme.typography.labelSmall.copy(color = Porcelain.copy(alpha = 0.8f)),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SmallCounterPill("Nem", "${gs.nemeanReturnsUsed}/2", NemeanGold)
                            SmallCounterPill("Jaula", "${gs.j1Jail.size}/3", EmberRose)
                        }
                    }
                }

                // Stepper + Chasis Kitsune Row
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            (1..4).forEach { step ->
                                val reached = gs.currentStep >= step
                                val active = gs.currentStep == step
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            when {
                                                active -> AltarGold.copy(alpha = 0.25f)
                                                reached -> FireIceBlue.copy(alpha = 0.20f)
                                                else -> CardSurfaceHigh
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            when {
                                                active -> NemeanGold
                                                reached -> FireIceBlue.copy(alpha = 0.7f)
                                                else -> HairlineBorder
                                            },
                                            RoundedCornerShape(8.dp),
                                        )
                                        .padding(vertical = 5.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "$step·${GameEngine.stepName(step, flat).take(6)}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (active) NemeanGold else if (reached) GlacialCyan else AshText,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 9.5.sp,
                                        ),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        ChasisKitsuneBadge(
                            isCaraB = gs.isCaraB,
                            burnResolved = gs.burnTheHeavenResolved,
                            forcedCollapses = gs.forcedCollapses,
                            canFlip = humanControlsJ1 && GameEngine.canFlipToCaraB(gs),
                            onClick = {
                                if (humanControlsJ1 && GameEngine.canFlipToCaraB(gs)) onFlipChasis()
                                else inspectChasis = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                // Active Arena: El Altar (J1) vs Zona Externa (J2)
                val activeEff = if (gs.activeMask?.avatar != null && gs.activeMask.species != null && gs.activeMold?.moldId != null) {
                    ResolutionMatrix.computeEffectivePwr(
                        gs.activeMask.avatar,
                        gs.activeMask.species,
                        gs.activeMold.moldId,
                        gs.activeMoldModifier,
                        gs.activeAtmosphere,
                        gs.cowAttachedOnKittens,
                        gs.tigerVariantActive,
                    )
                } else null

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ArenaSlot(
                        title = "EL ALTAR (J1)",
                        cardLabel = if (gs.activeMask?.isFaceDown == true) "Neblina (Boca abajo)" else gs.activeMask?.label,
                        pwr = if (gs.activeMask?.isFaceDown == true) null else (activeEff?.maskPwr ?: gs.activeMask?.basePwr),
                        accent = if (gs.activeMask != null) avatarAccent(gs.activeMask.avatar) else FireIceBlue,
                        avatar = if (gs.activeMask?.isFaceDown == true) null else gs.activeMask?.avatar,
                        species = if (gs.activeMask?.isFaceDown == true) null else gs.activeMask?.species,
                        moldId = null,
                        moldUid = null,
                        moldFamily = null,
                        subtitle = when {
                            gs.activeMask == null -> "Vacío · Baja Paso 1"
                            gs.cowAttachedOnKittens -> "Cow acoplado (+800)"
                            gs.tigerVariantActive -> "Variante Tigris"
                            else -> "Paso ${gs.currentStep}"
                        },
                        onClick = { gs.activeMask?.let { if (!it.isFaceDown) onInspectAltarCard(it) } },
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "VS",
                        style = MaterialTheme.typography.headlineMedium.copy(color = AshText.copy(alpha = 0.7f)),
                    )
                    ArenaSlot(
                        title = "EXTERNO (J2)",
                        cardLabel = gs.activeMold?.label,
                        pwr = activeEff?.moldPwr ?: gs.activeMold?.let { it.basePwr + (gs.activeMoldModifier?.pwrBonus ?: 0) },
                        accent = if (gs.activeMold != null) moldAccent(gs.activeMold.moldId?.family) else BloodCherry,
                        avatar = null,
                        species = null,
                        moldId = gs.activeMold?.moldId,
                        moldUid = gs.activeMold?.uid,
                        moldFamily = gs.activeMold?.moldId?.family,
                        subtitle = when {
                            gs.activeMold == null -> "Sin molde activo"
                            gs.activeMoldModifier != null -> "+${gs.activeMoldModifier.displayName}"
                            gs.activeMoldTurnsLeft > 0 -> "Queda ${gs.activeMoldTurnsLeft}t"
                            else -> "Permanente"
                        },
                        onClick = { gs.activeMold?.let(onInspectExternalCard) },
                        modifier = Modifier.weight(1f),
                    )
                }

                // Zones & Active Effects Chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SmallCounterPill("Pira", "${gs.j1Pyre.size}/${gs.config.effectivePyreLimit}", BloodCherry)
                    SmallCounterPill("Rein.", "${gs.ladderResetsFromP2Plus}/3", NemeanGold)
                    SmallCounterPill("Deshielo", "${gs.thawCounters}/2", GlacialCyan)
                    SmallCounterPill("Desc. J1", "${gs.j1Discard.size}", AshText)
                    SmallCounterPill("Mazo J1", "${gs.j1Deck.size}", FireIceBlue)
                    if (gs.activeAtmosphere != null) SmallCounterPill("Atm.", gs.activeAtmosphere.title, SanctuaryEmerald)
                    if (gs.equippedModule != null) SmallCounterPill("Mód.", gs.equippedModule.title.removePrefix("Módulo "), NemeanGold)
                    if (gs.pelucheLeoInPlay) SmallCounterPill("Amuleto", "Peluche Leo", AltarGold)
                    if (gs.hambreIntacta) SmallCounterPill("Estado", "Hambre intacta", EmberRose)
                    if (gs.evolutionLockTurns > 0) SmallCounterPill("Locked", "${gs.evolutionLockTurns}t", ReclusionAmber)
                    if (gs.hunterBlockTurns > 0) SmallCounterPill("Bloq.", "${gs.hunterBlockTurns}t", BloodCherry)
                    if (gs.reclusion != null) SmallCounterPill("Reclusión", "${gs.reclusion.card.shortLabel} (${gs.reclusion.turnsRemaining}t)", ReclusionAmber)
                    if (gs.tasteBeerLuckyTurns > 0) SmallCounterPill("Lucky", "${gs.tasteBeerLuckyTurns}t", AltarGold)
                    if (gs.j2PeekedCard != null) SmallCounterPill("Espiado", gs.j2PeekedCard.shortLabel, GlacialCyan)
                }

                // Status / Turn Banner
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (gs.phase == TurnPhase.ALTAR_ACTION) DeepBlueWash.copy(alpha = 0.7f) else CrimsonWash.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, if (gs.phase == TurnPhase.ALTAR_ACTION) FireIceBlue.copy(alpha = 0.5f) else EmberRose.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (uiState.aiThinking) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = NemeanGold)
                        }
                        Text(
                            text = if (uiState.aiThinking) "El oponente está calculando su movimiento..."
                            else gs.statusBanner ?: gs.phase.label,
                            style = MaterialTheme.typography.bodySmall.copy(color = Porcelain),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Bottom Hand & Action Dock
            Surface(
                color = CardSurface,
                tonalElevation = 10.dp,
                border = BorderStroke(1.dp, HairlineBorder),
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(top = 10.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    when {
                        humanControlsJ1 -> {
                            val unlockedViolet = GameEngine.isVioletUnlocked(gs)
                            val unlockedDolly = GameEngine.isDollyUnlocked(gs)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "MANO EL ALTAR (${gs.j1Hand.size})",
                                    style = MaterialTheme.typography.labelSmall.copy(color = GlacialCyan, fontWeight = FontWeight.Bold),
                                )
                                Text(
                                    "V:${if (unlockedViolet) "✓" else "✗"} D:${if (unlockedDolly) "✓" else "✗"} DCX:${if (gs.isCaraB) "✓" else "✗"}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily, color = NemeanGold),
                                )
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(gs.j1Hand, key = { it.uid }) { card ->
                                    val playable = if (card.isMask) GameEngine.canPlayMask(gs, card).first
                                    else GameEngine.canPlaySupport(gs, card).first
                                    val stepBadge = if (card.isMask) "P${card.requiredStep(flat)}" else "SOP"
                                    Box {
                                        AltarHandCardView(
                                            card = card,
                                            isPlayable = playable,
                                            stepBadge = stepBadge,
                                            onClick = {
                                                if (playable) onPlayJ1Card(card) else onInspectAltarCard(card)
                                            },
                                        )
                                        IconButton(
                                            onClick = { onInspectAltarCard(card) },
                                            modifier = Modifier.align(Alignment.TopEnd).size(48.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(ObsidianVoid.copy(alpha = 0.74f))
                                                    .padding(4.dp),
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Info,
                                                    contentDescription = "Detalles de ${card.label}",
                                                    tint = Porcelain,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                item {
                                    OutlinedButton(
                                        onClick = { onEsperaEnEspejo(gs.j1Hand.firstOrNull { !GameEngine.canPlayMask(gs, it).first }?.uid) },
                                        border = BorderStroke(1.dp, FireIceBlue.copy(alpha = 0.6f)),
                                        modifier = Modifier.height(48.dp).testTag("espera_espejo_button"),
                                    ) {
                                        Text("Espera en Espejo", fontSize = 12.sp, color = GlacialCyan)
                                    }
                                }
                                if (!gs.isCaraB && gs.j1Hand.size >= 2 && gs.caraBLockTurns <= 0) {
                                    item {
                                        OutlinedButton(
                                            onClick = { onOpenMultiPick(MultiPickMode.APAGAR_LLANTO) },
                                            border = BorderStroke(1.dp, BloodCherry.copy(alpha = 0.7f)),
                                            modifier = Modifier.height(48.dp),
                                        ) {
                                            Text("Apagar el Llanto (-2 Pira)", fontSize = 12.sp, color = EmberRose)
                                        }
                                    }
                                }
                                if (gs.isCaraB && gs.j1Hand.size >= 2) {
                                    item {
                                        OutlinedButton(
                                            onClick = { onOpenMultiPick(MultiPickMode.RECONCILIACION) },
                                            border = BorderStroke(1.dp, AltarGold.copy(alpha = 0.7f)),
                                            modifier = Modifier.height(48.dp),
                                        ) {
                                            Text("Reconciliación (→Cara A)", fontSize = 12.sp, color = NemeanGold)
                                        }
                                    }
                                }
                                if (gs.evolutionLockTurns > 0 && gs.j1Hand.isNotEmpty()) {
                                    item {
                                        OutlinedButton(
                                            onClick = { onOpenMultiPick(MultiPickMode.HUIDA_FISICA) },
                                            border = BorderStroke(1.dp, EmberRose),
                                            modifier = Modifier.height(48.dp),
                                        ) {
                                            Text("Huida Física (-1 Pira)", fontSize = 12.sp, color = EmberRose)
                                        }
                                    }
                                }
                                if (gs.reclusion != null) {
                                    item {
                                        OutlinedButton(
                                            onClick = onSkipReclusion,
                                            border = BorderStroke(1.dp, ReclusionAmber),
                                            modifier = Modifier.height(48.dp),
                                        ) {
                                            Text("Liberar Reclusión", fontSize = 12.sp, color = ReclusionAmber)
                                        }
                                    }
                                }
                            }
                        }

                        humanControlsJ2 -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "MANO MUNDO EXTERNO (${gs.j2Hand.size})",
                                    style = MaterialTheme.typography.labelSmall.copy(color = EmberRose, fontWeight = FontWeight.Bold),
                                )
                                Text(
                                    if (uiState.selectedModifierUid != null) "Modificador seleccionado ✓" else "Toca molde para jugar",
                                    style = MaterialTheme.typography.labelSmall.copy(color = NemeanGold),
                                )
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(gs.j2Hand, key = { it.uid }) { card ->
                                    val isModSel = uiState.selectedModifierUid == card.uid
                                    Box {
                                        ExternalMoldCardView(
                                            card = card,
                                            isSelected = isModSel,
                                            onClick = {
                                                if (card.isModifier) onToggleModifier(card.uid) else onPlayJ2Mold(card)
                                            },
                                        )
                                        IconButton(
                                            onClick = { onInspectExternalCard(card) },
                                            modifier = Modifier.align(Alignment.TopEnd).size(48.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(ObsidianVoid.copy(alpha = 0.74f))
                                                    .padding(4.dp),
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Info,
                                                    contentDescription = "Detalles de ${card.label}",
                                                    tint = Porcelain,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = onJ2Pass,
                                    colors = ButtonDefaults.buttonColors(containerColor = CardSurfaceHigh, contentColor = Porcelain),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("j2_pass_button"),
                                ) {
                                    Icon(Icons.Outlined.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (gs.activeMold != null) "Mantener molde y resolver choque" else "Pasar turno (J2)")
                                }
                            }
                        }

                        else -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 28.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = NemeanGold)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "Resolviendo turno de la IA...",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Porcelain.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Overlays & Dialogs
        ClashBannerOverlay(
            clash = gs.lastClash,
            visible = uiState.showClashBanner && gs.phase != TurnPhase.GAME_OVER && gs.phase != TurnPhase.FIREWALL_PROMPT,
            onDismiss = onDismissClash,
        )

        if (gs.phase == TurnPhase.FIREWALL_PROMPT && gs.pendingFirewall != null &&
            (gs.config.playMode != PlayMode.VS_AI_J2)
        ) {
            FirewallPromptDialog(
                prompt = gs.pendingFirewall,
                j1Hand = gs.j1Hand,
                onSacrifice = { onRespondFirewall(it) },
                onDecline = { onRespondFirewall(null) },
            )
        }

        if (gs.phase == TurnPhase.RECLAMATION_CHOICE && gs.config.playMode != PlayMode.VS_AI_J2) {
            MultiPickDialog(
                mode = MultiPickMode.RECONCILIACION,
                hand = gs.j1Hand,
                selected = uiState.multiPickSelection,
                onToggle = onToggleMultiPick,
                onConfirm = {
                    val picks = uiState.multiPickSelection.toList()
                    onResolveSafeguard(if (picks.size == 2) picks else null)
                },
                onCancel = { onResolveSafeguard(null) },
            )
        }

        uiState.multiPickMode?.let { mode ->
            MultiPickDialog(
                mode = mode,
                hand = gs.j1Hand,
                selected = uiState.multiPickSelection,
                onToggle = onToggleMultiPick,
                onConfirm = onConfirmMultiPick,
                onCancel = onCancelMultiPick,
            )
        }

        CardInspectDialog(
            altarCard = uiState.inspectedAltarCard,
            externalCard = uiState.inspectedExternalCard,
            onDismiss = { onInspectAltarCard(null) },
        )

        if (inspectChasis) {
            ImageInspectDialog(
                artRes = if (gs.isCaraB) R.drawable.chasis_cara_b else R.drawable.chasis_cara_a,
                title = if (gs.isCaraB) "Chasis Kitsune · Cara B" else "Chasis Kitsune · Cara A",
                subtitle = if (gs.isCaraB) "CH-B · Cortafuegos Ejecutivo" else "CH-A · LuckyCharm (Pin Escolar)",
                rule = if (gs.isCaraB) {
                    "Habilita en mesa las 4 máscaras DCX (9100–9900). Vulnerable a Anomalías X* (shaking GLASS y °Nemean Skin → Pira) y Deshielo de °Bear (colapsa al 2.º). Reconciliación voluntaria: 2 mano → Descarte (vuelve a Cara A)."
                } else {
                    "Activa desde Turno 1. Habilita Peluche Leo y Victoria B (Ucronía LuckyCharm con I.B. · Panthera leo sin Burn the heaven). Voltea a Cara B con: (a) 3+ en Pira, (b) Burn the heaven, o (c) Apagar el Llanto (2 mano → Pira)."
                },
                accent = if (gs.isCaraB) BloodCherry else FireIceBlue,
                onDismiss = { inspectChasis = false },
            )
        }

        if (uiState.showLogSheet) {
            CombatLogSheet(logs = gs.logs, onDismiss = { onToggleLog(false) })
        }

        gs.winner?.let { reason ->
            VictoryOverlay(
                reason = reason,
                round = gs.round,
                pyreCount = gs.j1Pyre.size,
                pyreLimit = gs.config.effectivePyreLimit,
                resets = gs.ladderResetsFromP2Plus,
                collapses = gs.forcedCollapses,
                onRematch = onRematch,
                onHome = onExit,
            )
        }
    }
}

@Composable
private fun ArenaSlot(
    title: String,
    cardLabel: String?,
    pwr: Int?,
    accent: Color,
    avatar: Avatar?,
    species: MaskSpecies?,
    moldId: MoldId?,
    moldUid: String?,
    moldFamily: com.example.game.model.MoldFamily?,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val artRes = when {
        avatar != null && species != null -> maskCardDrawableRes(avatar, species)
        moldId != null -> moldCardDrawableRes(moldId, moldUid)
        else -> null
    }
    Surface(
        modifier = modifier.height(214.dp),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(if (cardLabel != null) 1.8.dp else 1.dp, if (cardLabel != null) accent else HairlineBorder),
        onClick = onClick,
    ) {
        if (artRes != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = artRes),
                    contentDescription = cardLabel,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .align(Alignment.TopCenter)
                        .background(Brush.verticalGradient(listOf(ObsidianVoid.copy(alpha = 0.85f), Color.Transparent))),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.88f), ObsidianVoid.copy(alpha = 0.97f))
                            )
                        ),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                    maxLines = 1,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 7.dp),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = cardLabel ?: "",
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 11.5.sp, color = Porcelain),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    if (pwr != null) {
                        Text(
                            text = "$pwr PWR",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = MonoFamily,
                                color = NemeanGold,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(color = Porcelain.copy(alpha = 0.78f), fontSize = 9.5.sp),
                        maxLines = 1,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(accent.copy(alpha = if (cardLabel != null) 0.2f else 0.05f), CardSurface)))
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                    maxLines = 1,
                )
                if (cardLabel != null) {
                    ArchetypeSigil(
                        modifier = Modifier.size(58.dp),
                        species = species,
                        moldFamily = moldFamily,
                        tint = Porcelain,
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = cardLabel,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 11.5.sp, color = Porcelain),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            lineHeight = 14.sp,
                        )
                        if (pwr != null) {
                            Text(
                                text = "$pwr PWR",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = MonoFamily,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                        Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(color = AshText, fontSize = 9.5.sp), maxLines = 1)
                    }
                } else {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text("—", style = MaterialTheme.typography.displayMedium.copy(color = HairlineBorder))
                    }
                    Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(color = AshText), maxLines = 1)
                }
            }
        }
    }
}
