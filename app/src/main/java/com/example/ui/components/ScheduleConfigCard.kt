package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.FolderCleanRule
import com.example.data.model.FolderFileCategory
import com.example.data.model.IntervalUnit
import com.example.data.model.ScheduleConfig
import com.example.data.model.ScheduleMode
import com.example.data.model.TargetFolder
import com.example.ui.theme.SkeuoCheckbox
import com.example.ui.theme.SkeuoHairline
import com.example.ui.theme.SkeuoIconButton
import com.example.ui.theme.SkeuoSwitch
import com.example.ui.theme.skeuoInset
import com.example.util.FormatUtils
import java.util.Calendar

/**
 * Rules tab body split into three calm, titled grouped panels: Folder Rules, Schedule, and Conditions.
 */
@Composable
fun ScheduleConfigCard(
    config: ScheduleConfig,
    selectedFolder: TargetFolder,
    folderDisplayName: String,
    onSelectFolder: (TargetFolder) -> Unit,
    onUpdateFolderRuleEnabled: (TargetFolder, Boolean) -> Unit,
    onToggleFolderCategory: (TargetFolder, FolderFileCategory) -> Unit,
    onUpdateScreenshotRetentionDays: (Int) -> Unit,
    onUpdateMode: (ScheduleMode) -> Unit,
    onUpdateInterval: (Int, IntervalUnit) -> Unit,
    onUpdateTargetTime: (Int, Int) -> Unit,
    onUpdateDayOfWeek: (Int) -> Unit,
    onUpdateConstraints: (Boolean, Boolean) -> Unit,
    onUpdateNotification: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("schedule_config_card"),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        FolderRulesSection(
            config = config,
            selectedFolder = selectedFolder,
            folderDisplayName = folderDisplayName,
            onSelectFolder = onSelectFolder,
            onUpdateFolderRuleEnabled = onUpdateFolderRuleEnabled,
            onToggleFolderCategory = onToggleFolderCategory,
            onUpdateScreenshotRetentionDays = onUpdateScreenshotRetentionDays
        )

        ScheduleSection(
            config = config,
            onUpdateMode = onUpdateMode,
            onUpdateInterval = onUpdateInterval,
            onUpdateTargetTime = onUpdateTargetTime,
            onUpdateDayOfWeek = onUpdateDayOfWeek
        )

        ConditionsSection(
            config = config,
            onUpdateConstraints = onUpdateConstraints,
            onUpdateNotification = onUpdateNotification
        )
    }
}

@Composable
private fun FolderRulesSection(
    config: ScheduleConfig,
    selectedFolder: TargetFolder,
    folderDisplayName: String,
    onSelectFolder: (TargetFolder) -> Unit,
    onUpdateFolderRuleEnabled: (TargetFolder, Boolean) -> Unit,
    onToggleFolderCategory: (TargetFolder, FolderFileCategory) -> Unit,
    onUpdateScreenshotRetentionDays: (Int) -> Unit
) {
    val offShort = stringResource(R.string.rule_off_short)
    val downloadsShortName = stringResource(R.string.segment_folder)
    val screenshotsName = stringResource(R.string.segment_screenshots)

    val dlBadge = if (config.downloadsRule.isEnabled) "${config.downloadsRule.enabledCategories.size}" else offShort
    val shotBadge = if (config.screenshotsRule.isEnabled) "${config.screenshotsRule.enabledCategories.size}" else offShort

    val activeRule: FolderCleanRule = config.ruleFor(selectedFolder)
    val activeAccent = if (selectedFolder == TargetFolder.DOWNLOADS) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }
    val activeContainer = if (selectedFolder == TargetFolder.DOWNLOADS) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    } else {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
    }
    val activeFolderTitle = if (selectedFolder == TargetFolder.DOWNLOADS) {
        folderDisplayName.substringAfterLast('/').ifEmpty { stringResource(R.string.downloads) }
    } else {
        screenshotsName
    }
    val totalCategories = FolderFileCategory.entries.size

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SkeuoSectionHeader(title = stringResource(R.string.section_folder_rules))
            SkeuoSegmentedControl(
                options = listOf(
                    SegmentedOption(
                        value = TargetFolder.DOWNLOADS,
                        label = "$downloadsShortName ($dlBadge)",
                        testTag = "rule_folder_downloads"
                    ),
                    SegmentedOption(
                        value = TargetFolder.SCREENSHOTS,
                        label = "$screenshotsName ($shotBadge)",
                        testTag = "rule_folder_screenshots"
                    )
                ),
                selected = selectedFolder,
                onSelect = onSelectFolder,
                activeTint = activeAccent,
                activeContentColor = if (selectedFolder == TargetFolder.DOWNLOADS) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSecondary
                }
            )
        }

        SkeuoPanel {
            Column(modifier = Modifier.fillMaxWidth()) {
                SwitchSettingRow(
                    title = stringResource(R.string.clean_folder_title, activeFolderTitle),
                    subtitle = if (activeRule.isEnabled) {
                        stringResource(R.string.rule_types_selected, activeRule.enabledCategories.size, totalCategories)
                    } else {
                        stringResource(R.string.rule_paused)
                    },
                    checked = activeRule.isEnabled,
                    onCheckedChange = { onUpdateFolderRuleEnabled(selectedFolder, it) },
                    checkedColor = activeAccent,
                    testTag = "folder_rule_toggle_${selectedFolder.name.lowercase()}"
                )

                AnimatedVisibility(visible = activeRule.isEnabled) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (selectedFolder == TargetFolder.SCREENSHOTS) {
                            SkeuoHairline(modifier = Modifier.padding(horizontal = 16.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.retention_window_label),
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (config.screenshotMaxAgeDays == 1) {
                                            stringResource(R.string.retention_one_day)
                                        } else {
                                            stringResource(R.string.retention_many_days, config.screenshotMaxAgeDays)
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        ),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                SkeuoSegmentedControl(
                                    options = listOf(1, 3, 7, 14, 30).map { days ->
                                        SegmentedOption(days, stringResource(R.string.days_short, days))
                                    },
                                    selected = config.screenshotMaxAgeDays,
                                    onSelect = onUpdateScreenshotRetentionDays,
                                    activeTint = MaterialTheme.colorScheme.secondary,
                                    activeContentColor = MaterialTheme.colorScheme.onSecondary,
                                    monospace = true
                                )
                            }
                        }

                        SkeuoHairline(modifier = Modifier.padding(horizontal = 16.dp))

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
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.7.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = stringResource(R.string.file_types_hint),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        FolderFileCategory.entries.forEachIndexed { index, category ->
                            if (index > 0) {
                                SkeuoHairline(modifier = Modifier.padding(start = 62.dp, end = 16.dp))
                            }
                            val isChecked = category in activeRule.enabledCategories
                            FileCategoryToggleRow(
                                category = category,
                                checked = isChecked,
                                activeAccent = activeAccent,
                                activeContainer = activeContainer,
                                onToggle = { onToggleFolderCategory(selectedFolder, category) },
                                testTag = "cat_toggle_${selectedFolder.name.lowercase()}_${category.name.lowercase()}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FileCategoryToggleRow(
    category: FolderFileCategory,
    checked: Boolean,
    activeAccent: Color,
    activeContainer: Color,
    onToggle: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                onClick = onToggle
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SkeuoSoftIcon(
            icon = FileCategoryUi.icon(category),
            tint = if (checked) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            containerColor = if (checked) activeContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            size = 34.dp,
            iconSize = 18.dp,
            cornerRadius = 9.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(FileCategoryUi.labelRes(category)),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(FileCategoryUi.formatsRes(category)),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        SkeuoCheckbox(
            checked = checked,
            onCheckedChange = null,
            accent = activeAccent
        )
    }
}

@Composable
private fun ScheduleSection(
    config: ScheduleConfig,
    onUpdateMode: (ScheduleMode) -> Unit,
    onUpdateInterval: (Int, IntervalUnit) -> Unit,
    onUpdateTargetTime: (Int, Int) -> Unit,
    onUpdateDayOfWeek: (Int) -> Unit
) {
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxWidth()) {
        SkeuoSectionHeader(
            title = stringResource(R.string.section_schedule),
            trailing = {
                Text(
                    text = FormatUtils.formatTimeOnly(context, config.targetHour, config.targetMinute),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        )
        SkeuoPanel {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Frequency mode switch
                SkeuoSegmentedControl(
                    options = listOf(
                        SegmentedOption(
                            value = ScheduleMode.INTERVAL,
                            label = stringResource(R.string.mode_interval_short),
                            testTag = "tab_interval_mode"
                        ),
                        SegmentedOption(
                            value = ScheduleMode.DAY_OF_WEEK,
                            label = stringResource(R.string.mode_weekly_short),
                            testTag = "tab_day_of_week_mode"
                        )
                    ),
                    selected = config.mode,
                    onSelect = onUpdateMode
                )

                // Interval days or Day of week picker
                if (config.mode == ScheduleMode.INTERVAL) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.repeat_interval),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SkeuoSegmentedControl(
                            options = listOf(1, 2, 3, 7, 14, 30).map { preset ->
                                SegmentedOption(preset, stringResource(R.string.days_short, preset))
                            },
                            selected = config.intervalValue,
                            onSelect = { onUpdateInterval(it, IntervalUnit.DAYS) },
                            monospace = true
                        )
                    }
                } else {
                    val days = listOf(
                        Calendar.SUNDAY,
                        Calendar.MONDAY,
                        Calendar.TUESDAY,
                        Calendar.WEDNESDAY,
                        Calendar.THURSDAY,
                        Calendar.FRIDAY,
                        Calendar.SATURDAY
                    )
                    SkeuoSegmentedControl(
                        options = days.map { dayInt ->
                            SegmentedOption(
                                value = dayInt,
                                label = FormatUtils.getDayOfWeekName(context, dayInt, short = true)
                            )
                        },
                        selected = config.dayOfWeek,
                        onSelect = onUpdateDayOfWeek
                    )
                }

                SkeuoHairline()

                // Time of day presets + custom clock stepper
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.execution_time_header),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val timePresets = listOf(
                        3 to "03:00",
                        4 to "04:00",
                        6 to "06:00",
                        12 to "12:00",
                        23 to "23:00"
                    )
                    val selectedPresetHour = if (config.targetMinute == 0) config.targetHour else -1
                    SkeuoSegmentedControl(
                        options = timePresets.map { (hour, label) -> SegmentedOption(hour, label) },
                        selected = selectedPresetHour,
                        onSelect = { hour -> onUpdateTargetTime(hour, 0) },
                        monospace = true
                    )

                    // Two-row recessed clock stepper (safe on all screen widths with 48.dp targets)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .skeuoInset(
                                cornerRadius = 12.dp,
                                fill = MaterialTheme.colorScheme.surfaceVariant
                            )
                    ) {
                        TimeUnitStepperRow(
                            label = stringResource(R.string.hour_label),
                            value = stringResource(R.string.format_hour_short, config.targetHour),
                            decreaseDesc = stringResource(R.string.decrease_hour),
                            increaseDesc = stringResource(R.string.increase_hour),
                            onDecrease = { onUpdateTargetTime((config.targetHour - 1 + 24) % 24, config.targetMinute) },
                            onIncrease = { onUpdateTargetTime((config.targetHour + 1) % 24, config.targetMinute) }
                        )
                        SkeuoHairline(modifier = Modifier.padding(horizontal = 14.dp))
                        TimeUnitStepperRow(
                            label = stringResource(R.string.minute_label),
                            value = stringResource(R.string.format_minute_short, config.targetMinute),
                            decreaseDesc = stringResource(R.string.decrease_minute),
                            increaseDesc = stringResource(R.string.increase_minute),
                            onDecrease = { onUpdateTargetTime(config.targetHour, (config.targetMinute - 15 + 60) % 60) },
                            onIncrease = { onUpdateTargetTime(config.targetHour, (config.targetMinute + 15) % 60) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeUnitStepperRow(
    label: String,
    value: String,
    decreaseDesc: String,
    increaseDesc: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            SkeuoIconButton(
                onClick = onDecrease,
                tint = MaterialTheme.colorScheme.surface,
                cornerRadius = 8.dp,
                visualSize = 32.dp
            ) {
                Icon(Icons.Default.Remove, contentDescription = decreaseDesc, modifier = Modifier.size(16.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 42.dp)
            )
            SkeuoIconButton(
                onClick = onIncrease,
                tint = MaterialTheme.colorScheme.surface,
                cornerRadius = 8.dp,
                visualSize = 32.dp
            ) {
                Icon(Icons.Default.Add, contentDescription = increaseDesc, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun ConditionsSection(
    config: ScheduleConfig,
    onUpdateConstraints: (Boolean, Boolean) -> Unit,
    onUpdateNotification: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SkeuoSectionHeader(title = stringResource(R.string.section_conditions))
        SkeuoPanel {
            Column(modifier = Modifier.fillMaxWidth()) {
                CheckboxSettingRow(
                    label = stringResource(R.string.skip_battery_low),
                    checked = config.requireBatteryNotLow,
                    onToggle = { onUpdateConstraints(!config.requireBatteryNotLow, config.requireCharging) },
                    accent = MaterialTheme.colorScheme.secondary,
                    testTag = "battery_not_low_checkbox"
                )
                SkeuoHairline(modifier = Modifier.padding(start = 52.dp, end = 16.dp))
                CheckboxSettingRow(
                    label = stringResource(R.string.only_charging),
                    checked = config.requireCharging,
                    onToggle = { onUpdateConstraints(config.requireBatteryNotLow, !config.requireCharging) },
                    accent = MaterialTheme.colorScheme.secondary,
                    testTag = "require_charging_checkbox"
                )
                SkeuoHairline(modifier = Modifier.padding(start = 52.dp, end = 16.dp))
                CheckboxSettingRow(
                    label = stringResource(R.string.alert_on_purge),
                    checked = config.notifyOnCleanup,
                    onToggle = { onUpdateNotification(!config.notifyOnCleanup) },
                    accent = MaterialTheme.colorScheme.primary,
                    testTag = "notify_cleanup_checkbox"
                )
            }
        }
    }
}

@Composable
internal fun SwitchSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    checkedColor: Color,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current
            ) { onCheckedChange(!checked) }
            .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        SkeuoSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            checkedColor = checkedColor,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun CheckboxSettingRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
    accent: Color,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                onClick = onToggle
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SkeuoCheckbox(
            checked = checked,
            onCheckedChange = null,
            accent = accent
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
