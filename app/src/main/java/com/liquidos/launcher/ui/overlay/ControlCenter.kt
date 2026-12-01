package com.liquidos.launcher.ui.overlay

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.liquidos.launcher.ui.components.LiquidGlassSurface
import com.liquidos.launcher.ui.theme.LiquidColors
import com.liquidos.launcher.ui.theme.LiquidTypography
import kotlin.math.roundToInt

@Composable
fun ControlCenterOverlay(
    specularOffset: Offset,
    onFallbackDimmerChange: (Float) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    var editTileSizeMode by remember { mutableStateOf(false) }

    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    val vibrator = remember(context) {
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    var brightness by remember { mutableFloatStateOf(0.75f) }
    var volume by remember {
        val max = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
        val cur = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 8
        mutableFloatStateOf(cur.toFloat() / max.toFloat())
    }
    var lastBoundTick by remember { mutableStateOf<String?>(null) }

    val wideTiles = remember {
        mutableStateMapOf(
            "rotasi" to false,
            "senter" to false,
            "gelap" to false,
            "hemat" to false
        )
    }

    fun tickAtBound(tag: String, value: Float) {
        val atBound = value <= 0.05f || value >= 0.99f
        if (atBound && lastBoundTick != tag) {
            vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            lastBoundTick = tag
        } else if (!atBound && lastBoundTick == tag) {
            lastBoundTick = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LiquidColors.OverlayScrim.copy(alpha = 0.55f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassSurface(
                    cornerRadius = 18.dp,
                    specularOffset = specularOffset,
                    modifier = Modifier.clickable { editTileSizeMode = !editTileSizeMode }
                ) {
                    Text(
                        text = if (editTileSizeMode) "Selesai" else "+ Ubah Ukuran",
                        style = LiquidTypography.cardTitle,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                Text(
                    text = if (pagerState.currentPage == 0) "Favorit" else "Konektivitas",
                    style = LiquidTypography.cardTitle
                )

                LiquidGlassSurface(
                    cornerRadius = 18.dp,
                    specularOffset = specularOffset,
                    modifier = Modifier.clickable { onDismiss() }
                ) {
                    Text(
                        text = "Tutup",
                        style = LiquidTypography.cardTitle,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                if (page == 0) {
                    ControlCenterFavoritesPage(
                        specularOffset = specularOffset,
                        brightness = brightness,
                        volume = volume,
                        editTileSizeMode = editTileSizeMode,
                        wideTiles = wideTiles,
                        onBrightnessChange = { value ->
                            val clamped = value.coerceIn(0.05f, 1f)
                            brightness = clamped
                            tickAtBound("brightness", clamped)
                            if (Settings.System.canWrite(context)) {
                                Settings.System.putInt(
                                    context.contentResolver,
                                    Settings.System.SCREEN_BRIGHTNESS,
                                    (clamped * 255).roundToInt()
                                )
                                onFallbackDimmerChange(0f)
                            } else {
                                onFallbackDimmerChange((1f - clamped) * 0.65f)
                            }
                        },
                        onRequestWriteSettings = {
                            if (!Settings.System.canWrite(context)) {
                                runCatching {
                                    val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(intent)
                                }
                            }
                        },
                        onVolumeChange = { value ->
                            val clamped = value.coerceIn(0f, 1f)
                            volume = clamped
                            tickAtBound("volume", clamped)
                            val max = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15
                            audioManager?.setStreamVolume(
                                AudioManager.STREAM_MUSIC,
                                (clamped * max).roundToInt(),
                                0
                            )
                        },
                        onToggleTileWidth = { key ->
                            wideTiles[key] = !(wideTiles[key] ?: false)
                        }
                    )
                } else {
                    ControlCenterConnectivityPage(specularOffset = specularOffset)
                }
            }
        }
    }
}

@Composable
private fun ControlCenterFavoritesPage(
    specularOffset: Offset,
    brightness: Float,
    volume: Float,
    editTileSizeMode: Boolean,
    wideTiles: Map<String, Boolean>,
    onBrightnessChange: (Float) -> Unit,
    onRequestWriteSettings: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleTileWidth: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 26.dp,
            specularOffset = specularOffset
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Kecerahan (${(brightness * 100).roundToInt()}%)", style = LiquidTypography.cardTitle)
                    Text(
                        text = "Izin Sistem",
                        style = LiquidTypography.cardBody.copy(color = LiquidColors.ConnectivityBlue),
                        modifier = Modifier.clickable { onRequestWriteSettings() }
                    )
                }
                Slider(
                    value = brightness,
                    onValueChange = onBrightnessChange,
                    valueRange = 0.05f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White
                    )
                )
                Text(text = "Volume Media (${(volume * 100).roundToInt()}%)", style = LiquidTypography.cardTitle)
                Slider(
                    value = volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = LiquidColors.ConnectivityBlue,
                        activeTrackColor = LiquidColors.ConnectivityBlue
                    )
                )
            }
        }

        val tiles = listOf(
            "rotasi" to "Kunci Rotasi",
            "senter" to "Senter",
            "gelap" to "Mode Gelap",
            "hemat" to "Hemat Baterai"
        )

        tiles.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { (key, label) ->
                    val isWide = wideTiles[key] == true
                    LiquidGlassSurface(
                        cornerRadius = 22.dp,
                        specularOffset = specularOffset,
                        modifier = Modifier
                            .weight(if (isWide) 2f else 1f)
                            .clickable {
                                if (editTileSizeMode) onToggleTileWidth(key)
                            }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = label, style = LiquidTypography.cardTitle)
                            if (editTileSizeMode) {
                                Text(
                                    text = if (isWide) "2×1 (ketuk ubah)" else "1×1 (ketuk ubah)",
                                    style = LiquidTypography.cardBody
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlCenterConnectivityPage(specularOffset: Offset) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        listOf(
            "Wi-Fi" to "Terhubung • Siap dipakai",
            "Bluetooth" to "Aktif • Menunggu perangkat",
            "Seluler 5G" to "Sinyal Stabil",
            "Mode Pesawat" to "Nonaktif"
        ).forEach { (title, status) ->
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                specularOffset = specularOffset
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = title, style = LiquidTypography.cardTitle)
                    Text(text = status, style = LiquidTypography.cardBody)
                }
            }
        }
    }
}
