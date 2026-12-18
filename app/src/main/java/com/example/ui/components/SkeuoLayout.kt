package com.example.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.skeuoInset
import com.example.ui.theme.skeuoRaised

/**
 * Calm uppercase section heading placed directly on the canvas above a grouped panel.
 */
@Composable
fun SkeuoSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                fontSize = 12.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        trailing?.invoke()
    }
}

/**
 * Primary grouped raised panel (single tactile layer over the background canvas).
 */
@Composable
fun SkeuoPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    accent: Color? = null,
    elevation: Dp = 5.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .skeuoRaised(
                cornerRadius = cornerRadius,
                accent = accent,
                elevation = elevation
            ),
        content = content
    )
}

/**
 * Single recessed track with one raised sliding-style thumb for the active option.
 * Eliminates the visual clutter of placing many individual inset boxes side-by-side.
 */
data class SegmentedOption<T>(
    val value: T,
    val label: String,
    val testTag: String? = null
)

@Composable
fun <T> SkeuoSegmentedControl(
    options: List<SegmentedOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    trackFill: Color = MaterialTheme.colorScheme.surfaceVariant,
    activeTint: Color = MaterialTheme.colorScheme.primary,
    activeContentColor: Color = MaterialTheme.colorScheme.onPrimary,
    monospace: Boolean = false,
    minHeight: Dp = 44.dp
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .skeuoInset(cornerRadius = 12.dp, fill = trackFill)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { option ->
            val isSelected = option.value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current
                    ) { onSelect(option.value) }
                    .then(option.testTag?.let { Modifier.testTag(it) } ?: Modifier)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = (minHeight - 8.dp).coerceAtLeast(36.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (isSelected) {
                                Modifier.skeuoRaised(
                                    cornerRadius = 8.dp,
                                    tint = activeTint,
                                    accent = activeTint.copy(alpha = 0.6f),
                                    elevation = 2.dp
                                )
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
                            fontSize = if (options.size >= 5) 11.sp else 12.sp
                        ),
                        color = if (isSelected) activeContentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Soft flat tonal icon badge used inside grouped list rows instead of heavily beveled mini-boxes.
 */
@Composable
fun SkeuoSoftIcon(
    icon: ImageVector,
    tint: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    cornerRadius: Dp = 11.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * High-contrast flat-tinted status pill with distinct borders and legible typography.
 */
@Composable
fun SkeuoTag(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    backgroundColor: Color = if (isSystemInDarkTheme()) color.copy(alpha = 0.22f) else color.copy(alpha = 0.14f)
) {
    val dark = isSystemInDarkTheme()
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .border(1.dp, color.copy(alpha = if (dark) 0.50f else 0.38f), shape)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp
            ),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Subtle vertical hairline divider matching SkeuoHairline.
 */
@Composable
fun SkeuoVerticalHairline(modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    Box(
        modifier = modifier
            .width(1.dp)
            .fillMaxHeight()
            .drawBehind {
                drawRect(
                    color = if (dark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.10f)
                )
            }
    )
}

/**
 * Recessed empty state container used inside lists when no records exist.
 */
@Composable
fun SkeuoEmptyWell(
    icon: ImageVector,
    message: String,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.secondary
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .skeuoInset(cornerRadius = 14.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
