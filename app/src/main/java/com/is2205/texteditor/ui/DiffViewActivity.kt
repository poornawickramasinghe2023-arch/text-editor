package com.is2205.texteditor.ui

import android.graphics.Color
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.BackgroundColorSpan
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.is2205.texteditor.R
import com.is2205.texteditor.data.AppDatabase
import com.is2205.texteditor.versioning.DiffEngine
import com.is2205.texteditor.versioning.VersionRepository
import kotlinx.coroutines.launch

/**
 * Displays a basic line-by-line Diff view (spec requirement) between the selected
 * historical version and the file's current content, using DiffEngine (java-diff-utils).
 */
class DiffViewActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_FILE_ID = "extra_file_id"
        const val EXTRA_VERSION_NUMBER = "extra_version_number"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_diff_view)
        setSupportActionBar(findViewById(R.id.diffToolbar))

        val fileId = intent.getLongExtra(EXTRA_FILE_ID, -1)
        val versionNumber = intent.getIntExtra(EXTRA_VERSION_NUMBER, -1)
        val diffTextView: TextView = findViewById(R.id.diffTextView)

        lifecycleScope.launch {
            val repo = VersionRepository(AppDatabase.getInstance(this@DiffViewActivity))
            val oldContent = repo.reconstructVersion(fileId, versionNumber)
            val file = repo.getFile(fileId)
            val currentContent = file?.currentContent ?: ""

            val diffLines = DiffEngine.computeDisplayDiff(oldContent, currentContent)
            diffTextView.text = buildSpannable(diffLines)
        }
    }

    private fun buildSpannable(lines: List<DiffEngine.DiffLine>): SpannableStringBuilder {
        val builder = SpannableStringBuilder()
        for (line in lines) {
            val prefix = when (line.type) {
                "INSERT" -> "+ "
                "DELETE" -> "- "
                "CHANGE" -> "~ "
                else -> "  "
            }
            val text = prefix + (line.newLine ?: line.oldLine ?: "") + "\n"
            val start = builder.length
            builder.append(text)
            val color = when (line.type) {
                "INSERT" -> Color.parseColor("#1B5E20")
                "DELETE" -> Color.parseColor("#B71C1C")
                "CHANGE" -> Color.parseColor("#4A148C")
                else -> Color.TRANSPARENT
            }
            if (color != Color.TRANSPARENT) {
                builder.setSpan(
                    BackgroundColorSpan(color),
                    start, builder.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
        return builder
    }
}
