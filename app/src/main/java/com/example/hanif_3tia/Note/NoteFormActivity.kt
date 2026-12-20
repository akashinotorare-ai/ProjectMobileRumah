package com.example.hanif_3tia.Note

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.hanif_3tia.data.api.RetrofitClient
import com.example.hanif_3tia.data.api.SessionManager
import com.example.hanif_3tia.databinding.ActivityNoteFormBinding
import kotlinx.coroutines.launch

class NoteFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoteFormBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityNoteFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val isEdit = intent.hasExtra("NOTE_ID")
        val noteId = intent.getLongExtra("NOTE_ID", 0L)

        binding.toolbar.title = if (isEdit) "Edit Catatan Belajar" else "Tambah Catatan Belajar"
        binding.btnSaveNote.text = if (isEdit) "Update Catatan" else "Simpan Catatan"
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        val categories = arrayOf(
            "📖 Grammar",
            "📝 Vocabulary",
            "✍️ Writing",
            "⚡ Tips Belajar"
        )
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        binding.actvCategory.setAdapter(categoryAdapter)

        if (isEdit) {
            binding.etTitle.setText(intent.getStringExtra("NOTE_TITLE"))
            binding.actvCategory.setText(intent.getStringExtra("NOTE_CATEGORY"), false)
            binding.etContent.setText(intent.getStringExtra("NOTE_CONTENT"))
        }

        binding.btnSaveNote.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val category = binding.actvCategory.text.toString().trim()
            val content = binding.etContent.text.toString().trim()

            if (title.isBlank() || content.isBlank() || category.isBlank()) {
                Toast.makeText(this, "Isi semua kolom form!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userId = SessionManager.getUserId(this)
            val bearer = SessionManager.getBearerToken(this)
            if (userId.isNullOrBlank() || bearer.isNullOrBlank()) {
                Toast.makeText(this, "Silakan login terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnSaveNote.isEnabled = false

            lifecycleScope.launch {
                try {
                    val response = if (isEdit && noteId > 0L) {
                        RetrofitClient.apiService.editStudyNote(
                            apiKey = RetrofitClient.API_KEY,
                            bearer = bearer,
                            idFilter = "eq.$noteId",
                            body = mapOf(
                                "title" to title,
                                "category" to category,
                                "content" to content
                            )
                        )
                    } else {
                        RetrofitClient.apiService.addStudyNote(
                            apiKey = RetrofitClient.API_KEY,
                            bearer = bearer,
                            body = mapOf(
                                "user_id" to userId,
                                "title" to title,
                                "category" to category,
                                "content" to content
                            )
                        )
                    }

                    if (response.isSuccessful) {
                        val msg = if (isEdit) "Catatan diperbarui!" else "Catatan berhasil disimpan!"
                        Toast.makeText(this@NoteFormActivity, msg, Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        binding.btnSaveNote.isEnabled = true
                        Toast.makeText(
                            this@NoteFormActivity,
                            "Gagal menyimpan (${response.code()})",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    binding.btnSaveNote.isEnabled = true
                    Toast.makeText(
                        this@NoteFormActivity,
                        "Koneksi ke Supabase gagal",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
