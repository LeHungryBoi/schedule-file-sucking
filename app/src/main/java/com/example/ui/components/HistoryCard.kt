package com.example.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CleanupHistoryItem
import com.example.data.preferences.StatsData
import com.example.ui.theme.SkeuoHairline
import com.example.ui.theme.skeuoInset
import com.example.util.FormatUtils

/**
 * Logs tab body: prominent lifetime totals panel paired with a clean chronological activity panel.
 */
@Composable
fun HistoryCard(
    stats: StatsData,
    history: List<CleanupHistoryItem>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("history_card"),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Lifetime stats section
        Column(modifier = Modifier.fillMaxWidth()) {
            SkeuoSectionHeader(title = stringResource(R.string.section_lifetime_stats))
            SkeuoPanel {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .skeuoInset(
                                cornerRadius = 14.dp,
                                fill = MaterialTheme.colorScheme.surfaceVariant
                            )
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.space_reclaimed_label),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.9.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = FormatUtils.formatBytes(context, stats.totalBytesReclaimed),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 30.sp
                                ),
                                color = MaterialTheme.colorScheme.secondary,
                                maxLines = 1
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LifetimeCounter(
                            value = "${stats.totalApksDeleted}",
                            label = stringResource(R.string.apks_purged_label),
                            modifier = Modifier.weight(1f)
                        )
                        SkeuoVerticalHairline(modifier = Modifier.padding(vertical = 4.dp))
                        LifetimeCounter(
                            value = "${stats.totalScreenshotsDeleted}",
                            label = stringResource(R.string.shots_purged_label),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Activity log section
        Column(modifier = Modifier.fillMaxWidth()) {
            SkeuoSectionHeader(title = stringResource(R.string.section_activity_log))
            if (history.isEmpty()) {
                SkeuoEmptyWell(
                    icon = Icons.Default.History,
                    message = stringResource(R.string.no_history),
                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                SkeuoPanel {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        history.take(30).forEachIndexed { index, item ->
                            if (index > 0) {
                                SkeuoHairline(modifier = Modifier.padding(start = 68.dp, end = 16.dp))
                            }
                            HistoryLogRow(item = item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LifetimeCounter(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 4.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                fontSize = 20.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HistoryLogRow(item: CleanupHistoryItem) {
    val context = LocalContext.current
    val breakdown = buildList {
        if (item.apksDeleted > 0) add(stringResource(R.string.history_apk, item.apksDeleted))
        if (item.videosDeleted > 0) add(stringResource(R.string.history_video, item.videosDeleted))
        if (item.otherFilesDeleted > 0) add(stringResource(R.string.history_other, item.otherFilesDeleted))
        if (item.screenshotsDeleted > 0) add(stringResource(R.string.history_shot, item.screenshotsDeleted))
        if (isEmpty() && item.filesDeleted > 0) add(stringResource(R.string.history_files, item.filesDeleted))
    }.joinToString(stringResource(R.string.breakdown_connector))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SkeuoSoftIcon(
            icon = if (item.isAutomated) Icons.Default.AutoAwesome else Icons.Default.TouchApp,
            tint = if (item.isAutomated) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
            containerColor = if (item.isAutomated) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
            } else {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
            },
            size = 40.dp,
            iconSize = 18.dp,
            cornerRadius = 20.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(
                    if (item.isAutomated) R.string.history_scheduled
                    else R.string.history_manual
                ),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = FormatUtils.formatDate(context, item.timestamp),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (breakdown.isNotEmpty()) {
                Text(
                    text = breakdown,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = stringResource(
                R.string.plus_bytes,
                FormatUtils.formatBytes(context, item.bytesReclaimed)
            ),
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            ),
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 1
        )
    }
}
