package com.example

import com.example.game.data.CardCatalog
import com.example.game.data.LoreCodex
import com.example.game.data.ResolutionMatrix
import com.example.game.engine.BalanceSimulator
import com.example.game.engine.GameEngine
import com.example.game.model.Avatar
import com.example.game.model.GameConfig
import com.example.game.model.GameFormat
import com.example.game.model.MaskSpecies
import com.example.game.model.ModifierId
import com.example.game.model.MoldId
import com.example.game.model.SupportId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class AltarRulesUnitTest {

    @Test
    fun deckCountsMatchV3OfficialSheet() {
        val j1 = CardCatalog.buildJ1Deck(GameConfig(format = GameFormat.ASYMMETRIC_V3))
        val j2 = CardCatalog.buildJ2Deck(GameConfig(format = GameFormat.ASYMMETRIC_V3))
        assertEquals(26, j1.size)
        assertEquals(16, j1.count { it.isMask })
        assertEquals(10, j1.count { it.isSupport })
        assertEquals(30, j2.size)
        assertEquals(28, j2.count { it.isMold })
        assertEquals(2, j2.count { it.isModifier })

        val protoJ2 = CardCatalog.buildJ2Deck(GameConfig(format = GameFormat.PROTOTYPE_V1))
        assertEquals(22, protoJ2.size)

        val singleJ1 = CardCatalog.buildJ1Deck(GameConfig(format = GameFormat.SINGLE_AVATAR))
        assertEquals(18, singleJ1.size)

        val blitzJ1 = CardCatalog.buildJ1Deck(GameConfig(format = GameFormat.BLITZ_PURE))
        assertEquals(12, blitzJ1.size)
    }

    @Test
    fun algebraicClosureIsFiftyFiveExactPairs() {
        val pairs = LoreCodex.allFiftyFivePairs
        assertEquals(55, pairs.size)
        assertEquals(28, pairs.count { it.operator == "X" })
        assertEquals(21, pairs.count { it.operator == "VS" })
        assertEquals(6, pairs.count { it.operator == "≠" })
        assertEquals(11, LoreCodex.archetypes.size)
    }

    @Test
    fun keyMatrixRulesAndPwrBonusesHold() {
        // I.B. Kitsune vs shaking GLASS = Rostro Visible (E*)
        val rostro = ResolutionMatrix.matrixCell(Avatar.IB, MaskSpecies.KITSUNE, MoldId.HUNTER_SHAKING_GLASS)
        assertEquals("E*", rostro.code)

        // DCX Kitsune vs shaking GLASS = X*
        val mirror = ResolutionMatrix.matrixCell(Avatar.DCX, MaskSpecies.KITSUNE, MoldId.HUNTER_SHAKING_GLASS)
        assertEquals("X*", mirror.code)

        // I.B. Leo vs Nemean Skin = LuckyCharm (S)
        val lucky = ResolutionMatrix.matrixCell(Avatar.IB, MaskSpecies.PANTHERA_LEO, MoldId.NEMEAN_SKIN)
        assertEquals("S", lucky.code)

        // DCX Leo vs Nemean Skin = X*
        val paradox = ResolutionMatrix.matrixCell(Avatar.DCX, MaskSpecies.PANTHERA_LEO, MoldId.NEMEAN_SKIN)
        assertEquals("X*", paradox.code)

        // Violet Doggy vs Before Six = 6000 exact draw
        val tie = ResolutionMatrix.matrixCell(Avatar.VIOLET, MaskSpecies.DOGGY, MoldId.WOLF_BEFORE_SIX)
        assertEquals("E", tie.code)

        // Cow + Blood Cherry interactions
        val dcxKittensCow = ResolutionMatrix.computeEffectivePwr(
            Avatar.DCX, MaskSpecies.KITTENS, MoldId.BULL_SAVAGE, null, SupportId.BLOOD_CHERRY, cowAttached = true, tigerVariant = false,
        )
        assertEquals(10100, dcxKittensCow.maskPwr)
        assertEquals(9700, dcxKittensCow.moldPwr)

        val savageDaddy = ResolutionMatrix.computeEffectivePwr(
            Avatar.DCX, MaskSpecies.KITTENS, MoldId.BULL_SAVAGE, ModifierId.DADDY, null, cowAttached = false, tigerVariant = false,
        )
        assertEquals(9600, savageDaddy.moldPwr)
    }

    @Test
    fun simulatorCompletesDeterministicallyWithoutInfiniteLoops() {
        val result = BalanceSimulator.run(games = 120, seed = 42L)
        assertEquals(120, result.j1Wins + result.j2Wins)
        assertTrue(result.averageRounds in 1f..13f)
    }

    @Test
    fun guaranteedOpeningHandAlwaysContainsIbDoggy() {
        val state = GameEngine.newMatch(GameConfig(guaranteedDoggy = true), Random(99))
        assertEquals(5, state.j1Hand.size)
        assertEquals(5, state.j2Hand.size)
        assertTrue(state.j1Hand.any { it.avatar == Avatar.IB && it.species == MaskSpecies.DOGGY })
    }
}
