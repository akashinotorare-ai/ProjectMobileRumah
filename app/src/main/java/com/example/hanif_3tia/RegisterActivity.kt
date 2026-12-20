package com.example.hanif_3tia

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.hanif_3tia.data.api.RetrofitClient
import com.example.hanif_3tia.data.api.SessionManager
import com.example.hanif_3tia.data.model.AuthSignUpRequest
import com.example.hanif_3tia.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.tvToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        binding.btnRegister.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (username.isEmpty()) {
                binding.tilUsername.error = "Nama panggilan wajib diisi!"
                return@setOnClickListener
            }
            binding.tilUsername.error = null

            if (email.isEmpty()) {
                binding.tilEmail.error = "Email wajib diisi!"
                return@setOnClickListener
            }
            binding.tilEmail.error = null

            if (password.length < 6) {
                binding.tilPassword.error = "Kata sandi minimal 6 karakter!"
                return@setOnClickListener
            }
            binding.tilPassword.error = null

            binding.btnRegister.isEnabled = false
            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.authService.signUp(
                        apiKey = RetrofitClient.API_KEY,
                        request = AuthSignUpRequest(
                            email = email,
                            password = password,
                            data = mapOf("username" to username)
                        )
                    )

                    if (response.isSuccessful) {
                        val body = response.body()
                        val accessToken = body?.accessToken
                        val userId = body?.user?.id ?: body?.id

                        if (!accessToken.isNullOrBlank() && !userId.isNullOrBlank()) {
                            SessionManager.saveAuthSession(
                                context = this@RegisterActivity,
                                accessToken = accessToken,
                                userId = userId,
                                email = email,
                                username = username
                            )
                            SessionManager.saveProfileCache(
                                context = this@RegisterActivity,
                                username = username,
                                englishLevel = "Beginner",
                                userXp = 0,
                                completedLevel = 0
                            )

                            val profileBody = mapOf<String, Any>(
                                "id" to userId,
                                "username" to username,
                                "english_level" to "Beginner",
                                "user_xp" to 0,
                                "completed_level" to 0
                            )
                            RetrofitClient.apiService.createProfile(
                                apiKey = RetrofitClient.API_KEY,
                                bearer = "Bearer $accessToken",
                                body = profileBody
                            )

                            startActivity(Intent(this@RegisterActivity, ChooseLanguageActivity::class.java))
                            finish()
                        } else {
                            AlertDialog.Builder(this@RegisterActivity)
                                .setTitle("Registrasi Berhasil")
                                .setMessage("Akun berhasil dibuat. Silakan cek email untuk konfirmasi lalu login kembali.")
                                .setPositiveButton("Ke Login") { dialog, _ ->
                                    dialog.dismiss()
                                    startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                                    finish()
                                }
                                .setCancelable(false)
                                .show()
                        }
                    } else {
                        binding.btnRegister.isEnabled = true
                        AlertDialog.Builder(this@RegisterActivity)
                            .setTitle("Registrasi Gagal")
                            .setMessage("Email mungkin sudah terdaftar atau format tidak valid (kode: ${response.code()}).")
                            .setPositiveButton("OK") { d, _ -> d.dismiss() }
                            .show()
                    }
                } catch (e: Exception) {
                    binding.btnRegister.isEnabled = true
                    Toast.makeText(
                        this@RegisterActivity,
                        "Koneksi ke Supabase gagal. Pastikan perangkat terhubung internet.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
