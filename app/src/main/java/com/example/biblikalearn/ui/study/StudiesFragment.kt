package com.example.biblikalearn.ui.study

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.core.view.GravityCompat
import androidx.core.widget.addTextChangedListener
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.adapter.StudiesAdapter
import com.example.biblikalearn.ui.db.BibleRepository
import com.example.biblikalearn.ui.db.ExamDatabaseHelper
import com.example.biblikalearn.ui.db.StudyDatabaseHelper
import com.example.biblikalearn.ui.study.sheeties.CreateStudyBottomSheet
import com.example.biblikalearn.ui.study.sheeties.EditStudyBottomSheet

import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.tabs.TabLayout
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class StudiesFragment : Fragment() {

    private lateinit var repository: BibleRepository
    private lateinit var adapter: StudiesAdapter
    private lateinit var toolbar: MaterialToolbar
    private lateinit var searchEdit: TextInputEditText
    private lateinit var currentTag: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_studies, container, false)

        repository = BibleRepository(StudyDatabaseHelper(requireContext()))

        adapter = StudiesAdapter(
            onClick = { study ->
                Log.d("StudiesFragment--------->>>>>>>", "onClick -> studyId=${study.id}, imageCover=${study.imageCover}")

                findNavController().navigate(
                    R.id.action_studiesFragment_to_studyDetailFragment,
                    bundleOf(
                        "studyId" to study.id,
                        "studyTitle" to study.title,
                        "studyDescription" to study.description,
                        "studyCreatedAt" to study.createdAt,
                        "studyTags" to study.tags,
                        "studyImageCover" to study.imageCover
                    )
                )
            },
            onEdit = { study ->
                val bottomSheet = EditStudyBottomSheet(study) { updated ->
                    repository.updateStudy(updated)
                    filterStudies(searchEdit.text?.toString() ?: "")
                }
                bottomSheet.show(parentFragmentManager, "EditStudyBottomSheet")
            },
            onDelete = { study ->
                repository.deleteStudy(study.id)
                filterStudies(searchEdit.text?.toString() ?: "")
            },
            onDeleteTask = { task ->
                repository.deleteTask(task.id)
                filterStudies(searchEdit.text?.toString() ?: "")
            },
            onToggleTask = { task, isChecked ->
                repository.toggleTaskCompletion(task.id, isChecked)
                filterStudies(searchEdit.text?.toString() ?: "")
            },
            repository = repository
        )

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerStudies)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        toolbar = view.findViewById(R.id.headerToolbar)

        toolbar.setNavigationOnClickListener {
            val drawerLayout = requireActivity().findViewById<DrawerLayout>(R.id.drawer_layout)
            drawerLayout.openDrawer(GravityCompat.START)
        }

        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_search -> {
                    val searchContainer = view.findViewById<TextInputLayout>(R.id.searchContainer)
                    searchContainer.visibility =
                        if (searchContainer.visibility == View.VISIBLE) View.GONE else View.VISIBLE
                    true
                }
                R.id.action_new -> {
                    val bottomSheet = CreateStudyBottomSheet { title, description, tags ->
                        repository.saveStudy(title, description, tags)
                        filterStudies(searchEdit.text?.toString() ?: "")
                    }
                    bottomSheet.show(parentFragmentManager, "CreateStudyBottomSheet")
                    true
                }
                else -> false
            }
        }

        // ahora searchEdit es propiedad de la clase
        searchEdit = view.findViewById(R.id.editSearch)
        searchEdit.addTextChangedListener { text ->
            filterStudies(text.toString())
        }


        currentTag = "estudios"

        // carga inicial
        filterStudies("")

        return view
    }

    private fun filterStudies(query: String) {
        val studies = repository.getStudiesByTag(currentTag)
        val filtered = if (query.isNotEmpty()) {
            studies.filter { it.title.contains(query, ignoreCase = true) }
        } else {
            studies
        }
        adapter.submitList(filtered)
        toolbar.subtitle = "${filtered.size} en $currentTag"
    }
}

/*

   if (ensureStudiesTable()) {
            loadStudies()
        } else {
            adapter.submitList(emptyList())
            toolbar.subtitle = "0 estudios guardados"
        }



    private fun ensureStudiesTable(): Boolean {
        val helper = ExamDatabaseHelper(requireContext())
        val db = helper.openDatabase(readOnly = false)
        val cursor = db.rawQuery(
            "SELECT name FROM sqlite_master WHERE type='table' AND name='studies'", null
        )
        val exists = cursor.count > 0
        cursor.close()
        if (!exists) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS studies (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    description TEXT,
                    created_at INTEGER,
                    updated_at INTEGER,
                    tags TEXT
                )
                """.trimIndent()
            )
        }
        db.close()
        return exists
    }

 */