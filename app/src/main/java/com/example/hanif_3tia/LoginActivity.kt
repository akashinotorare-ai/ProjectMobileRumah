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
import com.example.hanif_3tia.data.model.AuthLoginRequest
import com.example.hanif_3tia.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.tvToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            finish()
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan kata sandi wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnLogin.isEnabled = false
            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.authService.signInWithPassword(
                        apiKey = RetrofitClient.API_KEY,
                        request = AuthLoginRequest(email = email, password = password)
                    )

                    if (response.isSuccessful) {
                        val body = response.body()
                        val accessToken = body?.accessToken
                        val user = body?.user

                        if (!accessToken.isNullOrBlank() && user != null) {
                            val fallbackUsername = (user.userMetadata?.get("username") as? String)
                                ?.takeIf { it.isNotBlank() }
                                ?: email.substringBefore("@")

                            SessionManager.saveAuthSession(
                                context = this@LoginActivity,
                                accessToken = accessToken,
                                userId = user.id,
                                email = user.email ?: email,
                                username = fallbackUsername
                            )

                            val bearer = "Bearer $accessToken"
                            val profiles = try {
                                RetrofitClient.apiService.getProfile(
                                    apiKey = RetrofitClient.API_KEY,
                                    bearer = bearer,
                                    idFilter = "eq.${user.id}"
                                )
                            } catch (e: Exception) {
                                emptyList()
                            }

                            val profile = profiles.firstOrNull()
                            if (profile != null) {
                                SessionManager.saveProfileCache(
                                    context = this@LoginActivity,
                                    username = profile.username,
                                    englishLevel = profile.englishLevel,
                                    userXp = profile.userXp,
                                    completedLevel = profile.completedLevel
                                )
                            } else {
                                RetrofitClient.apiService.createProfile(
                                    apiKey = RetrofitClient.API_KEY,
                                    bearer = bearer,
                                    body = mapOf(
                                        "id" to user.id,
                                        "username" to fallbackUsername,
                                        "english_level" to "Beginner",
                                        "user_xp" to 0,
                                        "completed_level" to 0
                                    )
                                )
                                SessionManager.saveProfileCache(
                                    context = this@LoginActivity,
                                    username = fallbackUsername,
                                    englishLevel = "Beginner",
                                    userXp = 0,
                                    completedLevel = 0
                                )
                            }

                            val intent = Intent(this@LoginActivity, BaseActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                            finish()
                        } else {
                            binding.btnLogin.isEnabled = true
                            showLoginFailedDialog("Respons autentikasi tidak lengkap.")
                        }
                    } else {
                        binding.btnLogin.isEnabled = true
                        showLoginFailedDialog("Email atau kata sandi salah (kode: ${response.code()}). Pastikan akun sudah terdaftar di Supabase.")
                    }
                } catch (e: Exception) {
                    binding.btnLogin.isEnabled = true
                    Toast.makeText(
                        this@LoginActivity,
                        "Koneksi ke Supabase gagal. Pastikan perangkat terhubung internet.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun showLoginFailedDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Login Gagal")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}
