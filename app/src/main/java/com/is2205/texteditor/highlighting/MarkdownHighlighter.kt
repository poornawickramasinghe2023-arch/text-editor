package com.is2205.texteditor.highlighting

import android.graphics.Color
import android.graphics.Typeface
import android.text.Editable
import android.text.Spannable
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import java.util.regex.Pattern

/**
 * Lightweight in-editor Markdown syntax highlighter (headings, bold, italic, links,
 * inline code, code fences, blockquotes). This is distinct from the rendered HTML
 * preview panel, which uses the Markwon library (see MarkdownPreviewFragment).
 */
class MarkdownHighlighter {

    private val headingPattern = Pattern.compile("^#{1,6}\\s.*$", Pattern.MULTILINE)
    private val boldPattern = Pattern.compile("\\*\\*(.+?)\\*\\*|__(.+?)__")
    private val italicPattern = Pattern.compile("(?<!\\*)\\*(?!\\*)(.+?)\\*(?!\\*)")
    private val linkPattern = Pattern.compile("\\[.*?]\\(.*?\\)")
    private val inlineCodePattern = Pattern.compile("`[^`]+`")
    private val codeFencePattern = Pattern.compile("```[\\s\\S]*?```")
    private val quotePattern = Pattern.compile("^>.*$", Pattern.MULTILINE)

    companion object {
        val COLOR_HEADING = Color.parseColor("#4A9EFF")
        val COLOR_LINK = Color.parseColor("#57A5FF")
        val COLOR_CODE = Color.parseColor("#D68A4C")
        val COLOR_QUOTE = Color.parseColor("#8A8F98")
    }

    fun highlight(editable: Editable) {
        editable.getSpans(0, editable.length, ForegroundColorSpan::class.java)
            .forEach { editable.removeSpan(it) }
        editable.getSpans(0, editable.length, StyleSpan::class.java)
            .forEach { editable.removeSpan(it) }

        applyStyle(editable, headingPattern, COLOR_HEADING, Typeface.BOLD)
        applyStyle(editable, boldPattern, Color.WHITE, Typeface.BOLD)
        applyStyle(editable, italicPattern, Color.WHITE, Typeface.ITALIC)
        applyStyle(editable, linkPattern, COLOR_LINK, Typeface.NORMAL)
        applyStyle(editable, inlineCodePattern, COLOR_CODE, Typeface.NORMAL)
        applyStyle(editable, codeFencePattern, COLOR_CODE, Typeface.NORMAL)
        applyStyle(editable, quotePattern, COLOR_QUOTE, Typeface.ITALIC)
    }

    private fun applyStyle(editable: Editable, pattern: Pattern, color: Int, style: Int) {
        val matcher = pattern.matcher(editable)
        while (matcher.find()) {
            editable.setSpan(ForegroundColorSpan(color), matcher.start(), matcher.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            if (style != Typeface.NORMAL) {
                editable.setSpan(StyleSpan(style), matcher.start(), matcher.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
    }
}
