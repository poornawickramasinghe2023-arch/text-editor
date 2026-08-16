package com.is2205.texteditor.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a file being tracked by the app (independent of raw OS file path).
 * The very first version's full text is stored directly here as [baseContent].
 * Every later save is stored as a diff patch in [VersionEntity], never as a
 * full duplicate copy of the file — satisfies the "no duplication" requirement.
 */
@Entity(tableName = "files")
data class FileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val displayName: String,
    val uriString: String,          // SAF uri or internal storage path
    val encoding: String = "UTF-8",
    val isReadOnly: Boolean = false,
    val lastOpenedAt: Long = System.currentTimeMillis(),
    val baseContent: String,        // full text of version 1 (the anchor for all deltas)
    val currentContent: String      // latest reconstructed text, cached for fast reopen
)
