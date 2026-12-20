package com.example.hanif_3tia.Module

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hanif_3tia.R
import com.example.hanif_3tia.data.AppDatabase
import com.example.hanif_3tia.data.api.RetrofitClient
import com.example.hanif_3tia.data.api.SessionManager
import com.example.hanif_3tia.data.entity.VocabularyEntity
import com.example.hanif_3tia.databinding.ActivityVocabularyDetailBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VocabularyDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVocabularyDetailBinding
    private lateinit var db: AppDatabase
    private lateinit var adapter: DictionaryAdapter
    private var categoryName: String = "Food & Drinks"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityVocabularyDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        categoryName = intent.getStringExtra("CATEGORY_NAME") ?: "Food & Drinks"
        val categorySubtitle = intent.getStringExtra("CATEGORY_SUBTITLE") ?: ""

        binding.toolbar.title = categoryName
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        if (categorySubtitle.isNotBlank()) {
            binding.tvCategoryInfo.text = "$categorySubtitle • Ketuk kata untuk membuka Flashcard"
        }

        db = AppDatabase.getInstance(this)
        adapter = DictionaryAdapter(emptyList()) { item ->
            val intent = Intent(this, ModuleActivity::class.java).apply {
                putExtra("VOCAB_ID", item.id)
                putExtra("SENDER", item.word)
                putExtra("PHONETIC", item.phonetic)
                putExtra("MESSAGE", item.meaning)
                putExtra("EXAMPLE", item.example)
            }
            startActivity(intent)
        }

        binding.rvCategoryWords.apply {
            layoutManager = LinearLayoutManager(this@VocabularyDetailActivity)
            adapter = this@VocabularyDetailActivity.adapter
        }
    }

    override fun onResume() {
        super.onResume()
        loadCategoryWords()
    }

    private fun loadCategoryWords() {
        lifecycleScope.launch {
            val words = try {
                val items = RetrofitClient.apiService.getVocabularyItems(
                    apiKey = RetrofitClient.API_KEY
                ).filter { it.category == categoryName }
                val userId = SessionManager.getUserId(this@VocabularyDetailActivity)
                val bearer = SessionManager.getBearerToken(this@VocabularyDetailActivity)
                val memorizedIds = if (!userId.isNullOrBlank() && !bearer.isNullOrBlank()) {
                    try {
                        RetrofitClient.apiService.getUserVocabProgress(
                            apiKey = RetrofitClient.API_KEY,
                            bearer = bearer,
                            userIdFilter = "eq.$userId"
                        ).filter { it.isMemorized }.map { it.vocabularyId }.toSet()
                    } catch (_: Exception) {
                        emptySet()
                    }
                } else {
                    emptySet()
                }
                items.map {
                    VocabularyEntity(
                        id = it.id.toInt(),
                        word = it.word,
                        phonetic = it.phonetic,
                        meaning = it.meaning,
                        example = it.example,
                        partOfSpeech = it.partOfSpeech,
                        category = it.category,
                        isMemorized = memorizedIds.contains(it.id)
                    )
                }
            } catch (_: Exception) {
                withContext(Dispatchers.IO) {
                    db.vocabularyDao().getByCategory(categoryName)
                }
            }
            adapter.updateData(words)
        }
    }
}
