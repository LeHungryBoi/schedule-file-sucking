package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FolderFileCategory
import com.example.ui.theme.SkeuoButton
import com.example.ui.theme.SkeuoHairline
import com.example.ui.theme.SkeuoOutlineButton
import com.example.ui.theme.skeuoRaised
import com.example.ui.viewmodel.CombinedCleanResult
import com.example.ui.viewmodel.UiState
import com.example.util.FormatUtils

enum class CleanTargetMode {
    ALL,
    FILES,
    SCREENSHOTS
}

@Composable
fun CleanConfirmDialog(
    targetMode: CleanTargetMode,
    uiState: UiState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val titleText = when (targetMode) {
        CleanTargetMode.FILES -> stringResource(R.string.confirm_delete_files_title)
        CleanTargetMode.SCREENSHOTS -> stringResource(R.string.confirm_purge_screenshots_title)
        CleanTargetMode.ALL -> stringResource(R.string.confirm_full_sweep_title)
    }
    val descriptionText = when (targetMode) {
        CleanTargetMode.FILES -> stringResource(
            R.string.confirm_delete_files_message,
            uiState.enabledFolderFiles.size,
            uiState.folderDisplayName,
            FormatUtils.formatBytes(context, uiState.enabledFolderBytes)
        )
        CleanTargetMode.SCREENSHOTS -> stringResource(
            R.string.confirm_purge_screenshots_message,
            uiState.expiredScreenshotCount,
            uiState.scheduleConfig.screenshotMaxAgeDays,
            FormatUtils.formatBytes(context, uiState.expiredScreenshotBytes)
        )
        CleanTargetMode.ALL -> stringResource(
            R.string.confirm_full_sweep_message,
            uiState.enabledFolderFiles.size,
            uiState.expiredScreenshotCount,
            FormatUtils.formatBytes(context, uiState.enabledFolderBytes + uiState.expiredScreenshotBytes)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.skeuoRaised(cornerRadius = 18.dp, elevation = 14.dp),
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(18.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CleaningServices,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(titleText, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        },
        text = {
            Text(
                text = descriptionText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            SkeuoButton(
                onClick = onConfirm,
                accent = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                modifier = Modifier
                    .height(44.dp)
                    .testTag("confirm_clean_button"),
                cornerRadius = 10.dp
            ) {
                Text(stringResource(R.string.execute_purge), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            SkeuoOutlineButton(
                onClick = onDismiss,
                modifier = Modifier.height(44.dp),
                cornerRadius = 10.dp
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
fun CleanResultDialog(
    result: CombinedCleanResult,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val details = buildList {
        FolderFileCategory.entries.forEach { cat ->
            val entry = result.folderBreakdown[cat]
            if (entry != null && entry.first > 0) {
                add(
                    stringResource(
                        R.string.result_category_item,
                        entry.first,
                        stringResource(FileCategoryUi.labelRes(cat)),
                        FormatUtils.formatBytes(context, entry.second)
                    )
                )
            }
        }
        if (result.screenshotsDeleted > 0) {
            add(stringResource(R.string.result_screenshots, result.screenshotsDeleted, FormatUtils.formatBytes(context, result.screenshotBytes)))
        }
    }.joinToString(stringResource(R.string.and_connector_spaced))

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.skeuoRaised(cornerRadius = 18.dp, elevation = 14.dp),
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(18.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.ThumbUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    stringResource(R.string.maintenance_complete),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Text(
                text = stringResource(
                    R.string.result_summary,
                    details,
                    FormatUtils.formatBytes(context, result.totalBytes)
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            SkeuoButton(
                onClick = onDismiss,
                modifier = Modifier
                    .height(44.dp)
                    .testTag("dismiss_result_button"),
                cornerRadius = 10.dp
            ) {
                Text(stringResource(R.string.ok), fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun HowItWorksDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.skeuoRaised(cornerRadius = 18.dp, elevation = 14.dp),
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(18.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    stringResource(R.string.architecture_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoSection(
                    title = stringResource(R.string.architecture_idle_title),
                    body = stringResource(R.string.architecture_idle_body)
                )
                SkeuoHairline()
                InfoSection(
                    title = stringResource(R.string.architecture_time_title),
                    body = stringResource(R.string.architecture_time_body)
                )
                SkeuoHairline()
                InfoSection(
                    title = stringResource(R.string.architecture_media_title),
                    body = stringResource(R.string.architecture_media_body)
                )
            }
        },
        confirmButton = {
            SkeuoButton(
                onClick = onDismiss,
                modifier = Modifier.height(44.dp),
                cornerRadius = 10.dp
            ) {
                Text(stringResource(R.string.understood), fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun InfoSection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
