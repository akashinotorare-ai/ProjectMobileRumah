package com.example.hanif_3tia.More

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.hanif_3tia.Note.NoteActivity
import com.example.hanif_3tia.TutorialScreenActivity
import com.example.hanif_3tia.WebViewActivity
import com.example.hanif_3tia.data.AppDatabase
import com.example.hanif_3tia.data.api.RetrofitClient
import com.example.hanif_3tia.data.api.SessionManager
import com.example.hanif_3tia.databinding.FragmentMoreBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MoreFragment : Fragment() {
    private var _binding: FragmentMoreBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getInstance(requireContext())
        loadProfileAndStats()

        binding.tvActiveLang.setOnClickListener {
            showChangeLevelDialog()
        }

        binding.btnOpenNotes.setOnClickListener {
            startActivity(Intent(requireContext(), NoteActivity::class.java))
        }

        binding.btnOpenWebView.setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin keluar dari akun Bangbo?")
                .setPositiveButton("Ya") { dialog, _ ->
                    viewLifecycleOwner.lifecycleScope.launch {
                        withContext(Dispatchers.IO) {
                            db.vocabularyDao().resetAllMemorized()
                        }
                        SessionManager.clearSession(requireContext())
                        dialog.dismiss()

                        val intent = Intent(requireContext(), TutorialScreenActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        requireActivity().finish()
                    }
                }
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfileAndStats()
    }

    private fun loadProfileAndStats() {
        val ctx = context ?: return
        val username = SessionManager.getUsername(ctx)
        val email = SessionManager.getEmail(ctx).ifBlank { "$username@gmail.com" }
        val englishLevel = SessionManager.getEnglishLevel(ctx)
        val totalXp = SessionManager.getUserXp(ctx)

        binding.tvWelcomeUser.text = "Halo, $username!"
        binding.tvUserEmail.text = email
        binding.tvActiveLang.text = "Fokus: English ($englishLevel) ✏️"
        binding.tvTotalXp.text = "%,d".format(totalXp)

        viewLifecycleOwner.lifecycleScope.launch {
            val userId = SessionManager.getUserId(ctx)
            val bearer = SessionManager.getBearerToken(ctx)

            if (!userId.isNullOrBlank() && !bearer.isNullOrBlank()) {
                try {
                    val profiles = RetrofitClient.apiService.getProfile(
                        apiKey = RetrofitClient.API_KEY,
                        bearer = bearer,
                        idFilter = "eq.$userId"
                    )
                    val profile = profiles.firstOrNull()
                    if (profile != null && _binding != null) {
                        SessionManager.saveProfileCache(
                            context = ctx,
                            username = profile.username,
                            englishLevel = profile.englishLevel,
                            userXp = profile.userXp,
                            completedLevel = profile.completedLevel
                        )
                        binding.tvWelcomeUser.text = "Halo, ${profile.username}!"
                        binding.tvActiveLang.text = "Fokus: English (${profile.englishLevel}) ✏️"
                        binding.tvTotalXp.text = "%,d".format(profile.userXp)
                    }

                    val masteredCount = RetrofitClient.apiService.getUserVocabProgress(
                        apiKey = RetrofitClient.API_KEY,
                        bearer = bearer,
                        userIdFilter = "eq.$userId"
                    ).count { it.isMemorized }

                    if (_binding != null) {
                        binding.tvWordsMastered.text = "$masteredCount"
                    }
                    return@launch
                } catch (_: Exception) {
                }
            }

            val localMastered = withContext(Dispatchers.IO) {
                db.vocabularyDao().countMemorized()
            }
            if (_binding != null) {
                binding.tvWordsMastered.text = "$localMastered"
            }
        }
    }

    private fun showChangeLevelDialog() {
        val levels = arrayOf("Beginner", "Intermediate", "TOEFL & Career")
        val ctx = requireContext()

        AlertDialog.Builder(ctx)
            .setTitle("Pilih Level Bahasa Inggris")
            .setItems(levels) { _, which ->
                val chosenLevel = levels[which]
                SessionManager.getPrefs(ctx).edit().putString("english_level", chosenLevel).apply()
                binding.tvActiveLang.text = "Fokus: English ($chosenLevel) ✏️"

                viewLifecycleOwner.lifecycleScope.launch {
                    val userId = SessionManager.getUserId(ctx)
                    val bearer = SessionManager.getBearerToken(ctx)
                    if (!userId.isNullOrBlank() && !bearer.isNullOrBlank()) {
                        try {
                            RetrofitClient.apiService.updateProfile(
                                apiKey = RetrofitClient.API_KEY,
                                bearer = bearer,
                                idFilter = "eq.$userId",
                                body = mapOf("english_level" to chosenLevel)
                            )
                        } catch (_: Exception) {
                        }
                    }
                    Toast.makeText(ctx, "Level diubah ke $chosenLevel", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
