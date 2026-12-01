package com.liquidos.launcher.ui.home

import android.graphics.Rect
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidos.launcher.domain.model.AppCategory
import com.liquidos.launcher.domain.model.AppItem
import com.liquidos.launcher.ui.components.AppIconView
import com.liquidos.launcher.ui.components.LiquidGlassSurface
import com.liquidos.launcher.ui.theme.LiquidTypography
import kotlinx.coroutines.launch

@Composable
fun AppLibraryPage(
    allApps: List<AppItem.SingleApp>,
    categorizedApps: Map<AppCategory, List<AppItem.SingleApp>>,
    onLaunchApp: (AppItem.SingleApp, Rect?) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAzList by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "App Library",
                style = LiquidTypography.cardTitle.copy(fontSize = 18.sp)
            )
            LiquidGlassSurface(
                cornerRadius = 16.dp,
                modifier = Modifier.clickable { showAzList = !showAzList }
            ) {
                Text(
                    text = if (showAzList) "Folder" else "A–Z",
                    style = LiquidTypography.cardTitle,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (showAzList) {
            AlphabeticalAppList(apps = allApps, onLaunchApp = onLaunchApp)
        } else {
            CategoryFolderGrid(categorizedApps = categorizedApps, onLaunchApp = onLaunchApp)
        }
    }
}

@Composable
private fun CategoryFolderGrid(
    categorizedApps: Map<AppCategory, List<AppItem.SingleApp>>,
    onLaunchApp: (AppItem.SingleApp, Rect?) -> Unit
) {
    val entries = remember(categorizedApps) {
        categorizedApps.entries.filter { it.value.isNotEmpty() }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        items(entries, key = { it.key.name }) { (category, apps) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp
                ) {
                    val preview = apps.take(4)
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        preview.chunked(2).forEach { rowApps ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                rowApps.forEach { app ->
                                    AppIconView(
                                        app = app,
                                        onClick = { bounds -> onLaunchApp(app, bounds) },
                                        iconSize = 48.dp,
                                        showLabel = false
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = category.displayName, style = LiquidTypography.appLabel)
            }
        }
    }
}

@Composable
private fun AlphabeticalAppList(
    apps: List<AppItem.SingleApp>,
    onLaunchApp: (AppItem.SingleApp, Rect?) -> Unit
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val letters = remember { ('A'..'Z').toList() + '#' }
    val letterIndexMap = remember(apps) {
        buildMap {
            apps.forEachIndexed { idx, app ->
                val ch = app.label.firstOrNull()?.uppercaseChar() ?: '#'
                val key = if (ch in 'A'..'Z') ch else '#'
                putIfAbsent(key, idx)
            }
        }
    }
    var indexBarHeight by remember { mutableStateOf(1) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(apps, key = { it.id }) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLaunchApp(app, null) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIconView(
                        app = app,
                        onClick = { bounds -> onLaunchApp(app, bounds) },
                        iconSize = 44.dp,
                        showLabel = false
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(text = app.label, style = LiquidTypography.cardTitle)
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(20.dp)
                .onSizeChanged { indexBarHeight = it.height.coerceAtLeast(1) }
                .pointerInput(letterIndexMap, indexBarHeight) {
                    detectVerticalDragGestures { change, _ ->
                        val fraction = (change.position.y / indexBarHeight).coerceIn(0f, 0.999f)
                        val letter = letters[(fraction * letters.size).toInt()]
                        letterIndexMap[letter]?.let { target ->
                            scope.launch { listState.scrollToItem(target) }
                        }
                    }
                },
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            letters.forEach { ch ->
                Text(
                    text = ch.toString(),
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable {
                        letterIndexMap[ch]?.let { target ->
                            scope.launch { listState.scrollToItem(target) }
                        }
                    }
                )
            }
        }
    }
}
