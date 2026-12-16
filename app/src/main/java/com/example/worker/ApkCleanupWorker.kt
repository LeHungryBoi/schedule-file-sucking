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

        if (!config.isEnabled ||
            (!config.cleanApksEnabled && !config.cleanVideosEnabled &&
                !config.cleanOtherFilesEnabled && !config.cleanScreenshotsEnabled)
        ) {
            // Automation disabled or no cleaner active
            return Result.success()
        }

        var apksDeleted = 0
        var apkBytes = 0L
        var videosDeleted = 0
        var videoBytes = 0L
        var otherFilesDeleted = 0
        var otherBytes = 0L

        // 1. Clean enabled folder file categories
        if (config.cleanApksEnabled || config.cleanVideosEnabled || config.cleanOtherFilesEnabled) {
            val customFolderUri = prefs.customFolderUriFlow.first()
            val apkScanner = ApkScanner(appContext)
            val folderScanResult = apkScanner.scanApkFiles(customFolderUri)

            if (config.cleanApksEnabled) {
                val deleteResult = apkScanner.deleteApkFiles(
                    folderScanResult.files.filter { it.category == FolderFileCategory.APK }
                )
                apksDeleted = deleteResult.deletedCount
                apkBytes = deleteResult.bytesReclaimed
            }
            if (config.cleanVideosEnabled) {
                val deleteResult = apkScanner.deleteApkFiles(
                    folderScanResult.files.filter { it.category == FolderFileCategory.VIDEO }
                )
                videosDeleted = deleteResult.deletedCount
                videoBytes = deleteResult.bytesReclaimed
            }
            if (config.cleanOtherFilesEnabled) {
                val deleteResult = apkScanner.deleteApkFiles(
                    folderScanResult.files.filter { it.category == FolderFileCategory.OTHER }
                )
                otherFilesDeleted = deleteResult.deletedCount
                otherBytes = deleteResult.bytesReclaimed
            }
        }

        // 2. Clean expired screenshots if enabled
        var screenshotsDeleted = 0
        var screenshotBytes = 0L

        if (config.cleanScreenshotsEnabled) {
            val screenshotScanner = ScreenshotScanner(appContext)
            val screenshotScan = screenshotScanner.scanScreenshots(config.screenshotMaxAgeDays)
            val expiredList = screenshotScan.files.filter { it.isExpired }
            if (expiredList.isNotEmpty()) {
                val deleteResult = screenshotScanner.deleteScreenshots(expiredList)
                screenshotsDeleted = deleteResult.deletedCount
                screenshotBytes = deleteResult.bytesReclaimed
            }
        }

        val totalDeleted = apksDeleted + videosDeleted + otherFilesDeleted + screenshotsDeleted
        val totalBytes = apkBytes + videoBytes + otherBytes + screenshotBytes

        // Record history
        prefs.recordCleanupRun(
            apksDeleted = apksDeleted,
            videosDeleted = videosDeleted,
            otherFilesDeleted = otherFilesDeleted,
            screenshotsDeleted = screenshotsDeleted,
            bytesReclaimed = totalBytes,
            isAutomated = true
        )

        if (config.notifyOnCleanup && totalDeleted > 0) {
            sendCleanupNotification(
                apksCount = apksDeleted,
                videosCount = videosDeleted,
                otherFilesCount = otherFilesDeleted,
                screenshotsCount = screenshotsDeleted,
                bytes = totalBytes
            )
        }

        return Result.success()
    }

    private fun sendCleanupNotification(
        apksCount: Int,
        videosCount: Int,
        otherFilesCount: Int,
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
            if (apksCount > 0) add(appContext.getString(R.string.notification_apks, apksCount))
            if (videosCount > 0) add(appContext.getString(R.string.notification_videos, videosCount))
            if (otherFilesCount > 0) add(appContext.getString(R.string.notification_other_files, otherFilesCount))
            if (screenshotsCount > 0) add(appContext.getString(R.string.notification_screenshots, screenshotsCount))
        }.joinToString(appContext.getString(R.string.and_connector))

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
