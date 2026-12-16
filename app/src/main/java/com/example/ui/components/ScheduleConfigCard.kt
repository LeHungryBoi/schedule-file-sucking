package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.IntervalUnit
import com.example.data.model.ScheduleConfig
import com.example.data.model.ScheduleMode
import com.example.ui.theme.SkeuoCheckbox
import com.example.ui.theme.SkeuoDivider
import com.example.ui.theme.SkeuoHairline
import com.example.ui.theme.SkeuoIconButton
import com.example.ui.theme.SkeuoSwitch
import com.example.ui.theme.skeuoInset
import com.example.ui.theme.skeuoRaised
import com.example.util.FormatUtils
import java.util.Calendar

@Composable
fun ScheduleConfigCard(
    config: ScheduleConfig,
    onUpdateMode: (ScheduleMode) -> Unit,
    onUpdateInterval: (Int, IntervalUnit) -> Unit,
    onUpdateTargetTime: (Int, Int) -> Unit,
    onUpdateDayOfWeek: (Int) -> Unit,
    onUpdateCleanApks: (Boolean) -> Unit,
    onUpdateCleanVideos: (Boolean) -> Unit,
    onUpdateCleanOtherFiles: (Boolean) -> Unit,
    onUpdateCleanScreenshots: (Boolean) -> Unit,
    onUpdateScreenshotRetentionDays: (Int) -> Unit,
    onUpdateConstraints: (Boolean, Boolean) -> Unit,
    onUpdateNotification: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .skeuoRaised(cornerRadius = 14.dp, elevation = 8.dp)
            .testTag("schedule_config_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .skeuoRaised(cornerRadius = 8.dp, tint = MaterialTheme.colorScheme.primaryContainer, elevation = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.schedule_rules_title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            SkeuoDivider()

            // 1. Target Cleaners Selection (recessed panel)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .skeuoInset(cornerRadius = 10.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.active_targets_header),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Target 1: APK Sweeper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.clean_downloaded_apks),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.clean_apk_desc),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SkeuoSwitch(
                            checked = config.cleanApksEnabled,
                            onCheckedChange = onUpdateCleanApks,
                            modifier = Modifier.testTag("clean_apks_toggle"),
                            checkedColor = MaterialTheme.colorScheme.primary
                        )
                    }

                    SkeuoHairline()

                    // Target 2: Video Sweeper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.clean_videos),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.clean_videos_desc),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SkeuoSwitch(
                            checked = config.cleanVideosEnabled,
                            onCheckedChange = onUpdateCleanVideos,
                            modifier = Modifier.testTag("clean_videos_toggle"),
                            checkedColor = MaterialTheme.colorScheme.primary
                        )
                    }

                    SkeuoHairline()

                    // Target 3: Other Files Sweeper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.clean_other_files),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.clean_other_files_desc),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SkeuoSwitch(
                            checked = config.cleanOtherFilesEnabled,
                            onCheckedChange = onUpdateCleanOtherFiles,
                            modifier = Modifier.testTag("clean_other_files_toggle"),
                            checkedColor = MaterialTheme.colorScheme.primary
                        )
                    }

                    SkeuoHairline()

                    // Target 4: Screenshots Cleaner
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.clean_expired_screenshots),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(
                                    R.string.clean_screenshots_desc,
                                    config.screenshotMaxAgeDays
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SkeuoSwitch(
                            checked = config.cleanScreenshotsEnabled,
                            onCheckedChange = onUpdateCleanScreenshots,
                            modifier = Modifier.testTag("clean_screenshots_toggle"),
                            checkedColor = MaterialTheme.colorScheme.secondary
                        )
                    }

                    // Screenshot retention slider / chips if enabled
                    AnimatedVisibility(visible = config.cleanScreenshotsEnabled) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .skeuoInset(cornerRadius = 7.dp, fill = MaterialTheme.colorScheme.surface)
                                .padding(7.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.retention_window_label),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = if (config.screenshotMaxAgeDays == 1) {
                                        stringResource(R.string.retention_one_day)
                                    } else {
                                        stringResource(
                                            R.string.retention_many_days,
                                            config.screenshotMaxAgeDays
                                        )
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(1, 2, 3, 7, 14, 30).forEach { days ->
                                    val isSelected = config.screenshotMaxAgeDays == days
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .then(
                                                if (isSelected) {
                                                    Modifier.skeuoRaised(
                                                        cornerRadius = 5.dp,
                                                        tint = MaterialTheme.colorScheme.secondary,
                                                        accent = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f),
                                                        elevation = 2.dp
                                                    )
                                                } else {
                                                    Modifier.skeuoInset(
                                                        cornerRadius = 5.dp,
                                                        fill = MaterialTheme.colorScheme.surfaceVariant
                                                    )
                                                }
                                            )
                                            .clickable { onUpdateScreenshotRetentionDays(days) }
                                            .padding(vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.days_short, days),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Execution Time (Exact Hour & Minute) - User requested for interval to specify exact time!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .skeuoInset(cornerRadius = 10.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.execution_time_header),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = FormatUtils.formatTimeOnly(context, config.targetHour, config.targetMinute),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Stepper / Presets for exact time
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val timePresets = listOf(
                            Pair(3, 0) to "03:00",
                            Pair(4, 0) to "04:00",
                            Pair(6, 0) to "06:00",
                            Pair(12, 0) to "12:00",
                            Pair(23, 0) to "23:00"
                        )

                        timePresets.forEach { (timePair, label) ->
                            val (h, m) = timePair
                            val isSelected = config.targetHour == h && config.targetMinute == m
                            Box(
                                modifier = Modifier
                                    .weight(1f)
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
                                    .clickable { onUpdateTargetTime(h, m) }
                                    .padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }
                    }

                    SkeuoHairline()

                    // Hour & Minute Stepper
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .skeuoInset(cornerRadius = 7.dp, fill = MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.custom_time_label),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Hour minus
                            SkeuoIconButton(
                                onClick = { onUpdateTargetTime((config.targetHour - 1 + 24) % 24, config.targetMinute) },
                                modifier = Modifier.size(24.dp),
                                cornerRadius = 6.dp,
                                tint = MaterialTheme.colorScheme.surface
                            ) {
                                Icon(Icons.Default.Remove, null, modifier = Modifier.size(12.dp))
                            }

                            Text(
                                text = stringResource(R.string.format_hour_short, config.targetHour),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            // Hour plus
                            SkeuoIconButton(
                                onClick = { onUpdateTargetTime((config.targetHour + 1) % 24, config.targetMinute) },
                                modifier = Modifier.size(24.dp),
                                cornerRadius = 6.dp,
                                tint = MaterialTheme.colorScheme.surface
                            ) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(12.dp))
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Minute minus
                            SkeuoIconButton(
                                onClick = { onUpdateTargetTime(config.targetHour, (config.targetMinute - 15 + 60) % 60) },
                                modifier = Modifier.size(24.dp),
                                cornerRadius = 6.dp,
                                tint = MaterialTheme.colorScheme.surface
                            ) {
                                Icon(Icons.Default.Remove, null, modifier = Modifier.size(12.dp))
                            }

                            Text(
                                text = stringResource(R.string.format_minute_short, config.targetMinute),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            // Minute plus
                            SkeuoIconButton(
                                onClick = { onUpdateTargetTime(config.targetHour, (config.targetMinute + 15) % 60) },
                                modifier = Modifier.size(24.dp),
                                cornerRadius = 6.dp,
                                tint = MaterialTheme.colorScheme.surface
                            ) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }
            }

            // 3. Mode Selection (Interval vs Day of Week)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .skeuoInset(cornerRadius = 8.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val isInterval = config.mode == ScheduleMode.INTERVAL
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (isInterval) {
                                Modifier.skeuoRaised(
                                    cornerRadius = 5.dp,
                                    tint = MaterialTheme.colorScheme.primary,
                                    accent = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                    elevation = 2.dp
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onUpdateMode(ScheduleMode.INTERVAL) }
                        .padding(vertical = 7.dp)
                        .testTag("tab_interval_mode"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.mode_interval),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = if (isInterval) FontWeight.Bold else FontWeight.Normal,
                            color = if (isInterval) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                val isDayOfWeek = config.mode == ScheduleMode.DAY_OF_WEEK
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (isDayOfWeek) {
                                Modifier.skeuoRaised(
                                    cornerRadius = 5.dp,
                                    tint = MaterialTheme.colorScheme.primary,
                                    accent = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                    elevation = 2.dp
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onUpdateMode(ScheduleMode.DAY_OF_WEEK) }
                        .padding(vertical = 7.dp)
                        .testTag("tab_day_of_week_mode"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.mode_weekly),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = if (isDayOfWeek) FontWeight.Bold else FontWeight.Normal,
                            color = if (isDayOfWeek) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            // Interval or Day of Week Settings
            if (config.mode == ScheduleMode.INTERVAL) {
                // Interval Days Selector
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .skeuoInset(cornerRadius = 9.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 9.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = stringResource(R.string.repeat_interval),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(1, 2, 3, 7, 14, 30).forEach { preset ->
                            val isCurrent = config.intervalValue == preset
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (isCurrent) {
                                            Modifier.skeuoRaised(
                                                cornerRadius = 6.dp,
                                                tint = MaterialTheme.colorScheme.primary,
                                                accent = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                                elevation = 2.dp
                                            )
                                        } else {
                                            Modifier.skeuoInset(
                                                cornerRadius = 6.dp,
                                                fill = MaterialTheme.colorScheme.surface
                                            )
                                        }
                                    )
                                    .clickable { onUpdateInterval(preset, IntervalUnit.DAYS) }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.days_short, preset),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }
                    }
                }
            } else {
                // Day of Week
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val days = listOf(
                        Calendar.SUNDAY,
                        Calendar.MONDAY,
                        Calendar.TUESDAY,
                        Calendar.WEDNESDAY,
                        Calendar.THURSDAY,
                        Calendar.FRIDAY,
                        Calendar.SATURDAY
                    )
                    days.forEach { dayInt ->
                        val isSelected = config.dayOfWeek == dayInt
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (isSelected) {
                                        Modifier.skeuoRaised(
                                            cornerRadius = 6.dp,
                                            tint = MaterialTheme.colorScheme.primary,
                                            accent = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                            elevation = 2.dp
                                        )
                                    } else {
                                        Modifier.skeuoInset(
                                            cornerRadius = 6.dp,
                                            fill = MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    }
                                )
                                .clickable { onUpdateDayOfWeek(dayInt) }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = FormatUtils.getDayOfWeekName(context, dayInt, short = true),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 4. System Constraints & Notification
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .skeuoInset(cornerRadius = 9.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                // Battery not low
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkeuoCheckbox(
                        checked = config.requireBatteryNotLow,
                        onCheckedChange = { onUpdateConstraints(it, config.requireCharging) },
                        modifier = Modifier.size(22.dp).testTag("battery_not_low_checkbox"),
                        accent = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.skip_battery_low),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp)
                    )
                }

                SkeuoHairline()

                // Charging only
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkeuoCheckbox(
                        checked = config.requireCharging,
                        onCheckedChange = { onUpdateConstraints(config.requireBatteryNotLow, it) },
                        modifier = Modifier.size(22.dp).testTag("require_charging_checkbox"),
                        accent = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.only_charging),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp)
                    )
                }

                SkeuoHairline()

                // Notify
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkeuoCheckbox(
                        checked = config.notifyOnCleanup,
                        onCheckedChange = onUpdateNotification,
                        modifier = Modifier.size(22.dp).testTag("notify_cleanup_checkbox"),
                        accent = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.alert_on_purge),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp)
                    )
                }
            }
        }
    }
}
