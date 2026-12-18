package com.example.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.data.model.FolderFileCategory
import com.example.data.preferences.PreferencesManager
import com.example.data.storage.ApkScanner
import com.example.data.storage.ScreenshotScanner
import com.example.util.FormatUtils
import kotlinx.coroutines.flow.first

class ApkCleanupWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val WORK_NAME = "apk_sweeper_periodic_work"
        const val CHANNEL_ID = "apk_cleaner_notifications"
        const val NOTIFICATION_ID = 1001
    }

    override suspend fun doWork(): Result {
        val prefs = PreferencesManager(appContext)
        val config = prefs.scheduleConfigFlow.first()

        if (!config.isEnabled || !config.hasAnyActiveTarget) {
            return Result.success()
        }

        val folderCounts = mutableMapOf<FolderFileCategory, Int>()
        var folderBytes = 0L

        // 1. Clean enabled file categories in Downloads folder
        val activeDownloadCategories = config.downloadsRule.activeCategories
        val apkScanner = ApkScanner(appContext)
        if (activeDownloadCategories.isNotEmpty()) {
            val customFolderUri = prefs.customFolderUriFlow.first()
            val folderScanResult = apkScanner.scanApkFiles(customFolderUri)

            for (category in activeDownloadCategories) {
                val matching = folderScanResult.files.filter { it.category == category }
                if (matching.isNotEmpty()) {
                    val deleteResult = apkScanner.deleteApkFiles(matching)
                    if (deleteResult.deletedCount > 0) {
                        folderCounts[category] = (folderCounts[category] ?: 0) + deleteResult.deletedCount
                        folderBytes += deleteResult.bytesReclaimed
                    }
                }
            }
        }

        // 1b. Clean enabled custom folders
        for (customFolder in config.customFolders) {
            val uri = customFolder.treeUriString ?: continue
            val activeCats = customFolder.activeCategories
            if (!customFolder.isEnabled || activeCats.isEmpty()) continue

            val scanRes = apkScanner.scanCustomFolder(uri, customFolder.displayName)
            val now = System.currentTimeMillis()
            val maxAgeMillis = customFolder.retentionDays.toLong() * 24L * 60L * 60L * 1000L

            for (category in activeCats) {
                val matching = scanRes.files.filter { file ->
                    val catMatches = file.category == category
                    val ageMatches = if (customFolder.retentionDays > 0) {
                        (now - file.lastModified) >= maxAgeMillis
                    } else true
                    catMatches && ageMatches
                }
                if (matching.isNotEmpty()) {
                    val deleteResult = apkScanner.deleteApkFiles(matching)
                    if (deleteResult.deletedCount > 0) {
                        folderCounts[category] = (folderCounts[category] ?: 0) + deleteResult.deletedCount
                        folderBytes += deleteResult.bytesReclaimed
                    }
                }
            }
        }

        // 2. Clean expired files matching enabled categories in Screenshots folder
        var screenshotsDeleted = 0
        var screenshotBytes = 0L
        val activeScreenshotCategories = config.screenshotsRule.activeCategories
        if (activeScreenshotCategories.isNotEmpty()) {
            val screenshotScanner = ScreenshotScanner(appContext)
            val screenshotScan = screenshotScanner.scanScreenshots(config.screenshotMaxAgeDays)
            val expiredEligible = screenshotScan.files.filter {
                it.isExpired && it.category in activeScreenshotCategories
            }
            if (expiredEligible.isNotEmpty()) {
                val deleteResult = screenshotScanner.deleteScreenshots(expiredEligible)
                screenshotsDeleted = deleteResult.deletedCount
                screenshotBytes = deleteResult.bytesReclaimed
            }
        }

        val totalDeleted = folderCounts.values.sum() + screenshotsDeleted
        val totalBytes = folderBytes + screenshotBytes

        prefs.recordCleanupRun(
            folderCategoryCounts = folderCounts,
            screenshotsDeleted = screenshotsDeleted,
            bytesReclaimed = totalBytes,
            isAutomated = true
        )

        if (config.notifyOnCleanup && totalDeleted > 0) {
            sendCleanupNotification(
                folderCounts = folderCounts,
                screenshotsCount = screenshotsDeleted,
                bytes = totalBytes
            )
        }

        return Result.success()
    }

    private fun sendCleanupNotification(
        folderCounts: Map<FolderFileCategory, Int>,
        screenshotsCount: Int,
        bytes: Long
    ) {
        val notificationManager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                appContext.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = appContext.getString(R.string.notification_channel_description)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            appContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val formattedSize = FormatUtils.formatBytes(appContext, bytes)
        val details = buildList {
            FolderFileCategory.entries.forEach { cat ->
                val count = folderCounts[cat] ?: 0
                if (count > 0) {
                    add("$count ${FormatUtils.getCategoryLabel(appContext, cat)}")
                }
            }
            if (screenshotsCount > 0) {
                add(appContext.getString(R.string.notification_screenshots, screenshotsCount))
            }
        }.joinToString(appContext.getString(R.string.and_connector_spaced))

        val message = appContext.getString(R.string.notification_message, formattedSize, details)

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(appContext.getString(R.string.notification_title))
            .setContentText(message)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(appContext.getString(R.string.notification_big_text, message))
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        try {
            notificationManager.notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Missing POST_NOTIFICATIONS permission
        }
    }
}
