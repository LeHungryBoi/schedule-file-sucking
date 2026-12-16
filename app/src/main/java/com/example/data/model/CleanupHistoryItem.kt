package com.example.data.model

data class CleanupHistoryItem(
    val id: String,
    val timestamp: Long,
    val filesDeleted: Int,
    val bytesReclaimed: Long,
    val isAutomated: Boolean,
    val apksDeleted: Int = 0,
    val videosDeleted: Int = 0,
    val otherFilesDeleted: Int = 0,
    val screenshotsDeleted: Int = 0
)
