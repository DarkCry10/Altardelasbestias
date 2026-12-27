package com.example.game.engine

import com.example.game.data.CardCatalog
import com.example.game.data.ResolutionMatrix
import com.example.game.model.AltarCard
import com.example.game.model.Avatar
import com.example.game.model.ClashOutcome
import com.example.game.model.ClashReport
import com.example.game.model.ExternalCard
import com.example.game.model.GameConfig
import com.example.game.model.GameLogEntry
import com.example.game.model.GameState
import com.example.game.model.JailedMask
import com.example.game.model.LadderMode
import com.example.game.model.MaskSpecies
import com.example.game.model.ModifierId
import com.example.game.model.MoldFamily
import com.example.game.model.MoldId
import com.example.game.model.PendingFirewallPrompt
import com.example.game.model.ReclusionState
import com.example.game.model.Side
import com.example.game.model.SupportId
import com.example.game.model.TurnPhase
import com.example.game.model.WinnerReason
import kotlin.random.Random

object GameEngine {

    fun newMatch(config: GameConfig = GameConfig(), random: Random = Random.Default): GameState {
        val rawJ1 = CardCatalog.buildJ1Deck(config).toMutableList()
        val j1Hand = mutableListOf<AltarCard>()
        if (config.guaranteedDoggy) {
            val ibDoggyIdx = rawJ1.indexOfFirst { it.avatar == Avatar.IB && it.species == MaskSpecies.DOGGY }
            val fallbackIdx = if (ibDoggyIdx >= 0) ibDoggyIdx else rawJ1.indexOfFirst { it.species == MaskSpecies.DOGGY }
            if (fallbackIdx >= 0) {
                j1Hand.add(rawJ1.removeAt(fallbackIdx))
            }
        }
        rawJ1.shuffle(random)
        while (j1Hand.size < 5 && rawJ1.isNotEmpty()) {
            j1Hand.add(rawJ1.removeAt(0))
        }
        // Single pure-luck mulligan if no Doggy
        if (!config.guaranteedDoggy && j1Hand.none { it.species == MaskSpecies.DOGGY }) {
            rawJ1.addAll(j1Hand)
            j1Hand.clear()
            rawJ1.shuffle(random)
            repeat(5) { if (rawJ1.isNotEmpty()) j1Hand.add(rawJ1.removeAt(0)) }
        }

        val rawJ2 = CardCatalog.buildJ2Deck(config).toMutableList()
        rawJ2.shuffle(random)
        val j2Hand = mutableListOf<ExternalCard>()
        repeat(5) { if (rawJ2.isNotEmpty()) j2Hand.add(rawJ2.removeAt(0)) }
        // Optional automatic J2 mulligan if hand is only Little Mouse / Teddy / Modifiers
        if (j2Hand.all { it.isModifier || it.moldId?.family == MoldFamily.MOUSE || it.moldId?.family == MoldFamily.TEDDY }) {
            rawJ2.addAll(j2Hand)
            j2Hand.clear()
            rawJ2.shuffle(random)
            repeat(5) { if (rawJ2.isNotEmpty()) j2Hand.add(rawJ2.removeAt(0)) }
        }

        return GameState(
            config = config,
            j1Deck = rawJ1,
            j1Hand = j1Hand,
            j2Deck = rawJ2,
            j2Hand = j2Hand,
            logs = listOf(
                GameLogEntry(1, "INICIO", "${config.format.label} · ${config.ladderMode.label} · Pira máx. ${config.effectivePyreLimit}. Chasis Kitsune en Cara A."),
            ),
            statusBanner = "Turno 1 · J1 juega Paso 1 (Doggy) o un soporte.",
        )
    }

    fun isVioletUnlocked(state: GameState): Boolean =
        state.j1Pyre.isNotEmpty() || state.everTouchedTeddyOrHunter ||
            state.activeMold?.moldId?.family == MoldFamily.TEDDY ||
            state.activeMold?.moldId?.family == MoldFamily.HUNTER

    fun isDollyUnlocked(state: GameState): Boolean {
        val pyreReq = if (state.activeAtmosphere == SupportId.GRASS_BASS) 1 else 2
        val goldenCageBlocks = state.activeMold?.moldId == MoldId.TEDDY_GOLDEN_CAGE
        if (goldenCageBlocks) return false
        return state.j1Pyre.size >= pyreReq ||
            state.everTouchedBullOrKnife ||
            state.burnTheHeavenResolved ||
            state.activeAtmosphere == SupportId.BLOOD_CHERRY
    }

    fun canFlipToCaraB(state: GameState): Boolean {
        if (state.isCaraB) return false
        if (state.caraBLockTurns > 0) return false
        if (state.activeMold?.moldId == MoldId.BEAR_TASTE_LIKE_BEER) return false
        if (state.activeMold?.moldId == MoldId.WOLF_TIE) return false
        return state.j1Pyre.size >= 3 || state.burnTheHeavenResolved
    }

    fun canPlayMask(state: GameState, card: AltarCard): Pair<Boolean, String?> {
        if (!card.isMask) return false to "No es una máscara"
        if (state.phase != TurnPhase.ALTAR_ACTION) return false to "No es la Fase de Altar"
        if (state.hunterBlockTurns > 0) return false to "Bloqueado por °Hunter (${state.hunterBlockTurns}t)"
        if (state.evolutionLockTurns > 0 && state.currentStep >= 1) return false to "Evolución bloqueada (${state.evolutionLockTurns}t)"
        val flat = state.config.ladderMode == LadderMode.V1_FLAT
        val required = state.currentStep + 1
        val step = card.requiredStep(flat)
        if (step != required) return false to "Requiere Paso $required (${stepName(required, flat)})"
        if (state.cowBindTurns > 0 && card.species == MaskSpecies.KITTENS && !state.cowAttachedOnKittens) {
            return false to "Atadura Cow impide jugar Kittens"
        }
        if (state.bpmChainAvailable && card.avatar == Avatar.IB) {
            return false to "130–155 BPM prohíbe volver a I.B."
        }
        return when (card.avatar) {
            Avatar.IB -> true to null
            Avatar.VIOLET -> if (isVioletUnlocked(state)) true to null else false to "Requiere 1+ en Pira o contacto con °Teddy/°Hunter"
            Avatar.DOLLY -> if (isDollyUnlocked(state)) true to null else {
                if (state.activeMold?.moldId == MoldId.TEDDY_GOLDEN_CAGE) false to "Golden Cage bloquea a Dolly"
                else false to "Requiere ${if (state.activeAtmosphere == SupportId.GRASS_BASS) 1 else 2}+ en Pira, °Bull, The Knife, Burn o Blood Cherry"
            }
            Avatar.DCX -> if (state.isCaraB) true to null else false to "Requiere Chasis en Cara B (Cortafuegos)"
            null -> false to "Carta inválida"
        }
    }

    fun stepName(step: Int, flat: Boolean): String = when (step) {
        1 -> "Doggy"
        2 -> "Kittens"
        3 -> if (flat) "Kitsune" else "Panthera leo"
        4 -> if (flat) "Panthera leo" else "Sello Kitsune"
        else -> "—"
    }

    fun canPlaySupport(state: GameState, card: AltarCard): Pair<Boolean, String?> {
        if (!card.isSupport || card.supportId == null) return false to "No es un soporte"
        if (state.phase != TurnPhase.ALTAR_ACTION) return false to "No es la Fase de Altar"
        return when (card.supportId) {
            SupportId.FALSO_CAZADOR -> when {
                state.activeMold?.moldId == MoldId.TEDDY_GOLDEN_CAGE -> false to "Golden Cage impide jugar Falso Cazador"
                state.activeMold?.moldId?.family == MoldFamily.MOUSE ||
                    state.activeMold?.moldId?.family == MoldFamily.TEDDY ||
                    state.j1Jail.any { it.captorMold == MoldId.HUNTER_COMUN } -> true to null
                else -> false to "No hay °Mouse, °Teddy ni secuestro común que expulsar"
            }
            SupportId.MOD_SXW, SupportId.MOD_GLOOM_GRASS, SupportId.MOD_ADONIS ->
                if (state.isCaraB || (isDollyUnlocked(state) && state.j1Hand.size >= 2)) true to null
                else false to "Requiere Cara B (o 1 descarte en Dolly)"
            SupportId.PELUCHE_LEO ->
                if (!state.isCaraB && !state.pelucheLeoDestroyed) true to null
                else false to "Solo jugable en Cara A"
            SupportId.COW ->
                if (state.activeMask?.species == MaskSpecies.KITTENS) true to null
                else false to "Acoplable solo sobre Kittens activa"
            SupportId.PANTHERA_TIGRIS ->
                if (state.activeMask?.species == MaskSpecies.PANTHERA_LEO ||
                    state.currentStep + 1 == (if (state.config.ladderMode == LadderMode.V1_FLAT) 4 else 3)
                ) true to null
                else false to "Requiere Panthera leo en mesa o como siguiente paso"
            SupportId.FIRE_ICE, SupportId.BLOOD_CHERRY, SupportId.GRASS_BASS -> true to null
        }
    }

    fun playSupport(state: GameState, cardUid: String, random: Random = Random.Default): GameState {
        val card = state.j1Hand.find { it.uid == cardUid } ?: return state
        val (ok, _) = canPlaySupport(state, card)
        if (!ok || card.supportId == null) return state

        var s = state.copy(j1Hand = state.j1Hand.filterNot { it.uid == cardUid })
        when (card.supportId) {
            SupportId.FIRE_ICE -> {
                val peeked = if (s.j2Hand.isNotEmpty()) s.j2Hand.random(random) else null
                val note = if (peeked != null) " Espías en mano J2: ${peeked.shortLabel}." else ""
                s = s.copy(
                    activeAtmosphere = SupportId.FIRE_ICE,
                    j2PeekedCard = peeked,
                    j1Discard = s.j1Discard + card,
                    statusBanner = "Atmósfera FireIce activa.$note",
                ).addLog("SOPORTE", "FireIce activa (+500 Kitsune / +500 shaking GLASS).$note", Side.J1_ALTAR)
            }
            SupportId.BLOOD_CHERRY -> {
                s = s.copy(
                    activeAtmosphere = SupportId.BLOOD_CHERRY,
                    callWaitingTurns = 0,
                    j1Discard = s.j1Discard + card,
                    statusBanner = "Atmósfera Blood Cherry activa (+500 Leo/Dolly/Savage).",
                ).addLog("SOPORTE", "Blood Cherry apaga la Cold Law (anula Era Z y Call waiting).", Side.J1_ALTAR)
            }
            SupportId.GRASS_BASS -> {
                val foundIdx = s.j1Deck.indexOfFirst {
                    it.supportId == SupportId.MOD_SXW ||
                        it.supportId == SupportId.MOD_GLOOM_GRASS ||
                        it.supportId == SupportId.MOD_ADONIS ||
                        it.species == MaskSpecies.KITTENS
                }
                var deck = s.j1Deck.toMutableList()
                var hand = s.j1Hand
                val foundNote = if (foundIdx >= 0) {
                    val found = deck.removeAt(foundIdx)
                    hand = hand + found
                    deck.shuffle(random)
                    " Buscaste: ${found.shortLabel}."
                } else ""
                s = s.copy(
                    activeAtmosphere = SupportId.GRASS_BASS,
                    j1Deck = deck,
                    j1Hand = hand,
                    j1Discard = s.j1Discard + card,
                    statusBanner = "Grass Bass activa.$foundNote",
                ).addLog("SOPORTE", "Grass Bass reduce en 1 el requisito de Pira para Dolly.$foundNote", Side.J1_ALTAR)
            }
            SupportId.MOD_SXW, SupportId.MOD_GLOOM_GRASS, SupportId.MOD_ADONIS -> {
                var extraDiscard = emptyList<AltarCard>()
                if (!s.isCaraB) {
                    val victim = s.j1Hand.firstOrNull()
                    if (victim != null) {
                        extraDiscard = listOf(victim)
                        s = s.copy(j1Hand = s.j1Hand.drop(1))
                    }
                }
                val oldMod = s.equippedModule?.let { CardCatalog.createSupportCard(it) }
                s = s.copy(
                    equippedModule = card.supportId,
                    moduleGloomCounter = 0,
                    nextMaskFaceDown = if (card.supportId == SupportId.MOD_ADONIS) true else s.nextMaskFaceDown,
                    j1Discard = s.j1Discard + listOfNotNull(oldMod) + extraDiscard,
                    statusBanner = "${card.supportId.title} equipado.",
                ).addLog("MÓDULO", "Equipado ${card.supportId.title}.", Side.J1_ALTAR)
            }
            SupportId.PANTHERA_TIGRIS -> {
                s = s.copy(
                    tigerVariantActive = true,
                    tigerJustDeployed = true,
                    j1Discard = s.j1Discard + card,
                    statusBanner = "Panthera tigris desplegada (inmune a °Hunter Común y The Knife este turno).",
                ).addLog("VARIANTE", "Panthera tigris reemplaza a Panthera leo este despliegue.", Side.J1_ALTAR)
            }
            SupportId.FALSO_CAZADOR -> {
                val active = s.activeMold?.moldId
                if (active == MoldId.HUNTER_CAPTIVITY || active == MoldId.HUNTER_LOCKED_DOOR) {
                    val burned = s.j1Hand.firstOrNull()
                    val rest = if (burned != null) s.j1Hand.drop(1) else s.j1Hand
                    s = s.copy(
                        j1Hand = rest,
                        j1Pyre = s.j1Pyre + listOfNotNull(burned),
                        j1Discard = s.j1Discard + card,
                        evolutionLockTurns = maxOf(s.evolutionLockTurns, 1),
                        statusBanner = "Falso Cazador falló contra ${active.variantName}: +1 a Pira.",
                    ).addLog("CONTRAGOLPE", "Falso Cazador interceptado por ${active.variantName} (1t bloqueo, 1 a Pira).", Side.J2_EXTERNO)
                } else {
                    val released = s.j1Jail.filter { it.captorMold == MoldId.HUNTER_COMUN }
                    val keptJail = s.j1Jail.filterNot { it.captorMold == MoldId.HUNTER_COMUN }
                    val dropMold = active?.family == MoldFamily.MOUSE || active?.family == MoldFamily.TEDDY
                    s = s.copy(
                        j1Jail = keptJail,
                        j1Discard = s.j1Discard + released.map { it.card } + card,
                        activeMold = if (dropMold) null else s.activeMold,
                        activeMoldModifier = if (dropMold) null else s.activeMoldModifier,
                        j2Discard = if (dropMold && s.activeMold != null) s.j2Discard + s.activeMold!! else s.j2Discard,
                        statusBanner = "Falso Cazador despejó el campo y liberó ${released.size} máscara(s).",
                    ).addLog("CONTRAGOLPE", "Falso Cazador expulsó molde menor / liberó ${released.size} prisionera(s).", Side.J1_ALTAR)
                }
            }
            SupportId.PELUCHE_LEO -> {
                s = s.copy(
                    pelucheLeoInPlay = true,
                    statusBanner = "Peluche Leo activo en mesa (Cara A).",
                ).addLog("AMULETO", "Peluche Leo colocado en el Altar.", Side.J1_ALTAR)
            }
            SupportId.COW -> {
                s = s.copy(
                    cowAttachedOnKittens = true,
                    cowBindTurns = 0,
                    statusBanner = "Cow / «Gatita Mala» acoplado a Kittens (+800 vs °Bull/°Mouse).",
                ).addLog("SOPORTE", "Cow acoplado sobre Kittens (anula atadura Cow).", Side.J1_ALTAR)
            }
        }
        return checkImmediateVictory(s.copy(j1PlayedCardThisTurn = true))
    }

    fun flipChasisToCaraB(state: GameState): GameState {
        if (!canFlipToCaraB(state)) return state
        return state.copy(
            isCaraB = true,
            pelucheLeoInPlay = false,
            statusBanner = "Chasis Kitsune volteado a CARA B (Cortafuegos Ejecutivo).",
        ).addLog("CHASIS", "Cara A → Cara B: DCX Cortafuegos desbloqueado.", Side.J1_ALTAR)
    }

    fun apagarElLlanto(state: GameState, cardUids: List<String>): GameState {
        if (state.phase != TurnPhase.ALTAR_ACTION || state.isCaraB || state.caraBLockTurns > 0) return state
        if (state.activeMold?.moldId == MoldId.BEAR_TASTE_LIKE_BEER || state.activeMold?.moldId == MoldId.WOLF_TIE) return state
        if (cardUids.size != 2) return state
        val chosen = state.j1Hand.filter { it.uid in cardUids }
        if (chosen.size != 2) return state
        val s = state.copy(
            j1Hand = state.j1Hand.filterNot { it.uid in cardUids },
            j1Pyre = state.j1Pyre + chosen,
            isCaraB = true,
            pelucheLeoInPlay = false,
            statusBanner = "Apagar el Llanto: 2 cartas a Pira → CARA B activa.",
        ).addLog("CHASIS", "Apagar el Llanto: envía 2 cartas a Pira para activar Cara B.", Side.J1_ALTAR)
        return checkImmediateVictory(s)
    }

    fun reconciliacion(state: GameState, cardUids: List<String>): GameState {
        if (state.phase != TurnPhase.ALTAR_ACTION || !state.isCaraB || cardUids.size != 2) return state
        val chosen = state.j1Hand.filter { it.uid in cardUids }
        if (chosen.size != 2) return state
        return state.copy(
            j1Hand = state.j1Hand.filterNot { it.uid in cardUids },
            j1Discard = state.j1Discard + chosen,
            isCaraB = false,
            thawCounters = 0,
            statusBanner = "Reconciliación: vuelves a Cara A (sin sumar colapso).",
        ).addLog("CHASIS", "Reconciliación voluntaria: 2 cartas al Descarte → Cara A.", Side.J1_ALTAR)
    }

    fun huidaFisica(state: GameState, cardUid: String, random: Random = Random.Default): GameState {
        if (state.evolutionLockTurns <= 0 && state.lockedDoorHeldCard == null) return state
        val cost = state.j1Hand.find { it.uid == cardUid } ?: return state
        var s = state.copy(
            j1Hand = state.j1Hand.filterNot { it.uid == cardUid } + listOfNotNull(state.lockedDoorHeldCard),
            j1Pyre = state.j1Pyre + cost,
            lockedDoorHeldCard = null,
            evolutionLockTurns = 0,
        )
        if (s.j2Deck.isNotEmpty()) {
            val deck = s.j2Deck.toMutableList()
            val drawn = deck.removeAt(0)
            s = s.copy(j2Deck = deck, j2Hand = s.j2Hand + drawn)
        }
        return checkImmediateVictory(
            s.copy(statusBanner = "Huida Física: 1 carta a Pira, bloqueo roto (J2 roba 1).")
                .addLog("VÁLVULA", "Huida Física rompe Locked Door (1 a Pira; J2 roba 1).", Side.J1_ALTAR)
        )
    }

    fun releaseReclusionBySkippingAltar(state: GameState, random: Random = Random.Default): GameState {
        val rec = state.reclusion ?: return state
        if (state.phase != TurnPhase.ALTAR_ACTION) return state
        val deck = (state.j1Deck + rec.card).shuffled(random)
        return state.copy(
            reclusion = null,
            j1Deck = deck,
            phase = TurnPhase.EXTERNAL_CLASH,
            j2PlayedCardThisTurn = false,
            statusBanner = "Reclusión liberada (${rec.card.shortLabel} vuelve barajada). Turno de J2.",
        ).addLog("RECLUSIÓN", "J1 renuncia a su Fase de Altar para liberar ${rec.card.shortLabel}.", Side.J1_ALTAR)
    }

    fun playMask(state: GameState, cardUid: String, random: Random = Random.Default): GameState {
        val card = state.j1Hand.find { it.uid == cardUid } ?: return state
        val (ok, _) = canPlayMask(state, card)
        if (!ok) return state

        val previous = state.activeMask
        val oldCowDiscard = if (previous?.species == MaskSpecies.KITTENS && state.cowAttachedOnKittens) {
            listOf(CardCatalog.createSupportCard(SupportId.COW))
        } else emptyList()

        val played = if (state.nextMaskFaceDown) card.copy(isFaceDown = true) else card
        val nextStep = state.currentStep + 1
        val willNeedFinalSurvival = nextStep == 4

        var s = state.copy(
            j1Hand = state.j1Hand.filterNot { it.uid == cardUid },
            j1Discard = state.j1Discard + listOfNotNull(previous) + oldCowDiscard,
            cowAttachedOnKittens = if (previous?.species == MaskSpecies.KITTENS) false else state.cowAttachedOnKittens,
            activeMask = played,
            currentStep = nextStep,
            nextMaskFaceDown = false,
            chubbyCivilWarPending = if (card.avatar == Avatar.DOLLY) false else state.chubbyCivilWarPending,
            bpmChainAvailable = false,
            awaitingFinalSurvival = willNeedFinalSurvival,
            j1PlayedCardThisTurn = true,
            phase = TurnPhase.EXTERNAL_CLASH,
            j2PlayedCardThisTurn = false,
            statusBanner = "${played.shortLabel} entra al Paso $nextStep. Ventana de J2.",
        ).addLog(
            "ALTAR",
            if (played.isFaceDown) "Baja una máscara boca abajo (Efecto Neblina) al Paso $nextStep."
            else "Baja ${played.label} (${played.basePwr} PWR) al Paso $nextStep.",
            Side.J1_ALTAR,
        )

        // If J2 already had a persistent mold on field, immediately note it in the clash
        return s
    }

    fun esperaEnElEspejo(state: GameState, discardUid: String?, random: Random = Random.Default): GameState {
        if (state.phase != TurnPhase.ALTAR_ACTION) return state
        var s = state
        if (discardUid != null) {
            val victim = s.j1Hand.find { it.uid == discardUid }
            if (victim != null) {
                val deck = s.j1Deck.toMutableList()
                val newHand = s.j1Hand.filterNot { it.uid == discardUid }.toMutableList()
                if (deck.isNotEmpty()) newHand.add(deck.removeAt(0))
                s = s.copy(j1Hand = newHand, j1Deck = deck, j1Discard = s.j1Discard + victim)
                    .addLog("ESPERA", "Espera en el Espejo: descarta ${victim.shortLabel} y roba 1.", Side.J1_ALTAR)
            }
        } else {
            s = s.addLog("ESPERA", "J1 mantiene su posición y cede a Fase 3.", Side.J1_ALTAR)
        }

        // Chubby civil war check
        if (s.chubbyCivilWarPending && s.j1Hand.isNotEmpty()) {
            val burn = s.j1Hand.first()
            s = s.copy(
                j1Hand = s.j1Hand.drop(1),
                j1Pyre = s.j1Pyre + burn,
                chubbyCivilWarPending = false,
            ).addLog("GUERRA CIVIL", "Chubby, I'm Fuzzy: sin transmutar a Dolly, ${burn.shortLabel} va a Pira.", Side.J2_EXTERNO)
        }

        return checkImmediateVictory(
            s.copy(
                phase = TurnPhase.EXTERNAL_CLASH,
                j2PlayedCardThisTurn = false,
                statusBanner = "Ventana de Choque · J2 puede responder o mantener su molde.",
            )
        )
    }

    fun j2PassOrKeep(state: GameState, random: Random = Random.Default): GameState {
        if (state.phase != TurnPhase.EXTERNAL_CLASH) return state
        val active = state.activeMold
        var s = state
        if (active != null && s.activeMask != null) {
            // Reveal face-down mask
            s = s.copy(activeMask = s.activeMask?.copy(isFaceDown = false))
            s = resolveClash(s, active, s.activeMoldModifier, isNewMoldPlay = false, random = random)
        } else {
            s = s.copy(
                activeMask = s.activeMask?.copy(isFaceDown = false),
                statusBanner = "J2 pasa. Fase de Desgaste y cierre.",
            ).addLog("EXTERNO", "J2 pasa sin responder.", Side.J2_EXTERNO)
        }
        if (s.phase == TurnPhase.FIREWALL_PROMPT || s.phase == TurnPhase.RECLAMATION_CHOICE || s.phase == TurnPhase.GAME_OVER) {
            return s
        }
        return finishTurnAndAdvance(s, random)
    }

    fun j2PlayMold(
        state: GameState,
        moldUid: String,
        modifierUid: String? = null,
        random: Random = Random.Default,
    ): GameState {
        if (state.phase != TurnPhase.EXTERNAL_CLASH) return state
        val card = state.j2Hand.find { it.uid == moldUid } ?: return state
        val moldId = card.moldId ?: return state

        // Before Six prevents replacing with Hunter Común during its 1st turn
        if (state.activeMold?.moldId == MoldId.WOLF_BEFORE_SIX && moldId == MoldId.HUNTER_COMUN) {
            return state.copy(statusBanner = "Before Six bloquea sustituir por °Hunter Común.")
        }
        // Tie in the mirror blocks shaking GLASS
        if (state.activeMold?.moldId == MoldId.WOLF_TIE && moldId == MoldId.HUNTER_SHAKING_GLASS) {
            return state.copy(statusBanner = "Tie in the mirror bloquea shaking GLASS.")
        }

        val modCard = modifierUid?.let { uid -> state.j2Hand.find { it.uid == uid && it.isModifier } }
        val modId = modCard?.modifierId

        // Handle previous active mold cleanup
        var j2Hand = state.j2Hand.filterNot { it.uid == moldUid || it.uid == modifierUid }
        var j2Discard = state.j2Discard
        var j1Jail = state.j1Jail
        var heldCard = state.lockedDoorHeldCard
        var j1Discard = state.j1Discard
        var j1Hand = state.j1Hand

        val prev = state.activeMold
        if (prev != null && prev.moldId != null) {
            // If Young Wolf (Escaso) is replaced by a colossus (Bull/Bear/Nemean), it flees once!
            val isColossus = moldId.family == MoldFamily.BULL || moldId.family == MoldFamily.BEAR || moldId == MoldId.NEMEAN_SKIN
            if (isColossus && prev.moldId.family == MoldFamily.WOLF && prev.moldId != MoldId.WOLF_BURN_THE_HEAVEN && !prev.fleeUsed) {
                j2Hand = j2Hand + prev.copy(fleeUsed = true)
            } else if (prev.moldId != MoldId.HUNTER_CAPTIVITY) {
                j2Discard = j2Discard + prev
            }
        }

        // Nemean Skin friendly fire: expels own °Hunter & frees jailed masks!
        var newLogs = state.logs
        if (moldId == MoldId.NEMEAN_SKIN) {
            val freed = j1Jail.map { it.card }
            if (freed.isNotEmpty()) {
                j1Discard = j1Discard + freed
                j1Jail = emptyList()
                newLogs = newLogs + GameLogEntry(state.round, "SANTUARIO", "°Nemean Skin expulsa °Hunter y libera ${freed.size} máscara(s).", Side.J2_EXTERNO)
            }
            if (heldCard != null) {
                j1Hand = j1Hand + heldCard
                heldCard = null
                newLogs = newLogs + GameLogEntry(state.round, "SANTUARIO", "°Nemean Skin devuelve la carta retenida por Locked Door.", Side.J1_ALTAR)
            }
        }

        // Golden Cage replaced by Bull or Bear
        var evoLock = state.evolutionLockTurns
        var caraBLock = state.caraBLockTurns
        var callWait = state.callWaitingTurns
        if (moldId == MoldId.BEAR_TASTE_LIKE_BEER) caraBLock = maxOf(caraBLock, 2)
        if (moldId == MoldId.WOLF_TIE && !state.isCaraB) caraBLock = maxOf(caraBLock, 2)
        if (moldId == MoldId.WOLF_CALL_WAITING && state.activeAtmosphere != SupportId.BLOOD_CHERRY) callWait = 1

        val duration = when {
            moldId.baseDuration == 0 -> 0
            modId == ModifierId.SILVER_FOX -> moldId.baseDuration + 1
            else -> moldId.baseDuration
        }

        var s = state.copy(
            j2Hand = j2Hand,
            j2Discard = j2Discard,
            j1Hand = j1Hand,
            j1Discard = j1Discard,
            j1Jail = j1Jail,
            lockedDoorHeldCard = heldCard,
            activeMold = card,
            activeMoldModifier = modId,
            activeMoldTurnsLeft = duration,
            activeMoldSurvivedUnchallenged = false,
            bullOrMousePlayedEver = state.bullOrMousePlayedEver || moldId.family == MoldFamily.BULL || moldId.family == MoldFamily.MOUSE,
            everTouchedTeddyOrHunter = state.everTouchedTeddyOrHunter || moldId.family == MoldFamily.TEDDY || moldId.family == MoldFamily.HUNTER,
            everTouchedBullOrKnife = state.everTouchedBullOrKnife || moldId.family == MoldFamily.BULL || moldId == MoldId.TEDDY_THE_KNIFE,
            evolutionLockTurns = evoLock,
            caraBLockTurns = caraBLock,
            callWaitingTurns = callWait,
            activeMask = state.activeMask?.copy(isFaceDown = false),
            j2PlayedCardThisTurn = true,
            logs = newLogs,
        ).addLog(
            "EXTERNO",
            "J2 despliega ${card.label}${if (modId != null) " + ${modId.displayName}" else ""} (${moldId.pwr + (modId?.pwrBonus ?: 0)} PWR).",
            Side.J2_EXTERNO,
        )

        // If no active mask on Altar, no clash yet
        if (s.activeMask == null) {
            return finishTurnAndAdvance(s, random)
        }

        s = resolveClash(s, card, modId, isNewMoldPlay = true, random = random)
        if (s.phase == TurnPhase.FIREWALL_PROMPT || s.phase == TurnPhase.RECLAMATION_CHOICE || s.phase == TurnPhase.GAME_OVER) {
            return s
        }
        return finishTurnAndAdvance(s, random)
    }

    /** Respond to DCX Cortafuegos prompt (protect I.B. from °Hunter by sending 1 hand card to Pyre). */
    fun respondFirewallPrompt(state: GameState, sacrificeCardUid: String?, random: Random = Random.Default): GameState {
        val prompt = state.pendingFirewall ?: return state
        if (sacrificeCardUid != null) {
            val victim = state.j1Hand.find { it.uid == sacrificeCardUid }
            if (victim != null) {
                val s = state.copy(
                    j1Hand = state.j1Hand.filterNot { it.uid == sacrificeCardUid },
                    j1Pyre = state.j1Pyre + victim,
                    pendingFirewall = null,
                    phase = TurnPhase.EXTERNAL_CLASH,
                    lastClash = ClashReport(
                        maskCard = prompt.targetMask,
                        moldCard = prompt.attackingMold,
                        modifierCard = state.activeMoldModifier,
                        maskEffectivePwr = prompt.targetMask.basePwr,
                        moldEffectivePwr = prompt.attackingMold.basePwr,
                        badge = "CORTAFUEGOS",
                        headline = "DCX Cortafuegos anula el castigo",
                        detail = "${victim.shortLabel} va a la Pira (costo 1 carta). I.B. permanece intacto sin secuestro ni bloqueo.",
                        outcome = ClashOutcome.DRAW,
                    ),
                ).addLog("CORTAFUEGOS", "DCX en mano protege a I.B.: ${victim.shortLabel} va a Pira (empate neutro).", Side.J1_ALTAR)
                return checkImmediateVictory(s)?.let {
                    if (it.winner != null) it else finishTurnAndAdvance(it, random)
                } ?: finishTurnAndAdvance(s, random)
            }
        }
        // Declined — apply full Hunter punishment!
        val cleared = state.copy(pendingFirewall = null, phase = TurnPhase.EXTERNAL_CLASH)
        val punished = applyHunterPenaltyOnIB(cleared, prompt.attackingMold, random)
        return finishTurnAndAdvance(punished, random)
    }

    /** Handle Doble Colapso safeguard choice (pay 2 hand cards to Discard to stay on Cara A & chase LuckyCharm). */
    fun resolveCollapseSafeguard(state: GameState, cardUids: List<String>?, random: Random = Random.Default): GameState {
        if (state.phase != TurnPhase.RECLAMATION_CHOICE) return state
        if (cardUids != null && cardUids.size == 2 && !state.burnTheHeavenResolved && !state.luckySafeguardUsed) {
            val chosen = state.j1Hand.filter { it.uid in cardUids }
            if (chosen.size == 2) {
                val s = state.copy(
                    j1Hand = state.j1Hand.filterNot { it.uid in cardUids },
                    j1Discard = state.j1Discard + chosen,
                    isCaraB = false,
                    luckySafeguardUsed = true,
                    phase = TurnPhase.EXTERNAL_CLASH,
                    statusBanner = "Salvaguarda LuckyCharm pagada: sigues en Cara A.",
                ).addLog("SALVAGUARDA", "J1 paga 2 cartas al Descarte para sobrevivir al 2.º colapso.", Side.J1_ALTAR)
                return finishTurnAndAdvance(s, random)
            }
        }
        return state.copy(
            winner = WinnerReason.J2_DOUBLE_COLLAPSE,
            phase = TurnPhase.GAME_OVER,
            statusBanner = WinnerReason.J2_DOUBLE_COLLAPSE.title,
        ).addLog("FIN", WinnerReason.J2_DOUBLE_COLLAPSE.title, Side.J2_EXTERNO)
    }

    private fun resolveClash(
        initialState: GameState,
        moldCard: ExternalCard,
        modifier: ModifierId?,
        isNewMoldPlay: Boolean,
        random: Random,
    ): GameState {
        val mask = initialState.activeMask ?: return initialState
        val avatar = mask.avatar ?: return initialState
        val species = mask.species ?: return initialState
        val moldId = moldCard.moldId ?: return initialState

        var s = initialState
        val eff = ResolutionMatrix.computeEffectivePwr(
            avatar = avatar,
            species = species,
            mold = moldId,
            modifier = modifier,
            atmosphere = s.activeAtmosphere,
            cowAttached = s.cowAttachedOnKittens,
            tigerVariant = s.tigerVariantActive && species == MaskSpecies.PANTHERA_LEO,
        )

        // 0. Check Panthera tigris deploy immunity vs Hunter Común & The Knife
        if (s.tigerJustDeployed && (moldId == MoldId.HUNTER_COMUN || moldId == MoldId.TEDDY_THE_KNIFE)) {
            return s.copy(
                lastClash = ClashReport(
                    mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                    "TIGRIS", "Panthera tigris esquiva la interrupción",
                    "En su despliegue no puede ser interceptada por °Hunter Común ni The Knife.",
                    ClashOutcome.MASK_WINS,
                ),
                activeMold = null,
                activeMoldModifier = null,
                j2Discard = s.j2Discard + moldCard,
            ).addLog("TIGRIS", "Inmunidad de despliegue anula ${moldId.variantName}.", Side.J1_ALTAR)
        }

        // 1. Burn the heaven special catalysis (NEVER flees)
        if (moldId == MoldId.WOLF_BURN_THE_HEAVEN && !s.burnTheHeavenResolved) {
            var pyreAdds = mutableListOf<AltarCard>()
            var hand = s.j1Hand
            if (s.pelucheLeoInPlay) {
                pyreAdds.add(CardCatalog.createSupportCard(SupportId.PELUCHE_LEO))
            } else {
                val pHand = hand.find { it.supportId == SupportId.PELUCHE_LEO }
                if (pHand != null) {
                    hand = hand - pHand
                    pyreAdds.add(pHand)
                }
            }
            // Tutor 1 °Hunter from J2 deck
            val hunterIdx = s.j2Deck.indexOfFirst { it.moldId?.family == MoldFamily.HUNTER }
            var j2Deck = s.j2Deck.toMutableList()
            var j2Hand = s.j2Hand
            if (hunterIdx >= 0) {
                j2Hand = j2Hand + j2Deck.removeAt(hunterIdx)
                j2Deck.shuffle(random)
            }
            s = s.copy(
                burnTheHeavenResolved = true,
                pelucheLeoInPlay = false,
                pelucheLeoDestroyed = true,
                j1Hand = hand,
                j1Pyre = s.j1Pyre + pyreAdds,
                j2Deck = j2Deck,
                j2Hand = j2Hand,
            ).addLog("LA PIRA", "Burn the heaven clausura LuckyCharm y desbloquea Dolly/Cara B.", Side.J2_EXTERNO)

            if (avatar == Avatar.IB && species == MaskSpecies.PANTHERA_LEO) {
                return s.copy(
                    activeMask = null,
                    currentStep = 0,
                    awaitingFinalSurvival = false,
                    j1Pyre = s.j1Pyre + mask,
                    j2Discard = s.j2Discard + moldCard,
                    activeMold = null,
                    activeMoldModifier = null,
                    pendingResetOnNextTurn = true,
                    lastClash = ClashReport(
                        mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                        "SIN LUCKY", "Burn the heaven incinera a I.B. · Leo",
                        "I.B. · Panthera leo va a la Pira. Ruta LuckyCharm clausurada para siempre.",
                        ClashOutcome.MOLD_WINS,
                    ),
                )
            }
        }

        // 2. Escaso °Young Wolf flees vs DCX (max 1 time per copy)
        if (avatar == Avatar.DCX && moldId.family == MoldFamily.WOLF && moldId != MoldId.WOLF_BURN_THE_HEAVEN && !moldCard.fleeUsed) {
            return s.copy(
                activeMold = null,
                activeMoldModifier = null,
                callWaitingTurns = 0,
                caraBLockTurns = 0,
                j2Hand = s.j2Hand + moldCard.copy(fleeUsed = true),
                lastClash = ClashReport(
                    mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                    "HUYE", "${moldId.variantName} huye a la mano",
                    "Escala óptica: el lobo joven se retira sin gastarse (máx. 1 huida por copia).",
                    ClashOutcome.WOLF_FLEES,
                ),
            ).addLog("HUIDA", "${moldId.variantName} huye a mano ante ${mask.shortLabel}.", Side.J2_EXTERNO)
        }

        // 3. °Hunter vs I.B. — offer DCX Cortafuegos from hand!
        if (moldId.family == MoldFamily.HUNTER && avatar == Avatar.IB && isNewMoldPlay &&
            !(species == MaskSpecies.KITSUNE && moldId == MoldId.HUNTER_SHAKING_GLASS)
        ) {
            val dcxInHand = s.j1Hand.filter { it.avatar == Avatar.DCX }
            val protectedByBeer = moldId == MoldId.HUNTER_COMUN && s.activeMold?.moldId == MoldId.BEAR_TASTE_LIKE_BEER
            val protectedBySxw = moldId == MoldId.HUNTER_COMUN && s.equippedModule == SupportId.MOD_SXW
            if (dcxInHand.isNotEmpty() && !protectedByBeer && !protectedBySxw && !(moldId == MoldId.HUNTER_COMUN && s.pelucheLeoInPlay)) {
                return s.copy(
                    phase = TurnPhase.FIREWALL_PROMPT,
                    pendingFirewall = PendingFirewallPrompt(
                        attackingMold = moldCard,
                        targetMask = mask,
                        firewallCardsInHand = dcxInHand,
                        penaltyDescription = if (moldId == MoldId.HUNTER_COMUN) "Secuestro + 2 cartas a Pira + 2t bloqueo"
                        else moldId.ruleSummary,
                    ),
                    statusBanner = "Puedes activar DCX Cortafuegos desde mano (1 carta a Pira).",
                )
            }
        }

        // 4. Special Anomalies & Immunities
        // 4a. Rostro Visible (I.B. Kitsune vs shaking GLASS)
        if (avatar == Avatar.IB && species == MaskSpecies.KITSUNE && moldId == MoldId.HUNTER_SHAKING_GLASS) {
            return s.copy(
                activeMold = null,
                activeMoldModifier = null,
                j2Discard = s.j2Discard + moldCard,
                lastClash = ClashReport(
                    mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                    "ROSTRO VISIBLE", "Empate neutro · Espejo anulado",
                    "I.B. · Kitsune omite comparación de PWR. shaking GLASS va al Descarte.",
                    ClashOutcome.ROSTRO_VISIBLE,
                ),
            ).addLog("ROSTRO", "I.B. · Kitsune anula shaking GLASS.", Side.J1_ALTAR)
        }

        // 4b. Espejo Acústico X* (DCX Kitsune vs shaking GLASS)
        if (avatar == Avatar.DCX && species == MaskSpecies.KITSUNE && moldId == MoldId.HUNTER_SHAKING_GLASS) {
            return applyFirewallCollapseToPyre(
                s, mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                "ESPEJO ACÚSTICO X*",
                "DCX · Kitsune va directo a la Pira. Chasis vuelve a Cara A y reinicia Paso 1.",
                random,
            )
        }

        // 4c. Sostener el Peluche (I.B. Panthera leo vs °Nemean Skin)
        if (avatar == Avatar.IB && species == MaskSpecies.PANTHERA_LEO && moldId == MoldId.NEMEAN_SKIN) {
            val lucky = !s.isCaraB && !s.burnTheHeavenResolved
            s = returnNemeanToDeck(s, moldCard, random)
            return s.copy(
                winner = if (lucky) WinnerReason.J1_VICTORIA_B else s.winner,
                phase = if (lucky) TurnPhase.GAME_OVER else s.phase,
                lastClash = ClashReport(
                    mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                    "LUCKYCHARM", "Sostener el Peluche · Victoria B",
                    "I.B. · Panthera leo omite PWR, anula Reclusión y devuelve °Nemean Skin barajada.",
                    ClashOutcome.LUCKY_CHARM_WIN,
                ),
            ).addLog("LUCKYCHARM", "Ucronía activada frente a °Nemean Skin.", Side.J1_ALTAR)
        }

        // 4d. Paradoja Maestra X* (DCX Panthera leo vs °Nemean Skin)
        if (avatar == Avatar.DCX && species == MaskSpecies.PANTHERA_LEO && moldId == MoldId.NEMEAN_SKIN) {
            val afterReclusion = applyReclusion(s, random)
            val afterReturn = returnNemeanToDeck(afterReclusion, moldCard, random)
            return applyFirewallCollapseToPyre(
                afterReturn, mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                "PARADOJA MAESTRA X*",
                "Escenario +22: DCX · Leo rebota y va a Pira. Chasis colapsa a Cara A y reinicia Paso 1.",
                random,
            )
        }

        // 4e. Taste like beer vs I.B. Panthera leo (Lucky 2t)
        if (avatar == Avatar.IB && species == MaskSpecies.PANTHERA_LEO && moldId == MoldId.BEAR_TASTE_LIKE_BEER) {
            return s.copy(
                tasteBeerLuckyTurns = maxOf(s.tasteBeerLuckyTurns, 2),
                lastClash = ClashReport(
                    mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                    "LUCKY 2T", "Empate protector (Taste like beer)",
                    "Sostén a I.B. · Panthera leo 2 turnos bajo Cara A sin Burn the heaven para ganar Victoria B.",
                    ClashOutcome.TASTE_BEER_LUCKY_2T,
                ),
            ).addLog("LUCKY 2T", "Ventana de 2 turnos hacia Victoria B abierta.", Side.J1_ALTAR)
        }

        // 4f. El Deshielo (°Bear — Taste like bear)
        if (moldId == MoldId.BEAR_TASTE_LIKE_BEAR) {
            return when (avatar) {
                Avatar.IB -> {
                    val newStep = (s.currentStep - 1).coerceAtLeast(0)
                    s.copy(
                        activeMask = null,
                        currentStep = newStep,
                        awaitingFinalSurvival = false,
                        j1Discard = s.j1Discard + mask,
                        lastClash = ClashReport(
                            mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                            "INMUNE P*", "I.B. resiste El Deshielo",
                            "Retrocede 1 escalón al Descarte reciclable, sin ir a Pira ni reiniciar.",
                            ClashOutcome.DESHIELO_PROTECT,
                        ),
                    ).addLog("DESHIELO", "I.B. retrocede 1 escalón (sin Pira).", Side.J1_ALTAR)
                }
                Avatar.VIOLET -> {
                    val drawNote = if (s.violetDrawBlockedTurns <= 0) " Violet roba 1." else ""
                    s = drawVioletIfAllowed(s)
                    resetLadder(s, mask, toPyre = false).copy(
                        lastClash = ClashReport(
                            mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                            "DESHIELO A+R1", "El Deshielo anula a Violet",
                            "Auto-anulación y reinicio a Paso 1.$drawNote",
                            ClashOutcome.DESHIELO_NULLIFY,
                        ),
                    ).addLog("DESHIELO", "Violet anulada por Taste like bear.$drawNote", Side.J2_EXTERNO)
                }
                Avatar.DOLLY -> resetLadder(s, mask, toPyre = false).copy(
                    lastClash = ClashReport(
                        mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                        "DESHIELO A", "El Deshielo anula a Dolly",
                        "Auto-anulación y reinicio a Paso 1 (sin robo).",
                        ClashOutcome.DESHIELO_NULLIFY,
                    ),
                ).addLog("DESHIELO", "Dolly anulada por Taste like bear.", Side.J2_EXTERNO)
                Avatar.DCX -> {
                    if (eff.moldPwr > eff.maskPwr) {
                        // With [Daddy]/[Silver Fox] 9400 beats Doggy 9100 / Kittens 9300 cleanly
                        resetLadder(s, mask, toPyre = false).copy(
                            lastClash = ClashReport(
                                mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                                "PWR", "${moldCard.shortLabel} supera a ${mask.shortLabel}",
                                "${eff.moldPwr} > ${eff.maskPwr}. DCX va al Descarte reciclable.",
                                ClashOutcome.MOLD_WINS,
                            ),
                        ).addLog("CHOQUE", "Taste like bear (${eff.moldPwr}) vence a ${mask.shortLabel}.", Side.J2_EXTERNO)
                    } else {
                        // DCX wins PWR, Taste like bear stays and adds Thaw in Phase 4!
                        s.copy(
                            lastClash = ClashReport(
                                mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                                "OBSOLESCENCIA", "${mask.shortLabel} resiste (D+1/t)",
                                "${eff.maskPwr} > ${eff.moldPwr}, pero Taste like bear permanece sumando Deshielo al cierre.",
                                ClashOutcome.MASK_WINS,
                            ),
                        ).addLog("DESHIELO", "Taste like bear permanece por Obsolescencia Térmica.", Side.J2_EXTERNO)
                    }
                }
            }
        }

        // 4g. The Knife reactive trap
        if (moldId == MoldId.TEDDY_THE_KNIFE && s.bullOrMousePlayedEver) {
            if (avatar == Avatar.IB && s.pelucheLeoInPlay) {
                return s.copy(
                    pelucheLeoInPlay = false,
                    j1Pyre = s.j1Pyre + CardCatalog.createSupportCard(SupportId.PELUCHE_LEO),
                    j2Discard = s.j2Discard + moldCard,
                    activeMold = null,
                    activeMoldModifier = null,
                    lastClash = ClashReport(
                        mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                        "THE KNIFE", "Peluche Leo intercepta la hoja",
                        "Peluche Leo va a Pira (sin clausurar LuckyCharm). I.B. sigue en pie.",
                        ClashOutcome.DRAW,
                    ),
                ).addLog("THE KNIFE", "Destruye Peluche Leo (LuckyCharm sigue abierta).", Side.J2_EXTERNO)
            } else if (avatar == Avatar.IB || avatar == Avatar.VIOLET || avatar == Avatar.DOLLY) {
                return resetLadder(s, mask, toPyre = false).copy(
                    j2Discard = s.j2Discard + moldCard,
                    activeMold = null,
                    activeMoldModifier = null,
                    lastClash = ClashReport(
                        mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                        "THE KNIFE*", "Trampa reactiva detona",
                        "Con detonante previo (°Bull/°Mouse), ignora PWR y destruye ${mask.shortLabel} (al Descarte).",
                        ClashOutcome.MOLD_WINS,
                    ),
                ).addLog("THE KNIFE", "Trampa reactiva derriba ${mask.shortLabel}.", Side.J2_EXTERNO)
            }
        }

        // 4h. Paradoja Inversa (Dolly/DCX Leo breaks Captivity)
        if (moldId == MoldId.HUNTER_CAPTIVITY && species == MaskSpecies.PANTHERA_LEO &&
            (avatar == Avatar.DOLLY || avatar == Avatar.DCX)
        ) {
            val freed = s.j1Jail.map { it.card }
            return s.copy(
                activeMold = null,
                activeMoldModifier = null,
                j2Discard = s.j2Discard + moldCard,
                j1Jail = emptyList(),
                j1Discard = s.j1Discard + freed,
                hambreIntacta = true,
                extraFinalMoldRequired = true,
                lastClash = ClashReport(
                    mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                    "PARADOJA G*", "${mask.shortLabel} rompe Captivity",
                    "La fiera destruye La Jaula y libera ${freed.size} máscara(s). Queda «Hambre intacta».",
                    ClashOutcome.MASK_WINS,
                ),
            ).addLog("PARADOJA G*", "Captivity destruida. Estado: «Hambre intacta».", Side.J1_ALTAR)
        }

        // 4i. Locked Door reveals its effect even if it loses PWR
        if (moldId == MoldId.HUNTER_LOCKED_DOOR && isNewMoldPlay) {
            val retainTarget = s.j1Hand.takeIf { it.isNotEmpty() }?.random(random)
            s = s.copy(
                evolutionLockTurns = maxOf(s.evolutionLockTurns, 2),
                lockedDoorHeldCard = retainTarget ?: s.lockedDoorHeldCard,
                j1Hand = if (retainTarget != null) s.j1Hand - retainTarget else s.j1Hand,
            ).addLog(
                "LOCKED DOOR",
                "Bloquea evolución 2t" + (if (retainTarget != null) " y retiene ${retainTarget.shortLabel}." else "."),
                Side.J2_EXTERNO,
            )
        }

        // 4j. Capture °Little Mouse (free step + BPM)
        if (species == MaskSpecies.KITTENS && moldId.family == MoldFamily.MOUSE) {
            val isKitty = moldId == MoldId.MOUSE_KITTY
            val bpm = avatar == Avatar.DOLLY || avatar == Avatar.DCX
            val bonusStep = (s.currentStep + 1).coerceAtMost(4)
            return s.copy(
                activeMold = null,
                activeMoldModifier = null,
                j2Discard = s.j2Discard + moldCard,
                bpmChainAvailable = bpm,
                currentStep = bonusStep,
                awaitingFinalSurvival = bonusStep == 4,
                evolutionLockTurns = if (isKitty) 0 else s.evolutionLockTurns,
                caraBLockTurns = if (isKitty) 0 else s.caraBLockTurns,
                lastClash = ClashReport(
                    mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                    if (isKitty) "PROFANACIÓN" else if (bpm) "130–155 BPM" else "CAPTURA",
                    "${mask.shortLabel} captura a ${moldId.variantName}",
                    "Avanza gratis al Paso $bonusStep" +
                        (if (isKitty) " y profana efectos protectores." else if (bpm) " (cadena 130–155 BPM)." else "."),
                    ClashOutcome.MASK_WINS,
                ),
            ).addLog("CAPTURA", "${mask.shortLabel} captura a ${moldId.shortLabel} (avance Paso $bonusStep).", Side.J1_ALTAR)
        }

        // 5. Standard PWR comparison (with Blood Cherry disabling Era Z brake)
        val effectiveOutcome = when {
            moldId == MoldId.TEDDY_ERA_Z && s.activeAtmosphere == SupportId.BLOOD_CHERRY -> ClashOutcome.MASK_WINS
            eff.maskPwr > eff.moldPwr -> ClashOutcome.MASK_WINS
            eff.maskPwr < eff.moldPwr -> ClashOutcome.MOLD_WINS
            else -> ClashOutcome.DRAW
        }

        return when (effectiveOutcome) {
            ClashOutcome.MASK_WINS -> {
                var cowMsg = ""
                if (moldId == MoldId.BULL_TITULAR && species == MaskSpecies.KITTENS && !s.cowAttachedOnKittens) {
                    s = s.copy(cowBindTurns = 1)
                    cowMsg = " (atadura Cow 1t)"
                }
                if (moldId == MoldId.TEDDY_CHUBBY && avatar == Avatar.VIOLET) {
                    s = s.copy(chubbyCivilWarPending = true)
                    cowMsg += " · Guerra civil interna pendiente"
                }
                if (moldId == MoldId.NEMEAN_SKIN) {
                    s = returnNemeanToDeck(applyReclusion(s, random), moldCard, random)
                } else {
                    s = s.copy(
                        activeMold = null,
                        activeMoldModifier = null,
                        j2Discard = s.j2Discard + moldCard,
                        extraFinalMoldRequired = false,
                    )
                }
                s.copy(
                    lastClash = ClashReport(
                        mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                        "GANA J1", "${mask.shortLabel} supera a ${moldCard.shortLabel}",
                        "${eff.maskPwr} > ${eff.moldPwr} PWR$cowMsg.",
                        ClashOutcome.MASK_WINS,
                    ),
                ).addLog("CHOQUE", "${mask.shortLabel} (${eff.maskPwr}) vence a ${moldCard.shortLabel} (${eff.moldPwr})$cowMsg.", Side.J1_ALTAR)
            }
            ClashOutcome.DRAW -> s.copy(
                lastClash = ClashReport(
                    mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                    "EMPATE", "Choque empatado (${eff.maskPwr})",
                    "Ambas cartas permanecen en mesa sin ruptura.",
                    ClashOutcome.DRAW,
                ),
            ).addLog("EMPATE", "${mask.shortLabel} = ${moldCard.shortLabel} (${eff.maskPwr} PWR).", null)
            else -> {
                // Mold wins! Apply post-defeat rules
                if (moldId == MoldId.HUNTER_COMUN && avatar == Avatar.IB) {
                    applyHunterPenaltyOnIB(s, moldCard, random)
                } else if (moldId == MoldId.HUNTER_COMUN && avatar == Avatar.VIOLET) {
                    resetLadder(s, mask, toPyre = false, jailMask = JailedMask(mask, MoldId.HUNTER_COMUN)).copy(
                        lastClash = ClashReport(
                            mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                            "SECUESTRO", "°Hunter secuestra a ${mask.shortLabel}",
                            "Violet va a La Jaula (sin quemar 2 cartas).",
                            ClashOutcome.MOLD_WINS,
                        ),
                    ).addLog("JAULA", "Violet secuestrada por °Hunter Común.", Side.J2_EXTERNO)
                } else if (moldId == MoldId.HUNTER_CAPTIVITY) {
                    resetLadder(s, mask, toPyre = false, jailMask = JailedMask(mask, MoldId.HUNTER_CAPTIVITY)).copy(
                        lastClash = ClashReport(
                            mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                            "LA JAULA", "Captivity encierra a ${mask.shortLabel}",
                            "Prisionera en Jaula (contador 1, 2, 3…).",
                            ClashOutcome.MOLD_WINS,
                        ),
                    ).addLog("JAULA", "${mask.shortLabel} encerrada bajo Captivity.", Side.J2_EXTERNO)
                } else if (moldId == MoldId.NEMEAN_SKIN) {
                    var next = applyReclusion(s, random)
                    if (avatar == Avatar.VIOLET) next = drawVioletIfAllowed(next)
                    next = resetLadder(next, mask, toPyre = false)
                    next = returnNemeanToDeck(next, moldCard, random)
                    next.copy(
                        lastClash = ClashReport(
                            mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                            "RECLUSIÓN", "°Nemean Skin vence y recluye 1 carta",
                            "${eff.moldPwr} > ${eff.maskPwr}. Retorno Perpetuo barajado.",
                            ClashOutcome.MOLD_WINS,
                        ),
                    ).addLog("SANTUARIO", "°Nemean Skin vence a ${mask.shortLabel} y retorna al mazo.", Side.J2_EXTERNO)
                } else {
                    var next = s
                    var extra = ""
                    if (avatar == Avatar.VIOLET && moldId.family != MoldFamily.HUNTER) {
                        if (moldId == MoldId.BULL_SAVAGE) {
                            next = next.copy(violetDrawBlockedTurns = 1)
                            extra = " «Llamada rechazada» apaga robo de Violet."
                        } else if (next.violetDrawBlockedTurns <= 0) {
                            next = drawVioletIfAllowed(next)
                            extra = " Violet roba 1 carta."
                        }
                    }
                    if (moldId == MoldId.BULL_TITULAR && species == MaskSpecies.KITTENS && !next.cowAttachedOnKittens) {
                        next = next.copy(cowBindTurns = 1)
                        extra += " Atadura Cow activa."
                    }
                    resetLadder(next, mask, toPyre = false).copy(
                        lastClash = ClashReport(
                            mask, moldCard, modifier, eff.maskPwr, eff.moldPwr,
                            "GANA J2", "${moldCard.shortLabel} derrota a ${mask.shortLabel}",
                            "${eff.moldPwr} > ${eff.maskPwr} PWR.$extra",
                            ClashOutcome.MOLD_WINS,
                        ),
                    ).addLog("CHOQUE", "${moldCard.shortLabel} (${eff.moldPwr}) derrota a ${mask.shortLabel} (${eff.maskPwr}).$extra", Side.J2_EXTERNO)
                }
            }
        }
    }

    private fun applyHunterPenaltyOnIB(state: GameState, moldCard: ExternalCard, random: Random): GameState {
        val mask = state.activeMask ?: return state
        if (state.equippedModule == SupportId.MOD_SXW || state.activeMold?.moldId == MoldId.BEAR_TASTE_LIKE_BEER) {
            return state.addLog("PROTEGIDO", "Módulo SXW / Taste like beer anula el castigo de °Hunter.", Side.J1_ALTAR)
        }
        if (state.pelucheLeoInPlay) {
            return state.copy(
                pelucheLeoInPlay = false,
                j1Pyre = state.j1Pyre + CardCatalog.createSupportCard(SupportId.PELUCHE_LEO),
                lastClash = ClashReport(
                    mask, moldCard, state.activeMoldModifier, mask.basePwr, moldCard.basePwr,
                    "PELUCHE LEO", "Peluche Leo absorbe el Castigo",
                    "Peluche Leo va a Pira (sin clausurar LuckyCharm). I.B. se salva.",
                    ClashOutcome.DRAW,
                ),
            ).addLog("AMULETO", "Peluche Leo intercepta Castigo Completo de °Hunter.", Side.J1_ALTAR)
        }
        // Full punishment: jail mask, burn top 2 of J1 deck, block 2 turns, reset
        val deck = state.j1Deck.toMutableList()
        val burned = mutableListOf<AltarCard>()
        repeat(2) { if (deck.isNotEmpty()) burned.add(deck.removeAt(0)) }
        return resetLadder(
            state.copy(
                j1Deck = deck,
                j1Pyre = state.j1Pyre + burned,
                hunterBlockTurns = 2,
            ),
            mask,
            toPyre = false,
            jailMask = JailedMask(mask, MoldId.HUNTER_COMUN),
        ).copy(
            lastClash = ClashReport(
                mask, moldCard, state.activeMoldModifier, mask.basePwr, moldCard.basePwr,
                "CASTIGO", "Castigo Completo de °Hunter",
                "${mask.shortLabel} en Jaula, ${burned.size} carta(s) del mazo a Pira y bloqueo de 2 turnos.",
                ClashOutcome.MOLD_WINS,
            ),
        ).addLog("CASTIGO", "I.B. secuestrado; ${burned.size} cartas a Pira; bloqueo 2t.", Side.J2_EXTERNO)
    }

    private fun applyFirewallCollapseToPyre(
        state: GameState,
        mask: AltarCard,
        moldCard: ExternalCard,
        modifier: ModifierId?,
        maskPwr: Int,
        moldPwr: Int,
        badge: String,
        detail: String,
        random: Random,
    ): GameState {
        val collapses = state.forcedCollapses + 1
        var s = resetLadder(state, mask, toPyre = true).copy(
            isCaraB = false,
            thawCounters = 0,
            forcedCollapses = collapses,
            lastClash = ClashReport(
                mask, moldCard, modifier, maskPwr, moldPwr,
                badge, "${mask.shortLabel} colapsa (X*)", detail, ClashOutcome.AUTO_ANNIHILATE_MASK,
            ),
        ).addLog("COLAPSO X*", "$badge · Cara B → Cara A ($collapses/2).", Side.J2_EXTERNO)

        if (collapses >= 2) {
            if (!s.luckySafeguardUsed && !s.burnTheHeavenResolved && s.j1Hand.size >= 2) {
                s = s.copy(
                    phase = TurnPhase.RECLAMATION_CHOICE,
                    statusBanner = "¡2.º Colapso! Paga 2 cartas al Descarte para seguir en Cara A o pierde.",
                )
            } else {
                s = s.copy(
                    winner = WinnerReason.J2_DOUBLE_COLLAPSE,
                    phase = TurnPhase.GAME_OVER,
                )
            }
        }
        return s
    }

    private fun applyReclusion(state: GameState, random: Random): GameState {
        if (state.reclusion != null || state.j1Hand.isEmpty()) return state
        val target = state.j1Hand.random(random)
        return state.copy(
            j1Hand = state.j1Hand - target,
            reclusion = ReclusionState(target, 2),
        ).addLog("RECLUSIÓN", "°Nemean Skin recluye ${target.shortLabel} boca arriba por 2 turnos.", Side.J2_EXTERNO)
    }

    private fun returnNemeanToDeck(state: GameState, card: ExternalCard, random: Random): GameState {
        val totalRemaining = state.j2Deck.size + state.j2Hand.size
        return if (state.nemeanReturnsUsed < 2 && totalRemaining > 0) {
            val deck = (state.j2Deck + card).shuffled(random)
            state.copy(
                activeMold = null,
                activeMoldModifier = null,
                j2Deck = deck,
                nemeanReturnsUsed = state.nemeanReturnsUsed + 1,
            ).addLog("RETORNO", "°Nemean Skin vuelve barajada al mazo de J2 (${state.nemeanReturnsUsed + 1}/2).", Side.J2_EXTERNO)
        } else {
            state.copy(
                activeMold = null,
                activeMoldModifier = null,
                j2Discard = state.j2Discard + card,
            ).addLog("RETORNO", "°Nemean Skin alcanza tope anti-bucle y va al Descarte Finito.", Side.J2_EXTERNO)
        }
    }

    private fun resetLadder(
        state: GameState,
        fallenMask: AltarCard,
        toPyre: Boolean,
        jailMask: JailedMask? = null,
    ): GameState {
        val wasP2Plus = state.currentStep >= 2
        val cowDiscard = if (fallenMask.species == MaskSpecies.KITTENS && state.cowAttachedOnKittens) {
            listOf(CardCatalog.createSupportCard(SupportId.COW))
        } else emptyList()

        return state.copy(
            activeMask = null,
            currentStep = 0,
            awaitingFinalSurvival = false,
            cowAttachedOnKittens = false,
            tigerVariantActive = false,
            tigerJustDeployed = false,
            pendingResetOnNextTurn = true,
            ladderResetsFromP2Plus = state.ladderResetsFromP2Plus + if (wasP2Plus) 1 else 0,
            j1Pyre = if (toPyre) state.j1Pyre + fallenMask else state.j1Pyre,
            j1Jail = if (jailMask != null) state.j1Jail + jailMask else state.j1Jail,
            j1Discard = if (!toPyre && jailMask == null) state.j1Discard + fallenMask + cowDiscard else state.j1Discard + cowDiscard,
        )
    }

    private fun drawVioletIfAllowed(state: GameState): GameState {
        if (state.violetDrawBlockedTurns > 0 || state.j1Deck.isEmpty()) return state
        val deck = state.j1Deck.toMutableList()
        val card = deck.removeAt(0)
        return state.copy(j1Deck = deck, j1Hand = state.j1Hand + card)
    }

    private fun finishTurnAndAdvance(state: GameState, random: Random): GameState {
        var s = state.copy(tigerJustDeployed = false)

        // Check Victoria A (Final step survived!)
        if (s.awaitingFinalSurvival && s.activeMask != null && s.currentStep == 4 && !s.extraFinalMoldRequired) {
            return s.copy(
                winner = WinnerReason.J1_VICTORIA_A,
                phase = TurnPhase.GAME_OVER,
                statusBanner = WinnerReason.J1_VICTORIA_A.title,
            ).addLog("VICTORIA A", "Altar Completo: ${s.activeMask!!.label} sostuvo el cierre.", Side.J1_ALTAR)
        }

        // Check immediate victory conditions before Phase 4 wear
        s = checkImmediateVictory(s)
        if (s.winner != null) return s

        // If BPM chain available and J1 has next step, grant immediate extra Altar action!
        if (s.bpmChainAvailable && s.currentStep in 1..3) {
            return s.copy(
                phase = TurnPhase.ALTAR_ACTION,
                statusBanner = "¡130–155 BPM! Encadena inmediatamente el Paso ${s.currentStep + 1}.",
            )
        }

        // Phase 4: Wear & Clocks (unless frozen by Your Eromenos!)
        if (!s.isFrozen) {
            // Decrement temporary blocks
            val newEvoLock = (s.evolutionLockTurns - 1).coerceAtLeast(0)
            var newHeld = s.lockedDoorHeldCard
            var j1Hand = s.j1Hand
            if (s.evolutionLockTurns > 0 && newEvoLock == 0 && newHeld != null) {
                j1Hand = j1Hand + newHeld
                newHeld = null
            }

            val newHunterBlock = (s.hunterBlockTurns - 1).coerceAtLeast(0)
            val newCaraBLock = (s.caraBLockTurns - 1).coerceAtLeast(0)
            val newCowBind = (s.cowBindTurns - 1).coerceAtLeast(0)
            val newVioletBlock = (s.violetDrawBlockedTurns - 1).coerceAtLeast(0)

            // Call waiting timeout
            var j1Pyre = s.j1Pyre
            var newCallWait = s.callWaitingTurns
            if (newCallWait > 0) {
                newCallWait -= 1
                if (newCallWait == 0 && s.activeMold?.moldId == MoldId.WOLF_CALL_WAITING && s.activeAtmosphere != SupportId.BLOOD_CHERRY) {
                    val burned = j1Hand.take(2)
                    j1Hand = j1Hand.drop(2)
                    j1Pyre = j1Pyre + burned
                    s = s.addLog("CALL WAITING", "Expiró la espera: ${burned.size} carta(s) a la Pira.", Side.J2_EXTERNO)
                }
            }

            // Reclusión del Santuario countdown
            var newRec = s.reclusion
            var j1Deck = s.j1Deck
            if (newRec != null) {
                val left = newRec.turnsRemaining - 1
                if (left <= 0) {
                    j1Deck = (j1Deck + newRec.card).shuffled(random)
                    s = s.addLog("RECLUSIÓN", "${newRec.card.shortLabel} liberada y barajada en el mazo J1.", Side.J1_ALTAR)
                    newRec = null
                } else {
                    newRec = newRec.copy(turnsRemaining = left)
                }
            }

            // Jail counters (1, 2, 3...)
            var j1Discard = s.j1Discard
            val nextJail = mutableListOf<JailedMask>()
            for (jm in s.j1Jail) {
                val t = jm.turnsHeld + 1
                if (t >= 3) {
                    j1Discard = j1Discard + jm.card
                    s = s.addLog("JAULA", "${jm.card.shortLabel} se liberó automáticamente (3 turnos).", Side.J1_ALTAR)
                } else {
                    nextJail.add(jm.copy(turnsHeld = t))
                }
            }

            // Obsolescencia Térmica: Taste like bear +1 Deshielo vs DCX Cara B
            var thaw = s.thawCounters
            var isCaraB = s.isCaraB
            var forcedCollapses = s.forcedCollapses
            var activeMask = s.activeMask
            var currentStep = s.currentStep
            var resetFlag = s.pendingResetOnNextTurn
            if (s.activeMold?.moldId == MoldId.BEAR_TASTE_LIKE_BEAR && s.isCaraB && activeMask?.avatar == Avatar.DCX) {
                thaw += 1
                s = s.addLog("DESHIELO", "Obsolescencia Térmica: contador de Deshielo $thaw/2.", Side.J2_EXTERNO)
                if (thaw >= 2) {
                    thaw = 0
                    isCaraB = false
                    forcedCollapses += 1
                    j1Discard = j1Discard + activeMask
                    activeMask = null
                    currentStep = 0
                    resetFlag = true
                    s = s.addLog("COLAPSO", "Deshielo 2/2: Cara B colapsa a Cara A ($forcedCollapses/2).", Side.J2_EXTERNO)
                }
            }

            // Taste like beer LuckyCharm 2-turn countdown
            var beerLucky = s.tasteBeerLuckyTurns
            if (beerLucky > 0 && activeMask?.avatar == Avatar.IB && activeMask.species == MaskSpecies.PANTHERA_LEO && !isCaraB && !s.burnTheHeavenResolved) {
                beerLucky -= 1
                if (beerLucky == 0) {
                    return s.copy(
                        winner = WinnerReason.J1_VICTORIA_B,
                        phase = TurnPhase.GAME_OVER,
                        statusBanner = WinnerReason.J1_VICTORIA_B.title,
                    ).addLog("LUCKYCHARM", "2 turnos bajo Taste like beer completados: Victoria B.", Side.J1_ALTAR)
                }
            }

            // Active mold duration
            var activeMold = s.activeMold
            var activeMod = s.activeMoldModifier
            var turnsLeft = s.activeMoldTurnsLeft
            var j2Discard = s.j2Discard
            var j2Deck = s.j2Deck
            var j2Hand = s.j2Hand
            if (activeMold?.moldId == MoldId.NEMEAN_SKIN) {
                val retState = returnNemeanToDeck(
                    s.copy(j2Deck = j2Deck, j2Discard = j2Discard),
                    activeMold,
                    random,
                )
                activeMold = null
                activeMod = null
                j2Deck = retState.j2Deck
                j2Discard = retState.j2Discard
                s = s.copy(nemeanReturnsUsed = retState.nemeanReturnsUsed)
            } else if (turnsLeft > 0) {
                turnsLeft -= 1
                if (turnsLeft == 0 && activeMold != null) {
                    if (activeMold.moldId == MoldId.MOUSE_MIAU && !s.j2PlayedCardThisTurn && j2Deck.isNotEmpty()) {
                        val d = j2Deck.toMutableList()
                        j2Hand = j2Hand + d.removeAt(0)
                        j2Deck = d
                        s = s.addLog("CARNADA", "°Little Mouse sobrevivió: J2 roba 1 carta.", Side.J2_EXTERNO)
                    }
                    j2Discard = j2Discard + activeMold
                    activeMold = null
                    activeMod = null
                }
            }

            // Módulo Gloom Grass: every 2 turns recover 1 mask from Discard
            var gloomCounter = s.moduleGloomCounter
            if (s.equippedModule == SupportId.MOD_GLOOM_GRASS) {
                gloomCounter += 1
                if (gloomCounter >= 2) {
                    gloomCounter = 0
                    val maskBack = j1Discard.lastOrNull { it.isMask }
                    if (maskBack != null) {
                        j1Discard = j1Discard - maskBack
                        j1Hand = j1Hand + maskBack
                        s = s.addLog("GLOOM GRASS", "Recupera ${maskBack.shortLabel} del Descarte a la mano.", Side.J1_ALTAR)
                    }
                }
            }

            s = s.copy(
                evolutionLockTurns = newEvoLock,
                lockedDoorHeldCard = newHeld,
                hunterBlockTurns = newHunterBlock,
                caraBLockTurns = newCaraBLock,
                cowBindTurns = newCowBind,
                violetDrawBlockedTurns = newVioletBlock,
                callWaitingTurns = newCallWait,
                reclusion = newRec,
                j1Deck = j1Deck,
                j1Hand = j1Hand,
                j1Discard = j1Discard,
                j1Pyre = j1Pyre,
                j1Jail = nextJail,
                thawCounters = thaw,
                isCaraB = isCaraB,
                forcedCollapses = forcedCollapses,
                activeMask = activeMask,
                currentStep = currentStep,
                pendingResetOnNextTurn = resetFlag,
                tasteBeerLuckyTurns = beerLucky,
                activeMold = activeMold,
                activeMoldModifier = activeMod,
                activeMoldTurnsLeft = turnsLeft,
                j2Deck = j2Deck,
                j2Hand = j2Hand,
                j2Discard = j2Discard,
                moduleGloomCounter = gloomCounter,
            )

            if (forcedCollapses >= 2) {
                return if (!s.luckySafeguardUsed && !s.burnTheHeavenResolved && s.j1Hand.size >= 2) {
                    s.copy(phase = TurnPhase.RECLAMATION_CHOICE)
                } else {
                    s.copy(winner = WinnerReason.J2_DOUBLE_COLLAPSE, phase = TurnPhase.GAME_OVER)
                }
            }
        }

        // Check victory again after wear
        s = checkImmediateVictory(s)
        if (s.winner != null) return s

        // Check Round 12 limit
        if (s.round >= 12) {
            val j1Wins = s.currentStep >= 2 &&
                s.j1Pyre.size <= (if (s.config.effectivePyreLimit >= 10) 5 else 4) &&
                s.ladderResetsFromP2Plus <= 1
            val reason = if (j1Wins) WinnerReason.J1_ROUND_12 else WinnerReason.J2_ROUND_12
            return s.copy(
                winner = reason,
                phase = TurnPhase.GAME_OVER,
                statusBanner = reason.title,
            ).addLog("RONDA 12", reason.title, reason.winner)
        }

        // Start Next Round: Phase 1 (Recovery & Draw)
        return startNextRound(s, random)
    }

    private fun startNextRound(state: GameState, random: Random): GameState {
        var j1Deck = state.j1Deck.toMutableList()
        var j1Discard = state.j1Discard
        var j1Hand = state.j1Hand.toMutableList()
        var logs = state.logs

        if (state.pendingResetOnNextTurn && j1Discard.isNotEmpty()) {
            j1Deck.addAll(j1Discard)
            j1Deck.shuffle(random)
            j1Discard = emptyList()
            logs = logs + GameLogEntry(state.round + 1, "RECICLAJE", "La Pila de Descarte de J1 vuelve barajada al mazo.", Side.J1_ALTAR)
        }

        val drawJ1Count = if (j1Hand.size >= 4) 1 else (5 - j1Hand.size)
        repeat(drawJ1Count) { if (j1Deck.isNotEmpty()) j1Hand.add(j1Deck.removeAt(0)) }

        val j2Deck = state.j2Deck.toMutableList()
        val j2Hand = state.j2Hand.toMutableList()
        val drawJ2Count = if (j2Hand.size >= 4) 1 else (5 - j2Hand.size)
        repeat(drawJ2Count) { if (j2Deck.isNotEmpty()) j2Hand.add(j2Deck.removeAt(0)) }

        val next = state.copy(
            round = state.round + 1,
            phase = TurnPhase.ALTAR_ACTION,
            pendingResetOnNextTurn = false,
            j1Deck = j1Deck,
            j1Discard = j1Discard,
            j1Hand = j1Hand,
            j2Deck = j2Deck,
            j2Hand = j2Hand,
            j1PlayedCardThisTurn = false,
            j2PlayedCardThisTurn = false,
            logs = logs,
            statusBanner = "Ronda ${state.round + 1} · Fase de El Altar.",
        )
        return checkImmediateVictory(next)
    }

    private fun checkImmediateVictory(state: GameState): GameState {
        if (state.winner != null) return state
        return when {
            state.j1Pyre.size >= state.config.effectivePyreLimit -> state.copy(
                winner = WinnerReason.J2_COLD_LAW,
                phase = TurnPhase.GAME_OVER,
                statusBanner = WinnerReason.J2_COLD_LAW.title,
            )
            state.ladderResetsFromP2Plus >= 3 -> state.copy(
                winner = WinnerReason.J2_THREE_RESETS,
                phase = TurnPhase.GAME_OVER,
                statusBanner = WinnerReason.J2_THREE_RESETS.title,
            )
            state.j1Jail.size >= 3 -> state.copy(
                winner = WinnerReason.J2_TRIPLE_CAPTURE,
                phase = TurnPhase.GAME_OVER,
                statusBanner = WinnerReason.J2_TRIPLE_CAPTURE.title,
            )
            state.currentStep == 0 &&
                (state.j1Hand + state.j1Deck + state.j1Discard + listOfNotNull(state.reclusion?.card))
                    .none { it.species == MaskSpecies.DOGGY } -> state.copy(
                winner = WinnerReason.J2_NO_DOGGY,
                phase = TurnPhase.GAME_OVER,
                statusBanner = WinnerReason.J2_NO_DOGGY.title,
            )
            state.j2Deck.isEmpty() && state.j2Hand.none { it.isMold } && state.activeMold == null -> state.copy(
                winner = WinnerReason.J1_VICTORIA_C,
                phase = TurnPhase.GAME_OVER,
                statusBanner = WinnerReason.J1_VICTORIA_C.title,
            )
            else -> state
        }
    }

    private fun GameState.addLog(tag: String, message: String, accent: Side?): GameState {
        val updated = (logs + GameLogEntry(round, tag, message, accent)).takeLast(45)
        return copy(logs = updated)
    }
}
