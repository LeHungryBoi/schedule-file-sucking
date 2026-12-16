package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PauseCircle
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
import com.example.data.model.ScheduleConfig
import com.example.ui.theme.SkeuoHairline
import com.example.ui.theme.SkeuoSwitch
import com.example.util.FormatUtils

/**
 * Compact automation status card on the overview screen.
 * Tapping the row opens the Rules tab; the trailing switch toggles scheduling directly.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeroAutomationCard(
    config: ScheduleConfig,
    lastRunTimestamp: Long,
    onToggleAutomation: (Boolean) -> Unit,
    onOpenRules: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnabled = config.isEnabled
    val context = LocalContext.current
    val hasAnyTarget = config.cleanApksEnabled ||
        config.cleanVideosEnabled ||
        config.cleanOtherFilesEnabled ||
        config.cleanScreenshotsEnabled

    Column(modifier = modifier.fillMaxWidth()) {
        SkeuoSectionHeader(title = stringResource(R.string.section_automation))
        SkeuoPanel(
            modifier = Modifier.testTag("hero_automation_card"),
            accent = if (isEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else null
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 68.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current,
                            onClick = onOpenRules
                        )
                        .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkeuoSoftIcon(
                        icon = if (isEnabled) Icons.Default.CheckCircle else Icons.Default.PauseCircle,
                        tint = if (isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        containerColor = if (isEnabled) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                        }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (isEnabled) R.string.automation_active_title
                                else R.string.automation_paused_title
                            ),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isEnabled) {
                                FormatUtils.formatScheduleSummary(context, config)
                            } else {
                                stringResource(R.string.open_rules_hint)
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    SkeuoSwitch(
                        checked = isEnabled,
                        onCheckedChange = onToggleAutomation,
                        modifier = Modifier.testTag("automation_toggle"),
                        checkedColor = MaterialTheme.colorScheme.primary
                    )
                }

                AnimatedVisibility(visible = isEnabled) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SkeuoHairline(modifier = Modifier.padding(horizontal = 16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 12.dp,
                                    bottom = if (hasAnyTarget) 10.dp else 14.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.next_run_label),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = FormatUtils.formatNextScheduledExecution(context, config, lastRunTimestamp),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (hasAnyTarget) {
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (config.cleanApksEnabled) {
                                    SkeuoTag(
                                        text = stringResource(R.string.apk_badge),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (config.cleanVideosEnabled) {
                                    SkeuoTag(
                                        text = stringResource(R.string.badge_videos),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (config.cleanOtherFilesEnabled) {
                                    SkeuoTag(
                                        text = stringResource(R.string.badge_other_files),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (config.cleanScreenshotsEnabled) {
                                    SkeuoTag(
                                        text = stringResource(R.string.shots_badge, config.screenshotMaxAgeDays),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
