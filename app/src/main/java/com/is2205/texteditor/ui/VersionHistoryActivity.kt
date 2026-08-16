package com.is2205.texteditor.ui

import android.os.Bundle
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.is2205.texteditor.R
import com.is2205.texteditor.data.AppDatabase
import com.is2205.texteditor.data.VersionEntity
import com.is2205.texteditor.versioning.VersionRepository
import kotlinx.coroutines.launch

/**
 * Shows the full incremental version history for a file (spec: "view past snapshots").
 * Each row lets the user open a line-by-line Diff view against the current content,
 * or Restore the file to that version (non-destructive: creates a new version, see
 * VersionRepository.rollbackTo).
 */
class VersionHistoryActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_FILE_ID = "extra_file_id"
    }

    private lateinit var repo: VersionRepository
    private var fileId: Long = -1
    private val adapter = VersionAdapter(
        onDiff = { openDiff(it) },
        onRestore = { confirmRestore(it) }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_version_history)
        setSupportActionBar(findViewById(R.id.historyToolbar))

        repo = VersionRepository(AppDatabase.getInstance(this))
        fileId = intent.getLongExtra(EXTRA_FILE_ID, -1)

        val recycler: RecyclerView = findViewById(R.id.recyclerVersions)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        loadHistory()
    }

    private fun loadHistory() {
        lifecycleScope.launch {
            adapter.submitList(repo.getHistory(fileId))
        }
    }

    private fun openDiff(version: VersionEntity) {
        startActivity(
            android.content.Intent(this, DiffViewActivity::class.java)
                .putExtra(DiffViewActivity.EXTRA_FILE_ID, fileId)
                .putExtra(DiffViewActivity.EXTRA_VERSION_NUMBER, version.versionNumber)
        )
    }

    private fun confirmRestore(version: VersionEntity) {
        AlertDialog.Builder(this)
            .setTitle("Restore ${version.label}?")
            .setMessage("This creates a new version with the content of v${version.versionNumber}. Nothing is deleted.")
            .setPositiveButton("Restore") { _, _ ->
                lifecycleScope.launch {
                    repo.rollbackTo(fileId, version.versionNumber)
                    Toast.makeText(this@VersionHistoryActivity, "Restored", Toast.LENGTH_SHORT).show()
                    loadHistory()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private class VersionAdapter(
        val onDiff: (VersionEntity) -> Unit,
        val onRestore: (VersionEntity) -> Unit
    ) : RecyclerView.Adapter<VersionAdapter.VH>() {

        private var items: List<VersionEntity> = emptyList()
        fun submitList(list: List<VersionEntity>) {
            items = list.sortedByDescending { it.versionNumber }
            notifyDataSetChanged()
        }

        class VH(view: android.view.View) : RecyclerView.ViewHolder(view) {
            val label: TextView = view.findViewById(R.id.textLabel)
            val timestamp: TextView = view.findViewById(R.id.textTimestamp)
            val diffBtn: Button = view.findViewById(R.id.btnDiff)
            val restoreBtn: Button = view.findViewById(R.id.btnRestore)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_version, parent, false)
            return VH(v)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val version = items[position]
            holder.label.text = "v${version.versionNumber} — ${version.label}" +
                if (version.isCheckpoint) " (checkpoint)" else ""
            holder.timestamp.text = DateFormat.format("MMM d, yyyy HH:mm", version.createdAt)
            holder.diffBtn.setOnClickListener { onDiff(version) }
            holder.restoreBtn.setOnClickListener { onRestore(version) }
        }

        override fun getItemCount() = items.size
    }
}
