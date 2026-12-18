package com.example.ui.screens

import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AddFolderCard
import com.example.ui.components.CleanConfirmDialog
import com.example.ui.components.CleanResultDialog
import com.example.ui.components.CleanTargetMode
import com.example.ui.components.FolderCard
import com.example.ui.components.FolderDetailView
import com.example.ui.components.HeroAutomationCard
import com.example.ui.components.HistoryCard
import com.example.ui.components.HowItWorksDialog
import com.example.ui.components.QuickCleanCard
import com.example.ui.components.ScheduleConfigCard
import com.example.ui.components.SkeuoSectionHeader
import com.example.ui.components.SkeuoVerticalHairline
import com.example.ui.components.StorageAccessCard
import com.example.ui.theme.SkeuoIconButton
import com.example.ui.theme.skeuoBackgroundBrush
import com.example.ui.theme.skeuoInset
import com.example.ui.theme.skeuoRaised
import com.example.ui.theme.skeuoTopBar
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showInfoDialog by remember { mutableStateOf(false) }
    var pendingCleanTarget by remember { mutableStateOf<CleanTargetMode?>(null) }

    // Android back handling: if in folder detail, pop back to folders; else pop back to Folders tab
    BackHandler(enabled = uiState.activeFolderDetailId != null || uiState.selectedTab != AppTab.OVERVIEW) {
        if (uiState.activeFolderDetailId != null) {
            viewModel.closeFolderDetail()
        } else {
            viewModel.selectTab(AppTab.OVERVIEW)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        viewModel.scanAllNow()
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            viewModel.addCustomFolder(uri)
        }
    }

    LaunchedEffect(Unit) {
        val permissions = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(android.Manifest.permission.POST_NOTIFICATIONS)
                add(android.Manifest.permission.READ_MEDIA_IMAGES)
            } else {
                add(android.Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissStatusMessage()
        }
    }

    val navItems = listOf(
        NavDestination(
            tab = AppTab.OVERVIEW,
            selectedIcon = Icons.Filled.Folder,
            unselectedIcon = Icons.Outlined.Folder,
            label = stringResource(R.string.monitored_folders_title)
        ),
        NavDestination(
            tab = AppTab.SCHEDULE,
            selectedIcon = Icons.Filled.Tune,
            unselectedIcon = Icons.Outlined.Tune,
            label = stringResource(R.string.tab_rules)
        ),
        NavDestination(
            tab = AppTab.HISTORY,
            selectedIcon = Icons.Filled.History,
            unselectedIcon = Icons.Outlined.History,
            label = stringResource(R.string.tab_logs)
        )
    )

    // Single continuous background gradient across content and navigation chrome
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(skeuoBackgroundBrush())
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 840.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavRail) {
                    SkeuoNavRail(
                        items = navItems,
                        selectedTab = uiState.selectedTab,
                        onSelect = { viewModel.selectTab(it) }
                    )
                    SkeuoVerticalHairline()
                }

                Scaffold(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        SweeperTopBar(
                            uiState = uiState,
                            onRefresh = { viewModel.scanAllNow() },
                            onClearHistory = { viewModel.clearHistory() },
                            onOpenInfo = { showInfoDialog = true },
                            onBackToFolders = { viewModel.closeFolderDetail() }
                        )
                    },
                    bottomBar = {
                        if (!useNavRail && uiState.activeFolderDetailId == null) {
                            SkeuoBottomNav(
                                items = navItems,
                                selectedTab = uiState.selectedTab,
                                onSelect = { viewModel.selectTab(it) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Crossfade(
                        targetState = uiState.selectedTab to uiState.activeFolderDetailId,
                        animationSpec = tween(durationMillis = 160),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .then(if (useNavRail) Modifier.navigationBarsPadding() else Modifier),
                        label = "tab_content"
                    ) { (tab, _) ->
                        TabContent(
                            tab = tab,
                            uiState = uiState,
                            viewModel = viewModel,
                            onRequestClean = { pendingCleanTarget = it },
                            onPickFolder = { folderPickerLauncher.launch(null) }
                        )
                    }
                }
            }
        }
    }

    pendingCleanTarget?.let { target ->
        CleanConfirmDialog(
            targetMode = target,
            uiState = uiState,
            onConfirm = {
                pendingCleanTarget = null
                when (target) {
                    CleanTargetMode.FILES -> viewModel.cleanFolderFilesOnly()
                    CleanTargetMode.SCREENSHOTS -> viewModel.cleanExpiredScreenshotsOnly()
                    CleanTargetMode.ALL -> viewModel.cleanAllPending()
                }
            },
            onDismiss = { pendingCleanTarget = null }
        )
    }

    uiState.lastCleanResult?.let { result ->
        CleanResultDialog(
            result = result,
            onDismiss = { viewModel.dismissCleanResultDialog() }
        )
    }

    if (showInfoDialog) {
        HowItWorksDialog(onDismiss = { showInfoDialog = false })
    }
}

@Composable
private fun TabContent(
    tab: AppTab,
    uiState: UiState,
    viewModel: MainViewModel,
    onRequestClean: (CleanTargetMode) -> Unit,
    onPickFolder: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when (tab) {
            AppTab.OVERVIEW -> {
                val activeFolder = uiState.activeManagedFolder
                if (activeFolder != null) {
                    // Folder Detail / Settings View
                    FolderDetailView(
                        folder = activeFolder,
                        uiState = uiState,
                        viewModel = viewModel,
                        onBack = { viewModel.closeFolderDetail() },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .fillMaxHeight()
                    )
                } else {
                    // Main Screen: Folders Hub
                    LazyColumn(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (!uiState.hasStorageAccess) {
                            item(key = "overview_permission") {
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

                        // Hero Reclaimable Card
                        item(key = "overview_hero") {
                            val totalFolderCount = uiState.enabledFolderFiles.size + uiState.scheduleConfig.customFolders.sumOf { cf ->
                                (uiState.customFolderFiles[cf.id] ?: emptyList()).count { it.category in cf.activeCategories }
                            }
                            val totalFolderBytes = uiState.enabledFolderBytes + uiState.scheduleConfig.customFolders.sumOf { cf ->
                                (uiState.customFolderFiles[cf.id] ?: emptyList()).filter { it.category in cf.activeCategories }.sumOf { it.sizeBytes }
                            }
                            QuickCleanCard(
                                folderFileCount = totalFolderCount,
                                folderFileBytes = totalFolderBytes,
                                expiredScreenshotCount = uiState.expiredScreenshotCount,
                                expiredScreenshotBytes = uiState.expiredScreenshotBytes,
                                isCleaning = uiState.isCleaning,
                                onCleanAll = { onRequestClean(CleanTargetMode.ALL) },
                                onCleanFolderFilesOnly = { onRequestClean(CleanTargetMode.FILES) },
                                onCleanScreenshotsOnly = { onRequestClean(CleanTargetMode.SCREENSHOTS) }
                            )
                        }

                        // Target Folders Header
                        item(key = "monitored_folders_header") {
                            SkeuoSectionHeader(
                                title = stringResource(R.string.monitored_folders_title)
                            )
                        }

                        // Folders list (Built-in Downloads, Screenshots, and Custom folders)
                        items(uiState.allManagedFolders, key = { "folder_${it.id}" }) { folder ->
                            FolderCard(
                                folder = folder,
                                uiState = uiState,
                                onClick = { viewModel.openFolderDetail(folder.id) }
                            )
                        }

                        // Add Selected Folder CTA
                        item(key = "add_folder_cta") {
                            AddFolderCard(
                                onAddClick = onPickFolder
                            )
                        }

                        // Compact Automation Status Card
                        item(key = "overview_automation") {
                            HeroAutomationCard(
                                config = uiState.scheduleConfig,
                                lastRunTimestamp = uiState.stats.lastCleanupTimestamp,
                                onToggleAutomation = { viewModel.toggleAutomation(it) },
                                onOpenRules = { viewModel.selectTab(AppTab.SCHEDULE) }
                            )
                        }
                    }
                }
            }

            AppTab.SCHEDULE -> {
                LazyColumn(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item(key = "schedule_rules") {
                        ScheduleConfigCard(
                            config = uiState.scheduleConfig,
                            selectedFolder = uiState.selectedRuleFolder,
                            folderDisplayName = uiState.folderDisplayName,
                            onSelectFolder = { viewModel.selectRuleFolder(it) },
                            onUpdateFolderRuleEnabled = { folder, enabled -> viewModel.updateFolderRuleEnabled(folder, enabled) },
                            onToggleFolderCategory = { folder, category -> viewModel.toggleFolderCategory(folder, category) },
                            onUpdateScreenshotRetentionDays = { viewModel.updateScreenshotMaxAgeDays(it) },
                            onUpdateMode = { viewModel.updateScheduleMode(it) },
                            onUpdateInterval = { value, unit -> viewModel.updateInterval(value, unit) },
                            onUpdateTargetTime = { hour, min -> viewModel.updateTargetTime(hour, min) },
                            onUpdateDayOfWeek = { viewModel.updateDayOfWeek(it) },
                            onUpdateConstraints = { battery, charging -> viewModel.updateConstraints(battery, charging) },
                            onUpdateNotification = { viewModel.updateNotifyOnCleanup(it) }
                        )
                    }

                    item(key = "schedule_storage") {
                        StorageAccessCard(
                            hasStorageAccess = uiState.hasStorageAccess,
                            customFolderUri = uiState.customFolderUri,
                            folderDisplayName = uiState.folderDisplayName,
                            onFolderSelected = { viewModel.onFolderSelected(it) },
                            onResetToDefault = { viewModel.resetToDefaultDownloadFolder() },
                            onPermissionChanged = { viewModel.checkStorageAccess() },
                            sectionTitle = stringResource(R.string.section_storage)
                        )
                    }
                }
            }

            AppTab.HISTORY -> {
                LazyColumn(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item(key = "history_content") {
                        HistoryCard(
                            stats = uiState.stats,
                            history = uiState.history
                        )
                    }
                }
            }

            AppTab.FILES -> {
                // Preserved for legacy routing
                LazyColumn(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(uiState.allManagedFolders, key = { "files_folder_${it.id}" }) { folder ->
                        FolderCard(
                            folder = folder,
                            uiState = uiState,
                            onClick = { viewModel.openFolderDetail(folder.id) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SweeperTopBar(
    uiState: UiState,
    onRefresh: () -> Unit,
    onClearHistory: () -> Unit,
    onOpenInfo: () -> Unit,
    onBackToFolders: () -> Unit
) {
    TopAppBar(
        modifier = Modifier.skeuoTopBar(),
        title = {
            if (uiState.activeFolderDetailId != null) {
                val folderName = uiState.activeManagedFolder?.displayName ?: "Folder"
                Text(
                    text = stringResource(R.string.folder_settings_title, folderName),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else if (uiState.selectedTab == AppTab.OVERVIEW) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_apk_cleaner_1793936298908),
                        contentDescription = stringResource(R.string.app_icon),
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                RoundedCornerShape(8.dp)
                            )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                val titleRes = when (uiState.selectedTab) {
                    AppTab.FILES -> R.string.tab_files
                    AppTab.SCHEDULE -> R.string.tab_rules
                    AppTab.HISTORY -> R.string.tab_logs
                    AppTab.OVERVIEW -> R.string.app_name
                }
                Text(
                    text = stringResource(titleRes),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        navigationIcon = {
            if (uiState.activeFolderDetailId != null) {
                SkeuoIconButton(
                    onClick = onBackToFolders,
                    modifier = Modifier.testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back_to_folders),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        actions = {
            when (uiState.selectedTab) {
                AppTab.OVERVIEW, AppTab.FILES -> {
                    SpinningRefreshButton(
                        isScanning = uiState.isScanning,
                        onClick = onRefresh
                    )
                }
                AppTab.HISTORY -> {
                    if (uiState.history.isNotEmpty() || uiState.stats.totalBytesReclaimed > 0) {
                        SkeuoIconButton(
                            onClick = onClearHistory,
                            modifier = Modifier.testTag("clear_history_button"),
                            visualSize = 36.dp
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = stringResource(R.string.clear_log),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    SkeuoIconButton(
                        onClick = onOpenInfo,
                        modifier = Modifier.testTag("info_button"),
                        visualSize = 36.dp
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = stringResource(R.string.how_it_works),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                AppTab.SCHEDULE -> {
                    SkeuoIconButton(
                        onClick = onOpenInfo,
                        modifier = Modifier.testTag("info_button"),
                        visualSize = 36.dp
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = stringResource(R.string.how_it_works),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent
        )
    )
}

@Composable
private fun SpinningRefreshButton(
    isScanning: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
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
            onClick()
        },
        enabled = !isScanning,
        modifier = Modifier.testTag("top_refresh_btn"),
        visualSize = 36.dp
    ) {
        Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = stringResource(R.string.scan_storage),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(19.dp)
                .graphicsLayer { rotationZ = rotation }
        )
    }
}

private data class NavDestination(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: String
)

@Composable
private fun SkeuoBottomNav(
    items: List<NavDestination>,
    selectedTab: AppTab,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .skeuoInset(cornerRadius = 18.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { item ->
                val isSelected = selectedTab == item.tab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .then(
                            if (isSelected) {
                                Modifier.skeuoRaised(
                                    cornerRadius = 14.dp,
                                    tint = MaterialTheme.colorScheme.primary,
                                    accent = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                    elevation = 3.dp
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current
                        ) { onSelect(item.tab) }
                        .padding(vertical = 7.dp, horizontal = 4.dp)
                        .testTag("tab_${item.tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
                ) {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SkeuoNavRail(
    items: List<NavDestination>,
    selectedTab: AppTab,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 16.dp)
            .width(84.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_apk_cleaner_1793936298908),
            contentDescription = stringResource(R.string.app_icon),
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    RoundedCornerShape(10.dp)
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .skeuoInset(cornerRadius = 18.dp, fill = MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { item ->
                val isSelected = selectedTab == item.tab
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .then(
                            if (isSelected) {
                                Modifier.skeuoRaised(
                                    cornerRadius = 14.dp,
                                    tint = MaterialTheme.colorScheme.primary,
                                    accent = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                    elevation = 3.dp
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current
                        ) { onSelect(item.tab) }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("tab_${item.tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
                ) {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
