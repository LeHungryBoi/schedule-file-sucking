package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R

import com.example.data.model.ApkFileInfo
import com.example.data.model.CleanupHistoryItem
import com.example.data.model.FolderFileCategory
import com.example.data.model.FolderType
import com.example.data.model.IntervalUnit
import com.example.data.model.ManagedFolder
import com.example.data.model.ScheduleConfig
import com.example.data.model.ScheduleMode
import com.example.data.model.ScreenshotFileInfo
import com.example.data.model.TargetFolder
import com.example.data.preferences.PreferencesManager
import com.example.data.preferences.StatsData
import com.example.data.storage.ApkScanner
import com.example.data.storage.ScreenshotScanner
import com.example.worker.WorkManagerScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    OVERVIEW,
    FILES,
    SCHEDULE,
    HISTORY
}

enum class FilesSegment {
    FOLDER,
    SCREENSHOTS
}

enum class ScreenshotFilter {
    ALL,
    EXPIRED_ONLY,
    PENDING_EXPIRY
}

data class CombinedCleanResult(
    val folderBreakdown: Map<FolderFileCategory, Pair<Int, Long>> = emptyMap(),
    val screenshotsDeleted: Int = 0,
    val screenshotBytes: Long = 0L,
    val customFolderDeleted: Int = 0,
    val customFolderBytes: Long = 0L
) {
    val folderFilesDeleted: Int get() = folderBreakdown.values.sumOf { it.first }
    val folderBytes: Long get() = folderBreakdown.values.sumOf { it.second }
    val totalDeleted: Int get() = folderFilesDeleted + screenshotsDeleted + customFolderDeleted
    val totalBytes: Long get() = folderBytes + screenshotBytes + customFolderBytes
}

data class UiState(
    val scheduleConfig: ScheduleConfig = ScheduleConfig(),
    val customFolderUri: String? = null,
    val stats: StatsData = StatsData(0L, 0, 0, 0L),
    val history: List<CleanupHistoryItem> = emptyList(),
    val scannedFolderFiles: List<ApkFileInfo> = emptyList(),
    val folderDisplayName: String = "",
    val scannedScreenshots: List<ScreenshotFileInfo> = emptyList(),
    val totalScreenshotBytes: Long = 0L,
    val customFolderFiles: Map<String, List<ApkFileInfo>> = emptyMap(),
    val activeFolderDetailId: String? = null,
    val isScanning: Boolean = false,
    val isCleaning: Boolean = false,
    val lastCleanResult: CombinedCleanResult? = null,
    val hasStorageAccess: Boolean = false,
    val statusMessage: String? = null,
    val selectedTab: AppTab = AppTab.OVERVIEW,
    val filesSegment: FilesSegment = FilesSegment.FOLDER,
    val selectedRuleFolder: TargetFolder = TargetFolder.DOWNLOADS,
    val screenshotFilter: ScreenshotFilter = ScreenshotFilter.ALL
) {
    val allManagedFolders: List<ManagedFolder>
        get() = scheduleConfig.getAllManagedFolders(customFolderUri, folderDisplayName)

    val activeManagedFolder: ManagedFolder?
        get() = activeFolderDetailId?.let { id -> allManagedFolders.find { it.id == id } }

    val activeDownloadCategories: Set<FolderFileCategory>
        get() = scheduleConfig.downloadsRule.activeCategories

    val activeScreenshotCategories: Set<FolderFileCategory>
        get() = scheduleConfig.screenshotsRule.activeCategories

    val enabledFolderFiles: List<ApkFileInfo>
        get() = scannedFolderFiles.filter { it.category in activeDownloadCategories }

    val enabledFolderBytes: Long
        get() = enabledFolderFiles.sumOf { it.sizeBytes }

    val enabledFolderCategoryCounts: Map<FolderFileCategory, Int>
        get() = enabledFolderFiles.groupingBy { it.category }.eachCount()

    val eligibleScreenshots: List<ScreenshotFileInfo>
        get() = scannedScreenshots.filter { it.isExpired && it.category in activeScreenshotCategories }

    val expiredScreenshotCount: Int
        get() = eligibleScreenshots.size

    val expiredScreenshotBytes: Long
        get() = eligibleScreenshots.sumOf { it.sizeBytes }

    fun getFilesForFolder(folder: ManagedFolder): List<ApkFileInfo> {
        return when (folder.type) {
            FolderType.DOWNLOADS -> scannedFolderFiles
            FolderType.SCREENSHOTS -> emptyList()
            FolderType.CUSTOM -> customFolderFiles[folder.id] ?: emptyList()
        }
    }

    fun getReclaimableForFolder(folder: ManagedFolder): Pair<Int, Long> {
        if (!folder.isEnabled) return 0 to 0L
        return when (folder.type) {
            FolderType.DOWNLOADS -> {
                val matching = scannedFolderFiles.filter { it.category in folder.activeCategories }
                matching.size to matching.sumOf { it.sizeBytes }
            }
            FolderType.SCREENSHOTS -> {
                expiredScreenshotCount to expiredScreenshotBytes
            }
            FolderType.CUSTOM -> {
                val files = customFolderFiles[folder.id] ?: emptyList()
                val now = System.currentTimeMillis()
                val maxAgeMillis = folder.retentionDays.toLong() * 24L * 60L * 60L * 1000L
                val matching = files.filter { file ->
                    val catMatches = file.category in folder.activeCategories
                    val ageMatches = if (folder.retentionDays > 0) (now - file.lastModified) >= maxAgeMillis else true
                    catMatches && ageMatches
                }
                matching.size to matching.sumOf { it.sizeBytes }
            }
        }
    }

    val totalReclaimableBytesAcrossAllFolders: Long
        get() = allManagedFolders.sumOf { getReclaimableForFolder(it).second }

    val totalReclaimableCountAcrossAllFolders: Int
        get() = allManagedFolders.sumOf { getReclaimableForFolder(it).first }

}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val context: Context get() = getApplication()
    private val prefs = PreferencesManager(context)
    private val apkScanner = ApkScanner(context)
    private val screenshotScanner = ScreenshotScanner(context)

    private val _uiState = MutableStateFlow(
        UiState(folderDisplayName = context.getString(R.string.downloads))
    )
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        observePreferences()
        checkStorageAccess()
        scanAllNow()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            prefs.scheduleConfigFlow.collectLatest { config ->
                val ageChanged = _uiState.value.scheduleConfig.screenshotMaxAgeDays != config.screenshotMaxAgeDays
                _uiState.update { it.copy(scheduleConfig = config) }
                if (ageChanged) {
                    scanScreenshots(config.screenshotMaxAgeDays)
                }
                scanCustomFolders(config.customFolders)
            }
        }
        viewModelScope.launch {
            prefs.customFolderUriFlow.collectLatest { uri ->
                _uiState.update { it.copy(customFolderUri = uri) }
                scanApks()
            }
        }
        viewModelScope.launch {
            prefs.statsFlow.collectLatest { stats ->
                _uiState.update { it.copy(stats = stats) }
            }
        }
        viewModelScope.launch {
            prefs.historyFlow.collectLatest { history ->
                _uiState.update { it.copy(history = history) }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab, activeFolderDetailId = null) }
    }

    fun selectFilesSegment(segment: FilesSegment) {
        _uiState.update { it.copy(filesSegment = segment) }
    }

    fun openFiles(segment: FilesSegment) {
        _uiState.update { it.copy(selectedTab = AppTab.FILES, filesSegment = segment) }
    }

    fun selectRuleFolder(folder: TargetFolder) {
        _uiState.update { it.copy(selectedRuleFolder = folder) }
    }

    fun openFolderDetail(folderId: String) {
        _uiState.update { it.copy(activeFolderDetailId = folderId) }
    }

    fun closeFolderDetail() {
        _uiState.update { it.copy(activeFolderDetailId = null) }
    }

    fun setScreenshotFilter(filter: ScreenshotFilter) {
        _uiState.update { it.copy(screenshotFilter = filter) }
    }

    fun checkStorageAccess() {
        val hasAccess = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager() || !_uiState.value.customFolderUri.isNullOrEmpty()
        } else {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
                !_uiState.value.customFolderUri.isNullOrEmpty()
        }
        _uiState.update { it.copy(hasStorageAccess = hasAccess) }
    }

    fun toggleAutomation(enabled: Boolean) {
        val updated = _uiState.value.scheduleConfig.copy(isEnabled = enabled)
        saveAndReschedule(updated)
        _uiState.update {
            it.copy(
                statusMessage = if (enabled) {
                    context.getString(R.string.status_automation_active)
                } else {
                    context.getString(R.string.automation_paused_summary)
                }
            )
        }
    }

    fun updateFolderRuleEnabled(folder: TargetFolder, enabled: Boolean) {
        val current = _uiState.value.scheduleConfig
        val updated = when (folder) {
            TargetFolder.DOWNLOADS -> current.copy(
                downloadsRule = current.downloadsRule.copy(isEnabled = enabled)
            )
            TargetFolder.SCREENSHOTS -> current.copy(
                screenshotsRule = current.screenshotsRule.copy(isEnabled = enabled)
            )
        }
        saveAndReschedule(updated)
    }

    fun toggleFolderCategory(folder: TargetFolder, category: FolderFileCategory) {
        val current = _uiState.value.scheduleConfig
        val rule = current.ruleFor(folder)
        val nextCategories = if (category in rule.enabledCategories) {
            rule.enabledCategories - category
        } else {
            rule.enabledCategories + category
        }
        val nextRule = rule.copy(enabledCategories = nextCategories)
        val updated = when (folder) {
            TargetFolder.DOWNLOADS -> current.copy(downloadsRule = nextRule)
            TargetFolder.SCREENSHOTS -> current.copy(screenshotsRule = nextRule)
        }
        saveAndReschedule(updated)
    }

    fun updateScreenshotMaxAgeDays(days: Int) {
        val clamped = days.coerceAtLeast(1)
        val updated = _uiState.value.scheduleConfig.copy(screenshotMaxAgeDays = clamped)
        saveAndReschedule(updated)
        scanScreenshots(clamped)
    }

    // --- Dynamic Multi-Folder Rule Handlers ---

    fun toggleFolderEnabledById(folderId: String, enabled: Boolean) {
        val folder = _uiState.value.allManagedFolders.find { it.id == folderId } ?: return
        viewModelScope.launch {
            prefs.updateFolderRule(
                folderId = folderId,
                isEnabled = enabled,
                enabledCategories = folder.enabledCategories,
                retentionDays = folder.retentionDays
            )
        }
    }

    fun toggleFolderCategoryById(folderId: String, category: FolderFileCategory) {
        val folder = _uiState.value.allManagedFolders.find { it.id == folderId } ?: return
        val current = folder.enabledCategories
        val updated = if (category in current) current - category else current + category
        viewModelScope.launch {
            prefs.updateFolderRule(
                folderId = folderId,
                isEnabled = folder.isEnabled,
                enabledCategories = updated,
                retentionDays = folder.retentionDays
            )
        }
    }

    fun updateFolderRetentionDaysById(folderId: String, days: Int) {
        val folder = _uiState.value.allManagedFolders.find { it.id == folderId } ?: return
        val clamped = days.coerceAtLeast(1)
        viewModelScope.launch {
            prefs.updateFolderRule(
                folderId = folderId,
                isEnabled = folder.isEnabled,
                enabledCategories = folder.enabledCategories,
                retentionDays = clamped
            )
            if (folder.type == FolderType.SCREENSHOTS) {
                scanScreenshots(clamped)
            }
        }
    }



    fun addCustomFolder(treeUri: Uri) {
        try {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        } catch (_: Exception) {}

        val doc = DocumentFile.fromTreeUri(context, treeUri)
        val name = doc?.name ?: context.getString(R.string.selected_folder)
        val path = doc?.uri?.path ?: name
        val newFolder = ManagedFolder.createCustom(
            displayName = name,
            treeUriString = treeUri.toString(),
            pathHint = path
        )

        viewModelScope.launch {
            prefs.addCustomFolder(newFolder)
            scanSingleCustomFolder(newFolder)
            _uiState.update {
                it.copy(
                    activeFolderDetailId = newFolder.id,
                    statusMessage = "Added folder \"$name\""
                )
            }
        }
    }

    fun removeCustomFolder(folderId: String) {
        val folder = _uiState.value.allManagedFolders.find { it.id == folderId }
        val name = folder?.displayName ?: ""
        viewModelScope.launch {
            prefs.removeCustomFolder(folderId)
            _uiState.update {
                it.copy(
                    activeFolderDetailId = if (it.activeFolderDetailId == folderId) null else it.activeFolderDetailId,
                    statusMessage = if (name.isNotEmpty()) "Removed \"$name\"" else null
                )
            }
        }
    }

    // --- Schedule & Constraints Settings ---

    fun updateScheduleMode(mode: ScheduleMode) {
        saveAndReschedule(_uiState.value.scheduleConfig.copy(mode = mode))
    }

    fun updateInterval(value: Int, unit: IntervalUnit) {
        saveAndReschedule(
            _uiState.value.scheduleConfig.copy(
                intervalValue = value.coerceAtLeast(1),
                intervalUnit = unit
            )
        )
    }

    fun updateTargetTime(hour: Int, minute: Int) {
        saveAndReschedule(
            _uiState.value.scheduleConfig.copy(
                targetHour = hour.coerceIn(0, 23),
                targetMinute = minute.coerceIn(0, 59)
            )
        )
    }

    fun updateDayOfWeek(dayOfWeek: Int) {
        saveAndReschedule(_uiState.value.scheduleConfig.copy(dayOfWeek = dayOfWeek))
    }

    fun updateConstraints(requireBatteryNotLow: Boolean, requireCharging: Boolean) {
        saveAndReschedule(
            _uiState.value.scheduleConfig.copy(
                requireBatteryNotLow = requireBatteryNotLow,
                requireCharging = requireCharging
            )
        )
    }

    fun updateNotifyOnCleanup(notify: Boolean) {
        saveAndReschedule(_uiState.value.scheduleConfig.copy(notifyOnCleanup = notify))
    }

    private fun saveAndReschedule(config: ScheduleConfig) {
        viewModelScope.launch {
            prefs.updateScheduleConfig(config)
            WorkManagerScheduler.scheduleOrCancel(context, config)
        }
    }

    // --- Scanning Operations ---

    fun scanAllNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true) }
            val folderResult = apkScanner.scanApkFiles(_uiState.value.customFolderUri)
            val shotResult = screenshotScanner.scanScreenshots(_uiState.value.scheduleConfig.screenshotMaxAgeDays)
            scanCustomFolders(_uiState.value.scheduleConfig.customFolders)
            _uiState.update {
                it.copy(
                    isScanning = false,
                    scannedFolderFiles = folderResult.files,
                    folderDisplayName = folderResult.folderPath,
                    scannedScreenshots = shotResult.files,
                    totalScreenshotBytes = shotResult.totalBytes
                )
            }
        }
    }

    private fun scanApks() {
        viewModelScope.launch {
            val folderResult = apkScanner.scanApkFiles(_uiState.value.customFolderUri)
            _uiState.update {
                it.copy(
                    scannedFolderFiles = folderResult.files,
                    folderDisplayName = folderResult.folderPath
                )
            }
        }
    }

    private fun scanScreenshots(maxAgeDays: Int) {
        viewModelScope.launch {
            val shotResult = screenshotScanner.scanScreenshots(maxAgeDays)
            _uiState.update {
                it.copy(
                    scannedScreenshots = shotResult.files,
                    totalScreenshotBytes = shotResult.totalBytes
                )
            }
        }
    }

    private fun scanCustomFolders(folders: List<ManagedFolder>) {
        viewModelScope.launch {
            val newMap = _uiState.value.customFolderFiles.toMutableMap()
            for (f in folders) {
                val uri = f.treeUriString ?: continue
                val res = apkScanner.scanCustomFolder(uri, f.displayName)
                newMap[f.id] = res.files
            }
            _uiState.update { it.copy(customFolderFiles = newMap) }
        }
    }

    private fun scanSingleCustomFolder(folder: ManagedFolder) {
        val uri = folder.treeUriString ?: return
        viewModelScope.launch {
            val res = apkScanner.scanCustomFolder(uri, folder.displayName)
            _uiState.update {
                val map = it.customFolderFiles.toMutableMap()
                map[folder.id] = res.files
                it.copy(customFolderFiles = map)
            }
        }
    }

    // --- Cleaning Operations ---

    private suspend fun deleteFolderFilesByCategory(
        files: List<ApkFileInfo>
    ): Map<FolderFileCategory, Pair<Int, Long>> {
        val result = mutableMapOf<FolderFileCategory, Pair<Int, Long>>()
        for ((category, group) in files.groupBy { it.category }) {
            val del = apkScanner.deleteApkFiles(group)
            if (del.deletedCount > 0) {
                result[category] = del.deletedCount to del.bytesReclaimed
            }
        }
        return result
    }

    fun cleanExpiredScreenshotsOnly() {
        val expired = _uiState.value.eligibleScreenshots
        if (expired.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCleaning = true) }
            val deleteResult = screenshotScanner.deleteScreenshots(expired)

            prefs.recordCleanupRun(
                screenshotsDeleted = deleteResult.deletedCount,
                bytesReclaimed = deleteResult.bytesReclaimed,
                isAutomated = false
            )

            _uiState.update {
                it.copy(
                    isCleaning = false,
                    lastCleanResult = CombinedCleanResult(
                        screenshotsDeleted = deleteResult.deletedCount,
                        screenshotBytes = deleteResult.bytesReclaimed
                    ),
                    statusMessage = context.getString(
                        R.string.status_purged_screenshots,
                        deleteResult.deletedCount
                    )
                )
            }
            scanScreenshots(_uiState.value.scheduleConfig.screenshotMaxAgeDays)
        }
    }

    fun cleanFolderFilesOnly() {
        val files = _uiState.value.enabledFolderFiles
        if (files.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCleaning = true) }
            val breakdown = deleteFolderFilesByCategory(files)
            val totalDeleted = breakdown.values.sumOf { it.first }
            val totalBytes = breakdown.values.sumOf { it.second }

            prefs.recordCleanupRun(
                folderCategoryCounts = breakdown.mapValues { it.value.first },
                bytesReclaimed = totalBytes,
                isAutomated = false
            )

            _uiState.update {
                it.copy(
                    isCleaning = false,
                    lastCleanResult = CombinedCleanResult(folderBreakdown = breakdown),
                    statusMessage = context.getString(R.string.status_cleaned_files, totalDeleted)
                )
            }
            scanApks()
        }
    }

    fun cleanSpecificFolder(folderId: String) {
        val folder = _uiState.value.allManagedFolders.find { it.id == folderId } ?: return
        when (folder.type) {
            FolderType.DOWNLOADS -> cleanFolderFilesOnly()
            FolderType.SCREENSHOTS -> cleanExpiredScreenshotsOnly()
            FolderType.CUSTOM -> {
                val files = _uiState.value.customFolderFiles[folder.id] ?: emptyList()
                val now = System.currentTimeMillis()
                val maxAgeMillis = folder.retentionDays.toLong() * 24L * 60L * 60L * 1000L
                val eligible = files.filter { file ->
                    val catMatches = file.category in folder.activeCategories
                    val ageMatches = if (folder.retentionDays > 0) (now - file.lastModified) >= maxAgeMillis else true
                    catMatches && ageMatches
                }
                if (eligible.isEmpty()) return

                viewModelScope.launch {
                    _uiState.update { it.copy(isCleaning = true) }
                    val breakdown = deleteFolderFilesByCategory(eligible)
                    val totalDeleted = breakdown.values.sumOf { it.first }
                    val totalBytes = breakdown.values.sumOf { it.second }

                    prefs.recordCleanupRun(
                        folderCategoryCounts = breakdown.mapValues { it.value.first },
                        bytesReclaimed = totalBytes,
                        isAutomated = false
                    )

                    _uiState.update {
                        it.copy(
                            isCleaning = false,
                            lastCleanResult = CombinedCleanResult(
                                customFolderDeleted = totalDeleted,
                                customFolderBytes = totalBytes
                            ),
                            statusMessage = context.getString(
                                R.string.status_folder_cleaned,
                                totalDeleted,
                                folder.displayName,
                                com.example.util.FormatUtils.formatBytes(context, totalBytes)
                            )
                        )
                    }
                    scanSingleCustomFolder(folder)
                }
            }
        }
    }

    fun cleanAllPending() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCleaning = true) }

            // 1. Clean downloads
            val breakdown = deleteFolderFilesByCategory(_uiState.value.enabledFolderFiles)
            val folderDeleted = breakdown.values.sumOf { it.first }
            val folderBytes = breakdown.values.sumOf { it.second }

            // 2. Clean screenshots
            var shotCount = 0
            var shotBytes = 0L
            val expiredShots = _uiState.value.eligibleScreenshots
            if (expiredShots.isNotEmpty()) {
                val shotDel = screenshotScanner.deleteScreenshots(expiredShots)
                shotCount = shotDel.deletedCount
                shotBytes = shotDel.bytesReclaimed
            }

            // 3. Clean custom folders
            var customCount = 0
            var customBytes = 0L
            val now = System.currentTimeMillis()
            for (customFolder in _uiState.value.scheduleConfig.customFolders) {
                if (!customFolder.isEnabled || customFolder.activeCategories.isEmpty()) continue
                val files = _uiState.value.customFolderFiles[customFolder.id] ?: emptyList()
                val maxAgeMillis = customFolder.retentionDays.toLong() * 24L * 60L * 60L * 1000L
                val matching = files.filter { f ->
                    val catMatches = f.category in customFolder.activeCategories
                    val ageMatches = if (customFolder.retentionDays > 0) (now - f.lastModified) >= maxAgeMillis else true
                    catMatches && ageMatches
                }
                if (matching.isNotEmpty()) {
                    val customDel = deleteFolderFilesByCategory(matching)
                    customCount += customDel.values.sumOf { it.first }
                    customBytes += customDel.values.sumOf { it.second }
                }
            }

            val totalBytes = folderBytes + shotBytes + customBytes

            prefs.recordCleanupRun(
                folderCategoryCounts = breakdown.mapValues { it.value.first },
                screenshotsDeleted = shotCount,
                bytesReclaimed = totalBytes,
                isAutomated = false
            )

            _uiState.update {
                it.copy(
                    isCleaning = false,
                    lastCleanResult = CombinedCleanResult(
                        folderBreakdown = breakdown,
                        screenshotsDeleted = shotCount,
                        screenshotBytes = shotBytes,
                        customFolderDeleted = customCount,
                        customFolderBytes = customBytes
                    ),
                    statusMessage = context.getString(
                        R.string.status_cleaned_all,
                        folderDeleted + customCount,
                        shotCount
                    )
                )
            }
            scanAllNow()
        }
    }

    fun deleteSingleApk(apk: ApkFileInfo) {
        viewModelScope.launch {
            val result = apkScanner.deleteApkFiles(listOf(apk))
            if (result.deletedCount > 0) {
                prefs.recordCleanupRun(
                    folderCategoryCounts = mapOf(apk.category to 1),
                    bytesReclaimed = result.bytesReclaimed,
                    isAutomated = false
                )
                scanApks()
                _uiState.value.scheduleConfig.customFolders.forEach { scanSingleCustomFolder(it) }
            }
        }
    }

    fun deleteSingleScreenshot(shot: ScreenshotFileInfo) {
        viewModelScope.launch {
            val result = screenshotScanner.deleteScreenshots(listOf(shot))
            if (result.deletedCount > 0) {
                prefs.recordCleanupRun(
                    screenshotsDeleted = 1,
                    bytesReclaimed = result.bytesReclaimed,
                    isAutomated = false
                )
                scanScreenshots(_uiState.value.scheduleConfig.screenshotMaxAgeDays)
            }
        }
    }

    fun onFolderSelected(uri: Uri?) {
        if (uri == null) return
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        } catch (_: Exception) {}
        viewModelScope.launch {
            prefs.setCustomFolderUri(uri.toString())
            checkStorageAccess()
            scanApks()
        }
    }

    fun resetToDefaultDownloadFolder() {
        viewModelScope.launch {
            prefs.setCustomFolderUri(null)
            checkStorageAccess()
            scanApks()
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            prefs.clearHistory()
        }
    }

    fun dismissStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun dismissCleanResultDialog() {
        _uiState.update { it.copy(lastCleanResult = null) }
    }
}
