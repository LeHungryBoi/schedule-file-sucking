package com.example.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.FolderFileCategory
import com.example.ui.theme.SkeuoButton
import com.example.ui.theme.SkeuoHairline
import com.example.ui.theme.SkeuoOutlineButton
import com.example.ui.theme.skeuoInset
import com.example.util.FormatUtils

/**
 * Primary overview hero: one recessed focal readout paired with a single clear sweep button.
 */
@Composable
fun QuickCleanCard(
    folderFileCount: Int,
    folderFileBytes: Long,
    expiredScreenshotCount: Int,
    expiredScreenshotBytes: Long,
    isCleaning: Boolean,
    onCleanAll: () -> Unit,
    onCleanFolderFilesOnly: () -> Unit,
    onCleanScreenshotsOnly: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalReclaimableBytes = folderFileBytes + expiredScreenshotBytes
    val totalPendingFiles = folderFileCount + expiredScreenshotCount
    val context = LocalContext.current
    val errorActive = expiredScreenshotCount > 0

    SkeuoPanel(
        modifier = modifier.testTag("quick_clean_card"),
        elevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Single recessed instrument readout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .skeuoInset(
                        cornerRadius = 14.dp,
                        fill = MaterialTheme.colorScheme.surfaceVariant
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.total_reclaimable_label).uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = FormatUtils.formatBytes(context, totalReclaimableBytes),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 34.sp
                        ),
                        color = if (totalReclaimableBytes > 0) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1
                    )
                    Text(
                        text = if (totalPendingFiles > 0) {
                            stringResource(R.string.items_ready, totalPendingFiles)
                        } else {
                            stringResource(R.string.all_clear)
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Primary Sweep CTA
            SkeuoButton(
                onClick = onCleanAll,
                enabled = totalPendingFiles > 0 && !isCleaning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("clean_all_now_button"),
                cornerRadius = 12.dp,
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                if (isCleaning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isCleaning) {
                        stringResource(R.string.cleaning)
                    } else {
                        stringResource(
                            R.string.sweep_all,
                            FormatUtils.formatBytes(context, totalReclaimableBytes)
                        )
                    },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                )
            }

            // Only show selective split actions when both categories actually have items to clean.
            if (folderFileCount > 0 && expiredScreenshotCount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SkeuoOutlineButton(
                        onClick = onCleanFolderFilesOnly,
                        enabled = !isCleaning,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("clean_files_only_button"),
                        cornerRadius = 10.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.files_button, folderFileCount),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    SkeuoOutlineButton(
                        onClick = onCleanScreenshotsOnly,
                        enabled = !isCleaning,
                        accent = if (errorActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                        contentColor = if (errorActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("clean_shots_only_button"),
                        cornerRadius = 10.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.shots_button, expiredScreenshotCount),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Grouped two-row breakdown on the overview screen; each row navigates straight to its queue.
 */
@Composable
fun QueuedItemsPanel(
    folderName: String,
    folderFileCount: Int,
    folderFileBytes: Long,
    folderCategoryCounts: Map<FolderFileCategory, Int>,
    folderRuleEnabled: Boolean,
    folderActiveCategories: Set<FolderFileCategory>,
    expiredScreenshotCount: Int,
    expiredScreenshotBytes: Long,
    screenshotsRuleEnabled: Boolean,
    screenshotsActiveCategories: Set<FolderFileCategory>,
    retentionDays: Int,
    onOpenFolder: () -> Unit,
    onOpenScreenshots: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shotsActive = expiredScreenshotCount > 0

    val folderSubtitle = when {
        !folderRuleEnabled -> stringResource(R.string.rule_paused)
        folderActiveCategories.isEmpty() -> stringResource(R.string.rule_no_types)
        folderFileCount > 0 -> FileCategoryUi.formatCounts(context, folderCategoryCounts)
            .ifEmpty { FileCategoryUi.formatCategoryList(context, folderActiveCategories) }
        else -> FileCategoryUi.formatCategoryList(context, folderActiveCategories)
    }

    val screenshotsSubtitle = when {
        !screenshotsRuleEnabled -> stringResource(R.string.rule_paused)
        screenshotsActiveCategories.isEmpty() -> stringResource(R.string.rule_no_types)
        else -> "${stringResource(R.string.older_than_days, retentionDays)} · ${
            FileCategoryUi.formatCategoryList(context, screenshotsActiveCategories, maxVisible = 2)
        }"
    }

    Column(modifier = modifier.fillMaxWidth()) {
        SkeuoSectionHeader(title = stringResource(R.string.section_queued_items))
        SkeuoPanel {
            Column(modifier = Modifier.fillMaxWidth()) {
                QueueSummaryRow(
                    icon = Icons.Default.Folder,
                    iconTint = MaterialTheme.colorScheme.primary,
                    iconContainer = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                    title = folderName.ifEmpty { stringResource(R.string.segment_folder) },
                    subtitle = folderSubtitle,
                    bytesText = FormatUtils.formatBytes(context, folderFileBytes),
                    countText = stringResource(R.string.item_count_short, folderFileCount),
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    onClick = onOpenFolder,
                    testTag = "overview_folder_row"
                )
                SkeuoHairline(modifier = Modifier.padding(start = 68.dp, end = 16.dp))
                QueueSummaryRow(
                    icon = Icons.Default.PhotoLibrary,
                    iconTint = if (shotsActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                    iconContainer = if (shotsActive) {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f)
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
                    },
                    title = stringResource(R.string.segment_screenshots),
                    subtitle = screenshotsSubtitle,
                    bytesText = FormatUtils.formatBytes(context, expiredScreenshotBytes),
                    countText = stringResource(R.string.item_count_short, expiredScreenshotCount),
                    valueColor = if (shotsActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    onClick = onOpenScreenshots,
                    testTag = "overview_screenshots_row"
                )
            }
        }
    }
}

@Composable
private fun QueueSummaryRow(
    icon: ImageVector,
    iconTint: Color,
    iconContainer: Color,
    title: String,
    subtitle: String,
    bytesText: String,
    countText: String,
    valueColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SkeuoSoftIcon(
            icon = icon,
            tint = iconTint,
            containerColor = iconContainer
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = bytesText,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                ),
                color = valueColor,
                maxLines = 1
            )
            Text(
                text = countText,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
    }
}
