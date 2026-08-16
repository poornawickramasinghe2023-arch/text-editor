package com.is2205.texteditor.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single saved version of a file.
 *
 * versionNumber == 1  -> patchText is EMPTY; the text lives in FileEntity.baseContent
 * versionNumber  > 1  -> patchText holds a unified diff (java-diff-utils UnifiedDiffUtils
 *                        format) describing how to go from the PREVIOUS version to THIS one.
 *
 * To reconstruct version N we start at baseContent (v1) and apply patches 2..N in order.
 * To keep replay cheap on long histories, we store a full-text "checkpoint" every 10th
 * version (see VersionRepository.CHECKPOINT_INTERVAL) instead of always replaying from v1.
 */
@Entity(tableName = "versions")
data class VersionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileId: Long,
    val versionNumber: Int,
    val label: String,              // user-given name, or "Autosave"/"v3" default
    val patchText: String,          // unified diff patch (empty for v1)
    val isCheckpoint: Boolean = false,
    val checkpointContent: String? = null, // full text, only set when isCheckpoint = true
    val createdAt: Long = System.currentTimeMillis()
)
