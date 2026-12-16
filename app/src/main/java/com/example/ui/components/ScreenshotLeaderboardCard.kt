package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.data.model.FolderFileCategory
import com.example.data.model.ScreenshotFileInfo
import com.example.ui.theme.SkeuoButton
import com.example.ui.theme.SkeuoHairline
import com.example.ui.theme.SkeuoIconButton
import com.example.ui.theme.skeuoInset
import com.example.ui.viewmodel.ScreenshotFilter
import com.example.util.FormatUtils

/**
 * Screenshots segment of the Files tab: metrics & retention panel, filter track, and single grouped list.
 */
@Composable
fun ScreenshotLeaderboardCard(
    files: List<ScreenshotFileInfo>,
    activeCategories: Set<FolderFileCategory>,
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
    modifier: Modifier = Modifier
) {
    val isEligible = { item: ScreenshotFileInfo -> item.isExpired && item.category in activeCategories }
    val displayedFiles = when (filter) {
        ScreenshotFilter.ALL -> files
        ScreenshotFilter.EXPIRED_ONLY -> files.filter(isEligible)
        ScreenshotFilter.PENDING_EXPIRY -> files.filter { !isEligible(it) }
    }
    val context = LocalContext.current
    val hasExpired = expiredCount > 0

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Summary + Retention control panel
        SkeuoPanel {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Single recessed 2-column metric readout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .skeuoInset(
                            cornerRadius = 12.dp,
                            fill = MaterialTheme.colorScheme.surfaceVariant
                        )
                        .padding(vertical = 14.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetricColumn(
                        label = stringResource(R.string.expired_queue_label),
                        count = "$expiredCount",
                        bytes = FormatUtils.formatBytes(context, expiredBytes),
                        accent = if (hasExpired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        labelColor = if (hasExpired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    SkeuoVerticalHairline(modifier = Modifier.padding(vertical = 4.dp))
                    MetricColumn(
                        label = stringResource(R.string.total_scanned_label),
                        count = "${files.size}",
                        bytes = FormatUtils.formatBytes(context, totalBytes),
                        accent = MaterialTheme.colorScheme.onSurface,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Retention preset segmented track
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (retentionDays == 1) {
                                stringResource(R.string.retention_24h)
                            } else {
                                stringResource(R.string.retention_days, retentionDays)
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.days_short, retentionDays),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    SkeuoSegmentedControl(
                        options = listOf(1, 3, 7, 14, 30).map { days ->
                            SegmentedOption(
                                value = days,
                                label = stringResource(R.string.days_short, days)
                            )
                        },
                        selected = retentionDays,
                        onSelect = onRetentionChange,
                        monospace = true
                    )

                    if (activeCategories.isEmpty()) {
                        Text(
                            text = stringResource(R.string.screenshots_rule_disabled_hint),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Purge Expired CTA
                AnimatedVisibility(visible = hasExpired) {
                    SkeuoButton(
                        onClick = onPurgeExpired,
                        enabled = !isCleaning,
                        accent = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("purge_expired_screenshots_btn"),
                        cornerRadius = 10.dp
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                R.string.purge_expired_button,
                                expiredCount,
                                FormatUtils.formatBytes(context, expiredBytes)
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Filter segmented track
        if (files.isNotEmpty()) {
            SkeuoSegmentedControl(
                options = listOf(
                    SegmentedOption(ScreenshotFilter.ALL, stringResource(R.string.filter_all, files.size)),
                    SegmentedOption(ScreenshotFilter.EXPIRED_ONLY, stringResource(R.string.filter_expired, expiredCount)),
                    SegmentedOption(
                        ScreenshotFilter.PENDING_EXPIRY,
                        stringResource(R.string.filter_safe, files.size - expiredCount)
                    )
                ),
                selected = filter,
                onSelect = onFilterChange,
                activeTint = MaterialTheme.colorScheme.secondary,
                activeContentColor = MaterialTheme.colorScheme.onSecondary
            )
        }

        // Ranked list or empty state
        if (displayedFiles.isEmpty()) {
            SkeuoEmptyWell(
                icon = Icons.Default.CheckCircle,
                message = stringResource(R.string.no_screenshots_category)
            )
        } else {
            SkeuoPanel {
                Column(modifier = Modifier.fillMaxWidth()) {
                    displayedFiles.forEachIndexed { index, item ->
                        if (index > 0) {
                            SkeuoHairline(modifier = Modifier.padding(horizontal = 16.dp))
                        }
                        ScreenshotLeaderboardRow(
                            rank = index + 1,
                            item = item,
                            isTargeted = item.category in activeCategories,
                            onDelete = { onDeleteSingle(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricColumn(
    label: String,
    count: String,
    bytes: String,
    accent: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = count,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                fontSize = 22.sp
            ),
            color = accent,
            maxLines = 1
        )
        Text(
            text = bytes,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun ScreenshotLeaderboardRow(
    rank: Int,
    item: ScreenshotFileInfo,
    isTargeted: Boolean,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEligible = item.isExpired && isTargeted
    val context = LocalContext.current
    val rowTint = if (isEligible) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.22f)
    } else {
        Color.Transparent
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(rowTint)
            .heightIn(min = 72.dp)
            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#$rank",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            ),
            color = if (isEligible) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(min = 26.dp)
        )

        Spacer(modifier = Modifier.width(6.dp))

        if (item.category == FolderFileCategory.IMAGES) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(
                        width = 1.dp,
                        color = if (isEligible) {
                            MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        },
                        shape = RoundedCornerShape(8.dp)
                    )
            ) {
                AsyncImage(
                    model = item.uri,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(46.dp)
                )
            }
        } else {
            SkeuoSoftIcon(
                icon = FileCategoryUi.icon(item.category),
                tint = when {
                    isEligible -> MaterialTheme.colorScheme.error
                    isTargeted -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                containerColor = when {
                    isEligible -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                    isTargeted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                size = 46.dp,
                iconSize = 22.dp,
                cornerRadius = 8.dp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${stringResource(FileCategoryUi.labelRes(item.category))} · ${FormatUtils.formatAgeString(context, item.ageDays)} · ${FormatUtils.formatBytes(context, item.sizeBytes)}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            when {
                isEligible -> SkeuoTag(
                    text = stringResource(R.string.expired_badge),
                    color = MaterialTheme.colorScheme.error
                )
                !item.isExpired -> SkeuoTag(
                    text = FormatUtils.formatCountdown(context, item.timeUntilExpiryMillis),
                    color = if (isTargeted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                else -> SkeuoTag(
                    text = stringResource(R.string.rule_off_short),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        SkeuoIconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_shot_${item.id}"),
            tint = MaterialTheme.colorScheme.errorContainer,
            cornerRadius = 9.dp,
            visualSize = 34.dp
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = stringResource(R.string.delete),
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
