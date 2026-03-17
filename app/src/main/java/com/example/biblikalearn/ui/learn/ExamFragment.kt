package com.example.biblikalearn.ui.learn

import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.example.biblikalearn.R
import com.example.biblikalearn.databinding.FragmentExamBinding
import com.example.biblikalearn.ui.data.ExamProvider
import com.example.biblikalearn.ui.data.ExamQuestion
import com.example.biblikalearn.ui.data.ProgressPrefs
import com.example.biblikalearn.ui.learn.adapter.ExamAdapter

class ExamFragment : Fragment() {

    private var _binding: FragmentExamBinding? = null
    private val binding get() = _binding!!

    private lateinit var questions: List<ExamQuestion>
    private var temaId: Int = 0
    private var currentLevel: Int = 1

    private var correctAnswers = 0
    private var totalQuestions = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExamBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        temaId = arguments?.getInt("selectedId") ?: 0
        currentLevel = ProgressPrefs.getLevel(requireContext(), temaId)


        // Cargar preguntas del tema y nivel actual
        questions = ExamProvider.getQuestionsForTopicAndLevel(temaId, currentLevel)
        totalQuestions = questions.size
        correctAnswers = 0

        val pagerAdapter = ExamAdapter(this, questions)
        binding.viewPager.adapter = pagerAdapter
        binding.viewPager.isUserInputEnabled = false
    }

    fun registerCorrectAnswer() {
        correctAnswers++
    }

    fun goToNextPage() {
        val current = binding.viewPager.currentItem
        if (current < (binding.viewPager.adapter?.itemCount ?: 0) - 1) {
            binding.viewPager.currentItem = current + 1
        } else {
            // Al terminar todas las preguntas del nivel
            if (correctAnswers == totalQuestions) {
                Toast.makeText(requireContext(), "Nivel aprobado ✅", Toast.LENGTH_SHORT).show()
                ProgressPrefs.saveLevel(requireContext(), temaId, currentLevel + 1)
                findNavController().navigate(R.id.nav_learn)
            } else {
                Toast.makeText(
                    requireContext(),
                    "Nivel no aprobado ❌. Debes responder todas correctamente para avanzar.",
                    Toast.LENGTH_LONG
                ).show()
                // Reiniciar el mismo nivel
                findNavController().navigate(R.id.nav_learn)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
