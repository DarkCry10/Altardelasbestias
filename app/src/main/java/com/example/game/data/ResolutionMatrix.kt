package com.example.game.data

import com.example.game.model.Avatar
import com.example.game.model.ClashOutcome
import com.example.game.model.MaskSpecies
import com.example.game.model.ModifierId
import com.example.game.model.MoldFamily
import com.example.game.model.MoldId
import com.example.game.model.SupportId

enum class CellTone { WIN_J1, WIN_J2, DRAW, ANOMALY, SPECIAL }

data class MatrixCell(
    val code: String,
    val tone: CellTone,
    val explanation: String,
)

data class EffectivePwr(
    val maskPwr: Int,
    val moldPwr: Int,
    val maskBonusNotes: List<String>,
    val moldBonusNotes: List<String>,
)

object ResolutionMatrix {

    fun computeEffectivePwr(
        avatar: Avatar,
        species: MaskSpecies,
        mold: MoldId,
        modifier: ModifierId?,
        atmosphere: SupportId?,
        cowAttached: Boolean,
        tigerVariant: Boolean,
    ): EffectivePwr {
        var maskPwr = CardCatalog.pwrFor(avatar, species)
        var moldPwr = mold.pwr
        val maskNotes = mutableListOf<String>()
        val moldNotes = mutableListOf<String>()

        if (atmosphere == SupportId.FIRE_ICE) {
            if (species == MaskSpecies.KITSUNE) {
                maskPwr += 500
                maskNotes += "+500 FireIce"
            }
            if (mold == MoldId.HUNTER_SHAKING_GLASS) {
                moldPwr += 500
                moldNotes += "+500 FireIce"
            }
        }
        if (atmosphere == SupportId.BLOOD_CHERRY) {
            if (species == MaskSpecies.PANTHERA_LEO || avatar == Avatar.DOLLY) {
                maskPwr += 500
                maskNotes += "+500 Blood Cherry"
            }
            if (mold == MoldId.BULL_SAVAGE) {
                moldPwr += 500
                moldNotes += "+500 Blood Cherry"
            }
        }
        if (cowAttached && species == MaskSpecies.KITTENS &&
            (mold.family == MoldFamily.BULL || mold.family == MoldFamily.MOUSE)
        ) {
            maskPwr += 800
            maskNotes += "+800 Cow"
        }
        if (tigerVariant && species == MaskSpecies.PANTHERA_LEO &&
            (mold.family == MoldFamily.BULL || mold == MoldId.NEMEAN_SKIN)
        ) {
            maskPwr -= 500
            maskNotes += "−500 Tigris"
        }
        if (modifier != null) {
            moldPwr += modifier.pwrBonus
            moldNotes += "+${modifier.pwrBonus} ${modifier.displayName}"
        }
        return EffectivePwr(maskPwr, moldPwr, maskNotes, moldNotes)
    }

    /** Exact static Matrix cell for Table A & Table B (base v3.0 values). */
    fun matrixCell(avatar: Avatar, species: MaskSpecies, mold: MoldId): MatrixCell {
        val baseMask = CardCatalog.pwrFor(avatar, species)
        val baseMold = mold.pwr

        // Special canon overrides first
        if (avatar == Avatar.IB && species == MaskSpecies.KITSUNE && mold == MoldId.HUNTER_SHAKING_GLASS) {
            return MatrixCell("E*", CellTone.DRAW, "Rostro Visible: omite PWR y anula Espejo Acústico (empate neutro; GLASS va a Descarte).")
        }
        if (avatar == Avatar.IB && species == MaskSpecies.PANTHERA_LEO && mold == MoldId.NEMEAN_SKIN) {
            return MatrixCell("S", CellTone.SPECIAL, "Sostener el Peluche: omite PWR, anula Reclusión y dispara Victoria B (LuckyCharm) con Cara A y sin Burn the heaven.")
        }
        if (avatar == Avatar.IB && species == MaskSpecies.PANTHERA_LEO && mold == MoldId.BEAR_TASTE_LIKE_BEER) {
            return MatrixCell("L2t", CellTone.SPECIAL, "Empate protector (Lucky 2t): si J1 sostiene I.B. · Leo esos 2 turnos bajo Cara A sin Burn the heaven, gana Victoria B.")
        }
        if (avatar == Avatar.DCX && species == MaskSpecies.KITSUNE && mold == MoldId.HUNTER_SHAKING_GLASS) {
            return MatrixCell("X*", CellTone.ANOMALY, "Espejo Acústico (X*): ignora PWR, envía DCX · Kitsune directo a Pira, voltea a Cara A y reinicia Paso 1.")
        }
        if (avatar == Avatar.DCX && species == MaskSpecies.PANTHERA_LEO && mold == MoldId.NEMEAN_SKIN) {
            return MatrixCell("X*", CellTone.ANOMALY, "Paradoja Maestra (X*): escenario +22. Rebota ataque, envía DCX · Leo a Pira, colapsa Cara B y reinicia Paso 1.")
        }
        if (avatar == Avatar.DCX && mold.family == MoldFamily.WOLF && mold != MoldId.WOLF_BURN_THE_HEAVEN) {
            return MatrixCell("Huye", CellTone.SPECIAL, "Escala óptica: ${mold.variantName} huye a la mano de J2 (máx. 1 vez por copia) sin gastarse.")
        }
        if (mold == MoldId.BEAR_TASTE_LIKE_BEAR) {
            return when (avatar) {
                Avatar.IB -> MatrixCell("P*", CellTone.DRAW, "Inmune al Deshielo: retrocede 1 escalón al Descarte reciclable, sin ir a Pira.")
                Avatar.VIOLET -> MatrixCell("A+R1", CellTone.WIN_J2, "El Deshielo: anula automáticamente a Violet, reinicia Paso 1 y Violet roba 1 carta.")
                Avatar.DOLLY -> MatrixCell("A", CellTone.WIN_J2, "El Deshielo: anula automáticamente a Dolly y reinicia Paso 1 (sin robo).")
                Avatar.DCX -> MatrixCell("G D+1", CellTone.WIN_J1, "DCX gana el choque de PWR, pero Taste like bear permanece sumando +1 Deshielo/turno (colapsa al 2.º).")
            }
        }
        if (species == MaskSpecies.PANTHERA_LEO && (avatar == Avatar.DOLLY || avatar == Avatar.DCX) && mold == MoldId.HUNTER_CAPTIVITY) {
            return MatrixCell("G*", CellTone.SPECIAL, "Paradoja Inversa: rompe Captivity definitivamente y deja estado «Hambre intacta» (1 molde extra antes de ganar).")
        }
        if (avatar == Avatar.IB && species == MaskSpecies.PANTHERA_LEO && mold == MoldId.WOLF_BURN_THE_HEAVEN) {
            return MatrixCell("P sL", CellTone.WIN_J2, "Burn the heaven destruye I.B. · Leo (a Pira) y Peluche Leo, clausura LuckyCharm y desbloquea Dolly/Cara B.")
        }
        if (avatar == Avatar.IB && species == MaskSpecies.DOGGY && mold == MoldId.TEDDY_ERA_Z) {
            return MatrixCell("P frn", CellTone.WIN_J2, "Anhedonia: frena a I.B. · Doggy por PWR real (3400 > 3000) sin ir a Pira. Anulado bajo Blood Cherry.")
        }
        if (avatar == Avatar.DOLLY && species == MaskSpecies.KITTENS && mold == MoldId.MOUSE_MIAU) {
            return MatrixCell("G+BPM", CellTone.SPECIAL, "130–155 BPM: captura a Miau Miau y encadena el siguiente peldaño en esa misma fase.")
        }
        if (species == MaskSpecies.KITTENS && mold == MoldId.MOUSE_MIAU) {
            return MatrixCell("G+Cap", CellTone.WIN_J1, "Captura °Little Mouse: avance gratis de 1 peldaño (130–155 BPM si es Dolly/DCX).")
        }
        if (species == MaskSpecies.KITTENS && mold == MoldId.MOUSE_KITTY) {
            return MatrixCell("G+Prf", CellTone.SPECIAL, "Profanación del hogar: captura, avanza 1 peldaño y anula Golden Cage o °Teddy Bear protector.")
        }
        if (avatar == Avatar.VIOLET && mold == MoldId.TEDDY_CHUBBY) {
            return MatrixCell("G Grra", CellTone.SPECIAL, "Guerra civil interna: Violet vence por PWR, pero debe transmutar a Dolly el próximo turno o quemar 1 carta.")
        }

        // Standard PWR comparison + suffix tags
        val outcome = when {
            baseMask > baseMold -> ClashOutcome.MASK_WINS
            baseMask < baseMold -> ClashOutcome.MOLD_WINS
            else -> ClashOutcome.DRAW
        }
        val baseCode = when (outcome) {
            ClashOutcome.MASK_WINS -> "G"
            ClashOutcome.MOLD_WINS -> "P"
            else -> "E"
        }
        val tags = mutableListOf<String>()
        val notes = mutableListOf("$baseMask vs $baseMold PWR.")

        if (mold == MoldId.HUNTER_COMUN && avatar == Avatar.IB && outcome == ClashOutcome.MOLD_WINS) {
            tags += "Cast"
            notes += "Castigo Completo salvo Peluche Leo o DCX Cortafuegos."
        }
        if (mold == MoldId.HUNTER_LOCKED_DOOR) {
            tags += if (avatar == Avatar.DOLLY && species == MaskSpecies.PANTHERA_LEO) "Blq*" else "Blq"
            notes += "Bloquea 2t y retiene 1 carta aleatoria de mano al revelarse."
        }
        if (mold == MoldId.HUNTER_CAPTIVITY && outcome == ClashOutcome.MOLD_WINS) {
            tags += "Jla"
            notes += "Secuestra en Jaula (contador 1, 2, 3…)."
        }
        if (mold == MoldId.BULL_TITULAR && species == MaskSpecies.KITTENS) {
            tags += "Cow"
            notes += "Sin soporte Cow, activa atadura Cow (1t)."
        }
        if (mold == MoldId.TEDDY_THE_KNIFE) {
            tags += "*"
            notes += "Con detonante previo (°Bull o °Little Mouse), ignora PWR y destruye Violet/Dolly o Peluche Leo."
        }
        if (avatar == Avatar.VIOLET && outcome == ClashOutcome.MOLD_WINS && mold.family != MoldFamily.HUNTER) {
            if (mold == MoldId.BULL_SAVAGE) {
                tags += "sR1"
                notes += "«Llamada rechazada» apaga 1 turno el robo de Violet."
            } else {
                tags += "R1"
                notes += "Violet roba 1 carta al caer ante no-Hunter."
            }
        }
        if (mold == MoldId.NEMEAN_SKIN && outcome == ClashOutcome.MOLD_WINS) {
            tags += "Rec"
            notes += "Aplica Reclusión del Santuario (2t) y retorna barajada (máx. 2 veces)."
        }

        val fullCode = if (tags.isEmpty()) baseCode else "$baseCode+${tags.joinToString("+")}"
        val tone = when (outcome) {
            ClashOutcome.MASK_WINS -> if (tags.any { it.startsWith("Blq") || it == "Cow" }) CellTone.SPECIAL else CellTone.WIN_J1
            ClashOutcome.MOLD_WINS -> CellTone.WIN_J2
            else -> CellTone.DRAW
        }
        return MatrixCell(fullCode, tone, notes.joinToString(" "))
    }
}
