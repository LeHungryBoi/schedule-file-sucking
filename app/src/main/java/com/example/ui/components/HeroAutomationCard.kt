package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ScheduleConfig
import com.example.ui.theme.SkeuoDivider
import com.example.ui.theme.SkeuoSwitch
import com.example.ui.theme.skeuoInset
import com.example.ui.theme.skeuoRaised
import com.example.util.FormatUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeroAutomationCard(
    config: ScheduleConfig,
    lastRunTimestamp: Long,
    onToggleAutomation: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnabled = config.isEnabled
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .skeuoRaised(
                cornerRadius = 14.dp,
                accent = if (isEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else null,
                elevation = 8.dp
            )
            .testTag("hero_automation_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Main Switch Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .skeuoRaised(
                                cornerRadius = 19.dp,
                                tint = if (isEnabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                accent = if (isEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else null,
                                elevation = 3.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isEnabled) Icons.Default.CheckCircle else Icons.Default.PauseCircle,
                            contentDescription = stringResource(
                                if (isEnabled) R.string.active else R.string.paused
                            ),
                            tint = if (isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(
                                    if (isEnabled) R.string.automation_active_title
                                    else R.string.automation_paused_title
                                ),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            // Status Pill (recessed readout)
                            Box(
                                modifier = Modifier.skeuoInset(
                                    cornerRadius = 4.dp,
                                    fill = if (isEnabled) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    accent = if (isEnabled) MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f) else null
                                ).padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = stringResource(
                                        if (isEnabled) R.string.status_workmanager else R.string.status_standby
                                    ),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = if (isEnabled) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isEnabled) {
                                FormatUtils.formatScheduleSummary(context, config)
                            } else {
                                stringResource(R.string.automation_off_hint)
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                SkeuoSwitch(
                    checked = isEnabled,
                    onCheckedChange = onToggleAutomation,
                    modifier = Modifier.testTag("automation_toggle"),
                    checkedColor = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = isEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeuoDivider()
                    // Next execution & active targets (stacked so long badge sets wrap cleanly)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .skeuoInset(cornerRadius = 9.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 9.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.next_execution),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = FormatUtils.formatNextScheduledExecution(context, config, lastRunTimestamp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (config.cleanApksEnabled) {
                                TargetBadge(stringResource(R.string.apk_badge), MaterialTheme.colorScheme.primary)
                            }
                            if (config.cleanVideosEnabled) {
                                TargetBadge(stringResource(R.string.badge_videos), MaterialTheme.colorScheme.primary)
                            }
                            if (config.cleanOtherFilesEnabled) {
                                TargetBadge(stringResource(R.string.badge_other_files), MaterialTheme.colorScheme.primary)
                            }
                            if (config.cleanScreenshotsEnabled) {
                                TargetBadge(
                                    stringResource(R.string.shots_badge, config.screenshotMaxAgeDays),
                                    MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TargetBadge(text: String, color: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier
            .skeuoRaised(cornerRadius = 4.dp, tint = color.copy(alpha = 0.18f), accent = color.copy(alpha = 0.55f), elevation = 1.dp)
            .padding(horizontal = 5.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = color
        )
    }
}
