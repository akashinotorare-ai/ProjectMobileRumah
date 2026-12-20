package com.example.hanif_3tia.Module

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hanif_3tia.data.AppDatabase
import com.example.hanif_3tia.data.VocabularySeeder
import com.example.hanif_3tia.data.api.RetrofitClient
import com.example.hanif_3tia.data.api.SessionManager
import com.example.hanif_3tia.data.entity.VocabularyEntity
import com.example.hanif_3tia.databinding.FragmentDictionaryBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DictionaryFragment : Fragment() {

    private var _binding: FragmentDictionaryBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private lateinit var dictionaryAdapter: DictionaryAdapter
    private var currentQuery: String = ""
    private var cachedWords: List<VocabularyEntity> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDictionaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getInstance(requireContext())

        dictionaryAdapter = DictionaryAdapter(emptyList()) { item ->
            val intent = Intent(requireContext(), ModuleActivity::class.java).apply {
                putExtra("VOCAB_ID", item.id)
                putExtra("SENDER", item.word)
                putExtra("PHONETIC", item.phonetic)
                putExtra("MESSAGE", item.meaning)
                putExtra("EXAMPLE", item.example)
            }
            startActivity(intent)
        }

        binding.rvDictionary.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = dictionaryAdapter
        }

        binding.etSearchWord.doAfterTextChanged { text ->
            currentQuery = text?.toString()?.trim() ?: ""
            applySearchFilter()
        }
    }

    override fun onResume() {
        super.onResume()
        loadDictionaryWords()
    }

    private fun loadDictionaryWords() {
        val ctx = context ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val remoteList = try {
                val items = RetrofitClient.apiService.getVocabularyItems(
                    apiKey = RetrofitClient.API_KEY
                )
                val userId = SessionManager.getUserId(ctx)
                val bearer = SessionManager.getBearerToken(ctx)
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
                    val dao = db.vocabularyDao()
                    VocabularySeeder.seedIfEmpty(dao)
                    dao.getAll()
                }
            }

            if (_binding == null) return@launch
            cachedWords = remoteList
            applySearchFilter()
        }
    }

    private fun applySearchFilter() {
        val filtered = if (currentQuery.isBlank()) {
            cachedWords
        } else {
            cachedWords.filter {
                it.word.contains(currentQuery, ignoreCase = true) ||
                    it.meaning.contains(currentQuery, ignoreCase = true)
            }
        }
        dictionaryAdapter.updateData(filtered)
        binding.tvEmptySearch.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
