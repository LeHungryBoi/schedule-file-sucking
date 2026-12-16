# Storage Sweeper Architecture

Storage Sweeper is a fully local, single-module Android application built with Kotlin, Jetpack Compose, and Material 3. It uses a tactile, skeuomorphic visual layer over an MVVM architecture with zero backend services or persistent background foreground services.

## Layer Overview

- **Entry Point (`MainActivity`)**: Enables edge-to-edge rendering, mounts `ApkSweeperTheme` and `MainScreen`, and refreshes storage permissions and scans on resume.
- **State (`ui/viewmodel/MainViewModel`)**: `AndroidViewModel` exposing a single `StateFlow<UiState>`. Coordinates scanning, manual deletion, preference updates, WorkManager scheduling, and navigation state (`AppTab`: `OVERVIEW`, `FILES`, `SCHEDULE`, `HISTORY`; `FilesSegment`: `FOLDER`, `SCREENSHOTS`; `ScreenshotFilter`).
- **UI & Tactile Design System (`ui/theme/`, `ui/screens/`, `ui/components/`)**:
  - `Skeuo.kt` defines directional beveled surfaces (`skeuoRaised`, `skeuoInset`, `skeuoTopBar`), hairlines/dividers, and interactive tactile controls (`SkeuoSwitch`, `SkeuoCheckbox`, `SkeuoButton`, `SkeuoOutlineButton`, `SkeuoIconButton`) wrapped in accessible `48.dp` touch targets.
  - `SkeuoLayout.kt` provides low-nesting grouped layout primitives (`SkeuoSectionHeader`, `SkeuoPanel`, `SkeuoSegmentedControl`, `SkeuoSoftIcon`, `SkeuoTag`, `SkeuoVerticalHairline`, `SkeuoEmptyWell`) keeping hierarchy to at most two tactile layers over a single seamless canvas gradient.
  - `MainScreen.kt` hosts a context-aware top bar, adaptive navigation (bottom dock on compact/medium widths, navigation rail on expanded widths `>= 840.dp`), system back handling back to `OVERVIEW`, and crossfaded tab views:
    - **Overview**: Permission alert banner (when missing), focal reclaimable-storage hero & sweep CTA (`QuickCleanCard`), tappable queued-items breakdown (`QueuedItemsPanel`), and compact automation status card (`HeroAutomationCard`).
    - **Files**: Segmented toggle between `Folder` (`ApkFileListCard`) and `Screenshots` (`ScreenshotLeaderboardCard`), each showing a summary panel and a single hairline-separated grouped list.
    - **Rules**: Grouped settings panels for Targets, Schedule (mode, interval/weekday, time presets, two-row clock stepper), Conditions (`ScheduleConfigCard`), and Storage folder access (`StorageAccessCard`).
    - **Logs**: Lifetime totals hero and chronological activity list (`HistoryCard`), with clear-log and info actions in the top bar.
  - `SweeperDialogs.kt` isolates type-safe confirmation, completion summary, and architecture info dialogs.
- **Data (`data/`)**:
  - `model/`: Immutable models (`ScheduleConfig`, `ApkFileInfo`, `FolderFileCategory`, `ScreenshotFileInfo`, `CleanupHistoryItem`).
  - `preferences/PreferencesManager`: Jetpack DataStore Preferences storing schedule rules, custom SAF folder URI, lifetime totals, and the latest 30 JSON-serialized cleanup runs.
  - `storage/`: `ApkScanner` (direct Downloads folder or SAF `DocumentFile` scanning/deletion) and `ScreenshotScanner` (MediaStore + direct Screenshots folder fallback, ranked by expiry and age).
- **Background Execution (`worker/`)**:
  - `WorkManagerScheduler` registers/cancels a unique periodic `ApkCleanupWorker` aligned to the configured time of day and device constraints.
  - `ApkCleanupWorker` (`CoroutineWorker`) executes enabled cleanups, records stats/history in DataStore, and posts an optional completion notification.
- **Utilities & Localization (`util/FormatUtils`, `res/values*`)**: Shared byte, date/time, age, countdown, and delay formatting; localized in English, Simplified Chinese (`zh-rCN`), and Traditional Chinese (`zh-rTW`).
