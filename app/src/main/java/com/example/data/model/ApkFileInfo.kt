package com.example.data.model

import android.net.Uri

enum class FolderFileCategory {
    APPS,
    IMAGES,
    VIDEOS,
    AUDIO,
    ARCHIVES,
    DOCUMENTS,
    OTHER
}

object FileCategoryClassifier {

    private val appExtensions = setOf(
        "apk", "apkm", "apks", "xapk", "xapks", "apkb", "apkx", "aab", "obb"
    )

    private val imageExtensions = setOf(
        "png", "jpg", "jpeg", "jpe", "jfif", "webp", "gif", "bmp", "dib",
        "heic", "heif", "avif", "jxl", "tiff", "tif", "svg", "ico",
        "raw", "dng", "cr2", "cr3", "nef", "arw", "orf", "rw2"
    )

    private val videoExtensions = setOf(
        "mp4", "m4v", "m4p", "m4s", "mkv", "avi", "mov", "qt", "wmv", "asf",
        "flv", "f4v", "f4p", "webm", "ogv", "3gp", "3g2", "3gpp", "3gpp2",
        "mpg", "mpeg", "mpe", "m2v", "mpv", "ts", "mts", "m2ts", "vob",
        "rm", "rmvb", "divx", "xvid", "mxf"
    )

    private val audioExtensions = setOf(
        "mp3", "m4a", "aac", "wav", "flac", "ogg", "oga", "opus", "wma",
        "aiff", "aif", "alac", "amr", "awb", "mid", "midi", "ac3", "dts",
        "mka", "ape", "wv", "caf"
    )

    private val archiveExtensions = setOf(
        "zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "tbz2", "xz", "txz",
        "zst", "tzst", "lz", "lzma", "lz4", "cab", "iso", "dmg", "img",
        "jar", "war", "z"
    )

    private val compoundArchiveSuffixes = listOf(
        ".tar.gz", ".tar.bz2", ".tar.xz", ".tar.zst", ".tar.lz", ".tar.lz4"
    )

    private val documentExtensions = setOf(
        "pdf", "doc", "docx", "odt", "rtf", "txt", "md", "markdown", "log",
        "csv", "tsv", "xls", "xlsx", "ods", "ppt", "pptx", "odp",
        "epub", "mobi", "azw3", "djvu", "pages", "numbers", "key",
        "json", "xml", "yaml", "yml", "html", "htm"
    )

    fun classify(fileName: String): FolderFileCategory {
        val lower = fileName.lowercase()
        if (compoundArchiveSuffixes.any { lower.endsWith(it) }) {
            return FolderFileCategory.ARCHIVES
        }
        val extension = lower.substringAfterLast('.', "")
        return when (extension) {
            in appExtensions -> FolderFileCategory.APPS
            in imageExtensions -> FolderFileCategory.IMAGES
            in videoExtensions -> FolderFileCategory.VIDEOS
            in audioExtensions -> FolderFileCategory.AUDIO
            in archiveExtensions -> FolderFileCategory.ARCHIVES
            in documentExtensions -> FolderFileCategory.DOCUMENTS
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
    val category: FolderFileCategory = FolderFileCategory.OTHER
)
