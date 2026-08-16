package com.is2205.texteditor.editor

import java.util.ArrayDeque

/**
 * In-memory undo/redo stack. Tracks granular edits (each text change event) during
 * the active session only — NOT persisted, distinct from the delta-based version
 * control system which persists named/numbered snapshots to disk.
 */
class UndoRedoManager(private val maxHistory: Int = 200) {

    data class EditOp(val start: Int, val before: String, val after: String)

    private val undoStack = ArrayDeque<EditOp>()
    private val redoStack = ArrayDeque<EditOp>()

    /** Call this whenever the user makes an edit (from a TextWatcher), BEFORE mutating state elsewhere. */
    fun recordEdit(start: Int, before: String, after: String) {
        if (before == after) return
        if (undoStack.size >= maxHistory) undoStack.removeLast()
        undoStack.addFirst(EditOp(start, before, after))
        redoStack.clear() // new edit invalidates redo history
    }

    fun canUndo() = undoStack.isNotEmpty()
    fun canRedo() = redoStack.isNotEmpty()

    /** Returns the op to reverse; caller applies it to the EditText and must NOT re-trigger recordEdit. */
    fun undo(): EditOp? {
        val op = undoStack.pollFirst() ?: return null
        redoStack.addFirst(op)
        return op
    }

    /** Returns the op to reapply. */
    fun redo(): EditOp? {
        val op = redoStack.pollFirst() ?: return null
        undoStack.addFirst(op)
        return op
    }

    fun clear() {
        undoStack.clear()
        redoStack.clear()
    }
}
