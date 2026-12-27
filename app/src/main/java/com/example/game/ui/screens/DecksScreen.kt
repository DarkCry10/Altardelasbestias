package com.example.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.data.CardCatalog
import com.example.game.model.AltarCard
import com.example.game.model.Avatar
import com.example.game.model.ExternalCard
import com.example.game.model.ModifierId
import com.example.game.model.MoldFamily
import com.example.game.model.MoldId
import com.example.game.ui.components.ArchetypeSigil
import com.example.game.ui.components.CardArtThumb
import com.example.game.ui.components.CardInspectDialog
import com.example.game.ui.components.ImageInspectDialog
import com.example.game.ui.components.MaskArtThumb
import com.example.game.ui.components.MoldArtThumb
import com.example.game.ui.components.avatarAccent
import com.example.game.ui.components.externalCardDrawableRes
import com.example.game.ui.components.maskCardDrawableRes
import com.example.game.ui.components.modifierCardDrawableRes
import com.example.game.ui.components.moldAccent
import com.example.game.ui.components.moldCardAllDrawableRes
import com.example.game.ui.components.moldCardDrawableRes
import com.example.game.ui.components.rarityBadgeColor
import com.example.game.ui.components.supportCardDrawableRes
import com.example.ui.theme.AltarGold
import com.example.ui.theme.AshText
import com.example.ui.theme.BloodCherry
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DecksScreen() {
    var tabIndex by remember { mutableIntStateOf(0) }
    var avatarFilter by remember { mutableStateOf<Avatar?>(null) }
    var moldFilter by remember { mutableStateOf<MoldFamily?>(null) }
    var galleryMode by remember { mutableStateOf(true) }
    var inspectedAltar by remember { mutableStateOf<AltarCard?>(null) }
    var inspectedExternal by remember { mutableStateOf<ExternalCard?>(null) }
    var inspectedChasisCaraB by remember { mutableStateOf<Boolean?>(null) }

    val j1Masks = remember { CardCatalog.allSixteenMasks() }
    val j1Supports = remember { CardCatalog.allTenSupports() }
    val j2DeckUnique = remember {
        CardCatalog.buildJ2Deck().distinctBy { it.moldId ?: it.modifierId }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianVoid), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 680.dp)) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("Mazos Cerrados v3.0", style = MaterialTheme.typography.headlineLarge, color = Porcelain)
                Text(
                    "J1: 26 cartas exactas (16+10) · J2: 30 cartas exactas (28+2)",
                    style = MaterialTheme.typography.bodySmall,
                    color = AshText,
                )
            }
            PrimaryTabRow(
                selectedTabIndex = tabIndex,
                containerColor = CardSurface,
                contentColor = NemeanGold,
            ) {
                Tab(
                    selected = tabIndex == 0,
                    onClick = { tabIndex = 0 },
                    text = { Text("El Altar (26)", fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.testTag("tab_deck_j1"),
                )
                Tab(
                    selected = tabIndex == 1,
                    onClick = { tabIndex = 1 },
                    text = { Text("Externo (30)", fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.testTag("tab_deck_j2"),
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                if (tabIndex == 0) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = avatarFilter == null,
                                    onClick = { avatarFilter = null },
                                    label = { Text("Todos (16+10)") },
                                )
                                Avatar.entries.forEach { av ->
                                    FilterChip(
                                        selected = avatarFilter == av,
                                        onClick = { avatarFilter = if (avatarFilter == av) null else av },
                                        label = { Text(av.displayName) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepBlueWash,
                                            selectedLabelColor = GlacialCyan,
                                        ),
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = galleryMode,
                                    onClick = { galleryMode = true },
                                    label = { Text("Galería de Cartas") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CardSurfaceHigh,
                                        selectedLabelColor = NemeanGold,
                                    ),
                                    modifier = Modifier.testTag("decks_view_gallery"),
                                )
                                FilterChip(
                                    selected = !galleryMode,
                                    onClick = { galleryMode = false },
                                    label = { Text("Vista Lista") },
                                    modifier = Modifier.testTag("decks_view_list"),
                                )
                            }
                        }
                    }
                    val shownMasks = j1Masks.filter { avatarFilter == null || it.avatar == avatarFilter }
                    if (galleryMode) {
                        val rows = shownMasks.chunked(2)
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEach { card ->
                                    MaskGalleryCard(
                                        card = card,
                                        onClick = { inspectedAltar = card },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        items(shownMasks, key = { it.uid }) { card ->
                            val delta = CardCatalog.maskPwrV2Delta[card.avatar to card.species] ?: 0
                            val deltaText = when {
                                delta > 0 -> "+$delta"
                                delta < 0 -> "$delta"
                                else -> "0"
                            }
                            DeckRowCard(
                                title = card.label,
                                subtitle = card.ruleSummary,
                                badge = "P${card.requiredStep(false)} · Δ$deltaText",
                                rightTop = "${card.basePwr}",
                                rightBottom = "PWR v3",
                                accent = avatarAccent(card.avatar),
                                avatar = card.avatar,
                                species = card.species,
                                artRes = maskCardDrawableRes(card.avatar, card.species),
                                moldFamily = null,
                                onClick = { inspectedAltar = card },
                            )
                        }
                    }
                    if (avatarFilter == null) {
                        item {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "SOPORTES TÁCTICOS (10 CARTAS · 1 COPIA C/U)",
                                style = MaterialTheme.typography.labelMedium.copy(color = SanctuaryEmerald, fontWeight = FontWeight.Bold),
                            )
                        }
                        if (galleryMode) {
                            val supportRows = j1Supports.chunked(2)
                            items(supportRows) { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    pair.forEach { card ->
                                        SupportGalleryCard(
                                            card = card,
                                            onClick = { inspectedAltar = card },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            items(j1Supports, key = { it.uid }) { card ->
                                DeckRowCard(
                                    title = card.label,
                                    subtitle = card.ruleSummary,
                                    badge = card.supportId?.category?.label ?: "Soporte",
                                    rightTop = "×1",
                                    rightBottom = "SOP",
                                    accent = SanctuaryEmerald,
                                    avatar = null,
                                    species = null,
                                    artRes = supportCardDrawableRes(card.supportId),
                                    moldFamily = null,
                                    onClick = { inspectedAltar = card },
                                )
                            }
                        }
                        item {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "CHASIS KITSUNE (2 CARAS · FUERA DEL MAZO)",
                                style = MaterialTheme.typography.labelMedium.copy(color = NemeanGold, fontWeight = FontWeight.Bold),
                            )
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ChasisGalleryCard(
                                    artRes = R.drawable.chasis_cara_a,
                                    title = "Cara A · Pin Escolar",
                                    badge = "CH-A",
                                    accent = GlacialCyan,
                                    onClick = { inspectedChasisCaraB = false },
                                    modifier = Modifier.weight(1f),
                                )
                                ChasisGalleryCard(
                                    artRes = R.drawable.chasis_cara_b,
                                    title = "Cara B · Cortafuegos",
                                    badge = "CH-B",
                                    accent = EmberRose,
                                    onClick = { inspectedChasisCaraB = true },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = moldFilter == null,
                                    onClick = { moldFilter = null },
                                    label = { Text("Todos (30)") },
                                )
                                MoldFamily.entries.forEach { fam ->
                                    FilterChip(
                                        selected = moldFilter == fam,
                                        onClick = { moldFilter = if (moldFilter == fam) null else fam },
                                        label = { Text(fam.shortName) },
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FilterChip(
                                    selected = galleryMode,
                                    onClick = { galleryMode = true },
                                    label = { Text("Galería de Cartas") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CardSurfaceHigh,
                                        selectedLabelColor = NemeanGold,
                                    ),
                                    modifier = Modifier.testTag("decks_j2_view_gallery"),
                                )
                                FilterChip(
                                    selected = !galleryMode,
                                    onClick = { galleryMode = false },
                                    label = { Text("Vista Lista") },
                                    modifier = Modifier.testTag("decks_j2_view_list"),
                                )
                            }
                            Text(
                                "Colección J2 completa: 21/21 moldes y 2/2 modificadores con arte oficial (29 ilustraciones; toca cartas ×2/×3 para ver artes alternos).",
                                style = MaterialTheme.typography.bodySmall,
                                color = AshText,
                            )
                        }
                    }
                    val shownJ2 = j2DeckUnique.filter { moldFilter == null || it.moldId?.family == moldFilter }
                    if (galleryMode) {
                        val rows = shownJ2.chunked(2)
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEach { card ->
                                    MoldGalleryCard(
                                        card = card,
                                        onClick = { inspectedExternal = card },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        items(shownJ2, key = { it.uid }) { card ->
                            val copies = card.moldId?.copies ?: 1
                            DeckRowCard(
                                title = card.label,
                                subtitle = card.ruleSummary,
                                badge = "${card.rarity.label} · ×$copies",
                                rightTop = if (card.isModifier) "+${card.basePwr}" else "${card.basePwr}",
                                rightBottom = if (card.isModifier) "MOD" else "PWR",
                                accent = if (card.isModifier) NemeanGold else moldAccent(card.moldId?.family),
                                avatar = null,
                                species = null,
                                artRes = externalCardDrawableRes(card),
                                moldFamily = card.moldId?.family,
                                onClick = { inspectedExternal = card },
                            )
                        }
                    }
                }
            }
        }
    }

    CardInspectDialog(
        altarCard = inspectedAltar,
        externalCard = inspectedExternal,
        onDismiss = {
            inspectedAltar = null
            inspectedExternal = null
        },
    )

    inspectedChasisCaraB?.let { isCaraB ->
        ImageInspectDialog(
            artRes = if (isCaraB) R.drawable.chasis_cara_b else R.drawable.chasis_cara_a,
            title = if (isCaraB) "Chasis Kitsune · Cara B" else "Chasis Kitsune · Cara A",
            subtitle = if (isCaraB) "CH-B · Cortafuegos Ejecutivo" else "CH-A · LuckyCharm (Pin Escolar)",
            rule = if (isCaraB) {
                "Habilita en mesa las 4 máscaras DCX (9100–9900). Vulnerable a Anomalías X* (shaking GLASS y °Nemean Skin → Pira) y Deshielo de °Bear (colapsa al 2.º). Reconciliación voluntaria: 2 mano → Descarte (vuelve a Cara A)."
            } else {
                "Activa desde Turno 1. Habilita Peluche Leo y Victoria B (Ucronía LuckyCharm con I.B. · Panthera leo sin Burn the heaven). Voltea a Cara B con: (a) 3+ en Pira, (b) Burn the heaven, o (c) Apagar el Llanto (2 mano → Pira)."
            },
            accent = if (isCaraB) BloodCherry else FireIceBlue,
            onDismiss = { inspectedChasisCaraB = null },
        )
    }
}

@Composable
private fun MaskGalleryCard(
    card: AltarCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = avatarAccent(card.avatar)
    val artRes = maskCardDrawableRes(card.avatar, card.species)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.75f)),
        onClick = onClick,
        modifier = modifier.testTag("gallery_card_${card.uid}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f),
            ) {
                if (artRes != null) {
                    Image(
                        painter = painterResource(id = artRes),
                        contentDescription = card.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(ObsidianVoid.copy(alpha = 0.85f))
                        .border(0.8.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "${card.basePwr}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFamily,
                            color = NemeanGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        ),
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(CardSurface, accent.copy(alpha = 0.14f))))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = card.shortLabel,
                    style = MaterialTheme.typography.labelLarge.copy(color = Porcelain, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "P${card.requiredStep(false)}",
                    style = MaterialTheme.typography.labelSmall.copy(color = accent, fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
private fun SupportGalleryCard(
    card: AltarCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val artRes = supportCardDrawableRes(card.supportId)
    val accent = SanctuaryEmerald
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.75f)),
        onClick = onClick,
        modifier = modifier.testTag("gallery_support_${card.uid}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.2f), CardSurfaceHigh, ObsidianVoid))),
                contentAlignment = Alignment.Center,
            ) {
                if (artRes != null) {
                    Image(
                        painter = painterResource(id = artRes),
                        contentDescription = card.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    ArchetypeSigil(modifier = Modifier.size(48.dp), tint = accent)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(ObsidianVoid.copy(alpha = 0.85f))
                        .border(0.8.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "SOP",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFamily,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        ),
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(CardSurface, accent.copy(alpha = 0.14f))))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = card.label,
                    style = MaterialTheme.typography.labelLarge.copy(color = Porcelain, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "×1",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFamily,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
    }
}

@Composable
private fun ChasisGalleryCard(
    @androidx.annotation.DrawableRes artRes: Int,
    title: String,
    badge: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.3.dp, accent.copy(alpha = 0.8f)),
        onClick = onClick,
        modifier = modifier.testTag("gallery_chasis_$badge"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f),
            ) {
                Image(
                    painter = painterResource(id = artRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(ObsidianVoid.copy(alpha = 0.85f))
                        .border(0.8.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFamily,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        ),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(color = Porcelain, fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(CardSurface, accent.copy(alpha = 0.14f))))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun MoldGalleryCard(
    card: ExternalCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (card.isModifier) NemeanGold else moldAccent(card.moldId?.family)
    val artRes = externalCardDrawableRes(card)
    val artCount = if (!card.isModifier) moldCardAllDrawableRes(card.moldId).size else 0
    val copies = card.moldId?.copies ?: 1
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.75f)),
        onClick = onClick,
        modifier = modifier.testTag("gallery_mold_${card.uid}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.2f), CardSurfaceHigh, ObsidianVoid))),
                contentAlignment = Alignment.Center,
            ) {
                if (artRes != null) {
                    Image(
                        painter = painterResource(id = artRes),
                        contentDescription = card.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ArchetypeSigil(
                            modifier = Modifier.size(56.dp),
                            moldFamily = card.moldId?.family,
                            tint = accent.copy(alpha = 0.9f),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (card.isModifier) "MODIFICADOR" else "SIN ARTE",
                            style = MaterialTheme.typography.labelSmall.copy(color = AshText, fontSize = 9.sp),
                        )
                    }
                }
                if (artCount > 1) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianVoid.copy(alpha = 0.85f))
                            .border(0.8.dp, NemeanGold.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "$artCount artes",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = NemeanGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                            ),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(ObsidianVoid.copy(alpha = 0.85f))
                        .border(0.8.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = if (card.isModifier) "+${card.basePwr}" else "${card.basePwr}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFamily,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        ),
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(CardSurface, accent.copy(alpha = 0.14f))))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = card.shortLabel,
                    style = MaterialTheme.typography.labelLarge.copy(color = Porcelain, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "×$copies",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFamily,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
    }
}

@Composable
private fun DeckRowCard(
    title: String,
    subtitle: String,
    badge: String,
    rightTop: String,
    rightBottom: String,
    accent: Color,
    avatar: Avatar?,
    species: com.example.game.model.MaskSpecies?,
    @androidx.annotation.DrawableRes artRes: Int?,
    moldFamily: MoldFamily?,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when {
                artRes != null -> {
                    CardArtThumb(
                        artRes = artRes,
                        contentDescription = title,
                        accent = accent,
                        modifier = Modifier.width(46.dp).height(62.dp),
                    )
                }
                avatar != null && species != null -> {
                    MaskArtThumb(
                        avatar = avatar,
                        species = species,
                        contentDescription = title,
                        modifier = Modifier.width(46.dp).height(62.dp),
                        accent = accent,
                    )
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(accent.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        ArchetypeSigil(
                            modifier = Modifier.size(28.dp),
                            species = species,
                            moldFamily = moldFamily,
                            tint = accent,
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = Porcelain, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(badge, style = MaterialTheme.typography.labelSmall.copy(color = accent, fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AshText, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    rightTop,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFamily, color = Porcelain, fontWeight = FontWeight.Bold),
                )
                Text(rightBottom, style = MaterialTheme.typography.labelSmall.copy(color = AshText, fontSize = 9.sp))
            }
        }
    }
}
