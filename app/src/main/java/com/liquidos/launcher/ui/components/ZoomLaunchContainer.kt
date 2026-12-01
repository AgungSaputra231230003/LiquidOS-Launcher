package com.liquidos.launcher.ui.components

import android.graphics.Rect
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/**
 * Wraps HomeScreen to provide spring Zoom-From-Icon launch feedback (damping 0.82f, stiffness 420f)
 * pivoting from the tapped icon's window bounds.
 */
@Composable
fun ZoomLaunchContainer(
    launchOrigin: Rect?,
    onLaunchTransitionFinished: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scale = remember { Animatable(1f) }
    val alpha = remember { Animatable(1f) }
    val density = LocalDensity.current
    val config = LocalConfiguration.current
    val screenW = with(density) { config.screenWidthDp.dp.toPx() }.coerceAtLeast(1f)
    val screenH = with(density) { config.screenHeightDp.dp.toPx() }.coerceAtLeast(1f)

    val pivot = remember(launchOrigin, screenW, screenH) {
        if (launchOrigin == null) {
            TransformOrigin.Center
        } else {
            TransformOrigin(
                pivotFractionX = (launchOrigin.exactCenterX() / screenW).coerceIn(0.05f, 0.95f),
                pivotFractionY = (launchOrigin.exactCenterY() / screenH).coerceIn(0.05f, 0.95f)
            )
        }
    }

    LaunchedEffect(launchOrigin) {
        if (launchOrigin != null) {
            scale.animateTo(
                targetValue = 1.12f,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f)
            )
            onLaunchTransitionFinished()
            scale.snapTo(1f)
            alpha.snapTo(1f)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                this.alpha = alpha.value
                transformOrigin = pivot
            }
    ) {
        content()
    }
}
