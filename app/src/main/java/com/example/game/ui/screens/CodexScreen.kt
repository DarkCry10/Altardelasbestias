package com.example.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.data.LoreCodex
import com.example.ui.theme.AltarGold
import com.example.ui.theme.AshText
import com.example.ui.theme.BloodCherry
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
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
fun CodexScreen() {
    var tabIndex by remember { mutableIntStateOf(0) }
    var opFilter by remember { mutableStateOf("TODOS") }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianVoid), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 680.dp)) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("Códice del Bestiario", style = MaterialTheme.typography.headlineLarge, color = Porcelain)
                Text(
                    "11 arquetipos cerrados · 55 pares binarios (28 X + 21 VS + 6 ≠)",
                    style = MaterialTheme.typography.bodySmall,
                    color = AshText,
                )
            }

            PrimaryTabRow(
                selectedTabIndex = tabIndex,
                containerColor = CardSurface,
                contentColor = NemeanGold,
            ) {
                Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Arquetipos") })
                Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("55 Pares") })
                Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text("Reglas & Prob.") })
            }

            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                when (tabIndex) {
                    0 -> {
                        items(LoreCodex.archetypes, key = { it.id }) { arch ->
                            val accent = if (arch.id.startsWith("M")) GlacialCyan else EmberRose
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = CardSurface,
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text("${arch.code} · ${arch.name}", style = MaterialTheme.typography.titleMedium, color = Porcelain)
                                        Text(arch.setLabel, style = MaterialTheme.typography.labelSmall.copy(color = accent, fontWeight = FontWeight.Bold))
                                    }
                                    Text(arch.subtitle, style = MaterialTheme.typography.labelLarge.copy(color = NemeanGold))
                                    Spacer(Modifier.height(6.dp))
                                    Text(arch.description, style = MaterialTheme.typography.bodySmall, color = Porcelain.copy(alpha = 0.88f))
                                    Spacer(Modifier.height(8.dp))
                                    Text("Termodinámica: ${arch.temperature}", style = MaterialTheme.typography.labelSmall, color = accent)
                                    Text("Canciones: ${arch.songs}", style = MaterialTheme.typography.labelSmall, color = AshText)
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("TODOS" to "Todos (55)", "X" to "X (28)", "VS" to "VS (21)", "≠" to "≠ (6)").forEach { (op, lbl) ->
                                    FilterChip(
                                        selected = opFilter == op,
                                        onClick = { opFilter = op },
                                        label = { Text(lbl) },
                                    )
                                }
                            }
                        }
                        val pairs = LoreCodex.allFiftyFivePairs.filter { opFilter == "TODOS" || it.operator == opFilter }
                        items(pairs) { pair ->
                            val color = when (pair.operator) {
                                "X" -> if (pair.status.contains("X*")) BloodCherry else GlacialCyan
                                "VS" -> AltarGold
                                else -> EmberRose
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CardSurface,
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            "${pair.left} ${pair.operator} ${pair.right}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Porcelain,
                                        )
                                        Text(
                                            pair.status,
                                            style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.Bold),
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(pair.summary, style = MaterialTheme.typography.bodySmall, color = AshText)
                                }
                            }
                        }
                    }

                    2 -> {
                        item {
                            Text(
                                "SEIS REGLAS CANÓNICAS INAMOVIBLES",
                                style = MaterialTheme.typography.labelMedium.copy(color = NemeanGold, fontWeight = FontWeight.Bold),
                            )
                        }
                        items(LoreCodex.canonicalRules, key = { it.number }) { r ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CardSurface,
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("${r.number}. ${r.title}", style = MaterialTheme.typography.titleSmall, color = Porcelain)
                                    Spacer(Modifier.height(4.dp))
                                    Text(r.detail, style = MaterialTheme.typography.bodySmall, color = Porcelain.copy(alpha = 0.85f))
                                }
                            }
                        }
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "PROBABILIDADES DE MANO INICIAL (HIPERGEOMÉTRICAS)",
                                style = MaterialTheme.typography.labelMedium.copy(color = SanctuaryEmerald, fontWeight = FontWeight.Bold),
                            )
                        }
                        items(LoreCodex.openingProbabilities) { p ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CardSurfaceHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.metric, style = MaterialTheme.typography.titleSmall, color = Porcelain)
                                        Text("${p.deck} · ${p.base}", style = MaterialTheme.typography.labelSmall, color = AshText)
                                    }
                                    Text(
                                        p.exact,
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily, color = GlacialCyan, fontWeight = FontWeight.Bold),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
