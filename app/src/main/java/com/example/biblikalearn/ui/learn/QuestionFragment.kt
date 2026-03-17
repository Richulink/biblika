package com.example.biblikalearn.ui.learn

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.biblikalearn.databinding.ItemExamBinding
import com.example.biblikalearn.ui.data.ExamQuestion

class QuestionFragment : Fragment() {

    private var _binding: ItemExamBinding? = null
    private val binding get() = _binding!!

    private lateinit var question: ExamQuestion

    companion object {
        private const val ARG_QUESTION = "arg_question"

        fun newInstance(question: ExamQuestion): QuestionFragment {
            val fragment = QuestionFragment()
            val bundle = Bundle()
            bundle.putSerializable(ARG_QUESTION, question)
            fragment.arguments = bundle
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        question = requireArguments().getSerializable(ARG_QUESTION) as ExamQuestion
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ItemExamBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Intro
        binding.introContainer.introText.text = question.intro
        binding.questionContainer.questionLayout.visibility = View.GONE
        binding.questionContainer.conclusionText.visibility = View.GONE

        binding.introContainer.startButton.setOnClickListener {
            binding.introContainer.introLayout.visibility = View.GONE
            binding.questionContainer.questionLayout.visibility = View.VISIBLE
        }

        // Mostrar nivel y pregunta
        binding.questionContainer.levelText.text = "Nivel ${question.level}"
        binding.questionContainer.questionText.text = question.question

        // Opciones
        val options = listOf(
            binding.questionContainer.optionA,
            binding.questionContainer.optionB,
            binding.questionContainer.optionC,
            binding.questionContainer.optionD
        )

        options.forEachIndexed { index, button ->
            button.text = question.options[index]
            button.setOnClickListener {
                val selected = question.options[index]
                if (selected == question.correctAnswer) {
                    binding.questionContainer.conclusionText.text = "Correcto ✅\n${question.conclusion}"
                    (requireParentFragment() as ExamFragment).registerCorrectAnswer()
                } else {
                    binding.questionContainer.conclusionText.text = "Incorrecto ❌\n${question.conclusion}"
                }
                binding.questionContainer.conclusionText.visibility = View.VISIBLE
            }
        }

        binding.questionContainer.nextButton.setOnClickListener {
            (requireParentFragment() as ExamFragment).goToNextPage()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}