package com.example.ui.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Raised panel/button surface with a hard outer rim, directional top-left highlight,
 * bottom-right shadow bevel and a soft glossy top strip.
 */
@Composable
fun Modifier.skeuoRaised(
    cornerRadius: Dp = 12.dp,
    tint: Color = MaterialTheme.colorScheme.surface,
    accent: Color? = null,
    elevation: Dp = 6.dp,
    pressed: Boolean = false
): Modifier {
    val dark = isSystemInDarkTheme()
    val shape = RoundedCornerShape(cornerRadius)
    val topColor = if (pressed) {
        lerp(tint, Color.Black, 0.14f)
    } else {
        lerp(tint, Color.White, if (dark) 0.10f else 0.55f)
    }
    val bottomColor = if (pressed) {
        lerp(tint, Color.White, 0.08f)
    } else {
        lerp(tint, Color.Black, if (dark) 0.30f else 0.12f)
    }
    val rim = accent?.copy(alpha = 0.95f)
        ?: if (dark) Color(0xFF141218).copy(alpha = 0.85f) else Color(0xFF9E97A6).copy(alpha = 0.95f)
    val highlight = Color.White.copy(alpha = if (pressed) 0.25f else if (dark) 0.30f else 0.80f)
    val shadowEdge = Color.Black.copy(alpha = if (pressed) 0.40f else 0.24f)

    return this
        .shadow(
            elevation = if (pressed) 1.dp else elevation,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = 0.45f),
            spotColor = Color.Black.copy(alpha = 0.55f)
        )
        .clip(shape)
        .drawBehind {
            val r = cornerRadius.toPx()
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(topColor, bottomColor)),
                cornerRadius = CornerRadius(r)
            )

            val rimStroke = 1.2.dp.toPx()
            drawRoundRect(
                color = rim,
                style = Stroke(width = rimStroke),
                cornerRadius = CornerRadius(r),
                topLeft = Offset(rimStroke / 2f, rimStroke / 2f),
                size = Size(size.width - rimStroke, size.height - rimStroke)
            )

            val inset = rimStroke + 0.5.dp.toPx()
            val innerW = (size.width - inset * 2f).coerceAtLeast(0f)
            val innerH = (size.height - inset * 2f).coerceAtLeast(0f)
            val innerR = (r - inset).coerceAtLeast(0f)

            // Directional bevel: light from top-left, shadow to bottom-right
            drawRoundRect(
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0f to highlight,
                        0.38f to Color.Transparent,
                        0.62f to Color.Transparent,
                        1f to shadowEdge
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                ),
                style = Stroke(width = 1.2.dp.toPx()),
                topLeft = Offset(inset, inset),
                size = Size(innerW, innerH),
                cornerRadius = CornerRadius(innerR)
            )

            if (!pressed) {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (dark) 0.10f else 0.32f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.45f
                    ),
                    topLeft = Offset(inset, inset),
                    size = Size(innerW, size.height * 0.45f),
                    cornerRadius = CornerRadius(innerR)
                )
            }
        }
}

/**
 * Recessed panel/field surface: darker at the top, lighter at the bottom with an
 * inverted inner bevel so it reads as pressed into the surrounding surface.
 */
@Composable
fun Modifier.skeuoInset(
    cornerRadius: Dp = 8.dp,
    fill: Color = MaterialTheme.colorScheme.surfaceVariant,
    accent: Color? = null
): Modifier {
    val dark = isSystemInDarkTheme()
    val topColor = lerp(fill, Color.Black, if (dark) 0.35f else 0.14f)
    val bottomColor = lerp(fill, Color.White, if (dark) 0.06f else 0.45f)
    val rim = accent?.copy(alpha = 0.85f)
        ?: if (dark) Color(0xFF0F0D13).copy(alpha = 0.9f) else Color(0xFF9A93A4).copy(alpha = 0.95f)
    val innerShadow = Color.Black.copy(alpha = if (dark) 0.55f else 0.30f)
    val innerLight = Color.White.copy(alpha = if (dark) 0.16f else 0.70f)

    return this
        .clip(RoundedCornerShape(cornerRadius))
        .drawBehind {
            val r = cornerRadius.toPx()
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(topColor, bottomColor)),
                cornerRadius = CornerRadius(r)
            )

            val rimStroke = 1.1.dp.toPx()
            drawRoundRect(
                color = rim,
                style = Stroke(width = rimStroke),
                cornerRadius = CornerRadius(r),
                topLeft = Offset(rimStroke / 2f, rimStroke / 2f),
                size = Size(size.width - rimStroke, size.height - rimStroke)
            )

            val inset = rimStroke + 0.4.dp.toPx()
            val innerW = (size.width - inset * 2f).coerceAtLeast(0f)
            val innerH = (size.height - inset * 2f).coerceAtLeast(0f)
            val innerR = (r - inset).coerceAtLeast(0f)
            drawRoundRect(
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0f to innerShadow,
                        0.40f to Color.Transparent,
                        0.62f to Color.Transparent,
                        1f to innerLight
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                ),
                style = Stroke(width = 1.1.dp.toPx()),
                topLeft = Offset(inset, inset),
                size = Size(innerW, innerH),
                cornerRadius = CornerRadius(innerR)
            )
        }
}

/**
 * Top bar surface: vertical gradient with a bottom shadow lip only.
 * Deliberately draws no perimeter rim so phone display corners never clip an outline.
 */
@Composable
fun Modifier.skeuoTopBar(): Modifier {
    val dark = isSystemInDarkTheme()
    val surface = MaterialTheme.colorScheme.surface
    val topColor = if (dark) lerp(surface, Color.White, 0.07f) else lerp(surface, Color.White, 0.55f)
    val bottomColor = if (dark) {
        lerp(surface, Color.Black, 0.22f)
    } else {
        lerp(surface, MaterialTheme.colorScheme.surfaceVariant, 0.55f)
    }
    val shadowLine = if (dark) Color.Black.copy(alpha = 0.55f) else Color(0xFF8B8494).copy(alpha = 0.55f)
    val highlightLine = Color.White.copy(alpha = if (dark) 0.08f else 0.75f)

    return this.drawBehind {
        drawRect(brush = Brush.verticalGradient(listOf(topColor, bottomColor)))
        val line = 1.dp.toPx()
        drawRect(
            color = shadowLine,
            topLeft = Offset(0f, size.height - line * 2f),
            size = Size(size.width, line)
        )
        drawRect(
            color = highlightLine,
            topLeft = Offset(0f, size.height - line),
            size = Size(size.width, line)
        )
    }
}

/**
 * Subtle 1.dp hairline used to separate stacked text rows inside a card or recessed panel.
 */
@Composable
fun SkeuoHairline(modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .drawBehind {
                drawRect(
                    color = if (dark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.10f)
                )
            }
    )
}

@Composable
fun skeuoBackgroundBrush(): Brush {
    return if (isSystemInDarkTheme()) {
        Brush.verticalGradient(listOf(Color(0xFF25232A), Color(0xFF141218)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFFDF8FF), Color(0xFFE7E0EC)))
    }
}

@Composable
fun SkeuoDivider(modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
            .drawBehind {
                val line = 1.dp.toPx()
                drawRect(
                    color = if (dark) Color.Black.copy(alpha = 0.55f) else Color(0xFF9A93A4).copy(alpha = 0.55f),
                    topLeft = Offset(0f, 0f),
                    size = Size(size.width, line)
                )
                drawRect(
                    color = if (dark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.85f),
                    topLeft = Offset(0f, line),
                    size = Size(size.width, line)
                )
            }
    )
}

@Composable
fun SkeuoSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedColor: Color = MaterialTheme.colorScheme.primary,
    uncheckedColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 23.dp else 3.dp,
        label = "switch_thumb"
    )
    val trackColor = if (checked) checkedColor else uncheckedColor

    Box(
        modifier = modifier
            .then(
                if (onCheckedChange != null) {
                    Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clickable(
                            enabled = enabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 24.dp)
                        ) {
                            onCheckedChange.invoke(!checked)
                        }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 48.dp, height = 28.dp)
                .skeuoInset(
                    cornerRadius = 14.dp,
                    fill = trackColor,
                    accent = if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else null
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(22.dp)
                    .skeuoRaised(
                        cornerRadius = 11.dp,
                        tint = if (checked) Color(0xFFFFFBFE) else Color(0xFFECE6F0),
                        elevation = 3.dp
                    )
            )
        }
    }
}

@Composable
fun SkeuoCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.secondary
) {
    Box(
        modifier = modifier
            .then(
                if (onCheckedChange != null) {
                    Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 24.dp)
                        ) {
                            onCheckedChange.invoke(!checked)
                        }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .skeuoInset(
                    cornerRadius = 5.dp,
                    fill = if (checked) accent else MaterialTheme.colorScheme.surface
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun SkeuoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    cornerRadius: Dp = 8.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val tint = if (enabled) accent else lerp(accent, MaterialTheme.colorScheme.surfaceVariant, 0.6f)

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier.skeuoRaised(
            cornerRadius = cornerRadius,
            tint = tint,
            accent = if (enabled) accent.copy(alpha = 0.65f) else null,
            elevation = 4.dp,
            pressed = pressed
        ),
        shape = RoundedCornerShape(cornerRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = contentColor,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = contentColor.copy(alpha = 0.55f)
        ),
        elevation = null,
        contentPadding = contentPadding,
        content = content
    )
}

@Composable
fun SkeuoOutlineButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    cornerRadius: Dp = 8.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val base = if (enabled) {
        lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant, 0.45f)
    } else {
        lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant, 0.75f)
    }

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier.skeuoRaised(
            cornerRadius = cornerRadius,
            tint = base,
            accent = if (enabled) accent.copy(alpha = 0.5f) else null,
            elevation = 3.dp,
            pressed = pressed
        ),
        shape = RoundedCornerShape(cornerRadius),
        border = null,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = contentColor,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = contentColor.copy(alpha = 0.5f)
        ),
        contentPadding = contentPadding,
        content = content
    )
}

@Composable
fun SkeuoIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.colorScheme.surfaceVariant,
    cornerRadius: Dp = 10.dp,
    visualSize: Dp = 36.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 24.dp),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(visualSize)
                .skeuoRaised(
                    cornerRadius = cornerRadius,
                    tint = tint,
                    elevation = 2.dp,
                    pressed = pressed && enabled
                ),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}
