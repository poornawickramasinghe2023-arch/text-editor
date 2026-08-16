package com.is2205.texteditor.versioning

import com.is2205.texteditor.data.AppDatabase
import com.is2205.texteditor.data.FileEntity
import com.is2205.texteditor.data.VersionEntity

/**
 * Coordinates the delta-based version control system described in the spec:
 *  - v1 is stored in full inside FileEntity.baseContent
 *  - every later save stores only a unified-diff patch relative to the previous version
 *  - every CHECKPOINT_INTERVAL-th version also stores a full-text checkpoint so that
 *    reconstructing recent versions doesn't require replaying the entire history from v1
 */
class VersionRepository(db: AppDatabase) {

    private val fileDao = db.fileDao()
    private val versionDao = db.versionDao()

    companion object {
        const val CHECKPOINT_INTERVAL = 10
    }

    /** Create the very first tracked version of a brand-new file. */
    suspend fun createInitialFile(displayName: String, uriString: String, content: String, encoding: String = "UTF-8"): Long {
        val file = FileEntity(
            displayName = displayName,
            uriString = uriString,
            encoding = encoding,
            baseContent = content,
            currentContent = content
        )
        val fileId = fileDao.insert(file)
        versionDao.insert(
            VersionEntity(
                fileId = fileId,
                versionNumber = 1,
                label = "Initial version",
                patchText = "",
                isCheckpoint = true,
                checkpointContent = content
            )
        )
        return fileId
    }

    /** Save a new snapshot/version for an existing file. Stores a diff, not a full copy. */
    suspend fun saveNewVersion(fileId: Long, newContent: String, label: String? = null): VersionEntity {
        val file = fileDao.getFileById(fileId) ?: error("File not found: $fileId")
        val latest = versionDao.getLatestVersion(fileId)
        val previousContent = if (latest != null) reconstructVersion(fileId, latest.versionNumber) else file.baseContent
        val nextVersionNumber = (latest?.versionNumber ?: 0) + 1

        val patch = DiffEngine.createPatch(previousContent, newContent, file.displayName)
        val isCheckpoint = nextVersionNumber % CHECKPOINT_INTERVAL == 0

        val version = VersionEntity(
            fileId = fileId,
            versionNumber = nextVersionNumber,
            label = label ?: "v$nextVersionNumber",
            patchText = patch,
            isCheckpoint = isCheckpoint,
            checkpointContent = if (isCheckpoint) newContent else null
        )
        versionDao.insert(version)
        fileDao.updateContent(fileId, newContent)
        return version
    }

    /** Rebuild the full text of any version by starting at the nearest checkpoint and replaying patches. */
    suspend fun reconstructVersion(fileId: Long, versionNumber: Int): String {
        if (versionNumber == 1) {
            val file = fileDao.getFileById(fileId) ?: error("File not found")
            return file.baseContent
        }
        val checkpoint = versionDao.getNearestCheckpoint(fileId, versionNumber)
        val startContent: String
        val startVersion: Int
        if (checkpoint != null) {
            startContent = checkpoint.checkpointContent!!
            startVersion = checkpoint.versionNumber
        } else {
            val file = fileDao.getFileById(fileId) ?: error("File not found")
            startContent = file.baseContent
            startVersion = 1
        }
        if (startVersion == versionNumber) return startContent

        val patches = versionDao.getPatchesBetween(fileId, startVersion, versionNumber)
        var content = startContent
        for (v in patches) {
            content = DiffEngine.applyPatch(content, v.patchText)
        }
        return content
    }

    suspend fun getHistory(fileId: Long): List<VersionEntity> = versionDao.getVersionsForFile(fileId)

    /** Restore file to an older version: this creates a NEW version whose content equals the old one,
     *  preserving full history (non-destructive rollback) rather than deleting later versions. */
    suspend fun rollbackTo(fileId: Long, versionNumber: Int): VersionEntity {
        val targetContent = reconstructVersion(fileId, versionNumber)
        return saveNewVersion(fileId, targetContent, label = "Restored from v$versionNumber")
    }

    suspend fun setReadOnly(fileId: Long, readOnly: Boolean) = fileDao.setReadOnly(fileId, readOnly)

    suspend fun getRecentFiles() = fileDao.getRecentFiles()

    suspend fun getFile(fileId: Long) = fileDao.getFileById(fileId)
}
