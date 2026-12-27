package com.example.game.engine

import com.example.game.data.ResolutionMatrix
import com.example.game.model.Avatar
import com.example.game.model.GameState
import com.example.game.model.MaskSpecies
import com.example.game.model.MoldFamily
import com.example.game.model.MoldId
import com.example.game.model.SupportId
import com.example.game.model.TurnPhase
import kotlin.random.Random

/** Tactical AI players for J1 (El Altar) and J2 (El Mundo Externo), used by both live matches and the Monte Carlo simulator. */
object GameAI {

    fun playJ1Turn(state: GameState, random: Random = Random.Default): GameState {
        var s = state
        if (s.phase != TurnPhase.ALTAR_ACTION || s.winner != null) return s

        // 1. If Cara B available, flip immediately for Firewall advantage
        if (GameEngine.canFlipToCaraB(s)) {
            s = GameEngine.flipChasisToCaraB(s)
        } else if (!s.isCaraB && s.j1Hand.size >= 5 && s.j1Pyre.size == 2 && s.caraBLockTurns <= 0 &&
            s.activeMold?.moldId != MoldId.BEAR_TASTE_LIKE_BEER && s.activeMold?.moldId != MoldId.WOLF_TIE &&
            s.j1Hand.any { it.avatar == Avatar.DCX } && s.j1Hand.count { it.isSupport } >= 2 &&
            s.config.effectivePyreLimit - s.j1Pyre.size >= 4
        ) {
            // Strategic Apagar el Llanto only when safe
            val expendable = s.j1Hand.filter { it.isSupport && it.supportId != SupportId.PELUCHE_LEO }.take(2)
            if (expendable.size == 2) {
                s = GameEngine.apagarElLlanto(s, expendable.map { it.uid })
            }
        }

        // 2. Play Peluche Leo if safe & in Cara A
        val peluche = s.j1Hand.find { it.supportId == SupportId.PELUCHE_LEO }
        if (peluche != null && !s.isCaraB && GameEngine.canPlaySupport(s, peluche).first) {
            s = GameEngine.playSupport(s, peluche.uid, random)
        }

        // 3. Play Blood Cherry or FireIce or Grass Bass if helpful
        val atmosphere = s.j1Hand.find {
            it.supportId == SupportId.BLOOD_CHERRY || it.supportId == SupportId.GRASS_BASS || it.supportId == SupportId.FIRE_ICE
        }
        if (atmosphere != null && s.activeAtmosphere == null && GameEngine.canPlaySupport(s, atmosphere).first) {
            s = GameEngine.playSupport(s, atmosphere.uid, random)
        }

        // 4. Play Cow on Kittens
        val cow = s.j1Hand.find { it.supportId == SupportId.COW }
        if (cow != null && GameEngine.canPlaySupport(s, cow).first) {
            s = GameEngine.playSupport(s, cow.uid, random)
        }

        // 5. Play Falso Cazador against Mouse/Teddy/Hunter Jail
        val falso = s.j1Hand.find { it.supportId == SupportId.FALSO_CAZADOR }
        if (falso != null && GameEngine.canPlaySupport(s, falso).first) {
            s = GameEngine.playSupport(s, falso.uid, random)
        }

        // 6. Pick best legal mask (highest effective PWR against current mold, or lowest expendable if empty)
        val playableMasks = s.j1Hand.filter { GameEngine.canPlayMask(s, it).first }
        if (playableMasks.isNotEmpty()) {
            val activeMold = s.activeMold?.moldId
            val chosen = if (activeMold != null) {
                playableMasks.maxBy { card ->
                    val eff = ResolutionMatrix.computeEffectivePwr(
                        card.avatar ?: Avatar.IB,
                        card.species ?: MaskSpecies.DOGGY,
                        activeMold,
                        s.activeMoldModifier,
                        s.activeAtmosphere,
                        s.cowAttachedOnKittens,
                        s.tigerVariantActive,
                    )
                    val score = eff.maskPwr
                    // Avoid triggering X* anomalies on purpose
                    val penalty = if ((card.avatar == Avatar.DCX && card.species == MaskSpecies.KITSUNE && activeMold == MoldId.HUNTER_SHAKING_GLASS) ||
                        (card.avatar == Avatar.DCX && card.species == MaskSpecies.PANTHERA_LEO && activeMold == MoldId.NEMEAN_SKIN)
                    ) -20000 else 0
                    score + penalty
                }
            } else {
                // Save DCX if possible for higher steps; prefer Violet/Dolly/I.B.
                playableMasks.sortedBy { card ->
                    when (card.avatar) {
                        Avatar.IB -> 1
                        Avatar.VIOLET -> 2
                        Avatar.DOLLY -> 3
                        Avatar.DCX -> 4
                        null -> 5
                    }
                }.first()
            }
            return GameEngine.playMask(s, chosen.uid, random)
        }

        // 7. No legal mask: try Huida Física if locked & safe
        if (s.evolutionLockTurns > 0 && s.j1Hand.size >= 2 && s.j1Pyre.size + 1 < s.config.effectivePyreLimit) {
            val burn = s.j1Hand.first()
            s = GameEngine.huidaFisica(s, burn.uid, random)
            val retryMasks = s.j1Hand.filter { GameEngine.canPlayMask(s, it).first }
            if (retryMasks.isNotEmpty()) return GameEngine.playMask(s, retryMasks.first().uid, random)
        }

        // 8. Espera en el Espejo
        val discard = s.j1Hand.firstOrNull { !it.isMask || it.requiredStep(s.config.ladderMode.name == "V1_FLAT") < s.currentStep + 1 }
            ?: s.j1Hand.firstOrNull()
        return GameEngine.esperaEnElEspejo(s, discard?.uid, random)
    }

    fun playJ2Turn(state: GameState, random: Random = Random.Default): GameState {
        if (state.phase != TurnPhase.EXTERNAL_CLASH || state.winner != null) return state
        val mask = state.activeMask
        val molds = state.j2Hand.filter { it.isMold && it.moldId != null }
        if (molds.isEmpty()) return GameEngine.j2PassOrKeep(state, random)

        // Score every legal mold candidate
        val modInHand = state.j2Hand.firstOrNull { it.isModifier }
        val scored = molds.mapNotNull { card ->
            val m = card.moldId ?: return@mapNotNull null
            if (state.activeMold?.moldId == MoldId.WOLF_BEFORE_SIX && m == MoldId.HUNTER_COMUN) return@mapNotNull null
            if (state.activeMold?.moldId == MoldId.WOLF_TIE && m == MoldId.HUNTER_SHAKING_GLASS) return@mapNotNull null

            val score = if (mask == null || mask.avatar == null || mask.species == null) {
                when (m.family) {
                    MoldFamily.TEDDY -> 30
                    MoldFamily.MOUSE -> 25
                    MoldFamily.WOLF -> 20
                    else -> 5
                }
            } else {
                val av = mask.avatar
                val sp = mask.species
                when {
                    // Instant X* kills!
                    av == Avatar.DCX && sp == MaskSpecies.KITSUNE && m == MoldId.HUNTER_SHAKING_GLASS -> 120
                    av == Avatar.DCX && sp == MaskSpecies.PANTHERA_LEO && m == MoldId.NEMEAN_SKIN -> 120
                    // Don't feed LuckyCharm to I.B. Leo!
                    av == Avatar.IB && sp == MaskSpecies.PANTHERA_LEO && m == MoldId.NEMEAN_SKIN -> -100
                    av == Avatar.IB && sp == MaskSpecies.PANTHERA_LEO && m == MoldId.WOLF_BURN_THE_HEAVEN -> 105
                    // El Deshielo vs Violet/Dolly
                    m == MoldId.BEAR_TASTE_LIKE_BEAR && (av == Avatar.VIOLET || av == Avatar.DOLLY) -> 95
                    m == MoldId.BEAR_TASTE_LIKE_BEAR && av == Avatar.DCX -> 88
                    // Full punishment Hunter vs I.B.
                    m == MoldId.HUNTER_COMUN && av == Avatar.IB -> 92
                    // Captivity on non-Leo
                    m == MoldId.HUNTER_CAPTIVITY && sp != MaskSpecies.PANTHERA_LEO -> 86
                    // Locked Door on high step
                    m == MoldId.HUNTER_LOCKED_DOOR && state.currentStep >= 2 -> 80
                    // Savage/Bull against Dolly or step 4
                    m.family == MoldFamily.BULL && m.pwr > mask.basePwr -> if (state.currentStep >= 3) 82 else 65
                    // Generic win on step 4 is critical
                    m.pwr > mask.basePwr -> if (state.currentStep >= 4) 98 else 55 + (m.pwr - mask.basePwr) / 200
                    // Don't throw Mouse against Kittens!
                    m.family == MoldFamily.MOUSE && sp == MaskSpecies.KITTENS -> -50
                    else -> 5
                }
            }
            Triple(card, m, score)
        }

        val best = scored.maxByOrNull { it.third } ?: return GameEngine.j2PassOrKeep(state, random)

        // Pass if active mold already wins and best candidate isn't overwhelmingly better
        val currentMold = state.activeMold?.moldId
        if (currentMold != null && mask != null && best.third < 40) {
            return GameEngine.j2PassOrKeep(state, random)
        }
        // Save elites on low Step 1 unless it's a high-value play
        if (state.currentStep <= 1 && best.third < 25 && state.activeMold == null) {
            return GameEngine.j2PassOrKeep(state, random)
        }

        val attachMod = if (modInHand != null && (best.second.family == MoldFamily.BULL || best.second.family == MoldFamily.BEAR) &&
            best.third >= 50
        ) modInHand.uid else null

        return GameEngine.j2PlayMold(state, best.first.uid, attachMod, random)
    }

    fun answerFirewallForAI(state: GameState, random: Random = Random.Default): GameState {
        val prompt = state.pendingFirewall ?: return state
        // Protect I.B. if we're close to Pyre cap or have expendable support
        val spare = state.j1Hand.firstOrNull { it.isSupport && it.supportId != SupportId.PELUCHE_LEO }
            ?: if (state.j1Pyre.size <= state.config.effectivePyreLimit - 3) prompt.firewallCardsInHand.firstOrNull() else null
        return GameEngine.respondFirewallPrompt(state, spare?.uid, random)
    }

    fun answerSafeguardForAI(state: GameState, random: Random = Random.Default): GameState {
        val expendable = state.j1Hand.take(2)
        return GameEngine.resolveCollapseSafeguard(state, expendable.takeIf { it.size == 2 }?.map { it.uid }, random)
    }
}
