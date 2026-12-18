package com.example.data.model

import androidx.annotation.StringRes
import com.example.R
import java.util.Calendar

enum class ScheduleMode {
    INTERVAL,
    DAY_OF_WEEK
}

enum class TargetFolder {
    DOWNLOADS,
    SCREENSHOTS
}

data class FolderCleanRule(
    val isEnabled: Boolean = true,
    val enabledCategories: Set<FolderFileCategory> = emptySet()
) {
    val activeCategories: Set<FolderFileCategory>
        get() = if (isEnabled) enabledCategories else emptySet()

    val hasActiveTargets: Boolean
        get() = isEnabled && activeCategories.isNotEmpty()
}

enum class IntervalUnit(@param:StringRes val labelRes: Int, val daysMultiplier: Long) {
    DAYS(R.string.days_unit, 1L),
    WEEKS(R.string.weeks_unit, 7L),
    MONTHS(R.string.months_unit, 30L)
}

data class ScheduleConfig(
    val isEnabled: Boolean = false,
    val downloadsRule: FolderCleanRule = FolderCleanRule(
        isEnabled = true,
        enabledCategories = setOf(FolderFileCategory.APPS)
    ),
    val screenshotsRule: FolderCleanRule = FolderCleanRule(
        isEnabled = true,
        enabledCategories = setOf(FolderFileCategory.IMAGES)
    ),
    val screenshotMaxAgeDays: Int = 1, // Keep screenshot-folder files up to N days old
    val customFolders: List<ManagedFolder> = emptyList(),
    val mode: ScheduleMode = ScheduleMode.INTERVAL,
    val intervalValue: Int = 1,
    val intervalUnit: IntervalUnit = IntervalUnit.DAYS,
    val dayOfWeek: Int = Calendar.SUNDAY, // Calendar.SUNDAY..SATURDAY
    val targetHour: Int = 3, // 03:00 AM default
    val targetMinute: Int = 0,
    val requireBatteryNotLow: Boolean = true,
    val requireCharging: Boolean = false,
    val notifyOnCleanup: Boolean = true
) {
    val hasAnyActiveTarget: Boolean
        get() = downloadsRule.hasActiveTargets || screenshotsRule.hasActiveTargets || customFolders.any { it.hasActiveTargets }

    fun ruleFor(folder: TargetFolder): FolderCleanRule = when (folder) {
        TargetFolder.DOWNLOADS -> downloadsRule
        TargetFolder.SCREENSHOTS -> screenshotsRule
    }

    fun getAllManagedFolders(downloadsUri: String? = null, downloadsDisplayName: String = "Downloads"): List<ManagedFolder> {
        val builtIns = listOf(
            ManagedFolder.createDownloads(
                displayName = downloadsDisplayName,
                uri = downloadsUri,
                rule = downloadsRule
            ),
            ManagedFolder.createScreenshots(
                rule = screenshotsRule,
                retentionDays = screenshotMaxAgeDays
            )
        )
        return builtIns + customFolders
    }

    fun findFolderById(id: String, downloadsUri: String? = null, downloadsDisplayName: String = "Downloads"): ManagedFolder? {
        return getAllManagedFolders(downloadsUri, downloadsDisplayName).find { it.id == id }
    }

    /**
     * Calculates total interval in days for INTERVAL mode
     */
    fun toIntervalDays(): Long {
        return (intervalValue.coerceAtLeast(1) * intervalUnit.daysMultiplier).coerceAtLeast(1L)
    }
}
