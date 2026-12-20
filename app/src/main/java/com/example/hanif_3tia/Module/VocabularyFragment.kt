package com.example.hanif_3tia.Module

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.hanif_3tia.data.AppDatabase
import com.example.hanif_3tia.data.VocabularySeeder
import com.example.hanif_3tia.data.api.RetrofitClient
import com.example.hanif_3tia.data.api.SessionManager
import com.example.hanif_3tia.databinding.FragmentVocabularyBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VocabularyFragment : Fragment() {

    private var _binding: FragmentVocabularyBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase

    private val baseCategories = listOf(
        Triple("Food & Drinks", "Makanan & Minuman", "https://picsum.photos/seed/food99/400/300"),
        Triple("Daily Activity", "Aktivitas Harian", "https://picsum.photos/seed/activity99/400/300"),
        Triple("Campus & Study", "Kuliah & Belajar", "https://picsum.photos/seed/study99/400/300"),
        Triple("Travel & Places", "Wisata & Tempat", "https://picsum.photos/seed/travel99/400/300"),
        Triple("Feelings & Mood", "Emosi & Perasaan", "https://picsum.photos/seed/mood99/400/300"),
        Triple("Technology & Work", "Teknologi & Kerja", "https://picsum.photos/seed/tech99/400/300")
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVocabularyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getInstance(requireContext())
        binding.rvVocabulary.layoutManager = GridLayoutManager(requireContext(), 2)
    }

    override fun onResume() {
        super.onResume()
        loadCategories()
    }

    private fun loadCategories() {
        val ctx = context ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val categoriesWithCounts = try {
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
                baseCategories.map { (title, subtitle, imageUrl) ->
                    val inCategory = items.filter { it.category == title }
                    val total = inCategory.size
                    val memorized = inCategory.count { memorizedIds.contains(it.id) }
                    VocabularyModel(
                        title = title,
                        subtitle = subtitle,
                        imageUrl = imageUrl,
                        count = "$memorized/$total Hafal"
                    )
                }
            } catch (_: Exception) {
                withContext(Dispatchers.IO) {
                    val dao = db.vocabularyDao()
                    VocabularySeeder.seedIfEmpty(dao)
                    baseCategories.map { (title, subtitle, imageUrl) ->
                        val total = dao.countByCategory(title)
                        val memorized = dao.countMemorizedByCategory(title)
                        VocabularyModel(
                            title = title,
                            subtitle = subtitle,
                            imageUrl = imageUrl,
                            count = "$memorized/$total Hafal"
                        )
                    }
                }
            }
            if (_binding == null) return@launch
            binding.rvVocabulary.adapter = VocabularyAdapter(categoriesWithCounts) { item ->
                val intent = Intent(requireContext(), VocabularyDetailActivity::class.java).apply {
                    putExtra("CATEGORY_NAME", item.title)
                    putExtra("CATEGORY_SUBTITLE", item.subtitle)
                }
                startActivity(intent)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
