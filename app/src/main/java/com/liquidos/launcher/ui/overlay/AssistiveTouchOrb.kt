package com.liquidos.launcher.ui.overlay

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidos.launcher.ui.components.LiquidGlassSurface
import com.liquidos.launcher.ui.theme.LiquidColors
import com.liquidos.launcher.ui.theme.LiquidTypography
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AssistiveTouchOrb(
    specularOffset: Offset,
    onAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val config = LocalConfiguration.current
    val scope = rememberCoroutineScope()

    val orbPx = with(density) { 48.dp.toPx() }
    val marginPx = with(density) { 12.dp.toPx() }
    val maxX = with(density) { config.screenWidthDp.dp.toPx() } - orbPx - marginPx
    val maxY = with(density) { config.screenHeightDp.dp.toPx() } - orbPx - marginPx * 6

    val offsetX = remember { Animatable(maxX) }
    var offsetY by remember { mutableFloatStateOf(maxY * 0.65f) }
    var menuOpen by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        if (menuOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LiquidColors.OverlayScrim.copy(alpha = 0.44f))
                    .clickable { menuOpen = false },
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassSurface(
                    modifier = Modifier.size(250.dp),
                    cornerRadius = 44.dp,
                    specularOffset = specularOffset
                ) {
                    val items = listOf(
                        "notif" to "Notifikasi",
                        "lock" to "Kunci",
                        "cc" to "Control",
                        "screenshot" to "Screen",
                        "home" to "Home",
                        "standby" to "StandBy",
                        "spotlight" to "Spotlight",
                        "timer" to "Timer",
                        "close" to "Tutup"
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        items.chunked(3).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                row.forEach { (key, label) ->
                                    Box(
                                        modifier = Modifier
                                            .size(66.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.14f))
                                            .clickable {
                                                menuOpen = false
                                                if (key != "close") onAction(key)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = LiquidTypography.cardBody.copy(fontSize = 11.sp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        LiquidGlassSurface(
            cornerRadius = 24.dp,
            specularOffset = specularOffset,
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), offsetY.roundToInt()) }
                .size(48.dp)
                .pointerInput(maxX, maxY) {
                    detectDragGestures(
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo((offsetX.value + dragAmount.x).coerceIn(marginPx, maxX))
                            }
                            offsetY = (offsetY + dragAmount.y).coerceIn(marginPx * 4, maxY)
                        },
                        onDragEnd = {
                            val snapTarget = if (offsetX.value < maxX / 2f) marginPx else maxX
                            scope.launch {
                                offsetX.animateTo(
                                    targetValue = snapTarget,
                                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 350f)
                                )
                            }
                        }
                    )
                }
                .clickable { menuOpen = !menuOpen }
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.75f))
            )
        }
    }
}
