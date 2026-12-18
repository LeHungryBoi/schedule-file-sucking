package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Screenshot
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.FolderType
import com.example.data.model.ManagedFolder
import com.example.ui.theme.SkeuoHairline
import com.example.ui.viewmodel.UiState
import com.example.util.FormatUtils

@Composable
fun FolderCard(
    folder: ManagedFolder,
    uiState: UiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val (count, bytes) = uiState.getReclaimableForFolder(folder)

    val folderIcon = when (folder.type) {
        FolderType.DOWNLOADS -> Icons.Default.Download
        FolderType.SCREENSHOTS -> Icons.Default.Screenshot
        FolderType.CUSTOM -> Icons.Default.FolderSpecial
    }

    val iconTint = when (folder.type) {
        FolderType.DOWNLOADS -> MaterialTheme.colorScheme.primary
        FolderType.SCREENSHOTS -> MaterialTheme.colorScheme.secondary
        FolderType.CUSTOM -> MaterialTheme.colorScheme.tertiary
    }

    val containerColor = when (folder.type) {
        FolderType.DOWNLOADS -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        FolderType.SCREENSHOTS -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
        FolderType.CUSTOM -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
    }

    SkeuoPanel(
        modifier = modifier
            .fillMaxWidth()
            .testTag("folder_card_${folder.id}")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Icon + Name & Path + Active Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SkeuoSoftIcon(
                        icon = folderIcon,
                        tint = iconTint,
                        containerColor = containerColor,
                        size = 42.dp,
                        iconSize = 22.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = folder.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp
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

                SkeuoTag(
                    text = if (folder.isEnabled) {
                        stringResource(R.string.folder_active_badge)
                    } else {
                        stringResource(R.string.folder_paused_badge)
                    },
                    color = if (folder.isEnabled) iconTint else MaterialTheme.colorScheme.outline
                )
            }

            // Middle Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (folder.isEnabled && count > 0) {
                        "$count file(s) · ${FormatUtils.formatBytes(context, bytes)} reclaimable"
                    } else if (!folder.isEnabled) {
                        stringResource(R.string.rule_paused)
                    } else {
                        stringResource(R.string.no_matching_files)
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = if (folder.isEnabled && count > 0) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )

                // Active rules count / retention pill
                val ruleLabel = if (!folder.isEnabled) {
                    stringResource(R.string.rule_off_short)
                } else if (folder.type == FolderType.SCREENSHOTS) {
                    ">${folder.retentionDays}d"
                } else {
                    "${folder.activeCategories.size} type(s)"
                }
                SkeuoTag(
                    text = ruleLabel,
                    color = if (folder.isEnabled && folder.activeCategories.isNotEmpty()) {
                        iconTint
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            SkeuoHairline()

            // Bottom Navigation Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeSummary = if (folder.isEnabled && folder.activeCategories.isNotEmpty()) {
                    val cats = folder.activeCategories.take(2).joinToString(", ") {
                        it.name.lowercase().replaceFirstChar { c -> c.titlecase() }
                    }
                    val more = folder.activeCategories.size - 2
                    if (more > 0) "$cats +$more" else cats
                } else {
                    stringResource(R.string.rule_no_types)
                }

                Text(
                    text = "Rules: $activeSummary",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Settings & Rules",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = stringResource(R.string.folder_card_tap_hint),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddFolderCard(
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SkeuoPanel(
        modifier = modifier
            .fillMaxWidth()
            .testTag("add_folder_card")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onAddClick
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SkeuoSoftIcon(
                icon = Icons.Default.CreateNewFolder,
                tint = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                size = 42.dp,
                iconSize = 22.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.add_folder_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.add_folder_subtitle),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.add_folder_title),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
