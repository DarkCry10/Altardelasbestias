package com.example.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.CardCatalog
import com.example.game.data.CellTone
import com.example.game.data.MatrixCell
import com.example.game.data.ResolutionMatrix
import com.example.game.model.Avatar
import com.example.game.model.MaskSpecies
import com.example.game.model.MoldId
import com.example.game.ui.components.MaskArtThumb
import com.example.game.ui.components.MoldArtThumb
import com.example.game.ui.components.avatarAccent
import com.example.game.ui.components.moldAccent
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatrixScreen() {
    var tabIndex by remember { mutableIntStateOf(0) }
    var selectedDetail by remember { mutableStateOf<Triple<String, String, MatrixCell>?>(null) }
    val masks = remember { CardCatalog.allSixteenMasks() }
    val molds = if (tabIndex == 0) CardCatalog.tableAMolds else CardCatalog.tableBMolds

    Box(modifier = Modifier.fillMaxSize().background(ObsidianVoid), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 860.dp)) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("Matriz de Resolución v3.0", style = MaterialTheme.typography.headlineLarge, color = Porcelain)
                Text(
                    "Toca cualquier celda para leer su regla exacta (16 máscaras × 21 variantes).",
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
                    onClick = { tabIndex = 0; selectedDetail = null },
                    text = { Text("Tabla A · Menores (10)") },
                )
                Tab(
                    selected = tabIndex == 1,
                    onClick = { tabIndex = 1; selectedDetail = null },
                    text = { Text("Tabla B · Colosos (11)") },
                )
            }

            // Legend
            FlowRow(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LegendChip("G · Gana J1", SanctuaryEmerald)
                LegendChip("P · Gana J2", EmberRose)
                LegendChip("E · Empate/Inm.", GlacialCyan)
                LegendChip("X* · Pira Directa", BloodCherry)
                LegendChip("Especial", NemeanGold)
            }

            // Selected Cell Detail Banner
            selectedDetail?.let { (mLabel, moldLabel, cell) ->
                val accent = toneColor(cell.tone)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.4.dp, accent),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("$mLabel vs $moldLabel", style = MaterialTheme.typography.titleSmall, color = Porcelain)
                            Text(
                                cell.code,
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily, color = accent, fontWeight = FontWeight.Bold),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(cell.explanation, style = MaterialTheme.typography.bodySmall, color = Porcelain.copy(alpha = 0.88f))
                    }
                }
            }

            val hScroll = rememberScrollState()
            val vScroll = rememberScrollState()

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .verticalScroll(vScroll)
                    .horizontalScroll(hScroll),
            ) {
                // Header Row
                Row {
                    Box(
                        modifier = Modifier
                            .width(126.dp)
                            .height(68.dp)
                            .background(CardSurfaceHigh, RoundedCornerShape(topStart = 10.dp))
                            .border(0.5.dp, HairlineBorder)
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text("Máscara", style = MaterialTheme.typography.labelSmall.copy(color = NemeanGold, fontWeight = FontWeight.Bold))
                    }
                    molds.forEach { mold ->
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(68.dp)
                                .background(CardSurfaceHigh)
                                .border(0.5.dp, HairlineBorder)
                                .padding(horizontal = 2.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                MoldArtThumb(
                                    moldId = mold,
                                    uid = null,
                                    contentDescription = mold.shortLabel,
                                    modifier = Modifier.width(24.dp).height(32.dp),
                                    accent = moldAccent(mold.family),
                                )
                                Text(
                                    mold.shortLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(color = Porcelain, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "${mold.pwr}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily, color = AshText, fontSize = 8.sp),
                                )
                            }
                        }
                    }
                }

                // Data Rows
                masks.forEach { mask ->
                    val av = mask.avatar ?: Avatar.IB
                    val sp = mask.species ?: MaskSpecies.DOGGY
                    Row {
                        Row(
                            modifier = Modifier
                                .width(126.dp)
                                .height(48.dp)
                                .background(CardSurface)
                                .border(0.5.dp, HairlineBorder)
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MaskArtThumb(
                                avatar = av,
                                species = sp,
                                contentDescription = mask.label,
                                modifier = Modifier.width(24.dp).height(32.dp),
                            )
                            Column {
                                Text(
                                    mask.shortLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(color = avatarAccent(av), fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                                    maxLines = 1,
                                )
                                Text(
                                    "${mask.basePwr}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily, color = AshText, fontSize = 8.5.sp),
                                )
                            }
                        }
                        molds.forEach { mold ->
                            val cell = remember(av, sp, mold) { ResolutionMatrix.matrixCell(av, sp, mold) }
                            val c = toneColor(cell.tone)
                            Box(
                                modifier = Modifier
                                    .width(64.dp)
                                    .height(48.dp)
                                    .background(c.copy(alpha = 0.16f))
                                    .border(0.5.dp, HairlineBorder)
                                    .clickable {
                                        selectedDetail = Triple(mask.shortLabel, mold.shortLabel, cell)
                                    }
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = cell.code,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = MonoFamily,
                                        color = c,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.5.sp,
                                    ),
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    lineHeight = 10.sp,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

private fun toneColor(tone: CellTone): Color = when (tone) {
    CellTone.WIN_J1 -> SanctuaryEmerald
    CellTone.WIN_J2 -> EmberRose
    CellTone.DRAW -> GlacialCyan
    CellTone.ANOMALY -> BloodCherry
    CellTone.SPECIAL -> NemeanGold
}

@Composable
private fun LegendChip(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = color, fontSize = 9.5.sp))
    }
}
