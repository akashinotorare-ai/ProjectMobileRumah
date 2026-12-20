package com.example.hanif_3tia

import android.os.Bundle
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.hanif_3tia.data.api.RetrofitClient
import com.example.hanif_3tia.databinding.ActivityDetailBinding
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val moduleName = intent.getStringExtra("MODULE_NAME") ?: "English Grammar Dasar"
        val nodeIndex = intent.getIntExtra("NODE_INDEX", -1)
        binding.tvDetailTitle.text = moduleName

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Materi: $moduleName"
            subtitle = "Bangbo English Learning"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        loadModuleFromSupabase(nodeIndex, moduleName)
    }

    private fun loadModuleFromSupabase(nodeIndex: Int, moduleName: String) {
        lifecycleScope.launch {
            try {
                val modules = RetrofitClient.apiService.getLearningModules(
                    apiKey = RetrofitClient.API_KEY
                )
                val target = if (nodeIndex >= 0) {
                    modules.firstOrNull { it.nodeIndex == nodeIndex }
                } else {
                    modules.firstOrNull { it.moduleName.equals(moduleName, ignoreCase = true) }
                }
                if (target != null) {
                    binding.tvDetailTitle.text = target.moduleName
                    supportActionBar?.title = "Materi: ${target.moduleName}"
                    binding.tvDetailText.text = target.summary
                    binding.tvSyllabusContent.text = target.syllabus
                }
            } catch (_: Exception) {
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
