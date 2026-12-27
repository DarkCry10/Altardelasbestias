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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.audio.MusicUiState
import com.example.game.model.Avatar
import com.example.game.model.GameConfig
import com.example.game.model.GameFormat
import com.example.game.model.LadderMode
import com.example.game.model.PlayMode
import com.example.game.ui.components.MusicIconButton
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    config: GameConfig,
    onUpdateConfig: ((GameConfig) -> GameConfig) -> Unit,
    onStartMatch: () -> Unit,
    modifier: Modifier = Modifier,
    musicState: MusicUiState = MusicUiState(),
    onOpenMusic: () -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF140B16),
                        ObsidianVoid,
                        Color(0xFF0E0912),
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero Banner
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardSurface,
                    border = BorderStroke(
                        1.2.dp,
                        Brush.linearGradient(listOf(FireIceBlue.copy(alpha = 0.6f), AltarGold, BloodCherry.copy(alpha = 0.7f))),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(CrimsonWash.copy(alpha = 0.55f), DeepBlueWash.copy(alpha = 0.35f), CardSurface),
                                    radius = 520f,
                                )
                            )
                            .padding(22.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            // Fanned quartet of the 4 official avatar mask cards
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(118.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                val fan = listOf(
                                    Triple(R.drawable.card_ib_doggy, -87.dp, -14f),
                                    Triple(R.drawable.card_violet_kittens, -29.dp, -5f),
                                    Triple(R.drawable.card_dolly_leo, 29.dp, 5f),
                                    Triple(R.drawable.card_dcx_kitsune, 87.dp, 14f),
                                )
                                fan.forEachIndexed { idx, (res, dx, rot) ->
                                    val dy = if (idx == 1 || idx == 2) 0.dp else 9.dp
                                    Image(
                                        painter = painterResource(id = res),
                                        contentDescription = "Carta destacada de El Altar de las Bestias",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .offset(x = dx, y = dy)
                                            .width(74.dp)
                                            .height(99.dp)
                                            .graphicsLayer {
                                                rotationZ = rot
                                                shadowElevation = if (idx == 1 || idx == 2) 14f else 6f
                                            }
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(
                                                width = 1.2.dp,
                                                color = when (idx) {
                                                    0 -> FireIceBlue
                                                    1 -> Color(0xFF93C5FD)
                                                    2 -> AltarGold
                                                    else -> BloodCherry
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                            ),
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "EL ALTAR DE LAS BESTIAS",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    letterSpacing = 1.6.sp,
                                    color = Porcelain,
                                ),
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "HOJA CERRADA · MODO ASIMÉTRICO v3.0",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = NemeanGold,
                                    letterSpacing = 1.1.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                HeroStat("26", "El Altar (J1)", GlacialCyan)
                                HeroStat("30", "Externo (J2)", EmberRose)
                                HeroStat("55", "Pares (X/VS/≠)", NemeanGold)
                            }
                            Spacer(Modifier.height(18.dp))
                            Button(
                                onClick = onStartMatch,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BloodCherry,
                                    contentColor = Porcelain,
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("start_match_button"),
                            ) {
                                Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.size(8.dp))
                                Text(
                                    "INICIAR PARTIDA",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        letterSpacing = 1.0.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }
                        }
                        MusicIconButton(
                            musicState = musicState,
                            onClick = onOpenMusic,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 10.dp, y = (-10).dp),
                        )
                    }
                }
            }

            // Play Mode selector
            item {
                SectionCard(title = "Modo de Juego", subtitle = "Elige quién controla El Altar (J1) y El Mundo Externo (J2)") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PlayMode.entries.forEach { mode ->
                            val selected = config.playMode == mode
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) CrimsonWash.copy(alpha = 0.7f) else CardSurfaceHigh,
                                border = BorderStroke(
                                    if (selected) 1.5.dp else 1.dp,
                                    if (selected) EmberRose else HairlineBorder,
                                ),
                                onClick = { onUpdateConfig { it.copy(playMode = mode) } },
                                modifier = Modifier.fillMaxWidth().testTag("play_mode_${mode.name}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Icon(
                                        imageVector = when (mode) {
                                            PlayMode.VS_AI_J1 -> Icons.Outlined.Shield
                                            PlayMode.VS_AI_J2 -> Icons.Outlined.AutoAwesome
                                            PlayMode.PASS_AND_PLAY -> Icons.Outlined.People
                                        },
                                        contentDescription = null,
                                        tint = if (selected) NemeanGold else AshText,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(mode.label, style = MaterialTheme.typography.titleSmall, color = Porcelain)
                                        Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = AshText)
                                    }
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(NemeanGold),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Format & Ladder Configuration
            item {
                SectionCard(title = "Formato de Mazo y Escalera", subtitle = "Compatible con la Escalera Oficial v3.0 y la Plana v1.0") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GameFormat.entries.forEach { fmt ->
                            val selected = config.format == fmt
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateConfig { it.copy(format = fmt) } },
                                label = { Text("${fmt.label} (${fmt.j1Size}/${fmt.j2Size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepBlueWash,
                                    selectedLabelColor = GlacialCyan,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    selectedBorderColor = FireIceBlue,
                                    borderColor = HairlineBorder,
                                ),
                            )
                        }
                    }

                    if (config.format == GameFormat.SINGLE_AVATAR || config.format == GameFormat.BLITZ_PURE) {
                        Spacer(Modifier.height(10.dp))
                        Text("Avatar seleccionado:", style = MaterialTheme.typography.labelLarge, color = IvoryLabel)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Avatar.entries.forEach { av ->
                                FilterChip(
                                    selected = config.singleAvatarChoice == av,
                                    onClick = { onUpdateConfig { it.copy(singleAvatarChoice = av) } },
                                    label = { Text(av.displayName) },
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Escalera:", style = MaterialTheme.typography.labelLarge, color = IvoryLabel)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        LadderMode.entries.forEach { lm ->
                            val selected = config.ladderMode == lm
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) BronzeWash else CardSurfaceHigh,
                                border = BorderStroke(if (selected) 1.4.dp else 1.dp, if (selected) AltarGold else HairlineBorder),
                                onClick = { onUpdateConfig { it.copy(ladderMode = lm) } },
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(lm.label, style = MaterialTheme.typography.labelLarge, color = if (selected) NemeanGold else Porcelain)
                                    Text(lm.desc, style = MaterialTheme.typography.bodySmall, color = AshText, lineHeight = 14.sp)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Arranque garantizado", style = MaterialTheme.typography.titleSmall, color = Porcelain)
                            Text("Separa I.B. · Doggy en la mano inicial de J1", style = MaterialTheme.typography.bodySmall, color = AshText)
                        }
                        Switch(
                            checked = config.guaranteedDoggy,
                            onCheckedChange = { checked -> onUpdateConfig { it.copy(guaranteedDoggy = checked) } },
                            colors = SwitchDefaults.colors(checkedTrackColor = FireIceBlue),
                        )
                    }

                    if (config.format == GameFormat.ASYMMETRIC_V3 || config.format == GameFormat.PROTOTYPE_V1) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Umbral de Pira / Cold Law", style = MaterialTheme.typography.titleSmall, color = Porcelain)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(8 to "8 Estándar", 10 to "10 Largo").forEach { (limit, lbl) ->
                                    FilterChip(
                                        selected = config.pyreLimit == limit,
                                        onClick = { onUpdateConfig { it.copy(pyreLimit = limit) } },
                                        label = { Text(lbl) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

private val IvoryLabel = Porcelain.copy(alpha = 0.85f)

@Composable
private fun HeroStat(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = MonoFamily,
                color = color,
                fontWeight = FontWeight.Bold,
            ),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = AshText),
        )
    }
}

@Composable
fun SectionCard(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = Porcelain)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AshText)
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}
