package com.is2205.texteditor.data

import androidx.room.*

@Dao
interface VersionDao {

    @Insert
    suspend fun insert(version: VersionEntity): Long

    @Query("SELECT * FROM versions WHERE fileId = :fileId ORDER BY versionNumber ASC")
    suspend fun getVersionsForFile(fileId: Long): List<VersionEntity>

    @Query("SELECT * FROM versions WHERE fileId = :fileId ORDER BY versionNumber DESC LIMIT 1")
    suspend fun getLatestVersion(fileId: Long): VersionEntity?

    @Query("""
        SELECT * FROM versions 
        WHERE fileId = :fileId AND isCheckpoint = 1 AND versionNumber <= :upToVersion
        ORDER BY versionNumber DESC LIMIT 1
    """)
    suspend fun getNearestCheckpoint(fileId: Long, upToVersion: Int): VersionEntity?

    @Query("""
        SELECT * FROM versions 
        WHERE fileId = :fileId AND versionNumber > :fromVersion AND versionNumber <= :toVersion 
        ORDER BY versionNumber ASC
    """)
    suspend fun getPatchesBetween(fileId: Long, fromVersion: Int, toVersion: Int): List<VersionEntity>

    @Query("DELETE FROM versions WHERE fileId = :fileId")
    suspend fun deleteAllForFile(fileId: Long)
}
