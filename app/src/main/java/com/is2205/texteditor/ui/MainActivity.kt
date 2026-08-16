package com.is2205.texteditor.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.is2205.texteditor.data.AppDatabase
import com.is2205.texteditor.data.FileEntity
import com.is2205.texteditor.filemanager.FileManager
import com.is2205.texteditor.versioning.VersionRepository
import kotlinx.coroutines.launch

/**
 * Single-active-file view: this screen is just the "New/Open + recent files" entry point.
 * The actual editor lives in EditorActivity, keeping mobile UI state simple (one file
 * open at a time, no tab-management complexity).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var repo: VersionRepository
    private lateinit var fileManager: FileManager
    private lateinit var recyclerRecentFiles: RecyclerView
    private val adapter = RecentFilesAdapter { openExistingFile(it) }

    private val openDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { importAndOpen(it) } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(com.is2205.texteditor.R.layout.activity_main)

        repo = VersionRepository(AppDatabase.getInstance(this))
        fileManager = FileManager(this)

        findViewById<View>(com.is2205.texteditor.R.id.btnNewFile).setOnClickListener { createNewFile() }
        findViewById<View>(com.is2205.texteditor.R.id.btnOpenFile).setOnClickListener {
            openDocumentLauncher.launch(arrayOf("text/*"))
        }

        recyclerRecentFiles = findViewById(com.is2205.texteditor.R.id.recyclerRecentFiles)
        recyclerRecentFiles.layoutManager = LinearLayoutManager(this)
        recyclerRecentFiles.adapter = adapter

        loadRecentFiles()
    }

    override fun onResume() {
        super.onResume()
        loadRecentFiles() // refresh in case a file was edited/saved
    }

    private fun loadRecentFiles() {
        lifecycleScope.launch {
            adapter.submitList(repo.getRecentFiles())
        }
    }

    private fun createNewFile() {
        lifecycleScope.launch {
            val fileId = repo.createInitialFile(
                displayName = "untitled_${System.currentTimeMillis()}.kt",
                uriString = "",
                content = ""
            )
            launchEditor(fileId)
        }
    }

    private fun importAndOpen(uri: Uri) {
        lifecycleScope.launch {
            val content = fileManager.readFile(uri)
            val name = fileManager.displayNameFromUri(uri)
            val fileId = repo.createInitialFile(name, uri.toString(), content)
            launchEditor(fileId)
        }
    }

    private fun openExistingFile(file: FileEntity) = launchEditor(file.id)

    private fun launchEditor(fileId: Long) {
        startActivity(Intent(this, EditorActivity::class.java).putExtra(EditorActivity.EXTRA_FILE_ID, fileId))
    }

    // --- Simple RecyclerView adapter for the recent files sidebar ---
    private class RecentFilesAdapter(private val onClick: (FileEntity) -> Unit) :
        RecyclerView.Adapter<RecentFilesAdapter.VH>() {

        private var items: List<FileEntity> = emptyList()
        fun submitList(list: List<FileEntity>) { items = list; notifyDataSetChanged() }

        class VH(val text: TextView) : RecyclerView.ViewHolder(text)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val tv = LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_1, parent, false) as TextView
            tv.setPadding(32, 24, 32, 24)
            return VH(tv)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val file = items[position]
            holder.text.text = file.displayName + if (file.isReadOnly) "  🔒" else ""
            holder.text.setOnClickListener { onClick(file) }
        }

        override fun getItemCount() = items.size
    }
}
