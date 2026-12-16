package com.example.ui.screens

import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.ApkFileListCard
import com.example.ui.components.HeroAutomationCard
import com.example.ui.components.HistoryCard
import com.example.ui.components.QuickCleanCard
import com.example.ui.components.ScheduleConfigCard
import com.example.ui.components.ScreenshotLeaderboardCard
import com.example.ui.components.StorageAccessCard
import com.example.ui.theme.SkeuoHairline
import com.example.ui.theme.SkeuoIconButton
import com.example.ui.theme.SkeuoOutlineButton
import com.example.ui.theme.skeuoBackgroundBrush
import com.example.ui.theme.skeuoInset
import com.example.ui.theme.skeuoRaised
import com.example.ui.theme.skeuoTopBar
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.MainViewModel
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showInfoDialog by remember { mutableStateOf(false) }
    var showConfirmCleanDialog by remember { mutableStateOf(false) }
    var cleanTargetMode by remember { mutableStateOf("ALL") } // "ALL", "FILES", "SCREENSHOTS"

    // Request permissions
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        viewModel.scanAllNow()
    }

    LaunchedEffect(Unit) {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(android.Manifest.permission.POST_NOTIFICATIONS)
            permissions.add(android.Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            permissions.add(android.Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissStatusMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier.skeuoTopBar(),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_apk_cleaner_1793936298908),
                            contentDescription = stringResource(R.string.app_icon),
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                // Power User Status Dot
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (uiState.scheduleConfig.isEnabled) MaterialTheme.colorScheme.secondary
                                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                        )
                                )
                            }
                            Text(
                                text = stringResource(R.string.app_subtitle),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    // Drive rotation from frame time so the developer "Animator duration scale"
                    // cannot speed it into invisibility. Only 40% of that setting's influence
                    // is applied (e.g. 0.1x system -> 0.64x effective).
                    val animatorScale = remember(context) {
                        Settings.Global.getFloat(
                            context.contentResolver,
                            Settings.Global.ANIMATOR_DURATION_SCALE,
                            1f
                        ).coerceAtLeast(0f)
                    }
                    val animationFactor = 1f + (animatorScale - 1f) * 0.4f

                    var spinKey by remember { mutableIntStateOf(0) }
                    var rotation by remember { mutableFloatStateOf(0f) }
                    val isScanning = uiState.isScanning

                    LaunchedEffect(isScanning, spinKey) {
                        if (isScanning) {
                            var lastFrame = withFrameNanos { it }
                            while (true) {
                                val now = withFrameNanos { it }
                                val deltaMs = (now - lastFrame) / 1_000_000f
                                lastFrame = now
                                rotation = (rotation + deltaMs / (1000f * animationFactor) * 360f) % 360f
                            }
                        } else if (spinKey > 0) {
                            val startFrame = withFrameNanos { it }
                            val durationMs = 900f * animationFactor
                            while (true) {
                                val now = withFrameNanos { it }
                                val elapsed = (now - startFrame) / 1_000_000f
                                val fraction = (elapsed / durationMs).coerceIn(0f, 1f)
                                rotation = FastOutSlowInEasing.transform(fraction) * 360f
                                if (fraction >= 1f) {
                                    rotation = 0f
                                    break
                                }
                            }
                        }
                    }

                    SkeuoIconButton(
                        onClick = {
                            spinKey++
                            viewModel.scanAllNow()
                        },
                        enabled = !isScanning,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("top_refresh_btn"),
                        cornerRadius = 9.dp
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.scan_storage),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer { rotationZ = rotation }
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(skeuoBackgroundBrush()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Power-User Segmented Navigation Tabs with 1.dp thin borders
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .skeuoInset(cornerRadius = 10.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf(
                        AppTab.OVERVIEW to stringResource(R.string.tab_overview),
                        AppTab.LEADERBOARD to stringResource(R.string.tab_leaderboard),
                        AppTab.SCHEDULE to stringResource(R.string.tab_rules),
                        AppTab.HISTORY to stringResource(R.string.tab_logs)
                    )

                    tabs.forEach { (tab, label) ->
                        val isSelected = uiState.selectedTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (isSelected) {
                                        Modifier.skeuoRaised(
                                            cornerRadius = 7.dp,
                                            tint = MaterialTheme.colorScheme.primary,
                                            accent = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                            elevation = 2.dp
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { viewModel.selectTab(tab) }
                                .padding(vertical = 7.dp)
                                .testTag("tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            // Tab Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(top = 4.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (uiState.selectedTab) {
                    AppTab.OVERVIEW -> {
                        // 1. Hero Automation Card
                        item {
                            HeroAutomationCard(
                                config = uiState.scheduleConfig,
                                lastRunTimestamp = uiState.stats.lastCleanupTimestamp,
                                onToggleAutomation = { viewModel.toggleAutomation(it) }
                            )
                        }

                        // 2. Quick Clean Card (Dual monitor)
                        item {
                            QuickCleanCard(
                                folderFileCount = uiState.enabledFolderFiles.size,
                                folderFileBytes = uiState.enabledFolderBytes,
                                apkCount = if (uiState.scheduleConfig.cleanApksEnabled) uiState.scannedApks.size else 0,
                                videoCount = if (uiState.scheduleConfig.cleanVideosEnabled) uiState.scannedVideos.size else 0,
                                otherFileCount = if (uiState.scheduleConfig.cleanOtherFilesEnabled) uiState.scannedOtherFiles.size else 0,
                                expiredScreenshotCount = uiState.expiredScreenshotCount,
                                expiredScreenshotBytes = uiState.expiredScreenshotBytes,
                                folderName = uiState.folderDisplayName,
                                isScanning = uiState.isScanning,
                                isCleaning = uiState.isCleaning,
                                onCleanAll = {
                                    cleanTargetMode = "ALL"
                                    showConfirmCleanDialog = true
                                },
                                onCleanFolderFilesOnly = {
                                    cleanTargetMode = "FILES"
                                    showConfirmCleanDialog = true
                                },
                                onCleanScreenshotsOnly = {
                                    cleanTargetMode = "SCREENSHOTS"
                                    showConfirmCleanDialog = true
                                },
                                onRefreshScan = { viewModel.scanAllNow() }
                            )
                        }

                        // 3. Mini Leaderboard Preview (Top 3 Expiring)
                        if (uiState.scannedScreenshots.isNotEmpty()) {
                            item {
                                ScreenshotLeaderboardCard(
                                    files = uiState.scannedScreenshots.take(5),
                                    expiredCount = uiState.expiredScreenshotCount,
                                    expiredBytes = uiState.expiredScreenshotBytes,
                                    totalBytes = uiState.totalScreenshotBytes,
                                    retentionDays = uiState.scheduleConfig.screenshotMaxAgeDays,
                                    filter = uiState.screenshotFilter,
                                    isCleaning = uiState.isCleaning,
                                    onFilterChange = { viewModel.setScreenshotFilter(it) },
                                    onRetentionChange = { viewModel.updateScreenshotMaxAgeDays(it) },
                                    onPurgeExpired = {
                                        cleanTargetMode = "SCREENSHOTS"
                                        showConfirmCleanDialog = true
                                    },
                                    onDeleteSingle = { viewModel.deleteSingleScreenshot(it) },
                                    onRefresh = { viewModel.scanAllNow() }
                                )
                            }
                        }

                        // 4. Detected Folder Files Preview
                        if (uiState.scannedFolderFiles.isNotEmpty()) {
                            item {
                                ApkFileListCard(
                                    files = uiState.scannedFolderFiles,
                                    onDeleteSingle = { viewModel.deleteSingleApk(it) }
                                )
                            }
                        }

                        // 5. Storage Permissions info
                        item {
                            StorageAccessCard(
                                hasStorageAccess = uiState.hasStorageAccess,
                                customFolderUri = uiState.customFolderUri,
                                folderDisplayName = uiState.folderDisplayName,
                                onFolderSelected = { viewModel.onFolderSelected(it) },
                                onResetToDefault = { viewModel.resetToDefaultDownloadFolder() },
                                onPermissionChanged = { viewModel.checkStorageAccess() }
                            )
                        }
                    }

                    AppTab.LEADERBOARD -> {
                        item {
                            ScreenshotLeaderboardCard(
                                files = uiState.scannedScreenshots,
                                expiredCount = uiState.expiredScreenshotCount,
                                expiredBytes = uiState.expiredScreenshotBytes,
                                totalBytes = uiState.totalScreenshotBytes,
                                retentionDays = uiState.scheduleConfig.screenshotMaxAgeDays,
                                filter = uiState.screenshotFilter,
                                isCleaning = uiState.isCleaning,
                                onFilterChange = { viewModel.setScreenshotFilter(it) },
                                onRetentionChange = { viewModel.updateScreenshotMaxAgeDays(it) },
                                onPurgeExpired = {
                                    cleanTargetMode = "SCREENSHOTS"
                                    showConfirmCleanDialog = true
                                },
                                onDeleteSingle = { viewModel.deleteSingleScreenshot(it) },
                                onRefresh = { viewModel.scanAllNow() }
                            )
                        }
                    }

                    AppTab.SCHEDULE -> {
                        item {
                            ScheduleConfigCard(
                                config = uiState.scheduleConfig,
                                onUpdateMode = { viewModel.updateScheduleMode(it) },
                                onUpdateInterval = { val_, unit -> viewModel.updateInterval(val_, unit) },
                                onUpdateTargetTime = { hour, min -> viewModel.updateTargetTime(hour, min) },
                                onUpdateDayOfWeek = { viewModel.updateDayOfWeek(it) },
                                onUpdateCleanApks = { viewModel.updateCleanApksEnabled(it) },
                                onUpdateCleanVideos = { viewModel.updateCleanVideosEnabled(it) },
                                onUpdateCleanOtherFiles = { viewModel.updateCleanOtherFilesEnabled(it) },
                                onUpdateCleanScreenshots = { viewModel.updateCleanScreenshotsEnabled(it) },
                                onUpdateScreenshotRetentionDays = { viewModel.updateScreenshotMaxAgeDays(it) },
                                onUpdateConstraints = { battery, charging -> viewModel.updateConstraints(battery, charging) },
                                onUpdateNotification = { viewModel.updateNotifyOnCleanup(it) }
                            )
                        }

                        item {
                            StorageAccessCard(
                                hasStorageAccess = uiState.hasStorageAccess,
                                customFolderUri = uiState.customFolderUri,
                                folderDisplayName = uiState.folderDisplayName,
                                onFolderSelected = { viewModel.onFolderSelected(it) },
                                onResetToDefault = { viewModel.resetToDefaultDownloadFolder() },
                                onPermissionChanged = { viewModel.checkStorageAccess() }
                            )
                        }
                    }

                    AppTab.HISTORY -> {
                        item {
                            HistoryCard(
                                stats = uiState.stats,
                                history = uiState.history,
                                onClearHistory = { viewModel.clearHistory() }
                            )
                        }
                        item {
                            SkeuoOutlineButton(
                                onClick = { showInfoDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .testTag("info_button"),
                                cornerRadius = 8.dp
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = stringResource(R.string.how_it_works),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.how_it_works),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation Dialog before Manual Clean
    if (showConfirmCleanDialog) {
        val titleText = when (cleanTargetMode) {
            "FILES" -> stringResource(R.string.confirm_delete_files_title)
            "SCREENSHOTS" -> stringResource(R.string.confirm_purge_screenshots_title)
            else -> stringResource(R.string.confirm_full_sweep_title)
        }

        val descriptionText = when (cleanTargetMode) {
            "FILES" -> stringResource(
                R.string.confirm_delete_files_message,
                uiState.enabledFolderFiles.size,
                uiState.folderDisplayName,
                FormatUtils.formatBytes(context, uiState.enabledFolderBytes)
            )
            "SCREENSHOTS" -> stringResource(
                R.string.confirm_purge_screenshots_message,
                uiState.expiredScreenshotCount,
                uiState.scheduleConfig.screenshotMaxAgeDays,
                FormatUtils.formatBytes(context, uiState.expiredScreenshotBytes)
            )
            else -> stringResource(
                R.string.confirm_full_sweep_message,
                uiState.enabledFolderFiles.size,
                uiState.expiredScreenshotCount,
                FormatUtils.formatBytes(context, uiState.enabledFolderBytes + uiState.expiredScreenshotBytes)
            )
        }

        AlertDialog(
            onDismissRequest = { showConfirmCleanDialog = false },
            modifier = Modifier.skeuoRaised(cornerRadius = 18.dp, elevation = 14.dp),
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(18.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CleaningServices,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(titleText)
                }
            },
            text = {
                Text(descriptionText)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmCleanDialog = false
                        when (cleanTargetMode) {
                            "FILES" -> viewModel.cleanFolderFilesOnly()
                            "SCREENSHOTS" -> viewModel.cleanExpiredScreenshotsOnly()
                            else -> viewModel.cleanAllPending()
                        }
                    },
                    modifier = Modifier
                        .skeuoRaised(cornerRadius = 7.dp, elevation = 2.dp)
                        .testTag("confirm_clean_button")
                ) {
                    Text(
                        stringResource(R.string.execute_purge),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showConfirmCleanDialog = false },
                    modifier = Modifier.skeuoRaised(cornerRadius = 7.dp, elevation = 2.dp)
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // Success dialog after clean
    uiState.lastCleanResult?.let { result ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissCleanResultDialog() },
            modifier = Modifier.skeuoRaised(cornerRadius = 18.dp, elevation = 14.dp),
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(18.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ThumbUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.maintenance_complete))
                }
            },
            text = {
                val details = buildList {
                    if (result.apksDeleted > 0) {
                        add(
                            stringResource(
                                R.string.result_apks,
                                result.apksDeleted,
                                FormatUtils.formatBytes(context, result.apkBytes)
                            )
                        )
                    }
                    if (result.videosDeleted > 0) {
                        add(
                            stringResource(
                                R.string.result_videos,
                                result.videosDeleted,
                                FormatUtils.formatBytes(context, result.videoBytes)
                            )
                        )
                    }
                    if (result.otherFilesDeleted > 0) {
                        add(
                            stringResource(
                                R.string.result_other_files,
                                result.otherFilesDeleted,
                                FormatUtils.formatBytes(context, result.otherBytes)
                            )
                        )
                    }
                    if (result.screenshotsDeleted > 0) {
                        add(
                            stringResource(
                                R.string.result_screenshots,
                                result.screenshotsDeleted,
                                FormatUtils.formatBytes(context, result.screenshotBytes)
                            )
                        )
                    }
                }.joinToString(stringResource(R.string.and_connector))

                Text(
                    stringResource(
                        R.string.result_summary,
                        details,
                        FormatUtils.formatBytes(context, result.totalBytes)
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.dismissCleanResultDialog() },
                    modifier = Modifier
                        .skeuoRaised(cornerRadius = 7.dp, elevation = 2.dp)
                        .testTag("dismiss_result_button")
                ) {
                    Text(stringResource(R.string.ok), fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Architecture Info Dialog explaining WorkManager and zero CPU usage
    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            modifier = Modifier.skeuoRaised(cornerRadius = 18.dp, elevation = 14.dp),
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(18.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.architecture_title))
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = stringResource(R.string.architecture_idle_title),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = stringResource(R.string.architecture_idle_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    SkeuoHairline()
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = stringResource(R.string.architecture_time_title),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = stringResource(R.string.architecture_time_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    SkeuoHairline()
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = stringResource(R.string.architecture_media_title),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = stringResource(R.string.architecture_media_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showInfoDialog = false },
                    modifier = Modifier.skeuoRaised(cornerRadius = 7.dp, elevation = 2.dp)
                ) {
                    Text(stringResource(R.string.understood), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
