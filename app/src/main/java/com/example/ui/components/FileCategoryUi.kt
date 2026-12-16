package com.example.ui.components

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.data.model.FolderFileCategory

object FileCategoryUi {

    fun icon(category: FolderFileCategory): ImageVector = when (category) {
        FolderFileCategory.APPS -> Icons.Default.Android
        FolderFileCategory.IMAGES -> Icons.Default.Image
        FolderFileCategory.VIDEOS -> Icons.Default.Movie
        FolderFileCategory.AUDIO -> Icons.Default.AudioFile
        FolderFileCategory.ARCHIVES -> Icons.Default.FolderZip
        FolderFileCategory.DOCUMENTS -> Icons.Default.Description
        FolderFileCategory.OTHER -> Icons.AutoMirrored.Filled.InsertDriveFile
    }

    @StringRes
    fun labelRes(category: FolderFileCategory): Int = when (category) {
        FolderFileCategory.APPS -> R.string.cat_apps
        FolderFileCategory.IMAGES -> R.string.cat_images
        FolderFileCategory.VIDEOS -> R.string.cat_videos
        FolderFileCategory.AUDIO -> R.string.cat_audio
        FolderFileCategory.ARCHIVES -> R.string.cat_archives
        FolderFileCategory.DOCUMENTS -> R.string.cat_documents
        FolderFileCategory.OTHER -> R.string.cat_other
    }

    @StringRes
    fun formatsRes(category: FolderFileCategory): Int = when (category) {
        FolderFileCategory.APPS -> R.string.cat_apps_formats
        FolderFileCategory.IMAGES -> R.string.cat_images_formats
        FolderFileCategory.VIDEOS -> R.string.cat_videos_formats
        FolderFileCategory.AUDIO -> R.string.cat_audio_formats
        FolderFileCategory.ARCHIVES -> R.string.cat_archives_formats
        FolderFileCategory.DOCUMENTS -> R.string.cat_documents_formats
        FolderFileCategory.OTHER -> R.string.cat_other_formats
    }

    fun formatCounts(
        context: Context,
        counts: Map<FolderFileCategory, Int>,
        separator: String = " · "
    ): String {
        return FolderFileCategory.entries
            .mapNotNull { cat ->
                val count = counts[cat] ?: 0
                if (count > 0) "$count ${context.getString(labelRes(cat))}" else null
            }
            .joinToString(separator)
    }

    fun formatCategoryList(
        context: Context,
        categories: Set<FolderFileCategory>,
        maxVisible: Int = 3
    ): String {
        if (categories.isEmpty()) return context.getString(R.string.rule_no_types)
        if (categories.size == FolderFileCategory.entries.size) {
            return context.getString(R.string.rule_all_types)
        }
        val ordered = FolderFileCategory.entries.filter { it in categories }
        val visible = ordered.take(maxVisible).map { context.getString(labelRes(it)) }
        val remaining = ordered.size - visible.size
        return if (remaining > 0) {
            "${visible.joinToString(", ")} +$remaining"
        } else {
            visible.joinToString(", ")
        }
    }
}
