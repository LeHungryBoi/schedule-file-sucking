package com.example.data.model

import android.net.Uri

enum class FolderFileCategory {
    APK,
    VIDEO,
    OTHER
}

object FileCategoryClassifier {
    private val videoExtensions = setOf(
        "mp4", "m4v", "mkv", "avi", "mov", "wmv", "flv", "webm",
        "3gp", "3g2", "mpg", "mpeg", "ts", "m2ts", "ogv", "rmvb", "asf"
    )

    fun classify(fileName: String): FolderFileCategory {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        return when {
            extension == "apk" -> FolderFileCategory.APK
            extension in videoExtensions -> FolderFileCategory.VIDEO
            else -> FolderFileCategory.OTHER
        }
    }
}

data class ApkFileInfo(
    val name: String,
    val path: String,
    val uri: Uri? = null,
    val sizeBytes: Long,
    val lastModified: Long,
    val isDocumentFile: Boolean = false,
    val category: FolderFileCategory = FolderFileCategory.APK
)
