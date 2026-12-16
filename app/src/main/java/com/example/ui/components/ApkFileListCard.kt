package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.data.model.ApkFileInfo
import com.example.data.model.FolderFileCategory
import com.example.ui.theme.SkeuoButton
import com.example.ui.theme.SkeuoHairline
import com.example.ui.theme.SkeuoIconButton
import com.example.ui.theme.skeuoInset
import com.example.util.FormatUtils

/**
 * Folder segment of the Files tab: summary panel + single grouped list of detected files.
 */
@Composable
fun ApkFileListCard(
    files: List<ApkFileInfo>,
    folderName: String,
    activeCategories: Set<FolderFileCategory>,
    enabledFileCount: Int,
    enabledFileBytes: Long,
    isCleaning: Boolean,
    onCleanEnabled: () -> Unit,
    onDeleteSingle: (ApkFileInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val categoryCounts = remember(files) { files.groupingBy { it.category }.eachCount() }
    val totalBytes = remember(files) { files.sumOf { it.sizeBytes } }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("apk_file_list_card"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (files.isEmpty()) {
            SkeuoEmptyWell(
                icon = Icons.Default.CheckCircleOutline,
                message = stringResource(R.string.no_files_found)
            )
        } else {
            // Summary panel
            SkeuoPanel {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .skeuoInset(
                                cornerRadius = 12.dp,
                                fill = MaterialTheme.colorScheme.surfaceVariant
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = folderName.ifEmpty { stringResource(R.string.downloads) },
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = FileCategoryUi.formatCounts(context, categoryCounts)
                                    .ifEmpty { stringResource(R.string.no_matching_files) },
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
                                text = FormatUtils.formatBytes(context, totalBytes),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 17.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.files_summary_meta, files.size),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    AnimatedVisibility(visible = enabledFileCount > 0) {
                        SkeuoButton(
                            onClick = onCleanEnabled,
                            enabled = !isCleaning,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("clean_files_only_button"),
                            cornerRadius = 10.dp
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(
                                    R.string.clean_folder_files_button,
                                    enabledFileCount,
                                    FormatUtils.formatBytes(context, enabledFileBytes)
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

            // Single grouped file list
            SkeuoPanel {
                Column(modifier = Modifier.fillMaxWidth()) {
                    files.forEachIndexed { index, file ->
                        if (index > 0) {
                            SkeuoHairline(modifier = Modifier.padding(start = 68.dp, end = 16.dp))
                        }
                        FolderFileRow(
                            file = file,
                            isTargeted = file.category in activeCategories,
                            index = index,
                            onDelete = { onDeleteSingle(file) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderFileRow(
    file: ApkFileInfo,
    isTargeted: Boolean,
    index: Int,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val icon = FileCategoryUi.icon(file.category)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SkeuoSoftIcon(
            icon = icon,
            tint = if (isTargeted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            containerColor = if (isTargeted) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            size = 40.dp,
            iconSize = 20.dp,
            cornerRadius = 10.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = file.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${stringResource(FileCategoryUi.labelRes(file.category))} · ",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = FormatUtils.formatBytes(context, file.sizeBytes),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = if (isTargeted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        R.string.date_bullet,
                        FormatUtils.formatDate(context, file.lastModified)
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(4.dp))
        SkeuoIconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_single_apk_$index"),
            tint = MaterialTheme.colorScheme.errorContainer,
            cornerRadius = 9.dp,
            visualSize = 34.dp
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = stringResource(R.string.delete_this_file),
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
