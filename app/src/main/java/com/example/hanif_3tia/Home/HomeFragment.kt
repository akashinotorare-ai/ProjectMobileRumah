package com.example.hanif_3tia.Home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.hanif_3tia.DetailActivity
import com.example.hanif_3tia.Note.NoteActivity
import com.example.hanif_3tia.Quiz.QuizSessionActivity
import com.example.hanif_3tia.R
import com.example.hanif_3tia.data.api.RetrofitClient
import com.example.hanif_3tia.data.api.SessionManager
import com.example.hanif_3tia.data.model.LearningModuleDto
import com.example.hanif_3tia.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var allModules: List<LearningModuleDto> = emptyList()
    private var selectedChapter: Int = 1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardNotesBanner.setOnClickListener {
            startActivity(Intent(requireContext(), NoteActivity::class.java))
        }

        binding.chipBab.setOnClickListener {
            showChapterPickerDialog()
        }

        renderProgressFromCache()
    }

    override fun onResume() {
        super.onResume()
        renderProgressFromCache()
        syncFromSupabase()
    }

    private fun renderProgressFromCache() {
        val ctx = context ?: return
        val englishLevel = SessionManager.getEnglishLevel(ctx)
        val userXp = SessionManager.getUserXp(ctx)
        val completedLevel = SessionManager.getCompletedLevel(ctx)

        binding.chipBab.text = "BAB $selectedChapter • $englishLevel"
        binding.tvXp.text = "%,d XP".format(userXp)

        val chapterModules = allModules
            .filter { it.chapterNumber == selectedChapter }
            .sortedBy { it.nodeIndex }

        val nodeViews = listOf(
            Quad(binding.node1, binding.ivNode1, binding.tvNode1Title, binding.badgeStart1),
            Quad(binding.node2, binding.ivNode2, binding.tvNode2Title, binding.badgeStart2),
            Quad(binding.node3, binding.ivNode3, binding.tvNode3Title, binding.badgeStart3),
            Quad(binding.node4, binding.ivNode4, binding.tvNode4Title, binding.badgeStart4),
            Quad(binding.node5, binding.ivNode5, binding.tvNode5Title, binding.badgeStart5)
        )

        val defaults = listOf(
            Pair("Tata Bahasa", "Grammar 1"),
            Pair("Kosakata", "Kosakata 1"),
            Pair("Perkenalan", "Perkenalan"),
            Pair("Sapaan", "Percakapan"),
            Pair("Angka & Waktu", "Review Akhir")
        )

        for (i in nodeViews.indices) {
            val (box, icon, title, badge) = nodeViews[i]
            val module = chapterModules.getOrNull(i)
            if (module != null) {
                box.visibility = View.VISIBLE
                title.visibility = View.VISIBLE
                title.text = module.moduleName
                setupNode(module.nodeIndex, box, icon, title, badge, module.moduleName, module.quizTopic, completedLevel)
            } else if (chapterModules.isEmpty() && selectedChapter == 1) {
                val (mName, qTopic) = defaults[i]
                box.visibility = View.VISIBLE
                title.visibility = View.VISIBLE
                title.text = mName
                setupNode(i, box, icon, title, badge, mName, qTopic, completedLevel)
            } else {
                box.visibility = View.INVISIBLE
                title.visibility = View.INVISIBLE
                badge.visibility = View.GONE
            }
        }
    }

    private fun showChapterPickerDialog() {
        val chapters = allModules.map { it.chapterNumber }.distinct().sorted()
        val available = if (chapters.isEmpty()) listOf(1) else chapters
        val labels = available.map { "BAB $it" }.toTypedArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Pilih Bab Belajar")
            .setItems(labels) { _, which ->
                selectedChapter = available[which]
                renderProgressFromCache()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun syncFromSupabase() {
        val ctx = context ?: return
        val userId = SessionManager.getUserId(ctx)
        val bearer = SessionManager.getBearerToken(ctx)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                allModules = RetrofitClient.apiService.getLearningModules(
                    apiKey = RetrofitClient.API_KEY
                )
            } catch (_: Exception) {
            }

            if (!userId.isNullOrBlank() && !bearer.isNullOrBlank()) {
                try {
                    val profiles = RetrofitClient.apiService.getProfile(
                        apiKey = RetrofitClient.API_KEY,
                        bearer = bearer,
                        idFilter = "eq.$userId"
                    )
                    val profile = profiles.firstOrNull()
                    if (profile != null) {
                        SessionManager.saveProfileCache(
                            context = ctx,
                            username = profile.username,
                            englishLevel = profile.englishLevel,
                            userXp = profile.userXp,
                            completedLevel = profile.completedLevel
                        )
                    }
                } catch (_: Exception) {
                }
            }

            if (_binding != null) {
                renderProgressFromCache()
            }
        }
    }

    private fun setupNode(
        nodeIndex: Int,
        nodeBox: FrameLayout,
        iconView: ImageView,
        titleView: TextView,
        startBadge: TextView,
        moduleName: String,
        quizTopic: String,
        completedLevel: Int
    ) {
        if (nodeIndex < completedLevel) {
            nodeBox.setBackgroundResource(R.drawable.bg_node_completed)
            iconView.setImageResource(R.drawable.ic_check)
            iconView.imageTintList = null
            titleView.setTextColor(ContextCompat.getColor(requireContext(), R.color.Black_Solid))
            startBadge.visibility = View.GONE

            nodeBox.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("$moduleName (Selesai)")
                    .setMessage("Kamu sudah menyelesaikan materi $moduleName! Ingin membuka review materi atau mengulang kuis?")
                    .setPositiveButton("Review Materi") { _, _ ->
                        val intent = Intent(requireContext(), DetailActivity::class.java)
                        intent.putExtra("MODULE_NAME", moduleName)
                        intent.putExtra("NODE_INDEX", nodeIndex)
                        startActivity(intent)
                    }
                    .setNeutralButton("Ulangi Kuis") { _, _ ->
                        val intent = Intent(requireContext(), QuizSessionActivity::class.java)
                        intent.putExtra("QUIZ_TITLE", quizTopic)
                        intent.putExtra("MODULE_NAME", moduleName)
                        intent.putExtra("NODE_INDEX", nodeIndex)
                        startActivity(intent)
                    }
                    .setNegativeButton("Tutup") { d, _ -> d.dismiss() }
                    .show()
            }
        } else if (nodeIndex == completedLevel) {
            nodeBox.setBackgroundResource(R.drawable.bg_node_active)
            iconView.setImageResource(R.drawable.ic_star)
            iconView.imageTintList = ContextCompat.getColorStateList(requireContext(), R.color.Black_Solid)
            titleView.setTextColor(ContextCompat.getColor(requireContext(), R.color.Black_Solid))
            startBadge.visibility = View.VISIBLE

            nodeBox.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Mulai: $moduleName")
                    .setMessage("Sesi belajar interaktif 3 soal Bahasa Inggris. Raih +10 XP per soal benar untuk membuka level berikutnya!")
                    .setPositiveButton("Mulai Belajar") { _, _ ->
                        val intent = Intent(requireContext(), QuizSessionActivity::class.java)
                        intent.putExtra("QUIZ_TITLE", quizTopic)
                        intent.putExtra("MODULE_NAME", moduleName)
                        intent.putExtra("NODE_INDEX", nodeIndex)
                        startActivity(intent)
                    }
                    .setNeutralButton("Lihat Materi") { _, _ ->
                        val intent = Intent(requireContext(), DetailActivity::class.java)
                        intent.putExtra("MODULE_NAME", moduleName)
                        intent.putExtra("NODE_INDEX", nodeIndex)
                        startActivity(intent)
                    }
                    .setNegativeButton("Batal") { d, _ -> d.dismiss() }
                    .show()
            }
        } else {
            nodeBox.setBackgroundResource(R.drawable.bg_node_locked)
            iconView.setImageResource(R.drawable.ic_lock)
            iconView.imageTintList = null
            titleView.setTextColor(ContextCompat.getColor(requireContext(), R.color.Gray))
            startBadge.visibility = View.GONE

            nodeBox.setOnClickListener {
                Toast.makeText(
                    requireContext(),
                    "Selesaikan materi sebelumnya untuk membuka '$moduleName'!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private data class Quad(
        val box: FrameLayout,
        val icon: ImageView,
        val title: TextView,
        val badge: TextView
    )
}
