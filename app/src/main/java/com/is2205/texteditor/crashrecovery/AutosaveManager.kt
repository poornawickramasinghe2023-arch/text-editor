package com.is2205.texteditor.crashrecovery

import android.content.Context
import android.os.Handler
import android.os.Looper
import java.io.File

/**
 * Periodically writes the active editor buffer to a temp cache file so that if the
 * app crashes or is killed by the system, unsaved work can be recovered on next launch.
 * Interval defaults to 10 seconds per the spec.
 */
class AutosaveManager(
    private val context: Context,
    private val intervalMs: Long = 10_000L,
    private val getCurrentText: () -> String,
    private val getFileKey: () -> String // unique id per open file, e.g. fileId.toString()
) {
    private val handler = Handler(Looper.getMainLooper())
    private var running = false

    private val runnable = object : Runnable {
        override fun run() {
            cacheNow()
            if (running) handler.postDelayed(this, intervalMs)
        }
    }

    fun start() {
        if (running) return
        running = true
        handler.postDelayed(runnable, intervalMs)
    }

    fun stop() {
        running = false
        handler.removeCallbacks(runnable)
    }

    fun cacheNow() {
        try {
            recoveryFile(getFileKey()).writeText(getCurrentText())
        } catch (_: Exception) {
            // best-effort; autosave failures must never crash the app
        }
    }

    /** Call on file open to check for and offer recovery of an orphaned autosave buffer. */
    fun findRecoverableContent(fileKey: String): String? {
        val f = recoveryFile(fileKey)
        return if (f.exists() && f.length() > 0) f.readText() else null
    }

    fun clearRecovery(fileKey: String) {
        recoveryFile(fileKey).let { if (it.exists()) it.delete() }
    }

    private fun recoveryFile(fileKey: String): File {
        val dir = File(context.cacheDir, "autosave").apply { mkdirs() }
        return File(dir, "$fileKey.tmp")
    }
}
