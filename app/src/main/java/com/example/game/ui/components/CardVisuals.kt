package com.example.game.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.AltarCard
import com.example.game.model.Avatar
import com.example.game.model.ExternalCard
import com.example.game.model.MaskSpecies
import com.example.game.model.ModifierId
import com.example.game.model.MoldFamily
import com.example.game.model.MoldId
import com.example.game.model.Rarity
import com.example.game.model.SupportCategory
import com.example.game.model.SupportId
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
import com.example.ui.theme.NeutralViolet
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.Porcelain
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.VioletWash

fun avatarAccent(avatar: Avatar?): Color = when (avatar) {
    Avatar.IB -> FireIceBlue
    Avatar.VIOLET -> NeutralViolet
    Avatar.DOLLY -> AltarGold
    Avatar.DCX -> BloodCherry
    null -> SanctuaryEmerald
}

fun avatarWash(avatar: Avatar?): Color = when (avatar) {
    Avatar.IB -> DeepBlueWash
    Avatar.VIOLET -> VioletWash
    Avatar.DOLLY -> BronzeWash
    Avatar.DCX -> CrimsonWash
    null -> Color(0xFF102826)
}

fun moldAccent(family: MoldFamily?): Color = when (family) {
    MoldFamily.HUNTER -> EmberRose
    MoldFamily.BULL -> BloodCherry
    MoldFamily.BEAR -> Color(0xFFD97706)
    MoldFamily.TEDDY -> Color(0xFF94A3B8)
    MoldFamily.NEMEAN -> NemeanGold
    MoldFamily.MOUSE -> SanctuaryEmerald
    MoldFamily.WOLF -> GlacialCyan
    null -> AltarGold
}

fun rarityBadgeColor(rarity: Rarity): Color = when (rarity) {
    Rarity.COMUN -> AshText
    Rarity.ESCASO -> GlacialCyan
    Rarity.ELITE -> EmberRose
    Rarity.LEGENDARIA -> NemeanGold
    Rarity.MODIFICADOR -> NeutralViolet
}

@DrawableRes
fun maskCardDrawableRes(avatar: Avatar?, species: MaskSpecies?): Int? = when (avatar to species) {
    Avatar.IB to MaskSpecies.DOGGY -> R.drawable.card_ib_doggy
    Avatar.IB to MaskSpecies.KITTENS -> R.drawable.card_ib_kittens
    Avatar.IB to MaskSpecies.KITSUNE -> R.drawable.card_ib_kitsune
    Avatar.IB to MaskSpecies.PANTHERA_LEO -> R.drawable.card_ib_leo
    Avatar.VIOLET to MaskSpecies.DOGGY -> R.drawable.card_violet_doggy
    Avatar.VIOLET to MaskSpecies.KITTENS -> R.drawable.card_violet_kittens
    Avatar.VIOLET to MaskSpecies.KITSUNE -> R.drawable.card_violet_kitsune
    Avatar.VIOLET to MaskSpecies.PANTHERA_LEO -> R.drawable.card_violet_leo
    Avatar.DOLLY to MaskSpecies.DOGGY -> R.drawable.card_dolly_doggy
    Avatar.DOLLY to MaskSpecies.KITTENS -> R.drawable.card_dolly_kittens
    Avatar.DOLLY to MaskSpecies.KITSUNE -> R.drawable.card_dolly_kitsune
    Avatar.DOLLY to MaskSpecies.PANTHERA_LEO -> R.drawable.card_dolly_leo
    Avatar.DCX to MaskSpecies.DOGGY -> R.drawable.card_dcx_doggy
    Avatar.DCX to MaskSpecies.KITTENS -> R.drawable.card_dcx_kittens
    Avatar.DCX to MaskSpecies.KITSUNE -> R.drawable.card_dcx_kitsune
    Avatar.DCX to MaskSpecies.PANTHERA_LEO -> R.drawable.card_dcx_leo
    else -> null
}

@Composable
fun MaskArtThumb(
    avatar: Avatar?,
    species: MaskSpecies?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    accent: Color = avatarAccent(avatar),
) {
    val artRes = maskCardDrawableRes(avatar, species)
    if (artRes != null) {
        Image(
            painter = painterResource(id = artRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(8.dp)),
        )
    } else {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            ArchetypeSigil(
                modifier = Modifier.size(26.dp),
                species = species,
                tint = accent,
            )
        }
    }
}

@DrawableRes
fun moldCardDrawableRes(moldId: MoldId?, uid: String? = null): Int? {
    val copyIdx = uid?.substringAfterLast("_")?.toIntOrNull() ?: 1
    return when (moldId) {
        MoldId.HUNTER_COMUN -> when (copyIdx % 3) {
            2 -> R.drawable.mold_hunter_comun_2
            0 -> R.drawable.mold_hunter_comun_3
            else -> R.drawable.mold_hunter_comun_1
        }
        MoldId.HUNTER_LOCKED_DOOR -> R.drawable.mold_hunter_locked_door
        MoldId.HUNTER_CAPTIVITY -> R.drawable.mold_hunter_captivity
        MoldId.HUNTER_SHAKING_GLASS -> R.drawable.mold_hunter_shaking_glass
        MoldId.BULL_MAS_AG -> if (copyIdx % 2 == 0) {
            R.drawable.mold_bull_mas_ag_2
        } else {
            R.drawable.mold_bull_mas_ag_1
        }
        MoldId.BULL_TITULAR -> R.drawable.mold_bull_titular
        MoldId.BULL_SAVAGE -> R.drawable.mold_bull_savage
        MoldId.BEAR_TASTE_LIKE_BEAR -> R.drawable.mold_bear_taste_like_bear
        MoldId.BEAR_EROMENOS -> R.drawable.mold_bear_eromenos
        MoldId.BEAR_TASTE_LIKE_BEER -> R.drawable.mold_bear_taste_like_beer
        MoldId.NEMEAN_SKIN -> R.drawable.mold_nemean_skin
        MoldId.WOLF_BEFORE_SIX -> if (copyIdx % 2 == 0) {
            R.drawable.mold_wolf_before_six_2
        } else {
            R.drawable.mold_wolf_before_six_1
        }
        MoldId.WOLF_TIE -> R.drawable.mold_wolf_tie
        MoldId.WOLF_CALL_WAITING -> R.drawable.mold_wolf_call_waiting
        MoldId.WOLF_BURN_THE_HEAVEN -> R.drawable.mold_wolf_burn_the_heaven
        MoldId.MOUSE_MIAU -> if (copyIdx % 2 == 0) {
            R.drawable.mold_mouse_miau_2
        } else {
            R.drawable.mold_mouse_miau_1
        }
        MoldId.MOUSE_KITTY -> R.drawable.mold_mouse_kitty
        MoldId.TEDDY_ERA_Z -> if (copyIdx % 2 == 0) {
            R.drawable.mold_teddy_era_z_2
        } else {
            R.drawable.mold_teddy_era_z_1
        }
        MoldId.TEDDY_CHUBBY -> R.drawable.mold_teddy_chubby
        MoldId.TEDDY_GOLDEN_CAGE -> R.drawable.mold_teddy_golden_cage
        MoldId.TEDDY_THE_KNIFE -> R.drawable.mold_teddy_the_knife
        null -> null
    }
}

fun moldCardAllDrawableRes(moldId: MoldId?): List<Int> = when (moldId) {
    MoldId.HUNTER_COMUN -> listOf(
        R.drawable.mold_hunter_comun_1,
        R.drawable.mold_hunter_comun_2,
        R.drawable.mold_hunter_comun_3,
    )
    MoldId.BULL_MAS_AG -> listOf(
        R.drawable.mold_bull_mas_ag_1,
        R.drawable.mold_bull_mas_ag_2,
    )
    MoldId.WOLF_BEFORE_SIX -> listOf(
        R.drawable.mold_wolf_before_six_1,
        R.drawable.mold_wolf_before_six_2,
    )
    MoldId.MOUSE_MIAU -> listOf(
        R.drawable.mold_mouse_miau_1,
        R.drawable.mold_mouse_miau_2,
    )
    MoldId.TEDDY_ERA_Z -> listOf(
        R.drawable.mold_teddy_era_z_1,
        R.drawable.mold_teddy_era_z_2,
    )
    else -> listOfNotNull(moldCardDrawableRes(moldId))
}

@Composable
fun MoldArtThumb(
    moldId: MoldId?,
    uid: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    accent: Color = moldAccent(moldId?.family),
) {
    val artRes = moldCardDrawableRes(moldId, uid)
    if (artRes != null) {
        Image(
            painter = painterResource(id = artRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(8.dp)),
        )
    } else {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .background(accent.copy(alpha = 0.16f))
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            ArchetypeSigil(
                modifier = Modifier.size(26.dp),
                moldFamily = moldId?.family,
                tint = accent,
            )
        }
    }
}

@DrawableRes
fun supportCardDrawableRes(supportId: SupportId?): Int? = when (supportId) {
    SupportId.FIRE_ICE -> R.drawable.support_fire_ice
    SupportId.BLOOD_CHERRY -> R.drawable.support_blood_cherry
    SupportId.GRASS_BASS -> R.drawable.support_grass_bass
    SupportId.MOD_SXW -> R.drawable.support_module_sxw
    SupportId.MOD_GLOOM_GRASS -> R.drawable.support_module_gloom_grass
    SupportId.MOD_ADONIS -> R.drawable.support_module_adonis
    SupportId.PANTHERA_TIGRIS -> R.drawable.support_panthera_tigris
    SupportId.FALSO_CAZADOR -> R.drawable.support_falso_cazador
    SupportId.PELUCHE_LEO -> R.drawable.support_peluche_leo
    SupportId.COW -> R.drawable.support_cow_gatita_mala
    null -> null
}

@DrawableRes
fun modifierCardDrawableRes(modifierId: ModifierId?): Int? = when (modifierId) {
    ModifierId.DADDY -> R.drawable.mod_daddy
    ModifierId.SILVER_FOX -> R.drawable.mod_silver_fox
    null -> null
}

@DrawableRes
fun altarCardDrawableRes(card: AltarCard): Int? = if (card.isMask) {
    maskCardDrawableRes(card.avatar, card.species)
} else {
    supportCardDrawableRes(card.supportId)
}

@DrawableRes
fun externalCardDrawableRes(card: ExternalCard): Int? = if (card.isModifier) {
    modifierCardDrawableRes(card.modifierId)
} else {
    moldCardDrawableRes(card.moldId, card.uid)
}

@Composable
fun CardArtThumb(
    @DrawableRes artRes: Int,
    contentDescription: String?,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(id = artRes),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(8.dp)),
    )
}



@Composable
fun ArchetypeSigil(
    modifier: Modifier = Modifier,
    species: MaskSpecies? = null,
    moldFamily: MoldFamily? = null,
    tint: Color = Porcelain,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when {
            species == MaskSpecies.KITSUNE -> {
                val p = Path().apply {
                    moveTo(cx, h * 0.88f)
                    lineTo(w * 0.16f, h * 0.44f)
                    lineTo(w * 0.24f, h * 0.12f)
                    lineTo(cx - w * 0.08f, h * 0.30f)
                    lineTo(cx + w * 0.08f, h * 0.30f)
                    lineTo(w * 0.76f, h * 0.12f)
                    lineTo(w * 0.84f, h * 0.44f)
                    close()
                }
                drawPath(p, tint, style = stroke)
                // Narrow fox eyes
                drawLine(tint, Offset(w * 0.28f, h * 0.48f), Offset(w * 0.42f, h * 0.54f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.72f, h * 0.48f), Offset(w * 0.58f, h * 0.54f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                drawCircle(tint, radius = w * 0.055f, center = Offset(cx, h * 0.74f))
            }
            species == MaskSpecies.DOGGY -> {
                // Ears & snout
                val p = Path().apply {
                    moveTo(w * 0.22f, h * 0.22f)
                    lineTo(w * 0.36f, h * 0.38f)
                    lineTo(w * 0.64f, h * 0.38f)
                    lineTo(w * 0.78f, h * 0.22f)
                    lineTo(w * 0.82f, h * 0.60f)
                    lineTo(cx, h * 0.88f)
                    lineTo(w * 0.18f, h * 0.60f)
                    close()
                }
                drawPath(p, tint, style = stroke)
                // Collar line
                drawLine(tint, Offset(w * 0.28f, h * 0.86f), Offset(w * 0.72f, h * 0.86f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                drawCircle(tint, radius = w * 0.06f, center = Offset(cx, h * 0.64f))
            }
            species == MaskSpecies.KITTENS -> {
                // Round cat face with whiskers
                drawCircle(tint, radius = w * 0.30f, center = Offset(cx, h * 0.58f), style = stroke)
                val earL = Path().apply {
                    moveTo(w * 0.22f, h * 0.44f)
                    lineTo(w * 0.22f, h * 0.16f)
                    lineTo(w * 0.40f, h * 0.31f)
                }
                val earR = Path().apply {
                    moveTo(w * 0.78f, h * 0.44f)
                    lineTo(w * 0.78f, h * 0.16f)
                    lineTo(w * 0.60f, h * 0.31f)
                }
                drawPath(earL, tint, style = stroke)
                drawPath(earR, tint, style = stroke)
                drawLine(tint, Offset(w * 0.08f, h * 0.58f), Offset(w * 0.26f, h * 0.60f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.92f, h * 0.58f), Offset(w * 0.74f, h * 0.60f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.12f, h * 0.68f), Offset(w * 0.26f, h * 0.66f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.88f, h * 0.68f), Offset(w * 0.74f, h * 0.66f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
            }
            species == MaskSpecies.PANTHERA_LEO -> {
                // Crown + Lion Mane Star
                val crown = Path().apply {
                    moveTo(w * 0.24f, h * 0.34f)
                    lineTo(w * 0.28f, h * 0.14f)
                    lineTo(cx, h * 0.26f)
                    lineTo(w * 0.72f, h * 0.14f)
                    lineTo(w * 0.76f, h * 0.34f)
                    close()
                }
                drawPath(crown, tint, style = stroke)
                val mane = Path().apply {
                    moveTo(cx, h * 0.88f)
                    lineTo(w * 0.20f, h * 0.64f)
                    lineTo(w * 0.24f, h * 0.40f)
                    lineTo(w * 0.76f, h * 0.40f)
                    lineTo(w * 0.80f, h * 0.64f)
                    close()
                }
                drawPath(mane, tint, style = stroke)
                drawCircle(tint, radius = w * 0.06f, center = Offset(cx, h * 0.58f))
            }
            moldFamily == MoldFamily.HUNTER -> {
                // Keyhole & prison bars
                drawCircle(tint, radius = w * 0.20f, center = Offset(cx, h * 0.38f), style = stroke)
                val hole = Path().apply {
                    moveTo(cx - w * 0.10f, h * 0.54f)
                    lineTo(cx + w * 0.10f, h * 0.54f)
                    lineTo(cx + w * 0.16f, h * 0.84f)
                    lineTo(cx - w * 0.16f, h * 0.84f)
                    close()
                }
                drawPath(hole, tint, style = stroke)
            }
            moldFamily == MoldFamily.BULL -> {
                // Massive horns
                val horns = Path().apply {
                    moveTo(w * 0.12f, h * 0.18f)
                    quadraticTo(w * 0.18f, h * 0.52f, w * 0.38f, h * 0.46f)
                    lineTo(w * 0.62f, h * 0.46f)
                    quadraticTo(w * 0.82f, h * 0.52f, w * 0.88f, h * 0.18f)
                }
                drawPath(horns, tint, style = stroke)
                val head = Path().apply {
                    moveTo(w * 0.32f, h * 0.46f)
                    lineTo(w * 0.40f, h * 0.82f)
                    lineTo(w * 0.60f, h * 0.82f)
                    lineTo(w * 0.68f, h * 0.46f)
                }
                drawPath(head, tint, style = stroke)
                drawCircle(tint, radius = w * 0.08f, center = Offset(cx, h * 0.82f), style = stroke)
            }
            moldFamily == MoldFamily.BEAR -> {
                // Strong bear shield + claws
                drawCircle(tint, radius = w * 0.12f, center = Offset(w * 0.24f, h * 0.24f), style = stroke)
                drawCircle(tint, radius = w * 0.12f, center = Offset(w * 0.76f, h * 0.24f), style = stroke)
                drawCircle(tint, radius = w * 0.32f, center = Offset(cx, h * 0.56f), style = stroke)
                drawCircle(tint, radius = w * 0.09f, center = Offset(cx, h * 0.66f))
            }
            moldFamily == MoldFamily.TEDDY -> {
                // Stitched plush button
                drawCircle(tint, radius = w * 0.34f, center = Offset(cx, cy), style = stroke)
                drawCircle(tint, radius = w * 0.055f, center = Offset(cx - w * 0.11f, cy - h * 0.10f))
                drawCircle(tint, radius = w * 0.055f, center = Offset(cx + w * 0.11f, cy - h * 0.10f))
                drawCircle(tint, radius = w * 0.055f, center = Offset(cx - w * 0.11f, cy + h * 0.10f))
                drawCircle(tint, radius = w * 0.055f, center = Offset(cx + w * 0.11f, cy + h * 0.10f))
            }
            moldFamily == MoldFamily.NEMEAN -> {
                // Sunburst golden shield
                drawCircle(tint, radius = w * 0.26f, center = Offset(cx, cy), style = stroke)
                for (i in 0 until 8) {
                    val angle = Math.toRadians(i * 45.0)
                    val x1 = cx + (kotlin.math.cos(angle) * w * 0.30f).toFloat()
                    val y1 = cy + (kotlin.math.sin(angle) * h * 0.30f).toFloat()
                    val x2 = cx + (kotlin.math.cos(angle) * w * 0.45f).toFloat()
                    val y2 = cy + (kotlin.math.sin(angle) * h * 0.45f).toFloat()
                    drawLine(tint, Offset(x1, y1), Offset(x2, y2), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
                }
            }
            moldFamily == MoldFamily.MOUSE -> {
                // Small ears + diamond
                drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.28f, h * 0.30f), style = stroke)
                drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.72f, h * 0.30f), style = stroke)
                val face = Path().apply {
                    moveTo(w * 0.28f, h * 0.48f)
                    lineTo(w * 0.72f, h * 0.48f)
                    lineTo(cx, h * 0.84f)
                    close()
                }
                drawPath(face, tint, style = stroke)
            }
            moldFamily == MoldFamily.WOLF -> {
                // Crescent moon + tie diamond
                drawArc(
                    color = tint,
                    startAngle = 40f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.14f),
                    size = Size(w * 0.64f, h * 0.64f),
                    style = stroke,
                )
                val tie = Path().apply {
                    moveTo(cx, h * 0.44f)
                    lineTo(cx + w * 0.10f, h * 0.64f)
                    lineTo(cx, h * 0.86f)
                    lineTo(cx - w * 0.10f, h * 0.64f)
                    close()
                }
                drawPath(tie, tint, style = stroke)
            }
            else -> {
                // Support star diamond
                val d = Path().apply {
                    moveTo(cx, h * 0.12f)
                    lineTo(w * 0.84f, cy)
                    lineTo(cx, h * 0.88f)
                    lineTo(w * 0.16f, cy)
                    close()
                }
                drawPath(d, tint, style = stroke)
            }
        }
    }
}

/** 3D Flipping Chasis Kitsune / LuckyCharm Badge */
@Composable
fun ChasisKitsuneBadge(
    isCaraB: Boolean,
    burnResolved: Boolean,
    forcedCollapses: Int,
    onClick: () -> Unit,
    canFlip: Boolean,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isCaraB) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "chasis_flip",
    )
    val accent = if (isCaraB) BloodCherry else FireIceBlue
    val bg = if (isCaraB) CrimsonWash else DeepBlueWash
    Surface(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .testTag("chasis_kitsune_badge"),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(
            width = if (canFlip) 2.dp else 1.2.dp,
            brush = Brush.linearGradient(
                listOf(accent, if (isCaraB) EmberRose else AltarGold)
            ),
        ),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .graphicsLayer { rotationY = if (rotation > 90f) 180f else 0f }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(
                painter = painterResource(
                    id = if (isCaraB) R.drawable.chasis_cara_b else R.drawable.chasis_cara_a
                ),
                contentDescription = if (isCaraB) "Chasis Kitsune Cara B" else "Chasis Kitsune Cara A",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(34.dp)
                    .height(45.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .border(1.2.dp, if (isCaraB) EmberRose else NemeanGold, RoundedCornerShape(7.dp)),
            )
            Column(verticalArrangement = Arrangement.Center, modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isCaraB) "CARA B · CORTAFUEGOS" else "CARA A · PIN ESCOLAR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isCaraB) EmberRose else GlacialCyan,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = when {
                        isCaraB -> "DCX activo · Colapsos $forcedCollapses/2 · Toca para ver"
                        canFlip -> "Toca para voltear a Cara B"
                        burnResolved -> "LuckyCharm clausurada · Toca para ver"
                        else -> "LuckyCharm abierta · Toca para ver"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(color = Porcelain.copy(alpha = 0.85f)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun AltarHandCardView(
    card: AltarCard,
    isPlayable: Boolean,
    isSelected: Boolean = false,
    stepBadge: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 110.dp,
    cardHeight: Dp = 148.dp,
) {
    val accent = if (card.isMask) avatarAccent(card.avatar) else SanctuaryEmerald
    val wash = if (card.isMask) avatarWash(card.avatar) else Color(0xFF102826)
    val artRes = if (!card.isFaceDown) altarCardDrawableRes(card) else null
    val borderColor = when {
        isSelected -> NemeanGold
        isPlayable -> accent
        else -> HairlineBorder
    }

    Surface(
        modifier = modifier
            .width(cardWidth)
            .height(cardHeight)
            .alpha(if (isPlayable || isSelected) 1f else 0.62f)
            .testTag("altar_card_${card.uid}"),
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(if (isSelected) 2.2.dp else if (isPlayable) 1.6.dp else 1.dp, borderColor),
        tonalElevation = if (isPlayable) 6.dp else 1.dp,
        onClick = onClick,
    ) {
        if (artRes != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = artRes),
                    contentDescription = card.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                // Subtle bottom scrim for crisp live v3 PWR readout
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.88f), ObsidianVoid.copy(alpha = 0.96f))
                            )
                        ),
                )
                if (!isPlayable) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianVoid.copy(alpha = 0.28f)),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp)
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianVoid.copy(alpha = 0.82f))
                            .border(0.8.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = stepBadge ?: card.avatar?.shortCode ?: "",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                    if (!isPlayable) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ObsidianVoid.copy(alpha = 0.78f))
                                .padding(3.dp),
                        ) {
                            Icon(
                                Icons.Outlined.Lock,
                                contentDescription = "No jugable ahora",
                                tint = Porcelain.copy(alpha = 0.9f),
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = card.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Porcelain,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = if (card.isMask) "${card.basePwr}" else "SOP",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFamily,
                            color = if (isPlayable) (if (card.isMask) NemeanGold else SanctuaryEmerald) else Porcelain.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                        ),
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(wash.copy(alpha = 0.85f), CardSurface, ObsidianVoid.copy(alpha = 0.9f)))
                    )
                    .padding(8.dp),
            ) {
                if (card.isFaceDown) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(Icons.Outlined.VisibilityOff, contentDescription = "Boca abajo", tint = AltarGold, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(6.dp))
                        Text("NEBLINA", style = MaterialTheme.typography.labelSmall, color = AltarGold)
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(accent.copy(alpha = 0.24f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = stepBadge ?: "SOP",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = accent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                    ),
                                    maxLines = 1,
                                )
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            ArchetypeSigil(
                                modifier = Modifier.size(44.dp),
                                species = card.species,
                                tint = if (isPlayable) Porcelain else AshText,
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = card.shortLabel,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 11.5.sp,
                                    color = Porcelain,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = card.supportId?.category?.label?.substringBefore(" ") ?: "Soporte",
                                style = MaterialTheme.typography.labelSmall.copy(color = SanctuaryEmerald, fontSize = 9.sp),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExternalMoldCardView(
    card: ExternalCard,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 110.dp,
    cardHeight: Dp = 148.dp,
) {
    val accent = if (card.isModifier) NemeanGold else moldAccent(card.moldId?.family)
    val rarityColor = rarityBadgeColor(card.rarity)
    val artRes = externalCardDrawableRes(card)
    Surface(
        modifier = modifier
            .width(cardWidth)
            .height(cardHeight)
            .testTag("external_card_${card.uid}"),
        shape = RoundedCornerShape(14.dp),
        color = CardSurfaceHigh,
        border = BorderStroke(if (isSelected) 2.2.dp else 1.2.dp, if (isSelected) NemeanGold else accent.copy(alpha = 0.78f)),
        tonalElevation = 4.dp,
        onClick = onClick,
    ) {
        if (artRes != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = artRes),
                    contentDescription = card.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.88f), ObsidianVoid.copy(alpha = 0.96f))
                            )
                        ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp)
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianVoid.copy(alpha = 0.82f))
                            .border(0.8.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = card.moldId?.family?.code ?: "MOD",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(rarityColor)
                            .border(1.dp, ObsidianVoid.copy(alpha = 0.8f), CircleShape),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = card.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Porcelain,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = if (card.isModifier) "+${card.basePwr}" else "${card.basePwr}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFamily,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                        ),
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(accent.copy(alpha = 0.22f), CardSurface, ObsidianVoid.copy(alpha = 0.92f)))
                    )
                    .padding(8.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = card.moldId?.family?.code ?: "MOD",
                            style = MaterialTheme.typography.labelSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(rarityColor),
                        )
                    }

                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        if (card.isModifier) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = "Modificador", tint = NeutralViolet, modifier = Modifier.size(34.dp))
                        } else {
                            ArchetypeSigil(
                                modifier = Modifier.size(44.dp),
                                moldFamily = card.moldId?.family,
                                tint = Porcelain,
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = card.shortLabel,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 11.5.sp, color = Porcelain),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (card.isModifier) "+${card.basePwr}" else "${card.basePwr}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = MonoFamily,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SmallCounterPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = IvoryTextSoft(accent)),
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                color = accent,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
    }
}

private fun IvoryTextSoft(accent: Color): Color = Porcelain.copy(alpha = 0.78f)
