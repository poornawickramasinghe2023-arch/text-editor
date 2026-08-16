package com.is2205.texteditor.filemanager

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.Charset

/**
 * Wraps Storage Access Framework calls for Open / Save / Save As with configurable
 * text encoding. Callers launch the appropriate ACTION_OPEN_DOCUMENT / ACTION_CREATE_DOCUMENT
 * intents from an Activity; this class does the actual stream reading/writing once a Uri
 * is returned.
 */
class FileManager(private val context: Context) {

    fun readFile(uri: Uri, encoding: String = "UTF-8"): String {
        val resolver: ContentResolver = context.contentResolver
        resolver.openInputStream(uri)?.use { input ->
            BufferedReader(InputStreamReader(input, Charset.forName(encoding))).use { reader ->
                return reader.readText()
            }
        }
        error("Could not open input stream for $uri")
    }

    fun writeFile(uri: Uri, content: String, encoding: String = "UTF-8") {
        val resolver: ContentResolver = context.contentResolver
        resolver.openOutputStream(uri, "wt")?.use { output ->
            output.write(content.toByteArray(Charset.forName(encoding)))
            output.flush()
        } ?: error("Could not open output stream for $uri")
    }

    fun displayNameFromUri(uri: Uri): String {
        var name = uri.lastPathSegment ?: "untitled.txt"
        if (name.contains("/")) name = name.substringAfterLast("/")
        return name
    }

    companion object {
        val SUPPORTED_ENCODINGS = listOf("UTF-8", "UTF-16", "ISO-8859-1", "US-ASCII")
        const val MIME_TEXT = "text/plain"
        const val MIME_KOTLIN = "text/x-kotlin"       // falls back to text/plain on most launchers
        const val MIME_MARKDOWN = "text/markdown"
    }
}
