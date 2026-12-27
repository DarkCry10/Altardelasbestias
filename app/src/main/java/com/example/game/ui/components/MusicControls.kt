package com.example.game.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.MusicOff
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.audio.MusicTrack
import com.example.game.audio.MusicUiState
import com.example.ui.theme.AltarGold
import com.example.ui.theme.AshText
import com.example.ui.theme.BloodCherry
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CrimsonWash
import com.example.ui.theme.DeepBlueWash
import com.example.ui.theme.EmberRose
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MonoFamily
import com.example.ui.theme.NemeanGold
import com.example.ui.theme.Porcelain
import kotlin.math.roundToInt

@Composable
fun MusicIconButton(
    musicState: MusicUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon = when {
        musicState.isMuted -> Icons.AutoMirrored.Outlined.VolumeOff
        musicState.isPlaying -> Icons.Filled.GraphicEq
        else -> Icons.Outlined.MusicOff
    }
    val tint = when {
        musicState.isMuted -> EmberRose
        musicState.isPlaying -> NemeanGold
        else -> AshText
    }
    IconButton(
        onClick = onClick,
        modifier = modifier.testTag("music_controls_button"),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Controles de música",
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
fun MusicControlDialog(
    musicState: MusicUiState,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleMute: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onSelectTrack: (MusicTrack) -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardSurface,
            border = BorderStroke(1.2.dp, Brush.linearGradient(listOf(AltarGold.copy(alpha = 0.8f), BloodCherry.copy(alpha = 0.7f)))),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Banda Sonora del Altar",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Porcelain,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = "${musicState.tracks.size} pistas · " +
                                if (musicState.shuffleEnabled) "rotación intercalada" else "orden secuencial",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AshText,
                                fontFamily = MonoFamily,
                            ),
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_music_dialog"),
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Cerrar controles de música", tint = AshText)
                    }
                }

                // Now Playing Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurfaceHigh,
                    border = BorderStroke(1.dp, AltarGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(CrimsonWash.copy(alpha = 0.45f), DeepBlueWash.copy(alpha = 0.3f), Color.Transparent),
                                ),
                            )
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val statusLabel = when {
                            musicState.isMuted -> "SILENCIADO"
                            musicState.isPlaying -> "REPRODUCIENDO"
                            else -> "EN PAUSA"
                        }
                        val statusColor = when {
                            musicState.isMuted -> EmberRose
                            musicState.isPlaying -> NemeanGold
                            else -> AshText
                        }
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = statusColor,
                                fontFamily = MonoFamily,
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = musicState.currentTrack?.title ?: "Sin pista",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Porcelain,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(10.dp))

                        // Transport controls
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            IconButton(
                                onClick = onToggleShuffle,
                                modifier = Modifier.testTag("music_shuffle_button"),
                            ) {
                                Icon(
                                    imageVector = if (musicState.shuffleEnabled) Icons.Outlined.Shuffle else Icons.Outlined.Repeat,
                                    contentDescription = if (musicState.shuffleEnabled) "Rotación aleatoria activa" else "Orden secuencial activo",
                                    tint = if (musicState.shuffleEnabled) NemeanGold else AshText,
                                )
                            }
                            IconButton(
                                onClick = onPrevious,
                                modifier = Modifier.testTag("music_prev_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SkipPrevious,
                                    contentDescription = "Canción anterior",
                                    tint = Porcelain,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = BloodCherry,
                                border = BorderStroke(1.dp, AltarGold.copy(alpha = 0.65f)),
                                onClick = onTogglePlayPause,
                                modifier = Modifier
                                    .size(52.dp)
                                    .testTag("music_play_pause_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (musicState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (musicState.isPlaying) "Pausar música" else "Reproducir música",
                                        tint = Porcelain,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }
                            IconButton(
                                onClick = onNext,
                                modifier = Modifier.testTag("music_next_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SkipNext,
                                    contentDescription = "Siguiente canción",
                                    tint = Porcelain,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            IconButton(
                                onClick = onToggleMute,
                                modifier = Modifier.testTag("music_mute_button"),
                            ) {
                                Icon(
                                    imageVector = if (musicState.isMuted) Icons.AutoMirrored.Outlined.VolumeOff else Icons.AutoMirrored.Outlined.VolumeUp,
                                    contentDescription = if (musicState.isMuted) "Activar sonido" else "Silenciar música",
                                    tint = if (musicState.isMuted) EmberRose else Porcelain,
                                )
                            }
                        }
                    }
                }

                // Volume Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "VOL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = AshText,
                            fontFamily = MonoFamily,
                            letterSpacing = 0.8.sp,
                        ),
                    )
                    Slider(
                        value = if (musicState.isMuted) 0f else musicState.volume,
                        onValueChange = onVolumeChange,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = NemeanGold,
                            activeTrackColor = NemeanGold,
                            inactiveTrackColor = HairlineBorder,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("music_volume_slider"),
                    )
                    val pct = if (musicState.isMuted) 0 else (musicState.volume * 100f).roundToInt()
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (musicState.isMuted) EmberRose else Porcelain,
                            fontFamily = MonoFamily,
                        ),
                        modifier = Modifier.width(38.dp),
                    )
                }

                HorizontalDivider(color = HairlineBorder)

                // Playlist
                Text(
                    text = "LISTA DE CANCIONES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = AshText,
                        fontFamily = MonoFamily,
                        letterSpacing = 1.sp,
                    ),
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    itemsIndexed(musicState.tracks, key = { _, t -> t.resId }) { index, track ->
                        val isCurrent = track == musicState.currentTrack
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isCurrent) CrimsonWash.copy(alpha = 0.55f) else Color.Transparent)
                                .clickable { onSelectTrack(track) }
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .testTag("music_track_item_$index"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (isCurrent && musicState.isPlaying) Icons.Filled.GraphicEq else Icons.Outlined.MusicNote,
                                contentDescription = null,
                                tint = if (isCurrent) NemeanGold else AshText,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "%02d".format(index + 1),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isCurrent) NemeanGold else AshText,
                                    fontFamily = MonoFamily,
                                ),
                            )
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (isCurrent) Porcelain else AshText,
                                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}
