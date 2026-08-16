package com.is2205.texteditor.versioning

import com.github.difflib.DiffUtils
import com.github.difflib.UnifiedDiffUtils
import com.github.difflib.patch.Patch
import com.github.difflib.patch.PatchFailedException

/**
 * Thin wrapper around java-diff-utils. Produces/consumes UNIFIED DIFF strings so patches
 * can be stored as plain text in Room (VersionEntity.patchText) instead of duplicating
 * whole files.
 */
object DiffEngine {

    private const val CONTEXT_LINES = 2

    /** Build a unified-diff patch string turning [oldText] into [newText]. */
    fun createPatch(oldText: String, newText: String, fileName: String = "file"): String {
        val oldLines = oldText.lines()
        val newLines = newText.lines()
        val patch: Patch<String> = DiffUtils.diff(oldLines, newLines)
        val unified = UnifiedDiffUtils.generateUnifiedDiff(
            fileName, fileName, oldLines, patch, CONTEXT_LINES
        )
        return unified.joinToString("\n")
    }

    /** Apply a previously generated unified-diff patch string to [oldText]. */
    fun applyPatch(oldText: String, patchText: String): String {
        if (patchText.isBlank()) return oldText
        val oldLines = oldText.lines()
        val patch: Patch<String> = UnifiedDiffUtils.parseUnifiedDiff(patchText.lines())
        return try {
            patch.applyTo(oldLines).joinToString("\n")
        } catch (e: PatchFailedException) {
            throw IllegalStateException("Failed to apply patch, history may be corrupted", e)
        }
    }

    /**
     * Human-readable line-by-line diff for the UI diff viewer.
     * Returns list of Triple(type, oldLineText, newLineText) where type is
     * "EQUAL", "INSERT", "DELETE", or "CHANGE".
     */
    data class DiffLine(val type: String, val oldLine: String?, val newLine: String?)

    fun computeDisplayDiff(oldText: String, newText: String): List<DiffLine> {
        val oldLines = oldText.lines()
        val newLines = newText.lines()
        val patch = DiffUtils.diff(oldLines, newLines)
        val result = mutableListOf<DiffLine>()
        var oldIndex = 0

        for (delta in patch.deltas) {
            // unchanged lines before this delta
            while (oldIndex < delta.source.position) {
                result.add(DiffLine("EQUAL", oldLines[oldIndex], oldLines[oldIndex]))
                oldIndex++
            }
            val oldChunk = delta.source.lines
            val newChunk = delta.target.lines
            val max = maxOf(oldChunk.size, newChunk.size)
            for (i in 0 until max) {
                val o = oldChunk.getOrNull(i)
                val n = newChunk.getOrNull(i)
                val type = when {
                    o != null && n == null -> "DELETE"
                    o == null && n != null -> "INSERT"
                    else -> "CHANGE"
                }
                result.add(DiffLine(type, o, n))
            }
            oldIndex = delta.source.position + delta.source.size()
        }
        while (oldIndex < oldLines.size) {
            result.add(DiffLine("EQUAL", oldLines[oldIndex], oldLines[oldIndex]))
            oldIndex++
        }
        return result
    }
}
