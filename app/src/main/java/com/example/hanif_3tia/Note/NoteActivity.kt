package com.example.hanif_3tia.Note

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hanif_3tia.data.api.RetrofitClient
import com.example.hanif_3tia.data.api.SessionManager
import com.example.hanif_3tia.data.model.StudyNoteDto
import com.example.hanif_3tia.databinding.ActivityNoteBinding
import kotlinx.coroutines.launch

class NoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoteBinding
    private lateinit var adapter: NoteAdapter
    private val notes = mutableListOf<StudyNoteDto>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        adapter = NoteAdapter(
            notes = notes,
            onEdit = { note -> openForm(note) },
            onDelete = { note -> deleteNote(note) }
        )

        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter

        binding.fabAddNote.setOnClickListener {
            openForm(null)
        }
    }

    override fun onResume() {
        super.onResume()
        fetchNotes()
    }

    private fun openForm(note: StudyNoteDto?) {
        val intent = Intent(this, NoteFormActivity::class.java)
        if (note?.id != null) {
            intent.putExtra("NOTE_ID", note.id)
            intent.putExtra("NOTE_TITLE", note.title)
            intent.putExtra("NOTE_CATEGORY", note.category)
            intent.putExtra("NOTE_CONTENT", note.content)
        }
        startActivity(intent)
    }

    private fun fetchNotes() {
        val userId = SessionManager.getUserId(this)
        val bearer = SessionManager.getBearerToken(this)
        if (userId.isNullOrBlank() || bearer.isNullOrBlank()) {
            binding.layoutEmpty.visibility = View.VISIBLE
            binding.rvNotes.visibility = View.GONE
            return
        }

        lifecycleScope.launch {
            try {
                val result = RetrofitClient.apiService.getStudyNotes(
                    apiKey = RetrofitClient.API_KEY,
                    bearer = bearer,
                    userIdFilter = "eq.$userId"
                )
                notes.clear()
                notes.addAll(result)
                adapter.notifyDataSetChanged()

                if (notes.isEmpty()) {
                    binding.layoutEmpty.visibility = View.VISIBLE
                    binding.rvNotes.visibility = View.GONE
                } else {
                    binding.layoutEmpty.visibility = View.GONE
                    binding.rvNotes.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@NoteActivity,
                    "Gagal memuat catatan dari Supabase",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun deleteNote(note: StudyNoteDto) {
        val noteId = note.id ?: return
        val bearer = SessionManager.getBearerToken(this) ?: return

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.deleteStudyNote(
                    apiKey = RetrofitClient.API_KEY,
                    bearer = bearer,
                    idFilter = "eq.$noteId"
                )
                if (response.isSuccessful) {
                    Toast.makeText(this@NoteActivity, "Catatan berhasil dihapus", Toast.LENGTH_SHORT).show()
                    fetchNotes()
                } else {
                    Toast.makeText(
                        this@NoteActivity,
                        "Gagal menghapus (${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@NoteActivity,
                    "Koneksi gagal saat menghapus catatan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
