package com.example.biblikalearn.ui.learn.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.biblikalearn.ui.data.ExamQuestion
import com.example.biblikalearn.ui.learn.QuestionFragment

class ExamAdapter(
    fragment: Fragment,
    private val questions: List<ExamQuestion>
) : FragmentStateAdapter(fragment) {


    override fun getItemCount(): Int = questions.size

    override fun createFragment(position: Int): Fragment {
        return QuestionFragment.newInstance(questions[position])
    }
}
