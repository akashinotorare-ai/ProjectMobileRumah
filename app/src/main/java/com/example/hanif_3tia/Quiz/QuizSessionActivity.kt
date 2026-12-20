package com.example.hanif_3tia.Quiz

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.hanif_3tia.R
import com.example.hanif_3tia.data.api.RetrofitClient
import com.example.hanif_3tia.data.api.SessionManager
import com.example.hanif_3tia.databinding.ActivityQuizSessionBinding
import kotlinx.coroutines.launch

data class QuizQuestion(
    val prompt: String,
    val word: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

class QuizSessionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityQuizSessionBinding

    private var currentQuestionIndex = 0
    private var selectedOptionIndex = -1
    private var earnedXp = 0
    private var correctCount = 0
    private var hearts = 3
    private var quizTopic = "Kuis Harian"
    private var nodeIndex = -1
    private var questions: List<QuizQuestion> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityQuizSessionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        quizTopic = intent.getStringExtra("QUIZ_TITLE")
            ?: intent.getStringExtra("MODULE_NAME")
            ?: "Kuis Harian"
        nodeIndex = intent.getIntExtra("NODE_INDEX", -1)

        binding.btnClose.setOnClickListener {
            showExitConfirmDialog()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showExitConfirmDialog()
            }
        })

        setupOptionButtons()

        binding.btnCheckAnswer.setOnClickListener {
            if (questions.isEmpty()) return@setOnClickListener
            if (selectedOptionIndex == -1) {
                Toast.makeText(this, "Silakan pilih salah satu jawaban!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            checkAnswer()
        }

        binding.btnNextQuestion.setOnClickListener {
            binding.layoutFeedback.visibility = View.GONE
            binding.btnCheckAnswer.visibility = View.VISIBLE

            if (hearts <= 0) {
                showGameOverDialog()
                return@setOnClickListener
            }

            currentQuestionIndex++
            if (currentQuestionIndex < questions.size) {
                loadQuestion(currentQuestionIndex)
            } else {
                finishQuizSession()
            }
        }

        questions = getFallbackQuestions(quizTopic)
        loadQuestion(0)
        loadQuestionsFromSupabase()
    }

    private fun loadQuestionsFromSupabase() {
        lifecycleScope.launch {
            try {
                val remote = RetrofitClient.apiService.getQuizQuestions(
                    apiKey = RetrofitClient.API_KEY,
                    topicFilter = "eq.$quizTopic"
                )
                if (remote.isNotEmpty() && currentQuestionIndex == 0 && selectedOptionIndex == -1) {
                    questions = remote.map {
                        QuizQuestion(
                            prompt = it.prompt,
                            word = it.word,
                            options = it.options,
                            correctIndex = it.correctIndex,
                            explanation = it.explanation
                        )
                    }
                    loadQuestion(0)
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun getFallbackQuestions(topic: String): List<QuizQuestion> {
        return when (topic) {
            "Grammar 1" -> listOf(
                QuizQuestion(
                    prompt = "Lengkapi kalimat Simple Present berikut:",
                    word = "She ___ to campus every morning.",
                    options = listOf("A. go", "B. goes", "C. going", "D. gone"),
                    correctIndex = 1,
                    explanation = "Subjek tunggal (He/She/It) pada Simple Present Tense memakai akhiran -s/-es (goes)."
                ),
                QuizQuestion(
                    prompt = "Pilih 'to be' yang tepat:",
                    word = "My friends and I ___ ready for the exam.",
                    options = listOf("A. am", "B. is", "C. are", "D. was"),
                    correctIndex = 2,
                    explanation = "'My friends and I' setara dengan subjek jamak 'We', sehingga menggunakan 'are'."
                ),
                QuizQuestion(
                    prompt = "Pilih bentuk Past Tense yang benar:",
                    word = "Yesterday, I ___ a new English book.",
                    options = listOf("A. buy", "B. buys", "C. buying", "D. bought"),
                    correctIndex = 3,
                    explanation = "'Yesterday' menandakan waktu lampau, dan bentuk Verb 2 dari 'buy' adalah 'bought'."
                )
            )
            "Kosakata 1" -> listOf(
                QuizQuestion(
                    prompt = "Apa arti kosakata Bahasa Inggris ini?",
                    word = "Accomplish",
                    options = listOf("A. Menyerah", "B. Menyelesaikan / Mencapai", "C. Menunda", "D. Melupakan"),
                    correctIndex = 1,
                    explanation = "'Accomplish' berarti berhasil menyelesaikan atau mencapai suatu target."
                ),
                QuizQuestion(
                    prompt = "Pilih terjemahan yang paling tepat:",
                    word = "Reliable",
                    options = listOf("A. Dapat diandalkan", "B. Terlambat", "C. Terburu-buru", "D. Ragu-ragu"),
                    correctIndex = 0,
                    explanation = "'Reliable' adalah kata sifat yang berarti dapat dipercaya atau diandalkan."
                ),
                QuizQuestion(
                    prompt = "Apa arti kata benda berikut?",
                    word = "Opportunity",
                    options = listOf("A. Tantangan", "B. Jadwal", "C. Kesempatan / Peluang", "D. Perjalanan"),
                    correctIndex = 2,
                    explanation = "'Opportunity' berarti kesempatan atau peluang yang baik."
                )
            )
            "Writing" -> listOf(
                QuizQuestion(
                    prompt = "Pilih artikel (a / an) yang tepat:",
                    word = "It takes ___ hour to get to the airport.",
                    options = listOf("A. a", "B. an", "C. many", "D. few"),
                    correctIndex = 1,
                    explanation = "Huruf 'h' pada 'hour' tidak dibaca (bunyi vokal /ˈaʊər/), sehingga memakai 'an'."
                ),
                QuizQuestion(
                    prompt = "Pilih bentuk jamak (plural) yang benar:",
                    word = "Child (Tunggal) → ___ (Jamak)",
                    options = listOf("A. Childs", "B. Childes", "C. Children", "D. Childrens"),
                    correctIndex = 2,
                    explanation = "'Child' merupakan irregular noun dengan bentuk jamak 'children'."
                ),
                QuizQuestion(
                    prompt = "Susunan kalimat Bahasa Inggris yang benar:",
                    word = "Urutkan: English / every day / practices / she",
                    options = listOf(
                        "A. She practices English every day.",
                        "B. Practices she English every day.",
                        "C. Every day English she practices.",
                        "D. She English practices every day."
                    ),
                    correctIndex = 0,
                    explanation = "Struktur standar kalimat Bahasa Inggris adalah Subject + Verb + Object + Time."
                )
            )
            "Reading" -> listOf(
                QuizQuestion(
                    prompt = "Pahami kalimat singkat ini:",
                    word = "\"The library closes at 5 PM on Friday.\"\nJam berapa perpustakaan tutup pada hari Jumat?",
                    options = listOf("A. Pukul 05.00 pagi", "B. Pukul 05.00 sore", "C. Pukul 07.00 malam", "D. Buka 24 jam"),
                    correctIndex = 1,
                    explanation = "'5 PM' menandakan pukul 5 sore (Post Meridiem)."
                ),
                QuizQuestion(
                    prompt = "Apa arti kalimat Bahasa Inggris berikut?",
                    word = "\"I would like chocolate cake for dessert.\"",
                    options = listOf(
                        "A. Saya suka berjalan di gurun pasir",
                        "B. Saya ingin kue cokelat untuk makanan penutup",
                        "C. Saya sedang memasak makan siang",
                        "D. Saya membeli kopi di kafe"
                    ),
                    correctIndex = 1,
                    explanation = "'Dessert' berarti makanan penutup. Kalimatnya berarti: Saya ingin kue cokelat untuk makanan penutup."
                ),
                QuizQuestion(
                    prompt = "Pahami informasi jadwal ini:",
                    word = "\"Our Mobile Programming class starts at 8 AM sharp.\"\nApa makna kata 'sharp' di kalimat tersebut?",
                    options = listOf("A. Tajam", "B. Terlambat", "C. Tepat waktu", "D. Dibatalkan"),
                    correctIndex = 2,
                    explanation = "Ketika digunakan bersama jam ('8 AM sharp'), 'sharp' berarti tepat pukul 8 tanpa terlambat."
                )
            )
            "Percakapan", "Perkenalan" -> listOf(
                QuizQuestion(
                    prompt = "Pilih respon paling ramah saat berkenalan:",
                    word = "\"Hi, I'm Alex. Nice to meet you!\"",
                    options = listOf(
                        "A. Good night!",
                        "B. Nice to meet you too!",
                        "C. See you yesterday!",
                        "D. You are welcome!"
                    ),
                    correctIndex = 1,
                    explanation = "Balasan yang paling natural untuk 'Nice to meet you' adalah 'Nice to meet you too!'."
                ),
                QuizQuestion(
                    prompt = "Bagaimana meminta seseorang mengulang ucapannya dengan sopan?",
                    word = "Situasi: Kamu kurang jelas memahami ucapan lawan bicara",
                    options = listOf(
                        "A. Could you repeat that, please?",
                        "B. Don't speak again.",
                        "C. I don't care.",
                        "D. Speak louder now!"
                    ),
                    correctIndex = 0,
                    explanation = "'Could you repeat that, please?' adalah ungkapan sopan untuk meminta pengulangan."
                ),
                QuizQuestion(
                    prompt = "Apa arti ungkapan percakapan ini?",
                    word = "\"How have you been?\"",
                    options = listOf(
                        "A. Kamu tinggal di mana?",
                        "B. Jam berapa sekarang?",
                        "C. Bagaimana kabarmu belakangan ini?",
                        "D. Siapa namamu?"
                    ),
                    correctIndex = 2,
                    explanation = "'How have you been?' dipakai untuk menanyakan kabar teman yang sudah lama tidak bertemu."
                )
            )
            else -> listOf(
                QuizQuestion(
                    prompt = "Pilih terjemahan yang tepat:",
                    word = "Good Morning",
                    options = listOf("A. Selamat Siang", "B. Selamat Pagi", "C. Terima Kasih", "D. Selamat Tinggal"),
                    correctIndex = 1,
                    explanation = "'Good Morning' digunakan sebagai sapaan pagi hari dalam Bahasa Inggris."
                ),
                QuizQuestion(
                    prompt = "Lengkapi kalimat berikut:",
                    word = "I ___ learning English with Bangbo.",
                    options = listOf("A. enjoy", "B. enjoys", "C. enjoying", "D. enjoyed to"),
                    correctIndex = 0,
                    explanation = "Subjek 'I' menggunakan bentuk dasar kata kerja 'enjoy' diikuti gerund (V-ing)."
                ),
                QuizQuestion(
                    prompt = "Apa arti kata sifat ini?",
                    word = "Confident",
                    options = listOf("A. Pemalu", "B. Lelah", "C. Percaya diri", "D. Bingung"),
                    correctIndex = 2,
                    explanation = "'Confident' berarti percaya diri — modal utama saat berbicara Bahasa Inggris."
                )
            )
        }
    }

    private fun setupOptionButtons() {
        val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                selectOption(index)
            }
        }
    }

    private fun selectOption(index: Int) {
        selectedOptionIndex = index
        val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)

        buttons.forEachIndexed { i, btn ->
            if (i == index) {
                btn.strokeColor = ContextCompat.getColorStateList(this, R.color.Yellow)
                btn.strokeWidth = 4
                btn.setBackgroundColor(Color.parseColor("#FFFDE7"))
            } else {
                btn.strokeColor = ContextCompat.getColorStateList(this, R.color.Gray_Light)
                btn.strokeWidth = 2
                btn.setBackgroundColor(Color.TRANSPARENT)
            }
        }
    }

    private fun loadQuestion(index: Int) {
        selectedOptionIndex = -1
        val q = questions[index]

        binding.tvQuestionCounter.text = "$quizTopic • Soal ${index + 1}/${questions.size}"
        binding.tvPromptTitle.text = q.prompt
        binding.tvQuestionWord.text = q.word
        binding.progressBarQuiz.progress = ((index + 1) * 100) / questions.size
        binding.tvQuizHeart.text = "❤️ $hearts"

        val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        buttons.forEachIndexed { i, btn ->
            btn.text = q.options[i]
            btn.strokeColor = ContextCompat.getColorStateList(this, R.color.Gray_Light)
            btn.strokeWidth = 2
            btn.setBackgroundColor(Color.TRANSPARENT)
            btn.isEnabled = true
        }
    }

    private fun checkAnswer() {
        val q = questions[currentQuestionIndex]
        val isCorrect = selectedOptionIndex == q.correctIndex

        val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        buttons.forEach { it.isEnabled = false }

        binding.btnCheckAnswer.visibility = View.GONE
        binding.layoutFeedback.visibility = View.VISIBLE

        if (isCorrect) {
            earnedXp += 10
            correctCount++
            binding.layoutFeedback.setBackgroundColor(Color.parseColor("#D1FADF"))
            binding.tvFeedbackStatus.text = "Jawaban Benar! +10 XP 🎉"
            binding.tvFeedbackStatus.setTextColor(Color.parseColor("#05603A"))
            binding.tvFeedbackExplanation.text = q.explanation
            binding.tvFeedbackExplanation.setTextColor(Color.parseColor("#05603A"))
            binding.btnNextQuestion.backgroundTintList = ContextCompat.getColorStateList(this, R.color.Green_Success)
            binding.btnNextQuestion.text = if (currentQuestionIndex == questions.size - 1) "LIHAT HASIL" else "LANJUTKAN"
        } else {
            hearts--
            binding.tvQuizHeart.text = "❤️ $hearts"
            binding.layoutFeedback.setBackgroundColor(Color.parseColor("#FEE2E2"))
            binding.tvFeedbackStatus.text = "Ups, Kurang Tepat! 😅"
            binding.tvFeedbackStatus.setTextColor(Color.parseColor("#B42318"))
            binding.tvFeedbackExplanation.text = "Jawaban benar adalah: ${q.options[q.correctIndex]}\n${q.explanation}"
            binding.tvFeedbackExplanation.setTextColor(Color.parseColor("#B42318"))
            binding.btnNextQuestion.backgroundTintList = ContextCompat.getColorStateList(this, R.color.Red_Error)

            binding.btnNextQuestion.text = when {
                hearts <= 0 -> "NYAWA HABIS"
                currentQuestionIndex == questions.size - 1 -> "LIHAT HASIL"
                else -> "LANJUTKAN"
            }
        }
    }

    private fun showExitConfirmDialog() {
        AlertDialog.Builder(this)
            .setTitle("Keluar dari Kuis?")
            .setMessage("Progres kuis $quizTopic belum disimpan. Apakah kamu yakin ingin keluar sekarang?")
            .setPositiveButton("Ya, Keluar") { _, _ ->
                finish()
            }
            .setNegativeButton("Lanjut Belajar") { d, _ ->
                d.dismiss()
            }
            .show()
    }

    private fun showGameOverDialog() {
        AlertDialog.Builder(this)
            .setTitle("Nyawa Habis! 💔")
            .setMessage("Jangan menyerah! Kamu kehabisan nyawa pada kuis $quizTopic. Ingin mencoba lagi dari awal?")
            .setPositiveButton("Coba Lagi") { d, _ ->
                d.dismiss()
                currentQuestionIndex = 0
                earnedXp = 0
                correctCount = 0
                hearts = 3
                loadQuestion(0)
            }
            .setNegativeButton("Keluar") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun finishQuizSession() {
        val pref = SessionManager.getPrefs(this)
        val newXp = pref.getInt("user_xp", 0) + earnedXp
        val newDailyXp = pref.getInt("daily_xp", 0) + earnedXp
        val currentCompleted = pref.getInt("completed_level", 0)
        val newCompleted = if (nodeIndex >= 0 && nodeIndex == currentCompleted) currentCompleted + 1 else currentCompleted

        pref.edit()
            .putInt("user_xp", newXp)
            .putInt("daily_xp", newDailyXp)
            .putInt("completed_level", newCompleted)
            .apply()

        lifecycleScope.launch {
            val userId = SessionManager.getUserId(this@QuizSessionActivity)
            val bearer = SessionManager.getBearerToken(this@QuizSessionActivity)
            if (!userId.isNullOrBlank() && !bearer.isNullOrBlank()) {
                try {
                    RetrofitClient.apiService.updateProfile(
                        apiKey = RetrofitClient.API_KEY,
                        bearer = bearer,
                        idFilter = "eq.$userId",
                        body = mapOf(
                            "user_xp" to newXp,
                            "completed_level" to newCompleted
                        )
                    )
                } catch (_: Exception) {
                }
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Sesi $quizTopic Selesai! 🎉")
            .setMessage("Kerja bagus! Kamu menjawab benar $correctCount/${questions.size} soal dan mendapatkan +$earnedXp XP!")
            .setPositiveButton("Kembali") { d, _ ->
                d.dismiss()
                finish()
            }
            .setCancelable(false)
            .show()
    }
}
