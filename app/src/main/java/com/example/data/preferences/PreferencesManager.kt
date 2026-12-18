package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CleanupHistoryItem
import com.example.data.model.FolderCleanRule
import com.example.data.model.FolderFileCategory
import com.example.data.model.FolderType
import com.example.data.model.IntervalUnit
import com.example.data.model.ManagedFolder
import com.example.data.model.ScheduleConfig
import com.example.data.model.ScheduleMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "apk_sweeper_prefs")

class PreferencesManager(private val context: Context) {

    companion object {
        private val KEY_AUTOMATION_ENABLED = booleanPreferencesKey("automation_enabled")

        // Per-folder rules
        private val KEY_DOWNLOADS_RULE_ENABLED = booleanPreferencesKey("downloads_rule_enabled")
        private val KEY_DOWNLOADS_CATEGORIES = stringSetPreferencesKey("downloads_categories")
        private val KEY_SCREENSHOTS_RULE_ENABLED = booleanPreferencesKey("screenshots_rule_enabled")
        private val KEY_SCREENSHOTS_CATEGORIES = stringSetPreferencesKey("screenshots_categories")
        private val KEY_CUSTOM_FOLDERS_JSON = stringPreferencesKey("custom_folders_json")

        // Legacy flat keys (read once for migration when new keys are absent)
        private val LEGACY_CLEAN_APKS = booleanPreferencesKey("clean_apks_enabled")
        private val LEGACY_CLEAN_VIDEOS = booleanPreferencesKey("clean_videos_enabled")
        private val LEGACY_CLEAN_OTHER = booleanPreferencesKey("clean_other_files_enabled")
        private val LEGACY_CLEAN_SCREENSHOTS = booleanPreferencesKey("clean_screenshots_enabled")

        private val KEY_SCREENSHOT_MAX_AGE_DAYS = intPreferencesKey("screenshot_max_age_days")
        private val KEY_SCHEDULE_MODE = stringPreferencesKey("schedule_mode")
        private val KEY_INTERVAL_VALUE = intPreferencesKey("interval_value")
        private val KEY_INTERVAL_UNIT = stringPreferencesKey("interval_unit")
        private val KEY_DAY_OF_WEEK = intPreferencesKey("day_of_week")
        private val KEY_TARGET_HOUR = intPreferencesKey("target_hour")
        private val KEY_TARGET_MINUTE = intPreferencesKey("target_minute")
        private val KEY_REQUIRE_BATTERY_NOT_LOW = booleanPreferencesKey("require_battery_not_low")
        private val KEY_REQUIRE_CHARGING = booleanPreferencesKey("require_charging")
        private val KEY_NOTIFY_ON_CLEANUP = booleanPreferencesKey("notify_on_cleanup")
        private val KEY_CUSTOM_FOLDER_URI = stringPreferencesKey("custom_folder_uri")

        private val KEY_LAST_CLEANUP_TIMESTAMP = longPreferencesKey("last_cleanup_timestamp")
        private val KEY_TOTAL_FOLDER_FILES_DELETED = intPreferencesKey("total_folder_files_deleted")
        private val LEGACY_TOTAL_APKS_DELETED = intPreferencesKey("total_apks_deleted")
        private val KEY_TOTAL_SCREENSHOTS_DELETED = intPreferencesKey("total_screenshots_deleted")
        private val KEY_TOTAL_BYTES_RECLAIMED = longPreferencesKey("total_bytes_reclaimed")
        private val KEY_HISTORY_JSON = stringPreferencesKey("history_json")
    }

    val scheduleConfigFlow: Flow<ScheduleConfig> = context.dataStore.data.map { prefs ->
        val enabled = prefs[KEY_AUTOMATION_ENABLED] ?: false

        val downloadsCategories = prefs[KEY_DOWNLOADS_CATEGORIES]?.let(::parseCategorySet)
            ?: buildSet {
                if (prefs[LEGACY_CLEAN_APKS] ?: true) add(FolderFileCategory.APPS)
                if (prefs[LEGACY_CLEAN_VIDEOS] ?: false) add(FolderFileCategory.VIDEOS)
                if (prefs[LEGACY_CLEAN_OTHER] ?: false) add(FolderFileCategory.OTHER)
            }
        val downloadsEnabled = prefs[KEY_DOWNLOADS_RULE_ENABLED] ?: true

        val screenshotsCategories = prefs[KEY_SCREENSHOTS_CATEGORIES]?.let(::parseCategorySet)
            ?: setOf(FolderFileCategory.IMAGES)
        val screenshotsEnabled = prefs[KEY_SCREENSHOTS_RULE_ENABLED]
            ?: prefs[LEGACY_CLEAN_SCREENSHOTS]
            ?: true

        val customFolders = prefs[KEY_CUSTOM_FOLDERS_JSON]?.let(::parseCustomFoldersJson) ?: emptyList()

        val screenshotMaxAgeDays = (prefs[KEY_SCREENSHOT_MAX_AGE_DAYS] ?: 1).coerceAtLeast(1)
        val modeStr = prefs[KEY_SCHEDULE_MODE] ?: ScheduleMode.INTERVAL.name
        val mode = try { ScheduleMode.valueOf(modeStr) } catch (_: Exception) { ScheduleMode.INTERVAL }
        val intervalValue = (prefs[KEY_INTERVAL_VALUE] ?: 1).coerceAtLeast(1)
        val unitStr = prefs[KEY_INTERVAL_UNIT] ?: IntervalUnit.DAYS.name
        val unit = try { IntervalUnit.valueOf(unitStr) } catch (_: Exception) { IntervalUnit.DAYS }
        val dayOfWeek = prefs[KEY_DAY_OF_WEEK] ?: Calendar.SUNDAY
        val targetHour = (prefs[KEY_TARGET_HOUR] ?: 3).coerceIn(0, 23)
        val targetMinute = (prefs[KEY_TARGET_MINUTE] ?: 0).coerceIn(0, 59)
        val requireBattery = prefs[KEY_REQUIRE_BATTERY_NOT_LOW] ?: true
        val requireCharging = prefs[KEY_REQUIRE_CHARGING] ?: false
        val notify = prefs[KEY_NOTIFY_ON_CLEANUP] ?: true

        ScheduleConfig(
            isEnabled = enabled,
            downloadsRule = FolderCleanRule(
                isEnabled = downloadsEnabled,
                enabledCategories = downloadsCategories
            ),
            screenshotsRule = FolderCleanRule(
                isEnabled = screenshotsEnabled,
                enabledCategories = screenshotsCategories
            ),
            screenshotMaxAgeDays = screenshotMaxAgeDays,
            customFolders = customFolders,
            mode = mode,
            intervalValue = intervalValue,
            intervalUnit = unit,
            dayOfWeek = dayOfWeek,
            targetHour = targetHour,
            targetMinute = targetMinute,
            requireBatteryNotLow = requireBattery,
            requireCharging = requireCharging,
            notifyOnCleanup = notify
        )
    }

    val customFolderUriFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_CUSTOM_FOLDER_URI]
    }

    val statsFlow: Flow<StatsData> = context.dataStore.data.map { prefs ->
        StatsData(
            lastCleanupTimestamp = prefs[KEY_LAST_CLEANUP_TIMESTAMP] ?: 0L,
            totalFolderFilesDeleted = prefs[KEY_TOTAL_FOLDER_FILES_DELETED]
                ?: prefs[LEGACY_TOTAL_APKS_DELETED]
                ?: 0,
            totalScreenshotsDeleted = prefs[KEY_TOTAL_SCREENSHOTS_DELETED] ?: 0,
            totalBytesReclaimed = prefs[KEY_TOTAL_BYTES_RECLAIMED] ?: 0L
        )
    }

    val historyFlow: Flow<List<CleanupHistoryItem>> = context.dataStore.data.map { prefs ->
        val jsonStr = prefs[KEY_HISTORY_JSON] ?: "[]"
        parseHistoryJson(jsonStr)
    }

    suspend fun updateScheduleConfig(config: ScheduleConfig) {
        context.dataStore.edit { prefs ->
            prefs[KEY_AUTOMATION_ENABLED] = config.isEnabled
            prefs[KEY_DOWNLOADS_RULE_ENABLED] = config.downloadsRule.isEnabled
            prefs[KEY_DOWNLOADS_CATEGORIES] = config.downloadsRule.enabledCategories.mapTo(mutableSetOf()) { it.name }
            prefs[KEY_SCREENSHOTS_RULE_ENABLED] = config.screenshotsRule.isEnabled
            prefs[KEY_SCREENSHOTS_CATEGORIES] = config.screenshotsRule.enabledCategories.mapTo(mutableSetOf()) { it.name }
            prefs[KEY_CUSTOM_FOLDERS_JSON] = serializeCustomFoldersJson(config.customFolders)
            prefs[KEY_SCREENSHOT_MAX_AGE_DAYS] = config.screenshotMaxAgeDays
            prefs[KEY_SCHEDULE_MODE] = config.mode.name
            prefs[KEY_INTERVAL_VALUE] = config.intervalValue
            prefs[KEY_INTERVAL_UNIT] = config.intervalUnit.name
            prefs[KEY_DAY_OF_WEEK] = config.dayOfWeek
            prefs[KEY_TARGET_HOUR] = config.targetHour
            prefs[KEY_TARGET_MINUTE] = config.targetMinute
            prefs[KEY_REQUIRE_BATTERY_NOT_LOW] = config.requireBatteryNotLow
            prefs[KEY_REQUIRE_CHARGING] = config.requireCharging
            prefs[KEY_NOTIFY_ON_CLEANUP] = config.notifyOnCleanup
        }
    }

    suspend fun addCustomFolder(folder: ManagedFolder) {
        context.dataStore.edit { prefs ->
            val list = (prefs[KEY_CUSTOM_FOLDERS_JSON]?.let(::parseCustomFoldersJson) ?: emptyList()).toMutableList()
            val existingIndex = list.indexOfFirst {
                it.id == folder.id || (it.treeUriString != null && it.treeUriString == folder.treeUriString)
            }
            if (existingIndex >= 0) {
                list[existingIndex] = folder
            } else {
                list.add(folder)
            }
            prefs[KEY_CUSTOM_FOLDERS_JSON] = serializeCustomFoldersJson(list)
        }
    }

    suspend fun removeCustomFolder(folderId: String) {
        context.dataStore.edit { prefs ->
            val list = (prefs[KEY_CUSTOM_FOLDERS_JSON]?.let(::parseCustomFoldersJson) ?: emptyList()).toMutableList()
            list.removeAll { it.id == folderId }
            prefs[KEY_CUSTOM_FOLDERS_JSON] = serializeCustomFoldersJson(list)
        }
    }

    suspend fun updateFolderRule(
        folderId: String,
        isEnabled: Boolean,
        enabledCategories: Set<FolderFileCategory>,
        retentionDays: Int? = null
    ) {
        context.dataStore.edit { prefs ->
            when (folderId) {
                ManagedFolder.ID_DOWNLOADS -> {
                    prefs[KEY_DOWNLOADS_RULE_ENABLED] = isEnabled
                    prefs[KEY_DOWNLOADS_CATEGORIES] = enabledCategories.mapTo(mutableSetOf()) { it.name }
                }
                ManagedFolder.ID_SCREENSHOTS -> {
                    prefs[KEY_SCREENSHOTS_RULE_ENABLED] = isEnabled
                    prefs[KEY_SCREENSHOTS_CATEGORIES] = enabledCategories.mapTo(mutableSetOf()) { it.name }
                    if (retentionDays != null) {
                        prefs[KEY_SCREENSHOT_MAX_AGE_DAYS] = retentionDays.coerceAtLeast(1)
                    }
                }
                else -> {
                    val list = (prefs[KEY_CUSTOM_FOLDERS_JSON]?.let(::parseCustomFoldersJson) ?: emptyList()).toMutableList()
                    val idx = list.indexOfFirst { it.id == folderId }
                    if (idx >= 0) {
                        val current = list[idx]
                        val updated = current.copy(
                            isEnabled = isEnabled,
                            enabledCategories = enabledCategories,
                            retentionDays = retentionDays ?: current.retentionDays
                        )
                        list[idx] = updated
                        prefs[KEY_CUSTOM_FOLDERS_JSON] = serializeCustomFoldersJson(list)
                    }
                }
            }
        }
    }

    suspend fun setCustomFolderUri(uriString: String?) {
        context.dataStore.edit { prefs ->
            if (uriString != null) {
                prefs[KEY_CUSTOM_FOLDER_URI] = uriString
            } else {
                prefs.remove(KEY_CUSTOM_FOLDER_URI)
            }
        }
    }

    suspend fun recordCleanupRun(
        folderCategoryCounts: Map<FolderFileCategory, Int> = emptyMap(),
        screenshotsDeleted: Int = 0,
        bytesReclaimed: Long,
        isAutomated: Boolean
    ) {
        val folderTotal = folderCategoryCounts.values.sum()
        val nonZeroCounts = folderCategoryCounts.filterValues { it > 0 }

        context.dataStore.edit { prefs ->
            val now = System.currentTimeMillis()
            prefs[KEY_LAST_CLEANUP_TIMESTAMP] = now

            val currentFolder = prefs[KEY_TOTAL_FOLDER_FILES_DELETED]
                ?: prefs[LEGACY_TOTAL_APKS_DELETED]
                ?: 0
            prefs[KEY_TOTAL_FOLDER_FILES_DELETED] = currentFolder + folderTotal

            val currentShots = prefs[KEY_TOTAL_SCREENSHOTS_DELETED] ?: 0
            prefs[KEY_TOTAL_SCREENSHOTS_DELETED] = currentShots + screenshotsDeleted

            val currentBytes = prefs[KEY_TOTAL_BYTES_RECLAIMED] ?: 0L
            prefs[KEY_TOTAL_BYTES_RECLAIMED] = currentBytes + bytesReclaimed

            val currentHistory = parseHistoryJson(prefs[KEY_HISTORY_JSON] ?: "[]").toMutableList()
            currentHistory.add(
                0,
                CleanupHistoryItem(
                    id = now.toString(),
                    timestamp = now,
                    filesDeleted = folderTotal + screenshotsDeleted,
                    bytesReclaimed = bytesReclaimed,
                    isAutomated = isAutomated,
                    categoryCounts = nonZeroCounts,
                    screenshotsDeleted = screenshotsDeleted
                )
            )
            prefs[KEY_HISTORY_JSON] = serializeHistoryJson(currentHistory.take(30))
        }
    }

    suspend fun clearHistory() {
        context.dataStore.edit { prefs ->
            prefs[KEY_HISTORY_JSON] = "[]"
            prefs[KEY_TOTAL_FOLDER_FILES_DELETED] = 0
            prefs[LEGACY_TOTAL_APKS_DELETED] = 0
            prefs[KEY_TOTAL_SCREENSHOTS_DELETED] = 0
            prefs[KEY_TOTAL_BYTES_RECLAIMED] = 0L
        }
    }

    private fun parseCategorySet(raw: Set<String>): Set<FolderFileCategory> {
        return raw.mapNotNullTo(mutableSetOf()) { name ->
            try {
                FolderFileCategory.valueOf(name)
            } catch (_: Exception) {
                when (name) {
                    "APK" -> FolderFileCategory.APPS
                    "VIDEO" -> FolderFileCategory.VIDEOS
                    else -> null
                }
            }
        }
    }

    private fun parseCustomFoldersJson(jsonStr: String): List<ManagedFolder> {
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<ManagedFolder>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optString("id", "")
                if (id.isEmpty()) continue
                val displayName = obj.optString("displayName", "Custom Folder")
                val pathHint = obj.optString("pathHint", displayName)
                val treeUriString = obj.optString("treeUriString", "").takeIf { it.isNotEmpty() && it != "null" }
                val isEnabled = obj.optBoolean("isEnabled", true)
                val retentionDays = obj.optInt("retentionDays", 0)
                val categoriesArray = obj.optJSONArray("enabledCategories")
                val categories = mutableSetOf<FolderFileCategory>()
                if (categoriesArray != null) {
                    for (j in 0 until categoriesArray.length()) {
                        val catName = categoriesArray.optString(j)
                        try {
                            categories.add(FolderFileCategory.valueOf(catName))
                        } catch (_: Exception) {}
                    }
                }
                list.add(
                    ManagedFolder(
                        id = id,
                        type = FolderType.CUSTOM,
                        displayName = displayName,
                        pathHint = pathHint,
                        treeUriString = treeUriString,
                        isEnabled = isEnabled,
                        enabledCategories = categories,
                        retentionDays = retentionDays
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeCustomFoldersJson(folders: List<ManagedFolder>): String {
        val array = JSONArray()
        for (f in folders) {
            val obj = JSONObject().apply {
                put("id", f.id)
                put("displayName", f.displayName)
                put("pathHint", f.pathHint)
                put("treeUriString", f.treeUriString ?: "")
                put("isEnabled", f.isEnabled)
                put("retentionDays", f.retentionDays)
                val catsArray = JSONArray()
                f.enabledCategories.forEach { catsArray.put(it.name) }
                put("enabledCategories", catsArray)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun parseHistoryJson(jsonStr: String): List<CleanupHistoryItem> {
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<CleanupHistoryItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val shots = obj.optInt("screenshotsDeleted", 0)
                val countsObj = obj.optJSONObject("categoryCounts")
                val counts = mutableMapOf<FolderFileCategory, Int>()

                if (countsObj != null) {
                    val keys = countsObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val value = countsObj.optInt(key, 0)
                        if (value > 0) {
                            val cat = try {
                                FolderFileCategory.valueOf(key)
                            } catch (_: Exception) {
                                when (key) {
                                    "APK" -> FolderFileCategory.APPS
                                    "VIDEO" -> FolderFileCategory.VIDEOS
                                    else -> null
                                }
                            }
                            if (cat != null) counts[cat] = value
                        }
                    }
                } else {
                    val apks = obj.optInt("apksDeleted", 0)
                    val videos = obj.optInt("videosDeleted", 0)
                    val others = obj.optInt("otherFilesDeleted", 0)
                    if (apks > 0) counts[FolderFileCategory.APPS] = apks
                    if (videos > 0) counts[FolderFileCategory.VIDEOS] = videos
                    if (others > 0) counts[FolderFileCategory.OTHER] = others
                }

                val sum = counts.values.sum() + shots
                val files = if (sum > 0) sum else obj.optInt("filesDeleted", 0)
                list.add(
                    CleanupHistoryItem(
                        id = obj.optString("id", i.toString()),
                        timestamp = obj.optLong("timestamp", 0L),
                        filesDeleted = files,
                        bytesReclaimed = obj.optLong("bytesReclaimed", 0L),
                        isAutomated = obj.optBoolean("isAutomated", true),
                        categoryCounts = counts,
                        screenshotsDeleted = shots
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeHistoryJson(items: List<CleanupHistoryItem>): String {
        val array = JSONArray()
        for (item in items) {
            val countsObj = JSONObject()
            item.categoryCounts.forEach { (cat, count) ->
                if (count > 0) countsObj.put(cat.name, count)
            }
            val obj = JSONObject().apply {
                put("id", item.id)
                put("timestamp", item.timestamp)
                put("filesDeleted", item.filesDeleted)
                put("bytesReclaimed", item.bytesReclaimed)
                put("isAutomated", item.isAutomated)
                put("categoryCounts", countsObj)
                put("screenshotsDeleted", item.screenshotsDeleted)
            }
            array.put(obj)
        }
        return array.toString()
    }
}

data class StatsData(
    val lastCleanupTimestamp: Long,
    val totalFolderFilesDeleted: Int,
    val totalScreenshotsDeleted: Int,
    val totalBytesReclaimed: Long
)
