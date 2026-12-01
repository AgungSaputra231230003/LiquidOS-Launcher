package com.liquidos.launcher.ui.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidos.launcher.ui.theme.LiquidColors
import com.liquidos.launcher.ui.theme.LiquidTypography
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StandByScreenOverlay(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var redNightMode by remember { mutableStateOf(false) }
    val timeText = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    val dateText = remember { SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(Date()) }
    val fgColor = if (redNightMode) LiquidColors.BadgeRed.copy(alpha = 0.85f) else Color.White

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (redNightMode) "Mode Malam: AKTIF" else "Mode Malam Merah",
                    style = LiquidTypography.cardTitle.copy(color = fgColor),
                    modifier = Modifier.clickable { redNightMode = !redNightMode }
                )
                Text(
                    text = "Keluar StandBy",
                    style = LiquidTypography.cardTitle.copy(color = fgColor),
                    modifier = Modifier.clickable { onDismiss() }
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = timeText,
                    color = fgColor,
                    fontSize = 112.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-4).sp
                )
                Text(
                    text = "$dateText • 29°C Cerah",
                    color = fgColor.copy(alpha = 0.8f),
                    fontSize = 18.sp
                )
            }

            Text(
                text = "StandBy Smart Bedside Display",
                style = LiquidTypography.cardBody.copy(color = fgColor.copy(alpha = 0.6f))
            )
        }
    }
}
