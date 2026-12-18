package com.example.data.model

import java.util.UUID

enum class FolderType {
    DOWNLOADS,
    SCREENSHOTS,
    CUSTOM
}

data class ManagedFolder(
    val id: String,
    val type: FolderType,
    val displayName: String,
    val pathHint: String = "",
    val treeUriString: String? = null,
    val isEnabled: Boolean = true,
    val enabledCategories: Set<FolderFileCategory> = emptySet(),
    val retentionDays: Int = 0 // 0 means clean all matching; >0 means clean files older than N days
) {
    val activeCategories: Set<FolderFileCategory>
        get() = if (isEnabled) enabledCategories else emptySet()

    val hasActiveTargets: Boolean
        get() = isEnabled && activeCategories.isNotEmpty()

    val isBuiltIn: Boolean
        get() = type != FolderType.CUSTOM

    companion object {
        const val ID_DOWNLOADS = "downloads"
        const val ID_SCREENSHOTS = "screenshots"

        fun createDownloads(displayName: String = "Downloads", uri: String? = null, rule: FolderCleanRule): ManagedFolder {
            return ManagedFolder(
                id = ID_DOWNLOADS,
                type = FolderType.DOWNLOADS,
                displayName = displayName,
                pathHint = uri?.substringAfterLast("%3A")?.replace("%2F", "/") ?: "Standard Downloads",
                treeUriString = uri,
                isEnabled = rule.isEnabled,
                enabledCategories = rule.enabledCategories
            )
        }

        fun createScreenshots(rule: FolderCleanRule, retentionDays: Int): ManagedFolder {
            return ManagedFolder(
                id = ID_SCREENSHOTS,
                type = FolderType.SCREENSHOTS,
                displayName = "Screenshots",
                pathHint = "System Pictures & MediaStore",
                isEnabled = rule.isEnabled,
                enabledCategories = rule.enabledCategories,
                retentionDays = retentionDays
            )
        }

        fun createCustom(
            displayName: String,
            treeUriString: String,
            pathHint: String = "",
            categories: Set<FolderFileCategory> = setOf(FolderFileCategory.OTHER)
        ): ManagedFolder {
            return ManagedFolder(
                id = "custom_${UUID.randomUUID()}",
                type = FolderType.CUSTOM,
                displayName = displayName,
                pathHint = pathHint.ifEmpty { displayName },
                treeUriString = treeUriString,
                isEnabled = true,
                enabledCategories = categories,
                retentionDays = 0
            )
        }
    }
}
