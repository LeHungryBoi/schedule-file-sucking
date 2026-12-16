package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.model.ApkFileInfo
import com.example.data.model.CleanupHistoryItem
import com.example.data.model.FolderFileCategory
import com.example.data.model.IntervalUnit
import com.example.data.model.ScheduleConfig
import com.example.data.model.ScheduleMode
import com.example.data.model.ScreenshotFileInfo
import com.example.data.preferences.PreferencesManager
import com.example.data.preferences.StatsData
import com.example.data.storage.ApkScanner
import com.example.data.storage.DeleteResult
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
    val apksDeleted: Int,
    val apkBytes: Long,
    val screenshotsDeleted: Int,
    val screenshotBytes: Long,
    val videosDeleted: Int = 0,
    val videoBytes: Long = 0L,
    val otherFilesDeleted: Int = 0,
    val otherBytes: Long = 0L
) {
    val folderFilesDeleted: Int get() = apksDeleted + videosDeleted + otherFilesDeleted
    val folderBytes: Long get() = apkBytes + videoBytes + otherBytes
    val totalDeleted: Int get() = folderFilesDeleted + screenshotsDeleted
    val totalBytes: Long get() = folderBytes + screenshotBytes
}

data class UiState(
    val scheduleConfig: ScheduleConfig = ScheduleConfig(),
    val customFolderUri: String? = null,
    val stats: StatsData = StatsData(0L, 0, 0, 0L),
    val history: List<CleanupHistoryItem> = emptyList(),
    val scannedApks: List<ApkFileInfo> = emptyList(),
    val totalApkBytes: Long = 0L,
    val scannedVideos: List<ApkFileInfo> = emptyList(),
    val totalVideoBytes: Long = 0L,
    val scannedOtherFiles: List<ApkFileInfo> = emptyList(),
    val totalOtherBytes: Long = 0L,
    val folderDisplayName: String = "",
    val scannedScreenshots: List<ScreenshotFileInfo> = emptyList(),
    val expiredScreenshotCount: Int = 0,
    val expiredScreenshotBytes: Long = 0L,
    val totalScreenshotBytes: Long = 0L,
    val isScanning: Boolean = false,
    val isCleaning: Boolean = false,
    val lastCleanResult: CombinedCleanResult? = null,
    val hasStorageAccess: Boolean = false,
    val statusMessage: String? = null,
    val selectedTab: AppTab = AppTab.OVERVIEW,
    val filesSegment: FilesSegment = FilesSegment.FOLDER,
    val screenshotFilter: ScreenshotFilter = ScreenshotFilter.ALL
) {
    val scannedFolderFiles: List<ApkFileInfo>
        get() = scannedApks + scannedVideos + scannedOtherFiles

    val enabledFolderFiles: List<ApkFileInfo>
        get() = buildList {
            if (scheduleConfig.cleanApksEnabled) addAll(scannedApks)
            if (scheduleConfig.cleanVideosEnabled) addAll(scannedVideos)
            if (scheduleConfig.cleanOtherFilesEnabled) addAll(scannedOtherFiles)
        }

    val enabledFolderBytes: Long
        get() = enabledFolderFiles.sumOf { it.sizeBytes }
}

private data class FolderDeleteBreakdown(
    val apksDeleted: Int = 0,
    val apkBytes: Long = 0L,
    val videosDeleted: Int = 0,
    val videoBytes: Long = 0L,
    val otherFilesDeleted: Int = 0,
    val otherBytes: Long = 0L
) {
    val totalDeleted: Int get() = apksDeleted + videosDeleted + otherFilesDeleted
    val totalBytes: Long get() = apkBytes + videoBytes + otherBytes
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
                _uiState.update { it.copy(scheduleConfig = config) }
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
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectFilesSegment(segment: FilesSegment) {
        _uiState.update { it.copy(filesSegment = segment) }
    }

    fun openFiles(segment: FilesSegment) {
        _uiState.update { it.copy(selectedTab = AppTab.FILES, filesSegment = segment) }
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

    fun updateCleanApksEnabled(enabled: Boolean) {
        val updated = _uiState.value.scheduleConfig.copy(cleanApksEnabled = enabled)
        saveAndReschedule(updated)
    }

    fun updateCleanVideosEnabled(enabled: Boolean) {
        val updated = _uiState.value.scheduleConfig.copy(cleanVideosEnabled = enabled)
        saveAndReschedule(updated)
    }

    fun updateCleanOtherFilesEnabled(enabled: Boolean) {
        val updated = _uiState.value.scheduleConfig.copy(cleanOtherFilesEnabled = enabled)
        saveAndReschedule(updated)
    }

    fun updateCleanScreenshotsEnabled(enabled: Boolean) {
        val updated = _uiState.value.scheduleConfig.copy(cleanScreenshotsEnabled = enabled)
        saveAndReschedule(updated)
    }

    fun updateScreenshotMaxAgeDays(days: Int) {
        val updated = _uiState.value.scheduleConfig.copy(screenshotMaxAgeDays = days.coerceAtLeast(1))
        saveAndReschedule(updated)
        scanScreenshots(days.coerceAtLeast(1))
    }

    fun updateScheduleMode(mode: ScheduleMode) {
        val updated = _uiState.value.scheduleConfig.copy(mode = mode)
        saveAndReschedule(updated)
    }

    fun updateInterval(value: Int, unit: IntervalUnit) {
        val updated = _uiState.value.scheduleConfig.copy(
            intervalValue = value.coerceAtLeast(1),
            intervalUnit = unit
        )
        saveAndReschedule(updated)
    }

    fun updateTargetTime(hour: Int, minute: Int) {
        val updated = _uiState.value.scheduleConfig.copy(
            targetHour = hour.coerceIn(0, 23),
            targetMinute = minute.coerceIn(0, 59)
        )
        saveAndReschedule(updated)
    }

    fun updateDayOfWeek(dayOfWeek: Int) {
        val updated = _uiState.value.scheduleConfig.copy(dayOfWeek = dayOfWeek)
        saveAndReschedule(updated)
    }

    fun updateConstraints(requireBatteryNotLow: Boolean, requireCharging: Boolean) {
        val updated = _uiState.value.scheduleConfig.copy(
            requireBatteryNotLow = requireBatteryNotLow,
            requireCharging = requireCharging
        )
        saveAndReschedule(updated)
    }

    fun updateNotifyOnCleanup(notify: Boolean) {
        val updated = _uiState.value.scheduleConfig.copy(notifyOnCleanup = notify)
        saveAndReschedule(updated)
    }

    private fun saveAndReschedule(config: ScheduleConfig) {
        viewModelScope.launch {
            prefs.updateScheduleConfig(config)
            WorkManagerScheduler.scheduleOrCancel(context, config)
        }
    }

    fun scanAllNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true) }
            val folderResult = apkScanner.scanApkFiles(_uiState.value.customFolderUri)
            val shotResult = screenshotScanner.scanScreenshots(_uiState.value.scheduleConfig.screenshotMaxAgeDays)
            val apks = folderResult.files.filter { it.category == FolderFileCategory.APK }
            val videos = folderResult.files.filter { it.category == FolderFileCategory.VIDEO }
            val others = folderResult.files.filter { it.category == FolderFileCategory.OTHER }

            _uiState.update {
                it.copy(
                    isScanning = false,
                    scannedApks = apks,
                    totalApkBytes = apks.sumOf { file -> file.sizeBytes },
                    scannedVideos = videos,
                    totalVideoBytes = videos.sumOf { file -> file.sizeBytes },
                    scannedOtherFiles = others,
                    totalOtherBytes = others.sumOf { file -> file.sizeBytes },
                    folderDisplayName = folderResult.folderPath,
                    scannedScreenshots = shotResult.files,
                    expiredScreenshotCount = shotResult.expiredCount,
                    expiredScreenshotBytes = shotResult.expiredBytes,
                    totalScreenshotBytes = shotResult.totalBytes
                )
            }
        }
    }

    private fun scanApks() {
        viewModelScope.launch {
            val folderResult = apkScanner.scanApkFiles(_uiState.value.customFolderUri)
            val apks = folderResult.files.filter { it.category == FolderFileCategory.APK }
            val videos = folderResult.files.filter { it.category == FolderFileCategory.VIDEO }
            val others = folderResult.files.filter { it.category == FolderFileCategory.OTHER }
            _uiState.update {
                it.copy(
                    scannedApks = apks,
                    totalApkBytes = apks.sumOf { file -> file.sizeBytes },
                    scannedVideos = videos,
                    totalVideoBytes = videos.sumOf { file -> file.sizeBytes },
                    scannedOtherFiles = others,
                    totalOtherBytes = others.sumOf { file -> file.sizeBytes },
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
                    expiredScreenshotCount = shotResult.expiredCount,
                    expiredScreenshotBytes = shotResult.expiredBytes,
                    totalScreenshotBytes = shotResult.totalBytes
                )
            }
        }
    }

    fun cleanExpiredScreenshotsOnly() {
        val expired = _uiState.value.scannedScreenshots.filter { it.isExpired }
        if (expired.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCleaning = true) }
            val deleteResult = screenshotScanner.deleteScreenshots(expired)

            prefs.recordCleanupRun(
                apksDeleted = 0,
                screenshotsDeleted = deleteResult.deletedCount,
                bytesReclaimed = deleteResult.bytesReclaimed,
                isAutomated = false
            )

            val combined = CombinedCleanResult(
                apksDeleted = 0,
                apkBytes = 0L,
                screenshotsDeleted = deleteResult.deletedCount,
                screenshotBytes = deleteResult.bytesReclaimed
            )

            _uiState.update {
                it.copy(
                    isCleaning = false,
                    lastCleanResult = combined,
                    statusMessage = context.getString(
                        R.string.status_purged_screenshots,
                        deleteResult.deletedCount
                    )
                )
            }
            scanScreenshots(_uiState.value.scheduleConfig.screenshotMaxAgeDays)
        }
    }

    private suspend fun deleteFolderFiles(files: List<ApkFileInfo>): FolderDeleteBreakdown {
        val apkResult = apkScanner.deleteApkFiles(files.filter { it.category == FolderFileCategory.APK })
        val videoResult = apkScanner.deleteApkFiles(files.filter { it.category == FolderFileCategory.VIDEO })
        val otherResult = apkScanner.deleteApkFiles(files.filter { it.category == FolderFileCategory.OTHER })
        return FolderDeleteBreakdown(
            apksDeleted = apkResult.deletedCount,
            apkBytes = apkResult.bytesReclaimed,
            videosDeleted = videoResult.deletedCount,
            videoBytes = videoResult.bytesReclaimed,
            otherFilesDeleted = otherResult.deletedCount,
            otherBytes = otherResult.bytesReclaimed
        )
    }

    fun cleanFolderFilesOnly() {
        val files = _uiState.value.enabledFolderFiles
        if (files.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCleaning = true) }
            val deleted = deleteFolderFiles(files)

            prefs.recordCleanupRun(
                apksDeleted = deleted.apksDeleted,
                videosDeleted = deleted.videosDeleted,
                otherFilesDeleted = deleted.otherFilesDeleted,
                screenshotsDeleted = 0,
                bytesReclaimed = deleted.totalBytes,
                isAutomated = false
            )

            val combined = CombinedCleanResult(
                apksDeleted = deleted.apksDeleted,
                apkBytes = deleted.apkBytes,
                videosDeleted = deleted.videosDeleted,
                videoBytes = deleted.videoBytes,
                otherFilesDeleted = deleted.otherFilesDeleted,
                otherBytes = deleted.otherBytes,
                screenshotsDeleted = 0,
                screenshotBytes = 0L
            )

            _uiState.update {
                it.copy(
                    isCleaning = false,
                    lastCleanResult = combined,
                    statusMessage = context.getString(
                        R.string.status_cleaned_files,
                        deleted.totalDeleted
                    )
                )
            }
            scanApks()
        }
    }

    fun cleanAllPending() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCleaning = true) }
            val deleted = deleteFolderFiles(_uiState.value.enabledFolderFiles)

            var shotCount = 0
            var shotBytes = 0L
            val expiredShots = _uiState.value.scannedScreenshots.filter { it.isExpired }
            if (expiredShots.isNotEmpty()) {
                val shotDel = screenshotScanner.deleteScreenshots(expiredShots)
                shotCount = shotDel.deletedCount
                shotBytes = shotDel.bytesReclaimed
            }

            prefs.recordCleanupRun(
                apksDeleted = deleted.apksDeleted,
                videosDeleted = deleted.videosDeleted,
                otherFilesDeleted = deleted.otherFilesDeleted,
                screenshotsDeleted = shotCount,
                bytesReclaimed = deleted.totalBytes + shotBytes,
                isAutomated = false
            )

            val combined = CombinedCleanResult(
                apksDeleted = deleted.apksDeleted,
                apkBytes = deleted.apkBytes,
                videosDeleted = deleted.videosDeleted,
                videoBytes = deleted.videoBytes,
                otherFilesDeleted = deleted.otherFilesDeleted,
                otherBytes = deleted.otherBytes,
                screenshotsDeleted = shotCount,
                screenshotBytes = shotBytes
            )

            _uiState.update {
                it.copy(
                    isCleaning = false,
                    lastCleanResult = combined,
                    statusMessage = context.getString(
                        R.string.status_cleaned_all,
                        deleted.totalDeleted,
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
                    apksDeleted = if (apk.category == FolderFileCategory.APK) 1 else 0,
                    videosDeleted = if (apk.category == FolderFileCategory.VIDEO) 1 else 0,
                    otherFilesDeleted = if (apk.category == FolderFileCategory.OTHER) 1 else 0,
                    screenshotsDeleted = 0,
                    bytesReclaimed = result.bytesReclaimed,
                    isAutomated = false
                )
                scanApks()
            }
        }
    }

    fun deleteSingleScreenshot(shot: ScreenshotFileInfo) {
        viewModelScope.launch {
            val result = screenshotScanner.deleteScreenshots(listOf(shot))
            if (result.deletedCount > 0) {
                prefs.recordCleanupRun(
                    apksDeleted = 0,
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

    fun scanNow() = scanAllNow()

    fun cleanNow() = cleanAllPending()

    fun dismissStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun dismissCleanResultDialog() {
        _uiState.update { it.copy(lastCleanResult = null) }
    }
}
