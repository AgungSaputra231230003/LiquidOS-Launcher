package com.liquidos.launcher.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.liquidos.launcher.data.datastore.IconThemeMode
import com.liquidos.launcher.ui.components.LiquidGlassSurface
import com.liquidos.launcher.ui.theme.LiquidColors
import com.liquidos.launcher.ui.theme.LiquidTypography

@Composable
fun ThemeCustomizationPanel(
    currentMode: IconThemeMode,
    currentHue: Float,
    specularOffset: Offset,
    onSelectMode: (IconThemeMode) -> Unit,
    onHueChange: (Float) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        cornerRadius = 26.dp,
        specularOffset = specularOffset
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Tema Ikon", style = LiquidTypography.cardTitle)
                Text(
                    text = "Tutup",
                    style = LiquidTypography.cardTitle.copy(color = LiquidColors.ConnectivityBlue),
                    modifier = Modifier.clickable { onDismiss() }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    IconThemeMode.LIGHT to "Terang",
                    IconThemeMode.DARK to "Gelap",
                    IconThemeMode.TINTED to "Tinted Glass"
                ).forEach { (mode, label) ->
                    val selected = mode == currentMode
                    LiquidGlassSurface(
                        cornerRadius = 16.dp,
                        specularOffset = specularOffset,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectMode(mode) }
                    ) {
                        Text(
                            text = label,
                            style = LiquidTypography.cardTitle.copy(
                                color = if (selected) LiquidColors.ConnectivityBlue else Color.White
                            ),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(vertical = 10.dp)
                        )
                    }
                }
            }

            if (currentMode == IconThemeMode.TINTED) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Warna Hue (${currentHue.toInt()}°)",
                    style = LiquidTypography.cardBody
                )
                Slider(
                    value = currentHue,
                    onValueChange = onHueChange,
                    valueRange = 0f..360f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.hsv(currentHue.coerceIn(0f, 360f), 0.7f, 1f),
                        activeTrackColor = Color.hsv(currentHue.coerceIn(0f, 360f), 0.7f, 1f)
                    )
                )
            }
        }
    }
}
