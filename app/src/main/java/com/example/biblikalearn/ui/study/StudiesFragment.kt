package com.example.biblikalearn.ui.study

import android.os.Bundle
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
import com.example.biblikalearn.ui.study.sheeties.CreateStudyBottomSheet
import com.example.biblikalearn.ui.study.sheeties.EditStudyBottomSheet

import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class StudiesFragment : Fragment() {

    private lateinit var repository: BibleRepository
    private lateinit var adapter: StudiesAdapter
    private lateinit var appBar: AppBarLayout
    private lateinit var parallaxText: TextView
    private lateinit var toolbar: MaterialToolbar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_studies, container, false)

        repository = BibleRepository(ExamDatabaseHelper(requireContext()))

        adapter = StudiesAdapter(
            onClick = { study ->
                findNavController().navigate(
                    R.id.action_studiesFragment_to_studyDetailFragment,
                    bundleOf(
                        "studyId" to study.id,
                        "studyTitle" to study.title,
                        "studyDescription" to study.description,
                        "studyCreatedAt" to study.createdAt,
                        "studyTags" to study.tags
                    )
                )
            },
            onEdit = { study ->
                val bottomSheet = EditStudyBottomSheet(study) { updated ->
                    repository.updateStudy(updated)
                    loadStudies()
                }
                bottomSheet.show(parentFragmentManager, "EditStudyBottomSheet")
            },
            onDelete = { study ->
                repository.deleteStudy(study.id)
                loadStudies()
            },
            onDeleteTask = { task ->
                repository.deleteTask(task.id)
                loadStudies()
            },
            onToggleTask = { task, isChecked ->
                repository.toggleTaskCompletion(task.id, isChecked)
                loadStudies()
            },
            repository = repository
        )

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerStudies)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        toolbar = view.findViewById(R.id.headerToolbar)

        if (ensureStudiesTable()) {
            loadStudies()
        } else {
            adapter.submitList(emptyList())
            toolbar.subtitle = "0 estudios guardados"
        }

        // Toolbar con búsqueda
        toolbar.setNavigationOnClickListener {
            val drawerLayout =
                requireActivity().findViewById<DrawerLayout>(R.id.drawer_layout)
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
                        loadStudies() // refresca lista y subtítulo
                    }
                    bottomSheet.show(parentFragmentManager, "CreateStudyBottomSheet")
                    true
                }

                else -> false
            }
        }

        val searchEdit = view.findViewById<TextInputEditText>(R.id.editSearch)
        searchEdit.addTextChangedListener { text ->
            val filtered = repository.getStudies().filter {
                it.title.contains(text.toString(), ignoreCase = true)
            }
            adapter.submitList(filtered)
            toolbar.subtitle = "${filtered.size} estudios encontrados"
        }

        return view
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

    private fun loadStudies() {
        val studies = repository.getStudies()
        adapter.submitList(studies)
        toolbar.subtitle = "${studies.size} estudios guardados"
    }
}

