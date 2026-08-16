package com.is2205.texteditor.data

import androidx.room.*

@Dao
interface FileDao {

    @Insert
    suspend fun insert(file: FileEntity): Long

    @Update
    suspend fun update(file: FileEntity)

    @Query("SELECT * FROM files ORDER BY lastOpenedAt DESC")
    suspend fun getRecentFiles(): List<FileEntity>

    @Query("SELECT * FROM files WHERE id = :id")
    suspend fun getFileById(id: Long): FileEntity?

    @Query("UPDATE files SET isReadOnly = :readOnly WHERE id = :id")
    suspend fun setReadOnly(id: Long, readOnly: Boolean)

    @Query("UPDATE files SET currentContent = :content, lastOpenedAt = :time WHERE id = :id")
    suspend fun updateContent(id: Long, content: String, time: Long = System.currentTimeMillis())

    @Delete
    suspend fun delete(file: FileEntity)
}
