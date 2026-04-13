package com.example.biblikalearn.ui.study

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R

class StudyHeaderFragment : Fragment() {

    private lateinit var adapter: IndexesAdapter
    private var studyTitle: String? = null
    private var studyDescription: String? = null
    private var indexes: List<String> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        studyTitle = requireArguments().getString("title")
        studyDescription = requireArguments().getString("description")
        indexes = requireArguments().getStringArrayList("indexes") ?: emptyList()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_section_header, container, false)

        view.findViewById<TextView>(R.id.textStudyTitle).text = studyTitle
        view.findViewById<TextView>(R.id.textStudyDescription).text = studyDescription

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerIndexes)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        adapter = IndexesAdapter()
        recycler.adapter = adapter
        adapter.submitList(indexes)

        return view
    }

    companion object {
        fun newInstance(title: String?, description: String?, indexes: List<String>): StudyHeaderFragment {
            val fragment = StudyHeaderFragment()
            val args = Bundle()
            args.putString("title", title)
            args.putString("description", description)
            args.putStringArrayList("indexes", ArrayList(indexes))
            fragment.arguments = args
            return fragment
        }
    }
}