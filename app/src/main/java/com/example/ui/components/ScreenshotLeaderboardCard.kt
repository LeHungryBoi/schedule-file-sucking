package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoDelete
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ScreenshotFileInfo
import com.example.ui.theme.SkeuoButton
import com.example.ui.theme.SkeuoDivider
import com.example.ui.theme.SkeuoHairline
import com.example.ui.theme.SkeuoIconButton
import com.example.ui.theme.skeuoInset
import com.example.ui.theme.skeuoRaised
import com.example.ui.viewmodel.ScreenshotFilter
import com.example.util.FormatUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScreenshotLeaderboardCard(
    files: List<ScreenshotFileInfo>,
    expiredCount: Int,
    expiredBytes: Long,
    totalBytes: Long,
    retentionDays: Int,
    filter: ScreenshotFilter,
    isCleaning: Boolean,
    onFilterChange: (ScreenshotFilter) -> Unit,
    onRetentionChange: (Int) -> Unit,
    onPurgeExpired: () -> Unit,
    onDeleteSingle: (ScreenshotFileInfo) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayedFiles = when (filter) {
        ScreenshotFilter.ALL -> files
        ScreenshotFilter.EXPIRED_ONLY -> files.filter { it.isExpired }
        ScreenshotFilter.PENDING_EXPIRY -> files.filter { !it.isExpired }
    }
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .skeuoRaised(cornerRadius = 14.dp, elevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header: Title & Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .skeuoRaised(cornerRadius = 8.dp, tint = MaterialTheme.colorScheme.primaryContainer, elevation = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoDelete,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.leaderboard_title),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    SkeuoIconButton(
                        onClick = onRefresh,
                        modifier = Modifier.size(30.dp).testTag("refresh_screenshots_btn"),
                        cornerRadius = 8.dp
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.refresh),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            SkeuoDivider()

            // Retention Rule Chip Selector (recessed panel)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .skeuoInset(cornerRadius = 9.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 9.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.retention_threshold_header),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (retentionDays == 1) {
                            stringResource(R.string.retention_24h)
                        } else {
                            stringResource(R.string.retention_days, retentionDays)
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val presets = listOf(1, 3, 7, 14, 30)
                    presets.forEach { days ->
                        val isSelected = retentionDays == days
                        Box(
                            modifier = Modifier
                                .then(
                                    if (isSelected) {
                                        Modifier.skeuoRaised(
                                            cornerRadius = 5.dp,
                                            tint = MaterialTheme.colorScheme.primary,
                                            accent = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                            elevation = 2.dp
                                        )
                                    } else {
                                        Modifier.skeuoInset(
                                            cornerRadius = 5.dp,
                                            fill = MaterialTheme.colorScheme.surface
                                        )
                                    }
                                )
                                .clickable { onRetentionChange(days) }
                                .padding(horizontal = 7.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.days_short, days),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 11.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }
            }

            // Stats Strip (Compact 3-column metrics with thin borders)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Metric 1: Expired
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .skeuoInset(
                            cornerRadius = 8.dp,
                            fill = if (expiredCount > 0) {
                                androidx.compose.ui.graphics.lerp(
                                    MaterialTheme.colorScheme.errorContainer,
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    0.35f
                                )
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            accent = if (expiredCount > 0) MaterialTheme.colorScheme.error.copy(alpha = 0.65f) else null
                        )
                        .padding(horizontal = 7.dp, vertical = 6.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.expired_queue_label),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (expiredCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$expiredCount",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 16.sp
                                ),
                                color = if (expiredCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "(${FormatUtils.formatBytes(context, expiredBytes)})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Metric 2: Total Scanned
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .skeuoInset(cornerRadius = 8.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 7.dp, vertical = 6.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.total_scanned_label),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${files.size}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 16.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "(${FormatUtils.formatBytes(context, totalBytes)})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Quick Purge Button if there are expired files
            AnimatedVisibility(visible = expiredCount > 0) {
                SkeuoButton(
                    onClick = onPurgeExpired,
                    enabled = !isCleaning,
                    accent = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .testTag("purge_expired_screenshots_btn"),
                    cornerRadius = 8.dp
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            R.string.purge_expired_button,
                            expiredCount,
                            FormatUtils.formatBytes(context, expiredBytes)
                        ),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Filter Tabs (All / Expired / Pending)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val filters = listOf(
                    ScreenshotFilter.ALL to stringResource(R.string.filter_all, files.size),
                    ScreenshotFilter.EXPIRED_ONLY to stringResource(R.string.filter_expired, expiredCount),
                    ScreenshotFilter.PENDING_EXPIRY to stringResource(
                        R.string.filter_safe,
                        files.size - expiredCount
                    )
                )
                filters.forEach { (itemFilter, label) ->
                    val isSelected = filter == itemFilter
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (isSelected) {
                                    Modifier.skeuoRaised(
                                        cornerRadius = 5.dp,
                                        tint = MaterialTheme.colorScheme.secondaryContainer,
                                        accent = MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f),
                                        elevation = 2.dp
                                    )
                                } else {
                                    Modifier.skeuoInset(
                                        cornerRadius = 5.dp,
                                        fill = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                            )
                            .clickable { onFilterChange(itemFilter) }
                            .padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 10.sp,
                                color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            // Ranked List / Empty state
            if (displayedFiles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .skeuoInset(cornerRadius = 9.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = stringResource(R.string.no_screenshots_category),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    displayedFiles.forEachIndexed { index, item ->
                        ScreenshotLeaderboardRow(
                            rank = index + 1,
                            item = item,
                            onDelete = { onDeleteSingle(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScreenshotLeaderboardRow(
    rank: Int,
    item: ScreenshotFileInfo,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isExpired = item.isExpired
    val context = LocalContext.current
    val borderCol = if (isExpired) {
        MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    }

    val bgCol = if (isExpired) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .skeuoRaised(
                cornerRadius = 9.dp,
                tint = if (isExpired) {
                    androidx.compose.ui.graphics.lerp(
                        MaterialTheme.colorScheme.errorContainer,
                        MaterialTheme.colorScheme.surface,
                        0.55f
                    )
                } else {
                    MaterialTheme.colorScheme.surface
                },
                accent = if (isExpired) MaterialTheme.colorScheme.error.copy(alpha = 0.55f) else null,
                elevation = 2.dp
            )
            .padding(horizontal = 7.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Rank Badge: #1, #2, etc.
        Box(
            modifier = Modifier
                .size(24.dp)
                .skeuoInset(
                    cornerRadius = 5.dp,
                    fill = if (isExpired) MaterialTheme.colorScheme.error.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
                    accent = if (isExpired) MaterialTheme.colorScheme.error.copy(alpha = 0.5f) else null
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp
                ),
                color = if (isExpired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Thumbnail with Coil
        Box(
            modifier = Modifier
                .size(40.dp)
                .skeuoRaised(cornerRadius = 6.dp, elevation = 2.dp)
                .padding(2.dp)
                .clip(RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = item.uri,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // File Details
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = FormatUtils.formatBytes(context, item.sizeBytes),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            SkeuoHairline(modifier = Modifier.padding(end = 6.dp))
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Age description
                Text(
                    text = stringResource(
                        R.string.age_label,
                        FormatUtils.formatAgeString(context, item.ageDays)
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Expiration badge
                if (isExpired) {
                    Box(
                        modifier = Modifier
                            .skeuoInset(
                                cornerRadius = 4.dp,
                                fill = MaterialTheme.colorScheme.error.copy(alpha = 0.2f),
                                accent = MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                            )
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.expired_badge),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .skeuoInset(
                                cornerRadius = 4.dp,
                                fill = MaterialTheme.colorScheme.primaryContainer,
                                accent = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            )
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = FormatUtils.formatCountdown(context, item.timeUntilExpiryMillis),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Individual Delete button
        SkeuoIconButton(
            onClick = onDelete,
            modifier = Modifier.size(28.dp).testTag("delete_shot_${item.id}"),
            tint = MaterialTheme.colorScheme.errorContainer,
            cornerRadius = 7.dp
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = stringResource(R.string.delete),
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
