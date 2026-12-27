package com.example.game.data

import com.example.game.model.AltarCard
import com.example.game.model.AltarCardType
import com.example.game.model.Avatar
import com.example.game.model.ExternalCard
import com.example.game.model.ExternalCardType
import com.example.game.model.GameConfig
import com.example.game.model.GameFormat
import com.example.game.model.MaskSpecies
import com.example.game.model.ModifierId
import com.example.game.model.MoldId
import com.example.game.model.Rarity
import com.example.game.model.SupportId

object CardCatalog {

    private val maskPwrV3: Map<Pair<Avatar, MaskSpecies>, Int> = mapOf(
        (Avatar.IB to MaskSpecies.DOGGY) to 3000,
        (Avatar.IB to MaskSpecies.KITTENS) to 4100,
        (Avatar.IB to MaskSpecies.KITSUNE) to 4500,
        (Avatar.IB to MaskSpecies.PANTHERA_LEO) to 5000,
        (Avatar.VIOLET to MaskSpecies.DOGGY) to 6000,
        (Avatar.VIOLET to MaskSpecies.KITTENS) to 6200,
        (Avatar.VIOLET to MaskSpecies.KITSUNE) to 6500,
        (Avatar.VIOLET to MaskSpecies.PANTHERA_LEO) to 6900,
        (Avatar.DOLLY to MaskSpecies.DOGGY) to 7400,
        (Avatar.DOLLY to MaskSpecies.KITTENS) to 7800,
        (Avatar.DOLLY to MaskSpecies.KITSUNE) to 8100,
        (Avatar.DOLLY to MaskSpecies.PANTHERA_LEO) to 8600,
        (Avatar.DCX to MaskSpecies.DOGGY) to 9100,
        (Avatar.DCX to MaskSpecies.KITTENS) to 9300,
        (Avatar.DCX to MaskSpecies.KITSUNE) to 9900,
        (Avatar.DCX to MaskSpecies.PANTHERA_LEO) to 9600,
    )

    private val maskRuleV3: Map<Pair<Avatar, MaskSpecies>, String> = mapOf(
        (Avatar.IB to MaskSpecies.DOGGY) to "Vence Miau Miau (2800). Cae ante KITTY KITTY (3200) y Era Z (3400, Anhedonia sin Pira). Inmune al Deshielo.",
        (Avatar.IB to MaskSpecies.KITTENS) to "Captura °Little Mouse. Supera Era Z, The Knife s/det y Chubby. Cae ante Golden Cage (4200). Inmune al Deshielo.",
        (Avatar.IB to MaskSpecies.KITSUNE) to "Rostro Visible: empate neutro ante shaking GLASS (omite PWR). Supera todo °Teddy Bear. Inmune al Deshielo.",
        (Avatar.IB to MaskSpecies.PANTHERA_LEO) to "Sostener el Peluche: ante °Nemean Skin omite PWR, anula Reclusión y activa Victoria B (LuckyCharm) con Cara A y sin Burn the heaven.",
        (Avatar.VIOLET to MaskSpecies.DOGGY) to "Empate exacto con Before Six (6000). Roba 1 si cae ante no-Hunter. Anulada por El Deshielo.",
        (Avatar.VIOLET to MaskSpecies.KITTENS) to "Captura °Little Mouse. Vence Before Six y Tie in the mirror. Cae ante Call waiting (6300). Roba 1 si cae ante no-Hunter.",
        (Avatar.VIOLET to MaskSpecies.KITSUNE) to "Vence °Young Wolf no-élite. Cae ante Burn the heaven (7100), °Hunter, °Bull y El Deshielo. Roba 1 si cae ante no-Hunter.",
        (Avatar.VIOLET to MaskSpecies.PANTHERA_LEO) to "Forma final afectiva (6900). Cae ante Burn the heaven, °Hunter, °Bull y El Deshielo. Roba 1 si cae ante no-Hunter.",
        (Avatar.DOLLY to MaskSpecies.DOGGY) to "Supera °Little Mouse, °Teddy Bear y todo °Young Wolf (incluido Burn the heaven 7100). Cae ante °Hunter, °Bull y El Deshielo.",
        (Avatar.DOLLY to MaskSpecies.KITTENS) to "Caza Letal (130–155 BPM): al capturar °Little Mouse encadena siguiente peldaño en esa misma fase. Cae ante °Hunter Común (7900).",
        (Avatar.DOLLY to MaskSpecies.KITSUNE) to "Supera °Hunter Común (7900) y shaking GLASS (8000, sin Espejo Acústico). En Blood Cherry sube a 8600.",
        (Avatar.DOLLY to MaskSpecies.PANTHERA_LEO) to "Paradoja Inversa: supera Locked Door y rompe Captivity («Hambre intacta»). En Blood Cherry sube a 9100.",
        (Avatar.DCX to MaskSpecies.DOGGY) to "Cortafuegos 1/4 (Cara B): barre Mouse, Teddy, Wolf (huye), Hunter, Mas/AG, «Bull» y °Bear por PWR (+1 Deshielo/t ante Taste like bear). Apoyo en mano vs °Hunter.",
        (Avatar.DCX to MaskSpecies.KITTENS) to "Cortafuegos 2/4 (Cara B): barre °Bull incluido Savage (9200). 130–155 BPM ante Mouse. +1 Deshielo/t ante Taste like bear. Apoyo en mano vs °Hunter.",
        (Avatar.DCX to MaskSpecies.KITSUNE) to "Cortafuegos 3/4 (Cara B): barre todo salvo °Nemean Skin. Anomalía X*: shaking GLASS ignora PWR, va a Pira y colapsa Cara B.",
        (Avatar.DCX to MaskSpecies.PANTHERA_LEO) to "Cortafuegos 4/4 (Cara B): rompe Captivity («Hambre intacta»). Paradoja Maestra (X*): °Nemean Skin (+22) la envía a Pira y colapsa Cara B.",
    )

    val maskPwrV2Delta: Map<Pair<Avatar, MaskSpecies>, Int> = mapOf(
        (Avatar.IB to MaskSpecies.DOGGY) to -800,
        (Avatar.IB to MaskSpecies.KITTENS) to 0,
        (Avatar.IB to MaskSpecies.KITSUNE) to 0,
        (Avatar.IB to MaskSpecies.PANTHERA_LEO) to 200,
        (Avatar.VIOLET to MaskSpecies.DOGGY) to 400,
        (Avatar.VIOLET to MaskSpecies.KITTENS) to 300,
        (Avatar.VIOLET to MaskSpecies.KITSUNE) to 300,
        (Avatar.VIOLET to MaskSpecies.PANTHERA_LEO) to 400,
        (Avatar.DOLLY to MaskSpecies.DOGGY) to -200,
        (Avatar.DOLLY to MaskSpecies.KITTENS) to -200,
        (Avatar.DOLLY to MaskSpecies.KITSUNE) to 0,
        (Avatar.DOLLY to MaskSpecies.PANTHERA_LEO) to 100,
        (Avatar.DCX to MaskSpecies.DOGGY) to 0,
        (Avatar.DCX to MaskSpecies.KITTENS) to 0,
        (Avatar.DCX to MaskSpecies.KITSUNE) to 0,
        (Avatar.DCX to MaskSpecies.PANTHERA_LEO) to 0,
    )

    fun pwrFor(avatar: Avatar, species: MaskSpecies): Int = maskPwrV3.getValue(avatar to species)

    fun ruleFor(avatar: Avatar, species: MaskSpecies): String = maskRuleV3.getValue(avatar to species)

    fun createMaskCard(avatar: Avatar, species: MaskSpecies, uidSuffix: String = "1"): AltarCard {
        val shortSp = when (species) {
            MaskSpecies.DOGGY -> "Doggy"
            MaskSpecies.KITTENS -> "Kittens"
            MaskSpecies.KITSUNE -> "Kitsune"
            MaskSpecies.PANTHERA_LEO -> "Leo"
        }
        return AltarCard(
            uid = "M_${avatar.name}_${species.name}_$uidSuffix",
            type = AltarCardType.MASK,
            avatar = avatar,
            species = species,
            basePwr = pwrFor(avatar, species),
            label = "${avatar.displayName} · ${species.displayName}",
            shortLabel = "${avatar.shortCode} · $shortSp",
            ruleSummary = ruleFor(avatar, species),
        )
    }

    fun createSupportCard(supportId: SupportId): AltarCard = AltarCard(
        uid = "S_${supportId.name}",
        type = AltarCardType.SUPPORT,
        supportId = supportId,
        basePwr = 0,
        label = supportId.title,
        shortLabel = supportId.title.take(12),
        ruleSummary = supportId.ruleSummary,
    )

    /** Official 26-card J1 deck (16 masks + 10 supports) or alternative formats. */
    fun buildJ1Deck(config: GameConfig = GameConfig()): List<AltarCard> = when (config.format) {
        GameFormat.ASYMMETRIC_V3, GameFormat.PROTOTYPE_V1 -> {
            val masks = Avatar.entries.flatMap { avatar ->
                MaskSpecies.entries.map { species -> createMaskCard(avatar, species) }
            }
            val supports = SupportId.entries.map { createSupportCard(it) }
            masks + supports // 16 + 10 = 26 exact
        }
        GameFormat.SINGLE_AVATAR -> {
            val av = config.singleAvatarChoice
            val masks = MaskSpecies.entries.flatMap { sp ->
                listOf(createMaskCard(av, sp, "A"), createMaskCard(av, sp, "B"))
            }
            val supports = SupportId.entries.map { createSupportCard(it) }
            masks + supports // 8 + 10 = 18 exact
        }
        GameFormat.BLITZ_PURE -> {
            val av = config.singleAvatarChoice
            MaskSpecies.entries.flatMap { sp ->
                (1..3).map { idx -> createMaskCard(av, sp, "$idx") }
            } // 12 exact
        }
    }

    /** Exact 16 canonical masks list for catalog/matrix views. */
    fun allSixteenMasks(): List<AltarCard> = Avatar.entries.flatMap { avatar ->
        MaskSpecies.entries.map { species -> createMaskCard(avatar, species) }
    }

    /** Exact 10 tactical supports list. */
    fun allTenSupports(): List<AltarCard> = SupportId.entries.map { createSupportCard(it) }

    /** Official 30-card J2 deck (28 molds + 2 modifiers) or Prototype 22. */
    fun buildJ2Deck(config: GameConfig = GameConfig()): List<ExternalCard> =
        if (config.format == GameFormat.PROTOTYPE_V1) {
            buildPrototype22Deck()
        } else {
            val molds = MoldId.entries.flatMap { mold ->
                (1..mold.copies).map { copyIdx ->
                    ExternalCard(
                        uid = "B_${mold.name}_$copyIdx",
                        type = ExternalCardType.MOLD,
                        moldId = mold,
                        basePwr = mold.pwr,
                        label = "${mold.family.displayName} — ${mold.variantName}",
                        shortLabel = mold.shortLabel,
                        rarity = mold.rarity,
                        ruleSummary = mold.ruleSummary,
                    )
                }
            }
            val mods = ModifierId.entries.map { mod ->
                ExternalCard(
                    uid = "MOD_${mod.name}",
                    type = ExternalCardType.MODIFIER,
                    modifierId = mod,
                    basePwr = mod.pwrBonus,
                    label = mod.displayName,
                    shortLabel = mod.displayName,
                    rarity = Rarity.MODIFICADOR,
                    ruleSummary = mod.ruleSummary,
                )
            }
            molds + mods // 28 + 2 = 30 exact
        }

    private fun buildPrototype22Deck(): List<ExternalCard> {
        val counts = listOf(
            MoldId.MOUSE_MIAU to 4,
            MoldId.TEDDY_ERA_Z to 3,
            MoldId.WOLF_BEFORE_SIX to 2,
            MoldId.BULL_MAS_AG to 3,
            MoldId.BEAR_TASTE_LIKE_BEAR to 2,
            MoldId.HUNTER_COMUN to 4,
            MoldId.HUNTER_LOCKED_DOOR to 1,
            MoldId.HUNTER_CAPTIVITY to 1,
            MoldId.HUNTER_SHAKING_GLASS to 1,
            MoldId.NEMEAN_SKIN to 1,
        )
        return counts.flatMap { (mold, count) ->
            (1..count).map { idx ->
                ExternalCard(
                    uid = "P_${mold.name}_$idx",
                    type = ExternalCardType.MOLD,
                    moldId = mold,
                    basePwr = mold.pwr,
                    label = "${mold.family.displayName} — ${mold.variantName}",
                    shortLabel = mold.shortLabel,
                    rarity = mold.rarity,
                    ruleSummary = mold.ruleSummary,
                )
            }
        } // 22 exact
    }

    /** Exact 21 distinct mold variants in order of Table A + Table B. */
    val tableAMolds: List<MoldId> = listOf(
        MoldId.MOUSE_MIAU,
        MoldId.MOUSE_KITTY,
        MoldId.TEDDY_ERA_Z,
        MoldId.TEDDY_THE_KNIFE,
        MoldId.TEDDY_CHUBBY,
        MoldId.TEDDY_GOLDEN_CAGE,
        MoldId.WOLF_BEFORE_SIX,
        MoldId.WOLF_TIE,
        MoldId.WOLF_CALL_WAITING,
        MoldId.WOLF_BURN_THE_HEAVEN,
    )

    val tableBMolds: List<MoldId> = listOf(
        MoldId.HUNTER_COMUN,
        MoldId.HUNTER_SHAKING_GLASS,
        MoldId.HUNTER_LOCKED_DOOR,
        MoldId.HUNTER_CAPTIVITY,
        MoldId.BULL_MAS_AG,
        MoldId.BULL_TITULAR,
        MoldId.BULL_SAVAGE,
        MoldId.BEAR_TASTE_LIKE_BEER,
        MoldId.BEAR_EROMENOS,
        MoldId.BEAR_TASTE_LIKE_BEAR,
        MoldId.NEMEAN_SKIN,
    )
}
