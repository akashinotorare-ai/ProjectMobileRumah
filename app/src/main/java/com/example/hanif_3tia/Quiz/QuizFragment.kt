package com.example.hanif_3tia.Quiz

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.hanif_3tia.R
import com.example.hanif_3tia.databinding.FragmentQuizBinding

class QuizFragment : Fragment() {
    private var _binding: FragmentQuizBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardDailyQuiz.setOnClickListener {
            openQuizSession("Kuis Harian")
        }

        binding.chipGroupCategory.setOnCheckedStateChangeListener { _, checkedIds ->
            val selectedChipId = checkedIds.firstOrNull() ?: R.id.chipAll
            filterQuizButtons(selectedChipId)
        }

        binding.btnQuiz1.setOnClickListener { openQuizSession("Grammar 1") }
        binding.btnQuiz2.setOnClickListener { openQuizSession("Kosakata 1") }
        binding.btnQuiz3.setOnClickListener { openQuizSession("Writing") }
        binding.btnQuiz6.setOnClickListener { openQuizSession("Review Akhir") }
    }

    private fun filterQuizButtons(selectedChipId: Int) {
        when (selectedChipId) {
            R.id.chipGrammar -> {
                binding.btnQuiz1.visibility = View.VISIBLE
                binding.btnQuiz2.visibility = View.GONE
                binding.btnQuiz3.visibility = View.VISIBLE
                binding.btnQuiz6.visibility = View.GONE
            }
            R.id.chipVocab -> {
                binding.btnQuiz1.visibility = View.GONE
                binding.btnQuiz2.visibility = View.VISIBLE
                binding.btnQuiz3.visibility = View.GONE
                binding.btnQuiz6.visibility = View.VISIBLE
            }
            else -> {
                binding.btnQuiz1.visibility = View.VISIBLE
                binding.btnQuiz2.visibility = View.VISIBLE
                binding.btnQuiz3.visibility = View.VISIBLE
                binding.btnQuiz6.visibility = View.VISIBLE
            }
        }
    }

    private fun openQuizSession(quizTitle: String) {
        val intent = Intent(requireContext(), QuizSessionActivity::class.java)
        intent.putExtra("QUIZ_TITLE", quizTitle)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
