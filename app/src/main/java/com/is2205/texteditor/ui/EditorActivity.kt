package com.is2205.texteditor.ui

import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.method.ScrollingMovementMethod
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.is2205.texteditor.R
import com.is2205.texteditor.crashrecovery.AutosaveManager
import com.is2205.texteditor.data.AppDatabase
import com.is2205.texteditor.data.FileEntity
import com.is2205.texteditor.editor.UndoRedoManager
import com.is2205.texteditor.filemanager.FileManager
import com.is2205.texteditor.highlighting.KotlinHighlighter
import com.is2205.texteditor.highlighting.MarkdownHighlighter
import com.is2205.texteditor.versioning.VersionRepository
import io.noties.markwon.Markwon
import kotlinx.coroutines.launch

class EditorActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_FILE_ID = "extra_file_id"
    }

    private lateinit var repo: VersionRepository
    private lateinit var fileManager: FileManager
    private lateinit var autosave: AutosaveManager
    private val undoRedo = UndoRedoManager()
    private lateinit var kotlinHighlighter: KotlinHighlighter
    private val markdownHighlighter = MarkdownHighlighter()

    private lateinit var editorText: EditText
    private lateinit var previewScroll: ScrollView
    private lateinit var previewText: TextView
    private lateinit var findReplaceBar: View
    private lateinit var editFind: EditText
    private lateinit var editReplace: EditText

    private var fileId: Long = -1
    private var currentFile: FileEntity? = null
    private var isKotlinFile = true
    private var suppressWatcher = false
    private var lastKnownText = ""

    private val saveAsLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri -> uri?.let { performSaveAs(it) } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editor)

        repo = VersionRepository(AppDatabase.getInstance(this))
        fileManager = FileManager(this)
        kotlinHighlighter = KotlinHighlighter(this)

        editorText = findViewById(R.id.editorText)
        previewScroll = findViewById(R.id.previewScroll)
        previewText = findViewById(R.id.previewText)
        findReplaceBar = findViewById(R.id.findReplaceBar)
        editFind = findViewById(R.id.editFind)
        editReplace = findViewById(R.id.editReplace)

        setSupportActionBar(findViewById(R.id.editorToolbar))

        fileId = intent.getLongExtra(EXTRA_FILE_ID, -1)
        if (fileId == -1L) { finish(); return }

        autosave = AutosaveManager(
            context = this,
            getCurrentText = { editorText.text.toString() },
            getFileKey = { fileId.toString() }
        )

        loadFile()
        setupEditorWatcher()
        setupFindReplace()
    }

    private fun loadFile() {
        lifecycleScope.launch {
            val file = repo.getFile(fileId) ?: return@launch
            currentFile = file
            isKotlinFile = file.displayName.endsWith(".kt") || file.displayName.endsWith(".kts")
            title = file.displayName

            // Crash-recovery check: prefer a cached autosave buffer if newer than saved content
            val recovered = autosave.findRecoverableContent(fileId.toString())
            val startingText = if (recovered != null && recovered != file.currentContent) {
                Toast.makeText(this@EditorActivity, R.string.recovered_content, Toast.LENGTH_LONG).show()
                recovered
            } else file.currentContent

            suppressWatcher = true
            editorText.setText(startingText)
            suppressWatcher = false
            lastKnownText = startingText

            editorText.isEnabled = !file.isReadOnly
            invalidateOptionsMenu()

            applyHighlighting()
            autosave.start()
        }
    }

    private fun setupEditorWatcher() {
        editorText.addTextChangedListener(object : TextWatcher {
            var before = ""
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                if (suppressWatcher) return
                before = s.toString()
            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                if (suppressWatcher) return
                undoRedo.recordEdit(0, before, s.toString())
                applyHighlighting()
            }
        })
    }

    private fun applyHighlighting() {
        val editable = editorText.text
        if (isKotlinFile) kotlinHighlighter.highlight(editable) else markdownHighlighter.highlight(editable)
    }

    private fun setupFindReplace() {
        findViewById<View>(R.id.btnReplaceAll).setOnClickListener {
            val find = editFind.text.toString()
            val replace = editReplace.text.toString()
            if (find.isNotEmpty()) {
                val newText = editorText.text.toString().replace(find, replace)
                setEditorTextPreservingUndo(newText)
            }
        }
    }

    private fun setEditorTextPreservingUndo(newText: String) {
        val before = editorText.text.toString()
        undoRedo.recordEdit(0, before, newText)
        suppressWatcher = true
        editorText.setText(newText)
        suppressWatcher = false
        applyHighlighting()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_editor, menu)
        menu.findItem(R.id.action_read_only).isChecked = currentFile?.isReadOnly ?: false
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_undo -> {
                undoRedo.undo()?.let { op ->
                    suppressWatcher = true
                    editorText.setText(op.before)
                    editorText.setSelection(minOf(op.start, op.before.length))
                    suppressWatcher = false
                    applyHighlighting()
                }
            }
            R.id.action_redo -> {
                undoRedo.redo()?.let { op ->
                    suppressWatcher = true
                    editorText.setText(op.after)
                    editorText.setSelection(minOf(op.start, op.after.length))
                    suppressWatcher = false
                    applyHighlighting()
                }
            }
            R.id.action_save -> saveNewVersion()
            R.id.action_save_as -> saveAsLauncher.launch(currentFile?.displayName ?: "untitled.txt")
            R.id.action_find -> {
                findReplaceBar.visibility = if (findReplaceBar.visibility == View.VISIBLE) View.GONE else View.VISIBLE
            }
            R.id.action_word_wrap -> {
                item.isChecked = !item.isChecked
                editorText.setHorizontallyScrolling(!item.isChecked)
            }
            R.id.action_read_only -> {
                item.isChecked = !item.isChecked
                lifecycleScope.launch {
                    repo.setReadOnly(fileId, item.isChecked)
                    editorText.isEnabled = !item.isChecked
                }
            }
            R.id.action_preview -> {
                item.isChecked = !item.isChecked
                togglePreview(item.isChecked)
            }
            R.id.action_version_history -> {
                startActivity(
                    android.content.Intent(this, VersionHistoryActivity::class.java)
                        .putExtra(VersionHistoryActivity.EXTRA_FILE_ID, fileId)
                )
            }
        }
        return true
    }

    private fun togglePreview(show: Boolean) {
        if (show) {
            val markwon = Markwon.create(this)
            markwon.setMarkdown(previewText, editorText.text.toString())
            previewScroll.visibility = View.VISIBLE
        } else {
            previewScroll.visibility = View.GONE
        }
    }

    private fun saveNewVersion() {
        lifecycleScope.launch {
            val file = currentFile ?: return@launch
            if (file.isReadOnly) {
                Toast.makeText(this@EditorActivity, "File is read-only", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val newText = editorText.text.toString()

            // write to actual OS-level file if we have a real URI
            if (file.uriString.isNotEmpty()) {
                fileManager.writeFile(Uri.parse(file.uriString), newText, file.encoding)
            }

            repo.saveNewVersion(fileId, newText)
            autosave.clearRecovery(fileId.toString())
            lastKnownText = newText
            Toast.makeText(this@EditorActivity, "Saved as new version", Toast.LENGTH_SHORT).show()
        }
    }

    private fun performSaveAs(uri: Uri) {
        lifecycleScope.launch {
            val newText = editorText.text.toString()
            fileManager.writeFile(uri, newText)
            val name = fileManager.displayNameFromUri(uri)
            val newFileId = repo.createInitialFile(name, uri.toString(), newText)
            Toast.makeText(this@EditorActivity, "Saved as $name", Toast.LENGTH_SHORT).show()
            finish()
            startActivity(
                android.content.Intent(this@EditorActivity, EditorActivity::class.java)
                    .putExtra(EXTRA_FILE_ID, newFileId)
            )
        }
    }

    override fun onPause() {
        super.onPause()
        autosave.cacheNow() // extra safety snapshot on backgrounding
    }

    override fun onDestroy() {
        super.onDestroy()
        autosave.stop()
    }
}
