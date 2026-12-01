package com.liquidos.launcher.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.liquidos.launcher.ui.theme.LiquidColors

/**
 * Multi-layered Liquid Glass surface:
 * 1. GPU RenderEffect blur backdrop (API 31+)
 * 2. 135° translucent glass fill gradient
 * 3. Gyro-driven radial specular glow
 * 4. 1dp directional bevel border
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    blurRadiusPx: Float = 32f,
    specularOffset: Offset = Offset(0.25f, 0.15f),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val glassFill = Brush.linearGradient(
        colors = listOf(
            LiquidColors.GlassWhiteTop,
            LiquidColors.GlassWhiteMid,
            LiquidColors.GlassWhiteBottom
        )
    )
    val bevelBorder = Brush.linearGradient(
        colors = listOf(
            LiquidColors.BorderTop,
            Color.White.copy(alpha = 0.22f),
            LiquidColors.BorderBottom
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .border(width = 1.dp, brush = bevelBorder, shape = shape)
    ) {
        // Blurred glass backdrop layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    renderEffect = RenderEffect
                        .createBlurEffect(blurRadiusPx, blurRadiusPx, Shader.TileMode.CLAMP)
                        .asComposeRenderEffect()
                }
                .background(LiquidColors.OverlayScrim.copy(alpha = 0.30f))
                .background(glassFill)
        )

        // Dynamic gyro specular highlight layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    val center = Offset(
                        x = size.width * specularOffset.x,
                        y = size.height * specularOffset.y
                    )
                    val radius = size.maxDimension * 0.75f
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.34f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = radius.coerceAtLeast(1f)
                        )
                    )
                }
        )

        content()
    }
}
