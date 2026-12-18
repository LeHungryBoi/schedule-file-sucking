# Storage Sweeper Architecture

Storage Sweeper is a fully local, single-module Android application built with Kotlin, Jetpack Compose, and Material 3. It uses a high-contrast tactile, skeuomorphic visual layer over an MVVM architecture with zero external cloud dependencies or persistent background foreground services.

## Layer Overview

- **Entry Point (`MainActivity`)**: Enables edge-to-edge rendering, mounts `ApkSweeperTheme` and `MainScreen`, and refreshes storage permissions and scans on resume.
- **State (`ui/viewmodel/MainViewModel`)**: `AndroidViewModel` exposing a single `StateFlow<UiState>`. Coordinates scanning across built-in and user-selected custom folders, manual single/bulk file deletion, preference updates, WorkManager scheduling, and navigation state (`AppTab`: `OVERVIEW` [Folders hub], `SCHEDULE`, `HISTORY`), multi-folder management (`ManagedFolder`, `allManagedFolders`, `activeFolderDetailId`), and per-folder reclaimable storage metrics.
- **UI & Tactile Design System (`ui/theme/`, `ui/screens/`, `ui/components/`)**:
  - `Skeuo.kt` defines directional beveled surfaces (`skeuoRaised`, `skeuoInset`, `skeuoTopBar`), hairlines/dividers, and interactive tactile controls (`SkeuoSwitch`, `SkeuoCheckbox`, `SkeuoButton`, `SkeuoOutlineButton`, `SkeuoIconButton`) wrapped in accessible `48.dp` touch targets with high-contrast text and border treatments.
  - `SkeuoLayout.kt` provides low-nesting grouped layout primitives (`SkeuoSectionHeader`, `SkeuoPanel`, `SkeuoSegmentedControl`, `SkeuoSoftIcon`, `SkeuoTag`, `SkeuoVerticalHairline`, `SkeuoEmptyWell`) engineered for sharp contrast in both light and dark themes.
  - `FolderCard.kt` renders tactile folder cards showing folder identity, path hints, active status pills, reclaimable file/byte counts, active rules summary, and navigation affordance, along with `AddFolderCard` for launching the SAF directory picker.
  - `FolderDetailView.kt` hosts the dedicated folder settings and rule view reached by tapping any folder card. Contains the master clean toggle, retention selector, 7-category checklist with per-category counts and sizes in that folder, folder-specific purge execution, and scanned file preview list with single-file deletion.
  - `MainScreen.kt` hosts a context-aware top bar, adaptive navigation (bottom dock on compact/medium widths, navigation rail on expanded widths `>= 840.dp`), system back handling, and crossfaded views:
    - **Folders Hub (Overview)**: Total reclaimable storage readout with "Sweep All" action, monitored folders list (Downloads, Screenshots, and user-selected custom folders), manual "+ Add Selected Folder" CTA, and compact automation status card. When a folder is selected, smoothly transitions to `FolderDetailView`.
    - **Schedule**: Grouped configuration for cleanup frequency (Interval vs. Weekly), exact execution time stepper, battery & charging constraints, and notifications.
    - **Logs**: Lifetime totals hero and chronological activity list (`HistoryCard`) with per-category counts and clear-history action.
  - `SweeperDialogs.kt` isolates type-safe confirmation, category-aware completion summary, and architecture info dialogs.
- **Data (`data/`)**:
  - `model/`: Immutable models (`ManagedFolder`, `FolderType`, `FolderCleanRule`, `ScheduleConfig`, `ApkFileInfo`, `FolderFileCategory`, `FileCategoryClassifier`, `ScreenshotFileInfo`, `CleanupHistoryItem`). `FolderFileCategory` groups files into seven high-level types (`APPS`, `IMAGES`, `VIDEOS`, `AUDIO`, `ARCHIVES`, `DOCUMENTS`, `OTHER`) classified by extension and compound archive suffixes.
  - `preferences/PreferencesManager`: Jetpack DataStore Preferences storing independent per-folder rules, serialized custom folders (`custom_folders_json`), schedule configuration, custom SAF folder URI, lifetime totals, and the latest 30 JSON-serialized cleanup runs with migration support.
  - `storage/`: `ApkScanner` (direct Downloads folder and arbitrary SAF `DocumentFile` tree directory scanning/deletion) and `ScreenshotScanner` (MediaStore and direct file-based screenshot scanning).
- **Background Execution (`worker/`)**:
  - `WorkManagerScheduler` registers/cancels a unique periodic `ApkCleanupWorker` when automation is enabled with at least one active folder target, aligned to the designated time of day and device constraints.
  - `ApkCleanupWorker` (`CoroutineWorker`) evaluates active categories independently for Downloads, Screenshots, and all enabled custom folders, records stats in DataStore, and posts completion notifications.
- **Utilities & Localization (`util/FormatUtils`, `res/values*`)**: Shared byte, date/time, age, countdown, delay, category-label, and schedule-summary formatting; localized in English, Simplified Chinese (`zh-rCN`), and Traditional Chinese (`zh-rTW`).
