package com.example.hanif_3tia

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.hanif_3tia.data.api.RetrofitClient
import com.example.hanif_3tia.data.api.SessionManager
import com.example.hanif_3tia.databinding.ActivityChooseLanguageBinding
import kotlinx.coroutines.launch

class ChooseLanguageActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChooseLanguageBinding
    private var selectedLevel = "Beginner"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityChooseLanguageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        updateSelection("Beginner")

        binding.cardBeginner.setOnClickListener {
            updateSelection("Beginner")
        }

        binding.cardIntermediate.setOnClickListener {
            updateSelection("Intermediate")
        }

        binding.cardAdvanced.setOnClickListener {
            updateSelection("TOEFL & Career")
        }

        binding.btnLanjutkan.setOnClickListener {
            binding.btnLanjutkan.isEnabled = false
            SessionManager.getPrefs(this).edit()
                .putString("selected_language", "English")
                .putString("english_level", selectedLevel)
                .putBoolean("isLogin", true)
                .apply()

            lifecycleScope.launch {
                val userId = SessionManager.getUserId(this@ChooseLanguageActivity)
                val bearer = SessionManager.getBearerToken(this@ChooseLanguageActivity)
                if (!userId.isNullOrBlank() && !bearer.isNullOrBlank()) {
                    try {
                        RetrofitClient.apiService.updateProfile(
                            apiKey = RetrofitClient.API_KEY,
                            bearer = bearer,
                            idFilter = "eq.$userId",
                            body = mapOf("english_level" to selectedLevel)
                        )
                    } catch (_: Exception) {
                    }
                }

                val intent = Intent(this@ChooseLanguageActivity, BaseActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }

    private fun updateSelection(level: String) {
        selectedLevel = level

        val isBeginner = level == "Beginner"
        val isIntermediate = level == "Intermediate"
        val isAdvanced = level == "TOEFL & Career"

        binding.cardBeginner.isSelected = isBeginner
        binding.cardIntermediate.isSelected = isIntermediate
        binding.cardAdvanced.isSelected = isAdvanced

        updateBadge(binding.badgeBeginner, isBeginner)
        updateBadge(binding.badgeIntermediate, isIntermediate)
        updateBadge(binding.badgeAdvanced, isAdvanced)
    }

    private fun updateBadge(badge: TextView, selected: Boolean) {
        if (selected) {
            badge.setBackgroundResource(R.drawable.bg_btn_yellow)
            badge.setTextColor(ContextCompat.getColor(this, R.color.Black_Solid))
            badge.text = "DIPILIH"
        } else {
            badge.setBackgroundResource(R.drawable.bg_btn_surface)
            badge.setTextColor(ContextCompat.getColor(this, R.color.Gray))
            badge.text = "PILIH"
        }
    }
}
