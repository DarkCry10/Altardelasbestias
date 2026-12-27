package com.example.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.engine.SimulationResult
import com.example.game.model.GameConfig
import com.example.game.model.Side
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
import java.util.Locale

@Composable
fun SimulatorScreen(
    config: GameConfig,
    result: SimulationResult?,
    isRunning: Boolean,
    onRunSimulation: (Int) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize().background(ObsidianVoid), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text("Simulador de Balance v3.0", style = MaterialTheme.typography.headlineLarge, color = Porcelain)
                Text(
                    "Ejecuta partidas completas IA vs IA usando el motor real para contrastar la meta dialogada (~47 % J1 / ~34 % J2 / ~19 % R12).",
                    style = MaterialTheme.typography.bodySmall,
                    color = AshText,
                )
            }

            item {
                SectionCard(
                    title = "Configuración Activa",
                    subtitle = "${config.format.label} · ${config.ladderMode.label} · Pira máx. ${config.effectivePyreLimit}",
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onRunSimulation(300) },
                            enabled = !isRunning,
                            colors = ButtonDefaults.buttonColors(containerColor = BloodCherry, contentColor = Porcelain),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("run_sim_300_button"),
                        ) {
                            if (isRunning) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Porcelain)
                            } else {
                                Text("300 Partidas")
                            }
                        }
                        OutlinedButton(
                            onClick = { onRunSimulation(1000) },
                            enabled = !isRunning,
                            border = BorderStroke(1.dp, AltarGold),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("run_sim_1000_button"),
                        ) {
                            Text("1000 Partidas", color = NemeanGold)
                        }
                    }
                }
            }

            if (result != null) {
                item {
                    SectionCard(
                        title = "Resultados (${result.totalGames} partidas)",
                        subtitle = "Duración media: ${String.format(Locale.US, "%.1f", result.averageRounds)} rondas",
                    ) {
                        DistributionBar("El Altar (J1)", result.j1Percent, "Meta ~47%", GlacialCyan)
                        Spacer(Modifier.height(10.dp))
                        DistributionBar("Mundo Externo (J2)", result.j2Percent, "Meta ~34%", EmberRose)
                        Spacer(Modifier.height(10.dp))
                        DistributionBar("Desempate Ronda 12", result.r12Percent, "Meta ~19%", NemeanGold)
                    }
                }

                item {
                    SectionCard(title = "Desglose por Condición de Victoria") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            result.breakdown.entries
                                .sortedByDescending { it.value }
                                .forEach { (reason, count) ->
                                    val pct = count * 100f / result.totalGames
                                    val color = if (reason.winner == Side.J1_ALTAR) SanctuaryEmerald else EmberRose
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(CardSurfaceHigh, RoundedCornerShape(10.dp))
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(reason.title, style = MaterialTheme.typography.bodySmall, color = Porcelain, modifier = Modifier.weight(1f))
                                        Text(
                                            "$count (${String.format(Locale.US, "%.1f", pct)}%)",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily, color = color, fontWeight = FontWeight.Bold),
                                        )
                                    }
                                }
                        }
                    }
                }
            } else {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            androidx.compose.material3.Icon(
                                Icons.Outlined.Analytics,
                                contentDescription = null,
                                tint = NemeanGold,
                                modifier = Modifier.size(44.dp),
                            )
                            Spacer(Modifier.height(10.dp))
                            Text("Pulsa 300 o 1000 Partidas para auditar el balance real de esta configuración.", style = MaterialTheme.typography.bodyMedium, color = AshText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DistributionBar(label: String, percent: Float, target: String, color: Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = Porcelain)
            Text(
                "${String.format(Locale.US, "%.1f", percent)}% · $target",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily, color = color, fontWeight = FontWeight.Bold),
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (percent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = color,
            trackColor = CardSurfaceHigh,
        )
    }
}
