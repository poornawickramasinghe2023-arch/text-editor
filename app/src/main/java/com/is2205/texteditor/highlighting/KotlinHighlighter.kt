package com.is2205.texteditor.highlighting

import android.content.Context
import android.graphics.Color
import android.text.Editable
import android.text.Spannable
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.graphics.Typeface
import java.util.regex.Pattern

/**
 * Regex-based Kotlin syntax highlighter.
 * Supports: keywords (loaded from assets/keywords_kotlin.txt), string literals,
 * single-line and block comments, and annotations (@Something).
 *
 * This is deliberately regex-based rather than a full AST/lexer, keeping it fast
 * enough to run on every text change in an EditText via a TextWatcher.
 */
class KotlinHighlighter(context: Context) {

    private val keywords: Set<String> = context.assets.open("keywords_kotlin.txt")
        .bufferedReader()
        .readLines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toSet()

    private val keywordPattern: Pattern by lazy {
        val escaped = keywords.filter { it.matches(Regex("[a-zA-Z_!?]+")) }
            .joinToString("|") { Pattern.quote(it) }
        Pattern.compile("\\b($escaped)\\b")
    }

    private val stringPattern = Pattern.compile("\"(?:\\\\.|[^\"\\\\])*\"")
    private val lineCommentPattern = Pattern.compile("//.*")
    private val blockCommentPattern = Pattern.compile("/\\*(?:.|\\n)*?\\*/")
    private val annotationPattern = Pattern.compile("@[A-Za-z_][A-Za-z0-9_]*")

    companion object {
        val COLOR_KEYWORD = Color.parseColor("#CF8E6D")
        val COLOR_STRING = Color.parseColor("#6AAB73")
        val COLOR_COMMENT = Color.parseColor("#7A7E85")
        val COLOR_ANNOTATION = Color.parseColor("#BBB529")
    }

    /** Applies spans directly onto [editable]. Call from a TextWatcher.afterTextChanged. */
    fun highlight(editable: Editable) {
        clearSpans(editable)

        applyPattern(editable, keywordPattern, COLOR_KEYWORD, bold = true)
        applyPattern(editable, stringPattern, COLOR_STRING, bold = false)
        applyPattern(editable, annotationPattern, COLOR_ANNOTATION, bold = false)
        // comments applied last so they always win over keyword matches inside them
        applyPattern(editable, lineCommentPattern, COLOR_COMMENT, bold = false, italic = true)
        applyPattern(editable, blockCommentPattern, COLOR_COMMENT, bold = false, italic = true)
    }

    private fun clearSpans(editable: Editable) {
        editable.getSpans(0, editable.length, ForegroundColorSpan::class.java)
            .forEach { editable.removeSpan(it) }
        editable.getSpans(0, editable.length, StyleSpan::class.java)
            .forEach { editable.removeSpan(it) }
    }

    private fun applyPattern(
        editable: Editable,
        pattern: Pattern,
        color: Int,
        bold: Boolean,
        italic: Boolean = false
    ) {
        val matcher = pattern.matcher(editable)
        while (matcher.find()) {
            editable.setSpan(
                ForegroundColorSpan(color),
                matcher.start(), matcher.end(),
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            if (bold) {
                editable.setSpan(
                    StyleSpan(Typeface.BOLD),
                    matcher.start(), matcher.end(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            if (italic) {
                editable.setSpan(
                    StyleSpan(Typeface.ITALIC),
                    matcher.start(), matcher.end(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
    }
}
