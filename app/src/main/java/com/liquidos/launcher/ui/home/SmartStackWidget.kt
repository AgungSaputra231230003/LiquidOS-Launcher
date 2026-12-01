package com.liquidos.launcher.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidos.launcher.domain.model.TodoItem
import com.liquidos.launcher.ui.components.LiquidGlassSurface
import com.liquidos.launcher.ui.theme.LiquidColors
import com.liquidos.launcher.ui.theme.LiquidTypography

@Composable
fun SmartStackWidget(
    isPlaying: Boolean,
    onTogglePlayPause: () -> Unit,
    specularOffset: Offset,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val todos = remember {
        mutableStateListOf(
            TodoItem("1", "Review UI Liquid Glass", false),
            TodoItem("2", "Uji profil RAM < 85 MB", false),
            TodoItem("3", "Build APK Rilis", false)
        )
    }

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(158.dp),
        cornerRadius = 26.dp,
        specularOffset = specularOffset
    ) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) { slide ->
            when (slide) {
                0 -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = null,
                                tint = LiquidColors.TimerOrange,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Cuaca Lokal", style = LiquidTypography.cardTitle)
                        }
                        Text(text = "29°C", style = LiquidTypography.cardTitle.copy(fontSize = 36.sp))
                        Text(text = "Cerah Berawan • T: 32° R: 24°", style = LiquidTypography.cardBody)
                    }
                }
                1 -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "Daftar Tugas", style = LiquidTypography.cardTitle)
                        todos.forEachIndexed { idx, todo ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { todos[idx] = todo.copy(done = !todo.done) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (todo.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (todo.done) LiquidColors.ActiveGreen else Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = todo.title, style = LiquidTypography.cardBody)
                            }
                        }
                    }
                }
                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Pemutar Musik Mini", style = LiquidTypography.cardTitle)
                        Text(text = "Liquid Ambient — Media Aktif", style = LiquidTypography.cardBody)
                        Row(
                            modifier = Modifier.clickable { onTogglePlayPause() },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = LiquidColors.ActiveGreen,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPlaying) "Jeda" else "Putar",
                                style = LiquidTypography.cardTitle
                            )
                        }
                    }
                }
            }
        }
    }
}
