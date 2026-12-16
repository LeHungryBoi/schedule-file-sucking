package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.SkeuoButton
import com.example.ui.theme.SkeuoDivider
import com.example.ui.theme.SkeuoHairline
import com.example.ui.theme.SkeuoIconButton
import com.example.ui.theme.SkeuoOutlineButton
import com.example.ui.theme.skeuoInset
import com.example.ui.theme.skeuoRaised
import com.example.util.FormatUtils

@Composable
fun QuickCleanCard(
    folderFileCount: Int,
    folderFileBytes: Long,
    apkCount: Int,
    videoCount: Int,
    otherFileCount: Int,
    expiredScreenshotCount: Int,
    expiredScreenshotBytes: Long,
    folderName: String,
    isScanning: Boolean,
    isCleaning: Boolean,
    onCleanAll: () -> Unit,
    onCleanFolderFilesOnly: () -> Unit,
    onCleanScreenshotsOnly: () -> Unit,
    onRefreshScan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalReclaimableBytes = folderFileBytes + expiredScreenshotBytes
    val totalPendingFiles = folderFileCount + expiredScreenshotCount
    val context = LocalContext.current
    val errorActive = expiredScreenshotCount > 0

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
            // Header Row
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
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.sweep_monitor_title),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    SkeuoIconButton(
                        onClick = onRefreshScan,
                        enabled = !isScanning && !isCleaning,
                        modifier = Modifier.size(30.dp).testTag("refresh_scan_button"),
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

            // Recessed metrics row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Metric 1: Folder Files
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .skeuoInset(cornerRadius = 9.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 7.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.folder_files_label),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$folderFileCount",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 16.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "(${FormatUtils.formatBytes(context, folderFileBytes)})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        SkeuoHairline()
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = folderName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(
                                R.string.folder_breakdown,
                                apkCount,
                                videoCount,
                                otherFileCount
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                // Metric 2: Expired Screenshots
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .skeuoInset(
                            cornerRadius = 9.dp,
                            fill = if (errorActive) {
                                lerp(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.surfaceVariant, 0.35f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            accent = if (errorActive) MaterialTheme.colorScheme.error.copy(alpha = 0.65f) else null
                        )
                        .padding(horizontal = 8.dp, vertical = 7.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = if (errorActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.expired_shots_label),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (errorActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$expiredScreenshotCount",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 16.sp
                                ),
                                color = if (errorActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "(${FormatUtils.formatBytes(context, expiredScreenshotBytes)})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        SkeuoHairline()
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.auto_scanned_media_store),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Total reclaim banner (recessed readout)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .skeuoInset(cornerRadius = 7.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 8.dp, vertical = 7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.total_reclaimable),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = FormatUtils.formatBytes(context, totalReclaimableBytes),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp
                        ),
                        color = if (totalReclaimableBytes > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SkeuoButton(
                    onClick = onCleanAll,
                    enabled = totalPendingFiles > 0 && !isCleaning,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(38.dp)
                        .testTag("clean_all_now_button"),
                    cornerRadius = 8.dp,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isCleaning) {
                            stringResource(R.string.cleaning)
                        } else {
                            stringResource(
                                R.string.sweep_all,
                                FormatUtils.formatBytes(context, totalReclaimableBytes)
                            )
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    )
                }

                SkeuoOutlineButton(
                    onClick = onCleanFolderFilesOnly,
                    enabled = folderFileCount > 0 && !isCleaning,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(38.dp)
                        .testTag("clean_files_only_button"),
                    cornerRadius = 8.dp,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.files_button, folderFileCount),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                    )
                }

                SkeuoOutlineButton(
                    onClick = onCleanScreenshotsOnly,
                    enabled = expiredScreenshotCount > 0 && !isCleaning,
                    accent = if (errorActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                    contentColor = if (errorActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .testTag("clean_shots_only_button"),
                    cornerRadius = 8.dp,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.shots_button, expiredScreenshotCount),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                    )
                }
            }
        }
    }
}
