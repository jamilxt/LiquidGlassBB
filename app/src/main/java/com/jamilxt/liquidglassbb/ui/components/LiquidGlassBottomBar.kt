package com.jamilxt.liquidglassbb.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

data class LiquidGlassBottomBarItem(
    val icon: ImageVector,
    val activeIcon: ImageVector? = null,
    val label: String,
    val badge: Int? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiquidGlassBottomBar(
    items: List<LiquidGlassBottomBarItem>,
    currentIndex: Int,
    onTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 74.dp,
    margin: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
    showLabels: Boolean = true,
    activeColor: Color = Color(0xFF34C3FF),
    barBlurSigma: Float = 20f,
    activeBlurSigma: Float = 28f
) {
    require(items.size >= 2) { "At least 2 items are required." }

    val density = LocalDensity.current
    val barHeight = if (showLabels) 74.dp else 56.dp

    Box(
        modifier = modifier
            .padding(margin)
            .height(barHeight)
            .fillMaxWidth()
    ) {
        // Main bar container with frosted glass effect
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.12f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    )
                )
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = Color.Black.copy(alpha = 0.16f),
                    spotColor = Color.Black.copy(alpha = 0.16f)
                )
        )

        // Sliding active pill
        SlidingActivePill(
            items = items,
            currentIndex = currentIndex,
            barHeight = barHeight,
            blurSigma = activeBlurSigma,
            showLabels = showLabels
        )

        // Items row
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == currentIndex
                val iconColor = if (isSelected) activeColor else Color.White.copy(alpha = 0.72f)
                val textColor = if (isSelected) activeColor else Color.White.copy(alpha = 0.82f)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onTap(index) }
                        .padding(
                            horizontal = 10.dp,
                            vertical = if (showLabels) 10.dp else 8.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box {
                            Icon(
                                imageVector = if (isSelected && item.activeIcon != null) {
                                    item.activeIcon
                                } else {
                                    item.icon
                                },
                                contentDescription = item.label,
                                tint = iconColor,
                                modifier = Modifier.size(22.dp)
                            )

                            // Badge
                            if ((item.badge ?: 0) > 0) {
                                Badge(
                                    count = item.badge!!,
                                    modifier = Modifier
                                        .offset(x = 8.dp, y = (-6).dp)
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }

                        if (showLabels) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                letterSpacing = 0.1.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlidingActivePill(
    items: List<LiquidGlassBottomBarItem>,
    currentIndex: Int,
    barHeight: Dp,
    blurSigma: Float,
    showLabels: Boolean
) {
    val density = LocalDensity.current
    val vPad = if (showLabels) 8.dp else 6.dp
    val pillHeight = barHeight - vPad * 2

    // Animate the pill position
    val animatedOffset by animateFloatAsState(
        targetValue = currentIndex.toFloat(),
        animationSpec = tween(durationMillis = 260, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "pill_position"
    )

    Layout(
        content = {
            // Single pill that moves
            Box(
                modifier = Modifier
                    .size(width = 60.dp, height = pillHeight)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.25f),
                                Color.White.copy(alpha = 0.1f)
                            )
                        )
                    )
                    .border(
                        width = 0.5.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.4f),
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(18.dp)
                    )
            )
        }
    ) { measurables, constraints ->
        val slots = items.size
        val slotWidth = constraints.maxWidth / slots
        val pillMeasurable = measurables.first()

        // Calculate pill width based on content
        val contentWidth = if (showLabels) {
            with(density) { (24.dp + 6.dp + (items[currentIndex].label.length * 6).dp).toPx() }
        } else {
            with(density) { 24.dp.toPx() }
        }
        val padH = if (showLabels) 20.dp else 14.dp
        val pillWidth = (contentWidth + with(density) { (padH * 2).toPx() })
            .coerceIn(with(density) { 48.dp.toPx() }, (slotWidth - with(density) { 12.dp.toPx() }))

        val pillPlaceable = pillMeasurable.measure(
            constraints.copy(
                minWidth = pillWidth.toInt(),
                maxWidth = pillWidth.toInt()
            )
        )

        // Calculate position
        val left = (slotWidth * animatedOffset + (slotWidth - pillWidth) / 2).toInt()
        val top = with(density) { vPad.toPx() }.toInt()

        layout(constraints.maxWidth, constraints.maxHeight) {
            pillPlaceable.place(left, top)
        }
    }
}

@Composable
private fun Badge(
    count: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFE53935).copy(alpha = 0.92f))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.78f),
                shape = CircleShape
            )
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.47f)
            )
            .padding(horizontal = 5.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (count > 99) "99+" else count.toString(),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            lineHeight = 9.sp
        )
    }
}
