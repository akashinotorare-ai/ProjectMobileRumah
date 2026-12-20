package com.example.hanif_3tia.Module

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.hanif_3tia.R
import com.example.hanif_3tia.data.AppDatabase
import com.example.hanif_3tia.data.api.RetrofitClient
import com.example.hanif_3tia.data.api.SessionManager
import com.example.hanif_3tia.databinding.ActivityModuleBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ModuleActivity : AppCompatActivity() {
    private lateinit var binding: ActivityModuleBinding
    private lateinit var db: AppDatabase
    private var vocabId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityModuleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        db = AppDatabase.getInstance(this)

        vocabId = intent.getIntExtra("VOCAB_ID", -1)
        val sender = intent.getStringExtra("SENDER") ?: "Appreciate"
        val message = intent.getStringExtra("MESSAGE") ?: "Menghargai / Berterima kasih"
        val example = intent.getStringExtra("EXAMPLE")
            ?: "\"Good morning, everyone! Let's practice speaking English with Bangbo today!\""

        binding.sender.text = sender
        binding.message.text = message
        binding.tvExampleSentence.text = example

        if (vocabId > 0) {
            lifecycleScope.launch {
                val memorizedRemote = try {
                    val userId = SessionManager.getUserId(this@ModuleActivity)
                    val bearer = SessionManager.getBearerToken(this@ModuleActivity)
                    if (!userId.isNullOrBlank() && !bearer.isNullOrBlank()) {
                        RetrofitClient.apiService.getUserVocabProgress(
                            apiKey = RetrofitClient.API_KEY,
                            bearer = bearer,
                            userIdFilter = "eq.$userId"
                        ).any { it.vocabularyId == vocabId.toLong() && it.isMemorized }
                    } else {
                        false
                    }
                } catch (_: Exception) {
                    withContext(Dispatchers.IO) {
                        db.vocabularyDao().getById(vocabId)?.isMemorized == true
                    }
                }
                if (memorizedRemote) {
                    setAlreadyMemorizedUI()
                }
            }
        }

        binding.btnMarkMemorized.setOnClickListener {
            binding.btnMarkMemorized.isEnabled = false
            lifecycleScope.launch {
                val userId = SessionManager.getUserId(this@ModuleActivity)
                val bearer = SessionManager.getBearerToken(this@ModuleActivity)

                if (vocabId > 0 && !userId.isNullOrBlank() && !bearer.isNullOrBlank()) {
                    try {
                        RetrofitClient.apiService.markVocabMemorized(
                            apiKey = RetrofitClient.API_KEY,
                            bearer = bearer,
                            body = mapOf(
                                "user_id" to userId,
                                "vocabulary_id" to vocabId.toLong(),
                                "is_memorized" to true
                            )
                        )
                    } catch (_: Exception) {
                    }
                }

                if (vocabId > 0) {
                    withContext(Dispatchers.IO) {
                        db.vocabularyDao().markAsMemorized(vocabId)
                    }
                }

                val pref = SessionManager.getPrefs(this@ModuleActivity)
                val newXp = pref.getInt("user_xp", 0) + 5
                val newDailyXp = pref.getInt("daily_xp", 0) + 5
                pref.edit()
                    .putInt("user_xp", newXp)
                    .putInt("daily_xp", newDailyXp)
                    .apply()

                if (!userId.isNullOrBlank() && !bearer.isNullOrBlank()) {
                    try {
                        RetrofitClient.apiService.updateProfile(
                            apiKey = RetrofitClient.API_KEY,
                            bearer = bearer,
                            idFilter = "eq.$userId",
                            body = mapOf("user_xp" to newXp)
                        )
                    } catch (_: Exception) {
                    }
                }

                setAlreadyMemorizedUI()
                Toast.makeText(
                    this@ModuleActivity,
                    "Hebat! Kata tersimpan sebagai dihafal (+5 XP)",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun setAlreadyMemorizedUI() {
        binding.btnMarkMemorized.isEnabled = false
        binding.btnMarkMemorized.text = "✓ SUDAH DIHAFAL"
        binding.btnMarkMemorized.setBackgroundColor(getColor(R.color.Gray_Light))
    }
}
