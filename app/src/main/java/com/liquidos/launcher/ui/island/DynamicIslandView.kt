package com.liquidos.launcher.ui.island

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidos.launcher.ui.theme.LiquidColors
import com.liquidos.launcher.ui.theme.LiquidTypography
import kotlinx.coroutines.delay

data class DynamicIslandState(
    val expanded: Boolean = false,
    val isPlaying: Boolean = true,
    val trackTitle: String = "Liquid Ambient",
    val trackArtist: String = "Media Aktif",
    val timerSecondsLeft: Int = 0,
    val toastMessage: String? = null
)

@Composable
fun DynamicIslandView(
    state: DynamicIslandState,
    onToggleExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onStartOrCancelTimer: () -> Unit,
    onClearToast: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(1800)
            onClearToast()
        }
    }

    val isToast = state.toastMessage != null
    val isDualSplit = !state.expanded && !isToast && state.timerSecondsLeft > 0

    val pillWidth by animateDpAsState(
        targetValue = when {
            state.expanded -> 350.dp
            isToast -> 240.dp
            else -> 118.dp
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 380f),
        label = "islandWidth"
    )
    val pillHeight by animateDpAsState(
        targetValue = if (state.expanded) 150.dp else 32.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 380f),
        label = "islandHeight"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (state.expanded) 34.dp else 24.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 380f),
        label = "islandRadius"
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(pillWidth)
                .height(pillHeight)
                .clip(RoundedCornerShape(cornerRadius))
                .background(Color.Black)
                .clickable { onToggleExpand() }
                .padding(horizontal = 14.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                isToast -> {
                    Text(
                        text = state.toastMessage.orEmpty(),
                        style = LiquidTypography.cardTitle,
                        maxLines = 1
                    )
                }
                state.expanded -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = LiquidColors.ActiveGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(text = state.trackTitle, style = LiquidTypography.cardTitle)
                                    Text(text = state.trackArtist, style = LiquidTypography.cardBody)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(LiquidColors.TimerOrange.copy(alpha = 0.22f))
                                    .clickable { onStartOrCancelTimer() }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (state.timerSecondsLeft > 0) formatTimer(state.timerSecondsLeft) else "Timer 5m",
                                    style = LiquidTypography.cardBody.copy(color = LiquidColors.TimerOrange)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Prev", tint = Color.White)
                            Icon(
                                imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable { onTogglePlayPause() }
                            )
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White)
                        }
                    }
                }
                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            listOf(10.dp, 15.dp, 8.dp).forEach { barH ->
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(if (state.isPlaying) barH else 4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(LiquidColors.ActiveGreen)
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = isDualSplit) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .width(54.dp)
                        .height(32.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black)
                        .clickable { onStartOrCancelTimer() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = LiquidColors.TimerOrange,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = formatTimer(state.timerSecondsLeft),
                            color = LiquidColors.TimerOrange,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

private fun formatTimer(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "%02d:%02d".format(m, s)
}
