package com.liquidos.launcher.ui.components

import android.graphics.Rect
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.liquidos.launcher.AppIconKey
import com.liquidos.launcher.data.datastore.IconThemeMode
import com.liquidos.launcher.domain.model.AppItem
import com.liquidos.launcher.ui.theme.LiquidColors
import com.liquidos.launcher.ui.theme.LiquidTypography

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconView(
    app: AppItem.SingleApp,
    onClick: (Rect?) -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 60.dp,
    showLabel: Boolean = true,
    themeMode: IconThemeMode = IconThemeMode.LIGHT,
    tintHue: Float = 210f,
    isJiggleMode: Boolean = false,
    isSelectedForMultiDrag: Boolean = false,
    multiDragCount: Int = 0,
    onLongClick: (() -> Unit)? = null,
    onRemoveClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var bounds by remember { mutableStateOf<Rect?>(null) }

    val wobbleAngle = if (isJiggleMode) {
        val transition = rememberInfiniteTransition(label = "jiggle")
        val angle by transition.animateFloat(
            initialValue = -1.8f,
            targetValue = 1.8f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 130),
                repeatMode = RepeatMode.Reverse
            ),
            label = "wobble"
        )
        angle
    } else {
        0f
    }

    val imageRequest = remember(app.packageName, app.activityName) {
        ImageRequest.Builder(context)
            .data(AppIconKey(app.packageName, app.activityName))
            .size(128, 128)
            .build()
    }

    val tintedColor = remember(tintHue) { Color.hsv(tintHue.coerceIn(0f, 360f), 0.55f, 0.95f) }
    val colorFilter = remember(themeMode, tintedColor) {
        when (themeMode) {
            IconThemeMode.LIGHT -> null
            IconThemeMode.DARK -> ColorFilter.colorMatrix(
                ColorMatrix().apply { setToScale(0.92f, 0.92f, 0.95f, 1f) }
            )
            IconThemeMode.TINTED -> ColorFilter.tint(tintedColor.copy(alpha = 0.78f))
        }
    }

    Column(
        modifier = modifier
            .graphicsLayer { rotationZ = wobbleAngle }
            .onGloballyPositioned { coords ->
                val rect = coords.boundsInWindow()
                bounds = Rect(
                    rect.left.toInt(),
                    rect.top.toInt(),
                    rect.right.toInt(),
                    rect.bottom.toInt()
                )
            }
            .combinedClickable(
                onClick = { onClick(bounds) },
                onLongClick = onLongClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            val shape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(shape)
                    .then(
                        when (themeMode) {
                            IconThemeMode.LIGHT -> Modifier
                            IconThemeMode.DARK -> Modifier.background(
                                Brush.verticalGradient(
                                    listOf(LiquidColors.DarkIconTop, LiquidColors.DarkIconBottom)
                                )
                            )
                            IconThemeMode.TINTED -> Modifier.background(
                                tintedColor.copy(alpha = 0.22f)
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = app.label,
                    colorFilter = colorFilter,
                    modifier = Modifier
                        .size(if (themeMode == IconThemeMode.LIGHT) iconSize else iconSize * 0.78f)
                        .clip(shape)
                )
            }

            if (isJiggleMode && onRemoveClick != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                        .clickable { onRemoveClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "−",
                        style = LiquidTypography.badge.copy(color = Color.Black)
                    )
                }
            }

            if (isSelectedForMultiDrag && multiDragCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(LiquidColors.ActiveGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = multiDragCount.toString(), style = LiquidTypography.badge)
                }
            } else if (app.badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(LiquidColors.BadgeRed),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (app.badgeCount > 99) "99+" else app.badgeCount.toString(),
                        style = LiquidTypography.badge,
                        maxLines = 1
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                style = LiquidTypography.appLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppFolderIconView(
    folder: AppItem.AppFolder,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    specularOffset: Offset = Offset(0.25f, 0.15f),
    isJiggleMode: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onRemoveClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            LiquidGlassSurface(
                modifier = Modifier.size(60.dp),
                cornerRadius = 16.dp,
                specularOffset = specularOffset
            ) {
                Column(
                    modifier = Modifier.padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    folder.apps.take(4).chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            row.forEach { app ->
                                AppIconView(
                                    app = app,
                                    onClick = { onClick() },
                                    iconSize = 21.dp,
                                    showLabel = false
                                )
                            }
                        }
                    }
                }
            }

            if (isJiggleMode && onRemoveClick != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                        .clickable { onRemoveClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "−", style = LiquidTypography.badge.copy(color = Color.Black))
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = folder.label,
            style = LiquidTypography.appLabel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
