package com.example.game.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.game.model.AltarCard
import com.example.game.model.ClashOutcome
import com.example.game.model.ClashReport
import com.example.game.model.ExternalCard
import com.example.game.model.GameLogEntry
import com.example.game.model.PendingFirewallPrompt
import com.example.game.model.Side
import com.example.game.model.WinnerReason
import com.example.game.ui.MultiPickMode
import com.example.ui.theme.AltarGold
import com.example.ui.theme.AshText
import com.example.ui.theme.BloodCherry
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
import com.example.ui.theme.SanctuaryEmerald

@Composable
fun ClashBannerOverlay(
    clash: ClashReport?,
    visible: Boolean,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible && clash != null,
        enter = fadeIn() + scaleIn(initialScale = 0.92f),
        exit = fadeOut(),
    ) {
        if (clash != null) {
            val accent = when (clash.outcome) {
                ClashOutcome.MASK_WINS, ClashOutcome.LUCKY_CHARM_WIN, ClashOutcome.TASTE_BEER_LUCKY_2T -> AltarGold
                ClashOutcome.AUTO_ANNIHILATE_MASK, ClashOutcome.MOLD_WINS, ClashOutcome.DESHIELO_NULLIFY -> BloodCherry
                ClashOutcome.DRAW, ClashOutcome.ROSTRO_VISIBLE, ClashOutcome.DESHIELO_PROTECT, ClashOutcome.WOLF_FLEES -> GlacialCyan
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianVoid.copy(alpha = 0.62f))
                    .padding(20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CardSurface,
                    border = BorderStroke(1.8.dp, accent),
                    modifier = Modifier.fillMaxWidth().testTag("clash_banner"),
                ) {
                    Column(
                        modifier = Modifier
                            .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.22f), CardSurface)))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .background(accent.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = clash.badge,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = clash.headline,
                            style = MaterialTheme.typography.headlineMedium.copy(color = Porcelain),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                MaskArtThumb(
                                    avatar = clash.maskCard.avatar,
                                    species = clash.maskCard.species,
                                    contentDescription = clash.maskCard.label,
                                    modifier = Modifier.width(56.dp).height(74.dp),
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(clash.maskCard.shortLabel, style = MaterialTheme.typography.titleSmall, color = Porcelain)
                                Text(
                                    "${clash.maskEffectivePwr}",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontFamily = MonoFamily,
                                        color = avatarAccent(clash.maskCard.avatar),
                                    ),
                                )
                            }
                            Text(
                                "VS",
                                style = MaterialTheme.typography.headlineMedium.copy(color = AshText),
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                MoldArtThumb(
                                    moldId = clash.moldCard.moldId,
                                    uid = clash.moldCard.uid,
                                    contentDescription = clash.moldCard.label,
                                    modifier = Modifier.width(56.dp).height(74.dp),
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(clash.moldCard.shortLabel, style = MaterialTheme.typography.titleSmall, color = Porcelain)
                                Text(
                                    "${clash.moldEffectivePwr}",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontFamily = MonoFamily,
                                        color = moldAccent(clash.moldCard.moldId?.family),
                                    ),
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = clash.detail,
                            style = MaterialTheme.typography.bodyMedium.copy(color = Porcelain.copy(alpha = 0.85f)),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianVoid),
                            modifier = Modifier.fillMaxWidth().testTag("dismiss_clash_button"),
                        ) {
                            Text("Continuar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FirewallPromptDialog(
    prompt: PendingFirewallPrompt,
    j1Hand: List<AltarCard>,
    onSacrifice: (String) -> Unit,
    onDecline: () -> Unit,
) {
    Dialog(onDismissRequest = onDecline) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardSurface,
            border = BorderStroke(1.8.dp, BloodCherry),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Shield, contentDescription = null, tint = EmberRose)
                    Text("Cortafuegos DCX en Mano", style = MaterialTheme.typography.headlineMedium, color = Porcelain)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "${prompt.attackingMold.label} amenaza a ${prompt.targetMask.label} (${prompt.penaltyDescription}).\n" +
                        "Elige 1 carta de tu mano para enviar a la Pira y anular el castigo por completo (empate neutro):",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Porcelain.copy(alpha = 0.85f),
                )
                Spacer(Modifier.height(12.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 220.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(j1Hand, key = { it.uid }) { card ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CardSurfaceHigh,
                            border = BorderStroke(1.dp, HairlineBorder),
                            onClick = { onSacrifice(card.uid) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val thumbRes = altarCardDrawableRes(card)
                                if (thumbRes != null) {
                                    CardArtThumb(
                                        artRes = thumbRes,
                                        contentDescription = card.label,
                                        accent = if (card.isMask) avatarAccent(card.avatar) else SanctuaryEmerald,
                                        modifier = Modifier.width(30.dp).height(40.dp),
                                    )
                                }
                                Text(card.label, style = MaterialTheme.typography.titleSmall, color = Porcelain, modifier = Modifier.weight(1f))
                                Text(
                                    if (card.isMask) "${card.basePwr}" else "SOP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmberRose,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onDecline,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, AshText),
                ) {
                    Text("Recibir castigo de °Hunter", color = AshText)
                }
            }
        }
    }
}

@Composable
fun MultiPickDialog(
    mode: MultiPickMode,
    hand: List<AltarCard>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val needed = if (mode == MultiPickMode.HUIDA_FISICA) 1 else 2
    val title = when (mode) {
        MultiPickMode.APAGAR_LLANTO -> "Apagar el Llanto"
        MultiPickMode.RECONCILIACION -> "Reconciliación Voluntaria"
        MultiPickMode.HUIDA_FISICA -> "Huida Física"
    }
    val subtitle = when (mode) {
        MultiPickMode.APAGAR_LLANTO -> "Envía 2 cartas de tu mano a la Pira para voltear el Chasis a Cara B (DCX)."
        MultiPickMode.RECONCILIACION -> "Envía 2 cartas al Descarte reciclable para volver a Cara A sin sumar colapso."
        MultiPickMode.HUIDA_FISICA -> "Envía 1 carta a la Pira para romper el bloqueo de Locked Door (J2 roba 1)."
    }

    Dialog(onDismissRequest = onCancel) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardSurface,
            border = BorderStroke(1.5.dp, AltarGold),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(title, style = MaterialTheme.typography.headlineMedium, color = Porcelain)
                Spacer(Modifier.height(6.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Porcelain.copy(alpha = 0.85f))
                Spacer(Modifier.height(10.dp))
                Text(
                    "Seleccionadas: ${selected.size}/$needed",
                    style = MaterialTheme.typography.labelMedium,
                    color = NemeanGold,
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 220.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(hand, key = { it.uid }) { card ->
                        val isSel = card.uid in selected
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) CrimsonWash else CardSurfaceHigh,
                            border = BorderStroke(if (isSel) 1.6.dp else 1.dp, if (isSel) NemeanGold else HairlineBorder),
                            onClick = { onToggle(card.uid) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val thumbRes = altarCardDrawableRes(card)
                                if (thumbRes != null) {
                                    CardArtThumb(
                                        artRes = thumbRes,
                                        contentDescription = card.label,
                                        accent = if (card.isMask) avatarAccent(card.avatar) else SanctuaryEmerald,
                                        modifier = Modifier.width(30.dp).height(40.dp),
                                    )
                                }
                                Text(card.label, style = MaterialTheme.typography.titleSmall, color = Porcelain, modifier = Modifier.weight(1f))
                                Text(
                                    if (isSel) "✓" else if (card.isMask) "${card.basePwr}" else "SOP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSel) NemeanGold else AshText,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                        Text("Cancelar", color = AshText)
                    }
                    Button(
                        onClick = onConfirm,
                        enabled = selected.size == needed,
                        colors = ButtonDefaults.buttonColors(containerColor = BloodCherry, contentColor = Porcelain),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Confirmar")
                    }
                }
            }
        }
    }
}

@Composable
fun CardInspectDialog(
    altarCard: AltarCard?,
    externalCard: ExternalCard?,
    onDismiss: () -> Unit,
) {
    if (altarCard == null && externalCard == null) return
    Dialog(onDismissRequest = onDismiss) {
        val accent = altarCard?.let { if (it.isMask) avatarAccent(it.avatar) else SanctuaryEmerald }
            ?: if (externalCard?.isModifier == true) NemeanGold else moldAccent(externalCard?.moldId?.family)
        val moldAllArts = remember(externalCard?.moldId) {
            if (externalCard != null && !externalCard.isModifier) moldCardAllDrawableRes(externalCard.moldId) else emptyList()
        }
        val initialArtRes = when {
            altarCard != null -> altarCardDrawableRes(altarCard)
            externalCard != null -> externalCardDrawableRes(externalCard)
            else -> null
        }
        var selectedVariantIdx by remember(externalCard?.uid, altarCard?.uid) {
            mutableIntStateOf(
                if (initialArtRes != null && moldAllArts.isNotEmpty()) {
                    moldAllArts.indexOf(initialArtRes).coerceAtLeast(0)
                } else 0
            )
        }
        val artRes = if (moldAllArts.isNotEmpty()) moldAllArts[selectedVariantIdx.coerceIn(0, moldAllArts.lastIndex)] else initialArtRes
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardSurface,
            border = BorderStroke(1.6.dp, accent),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (artRes != null) {
                    Image(
                        painter = painterResource(id = artRes),
                        contentDescription = altarCard?.label ?: externalCard?.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 260.dp)
                            .aspectRatio(3f / 4f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.4.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(14.dp)),
                    )
                    if (moldAllArts.size > 1) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            moldAllArts.forEachIndexed { idx, resId ->
                                val isActive = idx == selectedVariantIdx
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isActive) accent.copy(alpha = 0.2f) else CardSurfaceHigh,
                                    border = BorderStroke(
                                        width = if (isActive) 1.8.dp else 1.dp,
                                        color = if (isActive) NemeanGold else HairlineBorder,
                                    ),
                                    onClick = { selectedVariantIdx = idx },
                                    modifier = Modifier.testTag("inspect_variant_${idx + 1}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(id = resId),
                                            contentDescription = "Arte ${idx + 1}",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .width(22.dp)
                                                .height(30.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                        )
                                        Text(
                                            text = "${idx + 1}/${moldAllArts.size}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = MonoFamily,
                                                color = if (isActive) NemeanGold else AshText,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    ArchetypeSigil(
                        modifier = Modifier.size(64.dp),
                        species = altarCard?.species,
                        moldFamily = externalCard?.moldId?.family,
                        tint = accent,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = altarCard?.label ?: externalCard?.label ?: "",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Porcelain,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                val pwrText = when {
                    altarCard != null && altarCard.isMask -> "${altarCard.basePwr} PWR · ${altarCard.avatar?.displayName}"
                    altarCard != null -> altarCard.supportId?.category?.label ?: "Soporte"
                    externalCard != null && externalCard.isModifier -> "+${externalCard.basePwr} PWR · Modificador"
                    externalCard != null -> "${externalCard.basePwr} PWR · ${externalCard.rarity.label}"
                    else -> ""
                }
                Text(
                    text = pwrText,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFamily, color = accent),
                )
                if (externalCard?.moldId != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = externalCard.moldId.eraOrigin,
                        style = MaterialTheme.typography.bodySmall,
                        color = AshText,
                    )
                }
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = altarCard?.ruleSummary ?: externalCard?.ruleSummary ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Porcelain.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianVoid),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Cerrar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ImageInspectDialog(
    @androidx.annotation.DrawableRes artRes: Int,
    title: String,
    subtitle: String,
    rule: String,
    accent: Color,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardSurface,
            border = BorderStroke(1.6.dp, accent),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(id = artRes),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 260.dp)
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.4.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(14.dp)),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Porcelain,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFamily, color = accent),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = rule,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Porcelain.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianVoid),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Cerrar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun VictoryOverlay(
    reason: WinnerReason,
    round: Int,
    pyreCount: Int,
    pyreLimit: Int,
    resets: Int,
    collapses: Int,
    onRematch: () -> Unit,
    onHome: () -> Unit,
) {
    val isJ1 = reason.winner == Side.J1_ALTAR
    val accent = if (isJ1) AltarGold else BloodCherry
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.86f))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = CardSurface,
            border = BorderStroke(2.dp, accent),
            modifier = Modifier.fillMaxWidth().testTag("victory_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.24f), CardSurface)))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = if (isJ1) Icons.Outlined.EmojiEvents else Icons.Outlined.LocalFireDepartment,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(54.dp),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (isJ1) "GANA EL ALTAR (J1)" else "GANA MUNDO EXTERNO (J2)",
                    style = MaterialTheme.typography.labelMedium.copy(color = accent, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = reason.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Porcelain,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = reason.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Porcelain.copy(alpha = 0.84f),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    SmallCounterPill("Ronda", "$round/12", GlacialCyan)
                    SmallCounterPill("Pira", "$pyreCount/$pyreLimit", EmberRose)
                    SmallCounterPill("Rein.", "$resets/3", NemeanGold)
                    SmallCounterPill("Col.", "$collapses/2", BloodCherry)
                }
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = onRematch,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianVoid),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("rematch_button"),
                ) {
                    Text("Nueva Partida", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) {
                    Text("Volver al Menú Principal", color = AshText)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CombatLogSheet(
    logs: List<GameLogEntry>,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp).padding(bottom = 24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Registro de Mesa", style = MaterialTheme.typography.headlineMedium, color = Porcelain)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Cerrar registro", tint = AshText)
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(logs.reversed()) { entry ->
                    val accent = when (entry.accent) {
                        Side.J1_ALTAR -> GlacialCyan
                        Side.J2_EXTERNO -> EmberRose
                        null -> AltarGold
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CardSurfaceHigh, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            "R${entry.round}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily, color = AshText),
                        )
                        Column {
                            Text(
                                entry.tag,
                                style = MaterialTheme.typography.labelSmall.copy(color = accent, fontWeight = FontWeight.Bold),
                            )
                            Text(
                                entry.message,
                                style = MaterialTheme.typography.bodySmall.copy(color = Porcelain.copy(alpha = 0.88f)),
                            )
                        }
                    }
                }
            }
        }
    }
}
