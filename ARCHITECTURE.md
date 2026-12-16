# Storage Sweeper Architecture

Storage Sweeper is a fully local, single-module Android application built with Kotlin, Jetpack Compose, and Material 3. It uses a tactile, skeuomorphic visual layer over an MVVM architecture with zero backend services or persistent background foreground services.

## Layer Overview

- **Entry Point (`MainActivity`)**: Enables edge-to-edge rendering, mounts `ApkSweeperTheme` and `MainScreen`, and refreshes storage permissions and scans on resume.
- **State (`ui/viewmodel/MainViewModel`)**: `AndroidViewModel` exposing a single `StateFlow<UiState>`. Coordinates scanning, manual deletion, preference updates, WorkManager scheduling, and navigation state (`AppTab`: `OVERVIEW`, `FILES`, `SCHEDULE`, `HISTORY`; `FilesSegment`: `FOLDER`, `SCREENSHOTS`; `ScreenshotFilter`; `selectedRuleFolder: TargetFolder`), deriving active per-folder categories, queued counts, and expiry-eligible screenshot items.
- **UI & Tactile Design System (`ui/theme/`, `ui/screens/`, `ui/components/`)**:
  - `Skeuo.kt` defines directional beveled surfaces (`skeuoRaised`, `skeuoInset`, `skeuoTopBar`), hairlines/dividers, and interactive tactile controls (`SkeuoSwitch`, `SkeuoCheckbox`, `SkeuoButton`, `SkeuoOutlineButton`, `SkeuoIconButton`) wrapped in accessible `48.dp` touch targets.
  - `SkeuoLayout.kt` provides low-nesting grouped layout primitives (`SkeuoSectionHeader`, `SkeuoPanel`, `SkeuoSegmentedControl`, `SkeuoSoftIcon`, `SkeuoTag`, `SkeuoVerticalHairline`, `SkeuoEmptyWell`) keeping hierarchy to at most two tactile layers over a single seamless canvas gradient.
  - `FileCategoryUi.kt` maps the seven `FolderFileCategory` entries to Material icons, localized labels, format hints, and summary formatters.
  - `MainScreen.kt` hosts a context-aware top bar, adaptive navigation (bottom dock on compact/medium widths, navigation rail on expanded widths `>= 840.dp`), system back handling back to `OVERVIEW`, and crossfaded tab views:
    - **Overview**: Permission alert banner (when missing), focal reclaimable-storage hero & sweep CTA (`QuickCleanCard`), tappable queued-items breakdown (`QueuedItemsPanel`), and compact automation status card with per-folder active summaries (`HeroAutomationCard`).
    - **Files**: Segmented toggle between `Folder` (`ApkFileListCard`) and `Screenshots` (`ScreenshotLeaderboardCard`), each showing a summary panel and a single hairline-separated grouped list. Rows display category labels, highlight active-rule targets, and render thumbnails for images or category icons for other file types in Screenshots.
    - **Rules**: Grouped settings panels for per-folder rules (segmented switch between `Folder` and `Screenshots`, independent enable toggle, 7-category file-type checklist, and retention selector for Screenshots), Schedule (mode, interval/weekday, time presets, two-row clock stepper), Conditions (`ScheduleConfigCard`), and Storage folder access (`StorageAccessCard`).
    - **Logs**: Lifetime totals hero and chronological activity list (`HistoryCard`) with per-category counts, plus clear-log and info actions in the top bar.
  - `SweeperDialogs.kt` isolates type-safe confirmation, category-aware completion summary, and architecture info dialogs.
- **Data (`data/`)**:
  - `model/`: Immutable models (`ScheduleConfig`, `TargetFolder`, `FolderCleanRule`, `ApkFileInfo`, `FolderFileCategory`, `FileCategoryClassifier`, `ScreenshotFileInfo`, `CleanupHistoryItem`). `FolderFileCategory` groups files into seven high-level types (`APPS`, `IMAGES`, `VIDEOS`, `AUDIO`, `ARCHIVES`, `DOCUMENTS`, `OTHER`) classified by extension (including app bundle/split-APK formats such as `.apk`, `.apkm`, `.apks`, `.xapk`, `.aab`, diverse media formats, compound `.tar.*` archives, and documents).
  - `preferences/PreferencesManager`: Jetpack DataStore Preferences storing independent per-folder rules and category sets, schedule configuration, custom SAF folder URI, lifetime totals, and the latest 30 JSON-serialized cleanup runs, with transparent migration from legacy flat keys and history fields on read.
  - `storage/`: `ApkScanner` (direct Downloads folder or SAF `DocumentFile` scanning/deletion) and `ScreenshotScanner` (MediaStore + direct `Pictures/Screenshots` and `DCIM/Screenshots` folder scan classifying all non-hidden file types, ranked by expiry and age).
- **Background Execution (`worker/`)**:
  - `WorkManagerScheduler` registers/cancels a unique periodic `ApkCleanupWorker` when automation is enabled with at least one active folder rule target, aligned to the configured time of day and device constraints.
  - `ApkCleanupWorker` (`CoroutineWorker`) evaluates active categories independently for each targeted folder, records per-category stats/history in DataStore, and posts an optional completion notification.
- **Utilities & Localization (`util/FormatUtils`, `res/values*`)**: Shared byte, date/time, age, countdown, delay, category-label, and schedule-summary formatting; localized in English, Simplified Chinese (`zh-rCN`), and Traditional Chinese (`zh-rTW`).
