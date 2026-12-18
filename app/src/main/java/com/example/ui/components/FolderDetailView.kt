package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.model.FolderType
import com.example.data.model.ManagedFolder
import com.example.data.model.ScreenshotFileInfo
import com.example.ui.theme.SkeuoButton
import com.example.ui.theme.SkeuoCheckbox
import com.example.ui.theme.SkeuoHairline
import com.example.ui.theme.SkeuoIconButton
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UiState
import com.example.util.FormatUtils

@Composable
fun FolderDetailView(
    folder: ManagedFolder,
    uiState: UiState,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler { onBack() }

    val (reclaimableCount, reclaimableBytes) = uiState.getReclaimableForFolder(folder)
    val filesInFolder = uiState.getFilesForFolder(folder)
    var showRemoveDialog by remember { mutableStateOf(false) }
    var showCleanConfirmDialog by remember { mutableStateOf(false) }

    val totalCategories = FolderFileCategory.entries.size

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .testTag("folder_detail_view"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Navigation Header
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    SkeuoIconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("back_to_folders_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_to_folders),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = folder.displayName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = folder.pathHint,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!folder.isBuiltIn) {
                    SkeuoIconButton(
                        onClick = { showRemoveDialog = true },
                        modifier = Modifier.testTag("remove_folder_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.remove_folder_button),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        // 2. Folder Rule & Options Settings
        item(key = "rule_card") {
            SkeuoSectionHeader(title = stringResource(R.string.section_folder_rules))

            SkeuoPanel(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Master Toggle Row
                    SwitchSettingRow(
                        title = stringResource(R.string.clean_folder_title, folder.displayName),
                        subtitle = if (folder.isEnabled) {
                            stringResource(R.string.rule_types_selected, folder.enabledCategories.size, totalCategories)
                        } else {
                            stringResource(R.string.rule_paused)
                        },
                        checked = folder.isEnabled,
                        onCheckedChange = { viewModel.toggleFolderEnabledById(folder.id, it) },
                        checkedColor = MaterialTheme.colorScheme.primary,
                        testTag = "folder_enabled_switch_${folder.id}"
                    )

                    AnimatedVisibility(visible = folder.isEnabled) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Retention window setting for Screenshots or age-filtered folders
                            if (folder.type == FolderType.SCREENSHOTS || folder.retentionDays > 0) {
                                SkeuoHairline(modifier = Modifier.padding(horizontal = 16.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.retention_window_label),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (folder.retentionDays <= 1) {
                                                stringResource(R.string.retention_one_day)
                                            } else {
                                                stringResource(R.string.retention_many_days, folder.retentionDays)
                                            },
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            ),
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    SkeuoSegmentedControl(
                                        options = listOf(1, 3, 7, 14, 30).map { days ->
                                            SegmentedOption(days, stringResource(R.string.days_short, days))
                                        },
                                        selected = folder.retentionDays.coerceAtLeast(1),
                                        onSelect = { viewModel.updateFolderRetentionDaysById(folder.id, it) },
                                        activeTint = MaterialTheme.colorScheme.secondary,
                                        activeContentColor = MaterialTheme.colorScheme.onSecondary,
                                        monospace = true
                                    )
                                }
                            }

                            SkeuoHairline(modifier = Modifier.padding(horizontal = 16.dp))

                            // Categories Section Heading
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.file_types_header).uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.file_types_hint),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // 7 Categories Checklist with count & bytes in this folder
                            FolderFileCategory.entries.forEachIndexed { index, category ->
                                if (index > 0) {
                                    SkeuoHairline(modifier = Modifier.padding(start = 56.dp, end = 16.dp))
                                }

                                val countInFolder: Int
                                val bytesInFolder: Long
                                if (folder.type == FolderType.SCREENSHOTS) {
                                    val catShots = uiState.scannedScreenshots.filter { it.category == category }
                                    countInFolder = catShots.size
                                    bytesInFolder = catShots.sumOf { it.sizeBytes }
                                } else {
                                    val catFiles = filesInFolder.filter { it.category == category }
                                    countInFolder = catFiles.size
                                    bytesInFolder = catFiles.sumOf { it.sizeBytes }
                                }

                                val isChecked = category in folder.enabledCategories

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.toggleFolderCategoryById(folder.id, category) }
                                        .padding(horizontal = 16.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        SkeuoSoftIcon(
                                            icon = FileCategoryUi.icon(category),
                                            tint = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            containerColor = if (isChecked) {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                            }
                                        )
                                        Column {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = stringResource(FileCategoryUi.labelRes(category)),
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.5.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (countInFolder > 0) {
                                                    SkeuoTag(
                                                        text = "$countInFolder (${FormatUtils.formatBytes(context, bytesInFolder)})",
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                            Text(
                                                text = stringResource(FileCategoryUi.formatsRes(category)),
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Normal
                                                ),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    SkeuoCheckbox(
                                        checked = isChecked,
                                        onCheckedChange = { viewModel.toggleFolderCategoryById(folder.id, category) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Quick Clean Action for this folder
        item(key = "clean_action") {
            SkeuoSectionHeader(title = "CLEANUP ACTION")

            SkeuoPanel(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.clean_this_folder),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (folder.isEnabled && reclaimableCount > 0) {
                                    "$reclaimableCount item(s) eligible · ${FormatUtils.formatBytes(context, reclaimableBytes)}"
                                } else if (!folder.isEnabled) {
                                    stringResource(R.string.rule_paused)
                                } else {
                                    stringResource(R.string.no_matching_files)
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (folder.isEnabled && reclaimableCount > 0) {
                            SkeuoTag(
                                text = FormatUtils.formatBytes(context, reclaimableBytes),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    SkeuoButton(
                        onClick = { showCleanConfirmDialog = true },
                        enabled = folder.isEnabled && reclaimableCount > 0 && !uiState.isCleaning,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clean_single_folder_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (folder.isEnabled && reclaimableCount > 0) {
                                stringResource(
                                    R.string.folder_clean_now_button,
                                    folder.displayName,
                                    FormatUtils.formatBytes(context, reclaimableBytes)
                                )
                            } else {
                                stringResource(R.string.clean_this_folder)
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        )
                    }
                }
            }
        }

        // 4. Scanned Files in Folder Header
        item(key = "files_header") {
            SkeuoSectionHeader(
                title = if (folder.type == FolderType.SCREENSHOTS) {
                    "Screenshots in Gallery (${uiState.scannedScreenshots.size})"
                } else {
                    "Files in Folder (${filesInFolder.size})"
                }
            )
        }

        // 5. Files List Preview
        if (folder.type == FolderType.SCREENSHOTS) {
            val shots = uiState.scannedScreenshots.take(30)
            if (shots.isEmpty()) {
                item(key = "empty_shots") {
                    SkeuoEmptyWell(
                        icon = Icons.Default.Image,
                        message = stringResource(R.string.no_matching_files)
                    )
                }
            } else {
                items(shots, key = { "shot_${it.id}" }) { shot ->
                    ScreenshotRowItem(
                        shot = shot,
                        onDelete = { viewModel.deleteSingleScreenshot(shot) }
                    )
                }
            }
        } else {
            val displayFiles = filesInFolder.take(35)
            if (displayFiles.isEmpty()) {
                item(key = "empty_files") {
                    SkeuoEmptyWell(
                        icon = Icons.Default.Folder,
                        message = stringResource(R.string.no_matching_files)
                    )
                }
            } else {
                items(displayFiles, key = { it.path }) { file ->
                    FileRowItem(
                        file = file,
                        isTargeted = file.category in folder.activeCategories,
                        onDelete = { viewModel.deleteSingleApk(file) }
                    )
                }
            }
        }
    }

    // Dialogs
    if (showRemoveDialog) {
        AlertDialog(
            onDismissRequest = { showRemoveDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.remove_folder_button),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.remove_folder_confirm),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRemoveDialog = false
                        viewModel.removeCustomFolder(folder.id)
                        onBack()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(
                        stringResource(R.string.delete),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showCleanConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showCleanConfirmDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.clean_folder_dialog_title, folder.displayName),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.clean_folder_dialog_message,
                        reclaimableCount,
                        folder.displayName,
                        FormatUtils.formatBytes(context, reclaimableBytes)
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCleanConfirmDialog = false
                        viewModel.cleanSpecificFolder(folder.id)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(
                        stringResource(R.string.execute_purge),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showCleanConfirmDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun FileRowItem(
    file: ApkFileInfo,
    isTargeted: Boolean,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    SkeuoPanel(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SkeuoSoftIcon(
                    icon = FileCategoryUi.icon(file.category),
                    tint = if (isTargeted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    size = 38.dp,
                    iconSize = 20.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = file.name,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = FormatUtils.formatBytes(context, file.sizeBytes),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isTargeted) {
                            SkeuoTag(
                                text = "Marked for purge",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            SkeuoIconButton(
                onClick = onDelete
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = stringResource(R.string.delete_this_file),
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun ScreenshotRowItem(
    shot: ScreenshotFileInfo,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    SkeuoPanel(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SkeuoSoftIcon(
                    icon = Icons.Default.Image,
                    tint = if (shot.isExpired) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    size = 38.dp,
                    iconSize = 20.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = shot.name,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = FormatUtils.formatBytes(context, shot.sizeBytes),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (shot.isExpired) {
                            SkeuoTag(
                                text = "Expired",
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            SkeuoIconButton(
                onClick = onDelete
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = stringResource(R.string.delete),
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
