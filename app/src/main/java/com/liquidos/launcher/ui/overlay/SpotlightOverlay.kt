package com.liquidos.launcher.ui.overlay

import android.graphics.Rect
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidos.launcher.domain.model.AppItem
import com.liquidos.launcher.domain.usecase.SmartSpotlightUseCase
import com.liquidos.launcher.domain.usecase.SpotlightInstantResult
import com.liquidos.launcher.ui.components.AppIconView
import com.liquidos.launcher.ui.components.LiquidGlassSurface
import com.liquidos.launcher.ui.theme.LiquidColors
import com.liquidos.launcher.ui.theme.LiquidTypography

@Composable
fun SpotlightOverlay(
    allApps: List<AppItem.SingleApp>,
    specularOffset: Offset,
    onLaunchApp: (AppItem.SingleApp, Rect?) -> Unit,
    onQuickToggle: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val instantResult = remember(query) { SmartSpotlightUseCase.evaluate(query) }
    val matchedApps = remember(query, allApps) {
        if (query.isBlank()) allApps.take(8)
        else allApps.filter { it.label.contains(query, ignoreCase = true) }.take(12)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LiquidColors.OverlayScrim.copy(alpha = 0.58f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Cari app, 45000*3, 156 cm to ft, wifi...", style = LiquidTypography.cardBody) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Batal",
                    style = LiquidTypography.cardTitle.copy(color = LiquidColors.ConnectivityBlue),
                    modifier = Modifier.clickable { onDismiss() }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            instantResult?.let { result ->
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (result is SpotlightInstantResult.QuickToggle) {
                                onQuickToggle(result.actionKey)
                                onDismiss()
                            }
                        },
                    cornerRadius = 22.dp,
                    specularOffset = specularOffset
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        when (result) {
                            is SpotlightInstantResult.Calculation -> {
                                Text(text = "Kalkulator Instan", style = LiquidTypography.cardBody)
                                Text(text = "= ${result.result}", style = LiquidTypography.cardTitle.copy(fontSize = 22.sp))
                            }
                            is SpotlightInstantResult.UnitConversion -> {
                                Text(text = "Konverter Satuan", style = LiquidTypography.cardBody)
                                Text(text = result.result, style = LiquidTypography.cardTitle.copy(fontSize = 22.sp))
                            }
                            is SpotlightInstantResult.QuickToggle -> {
                                Text(text = result.title, style = LiquidTypography.cardTitle)
                                Text(text = result.subtitle, style = LiquidTypography.cardBody)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(matchedApps, key = { it.id }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onDismiss()
                                onLaunchApp(app, null)
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconView(
                            app = app,
                            onClick = { bounds ->
                                onDismiss()
                                onLaunchApp(app, bounds)
                            },
                            iconSize = 44.dp,
                            showLabel = false
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = app.label, style = LiquidTypography.cardTitle)
                    }
                }
            }
        }
    }
}
