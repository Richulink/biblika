package com.example.biblikalearn.ui.courses

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.courses.adapter.CourseAdapter
import com.example.biblikalearn.ui.courses.sheeties.AssignStudentsBottomSheet
import com.example.biblikalearn.ui.courses.sheeties.AssignStudiesBottomSheet
import com.example.biblikalearn.ui.courses.sheeties.CreateCourseBottomSheet
import com.example.biblikalearn.ui.data.CourseItem
import com.example.biblikalearn.ui.data.CourseItemSchelude
import com.example.biblikalearn.ui.data.CourseState
import com.example.biblikalearn.ui.db.BibleRepository
import com.example.biblikalearn.ui.db.StudyDatabaseHelper
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CoursesFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CourseAdapter
    private lateinit var repository: BibleRepository
    private lateinit var toolbar: MaterialToolbar

    private val courses = mutableListOf<CourseItem>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_courses, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        recyclerView = view.findViewById(R.id.recyclerCourses)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        toolbar = view.findViewById(R.id.headerToolbar)
        toolbar.title = ""

        toolbar.setNavigationOnClickListener {
            val drawer =
                requireActivity().findViewById<DrawerLayout>(R.id.drawer_layout)
            drawer.openDrawer(GravityCompat.START)
        }

        val helper = StudyDatabaseHelper(requireContext())
        repository = BibleRepository(helper)

        adapter = CourseAdapter(

            onStudentsClick = { item ->
                item.groupId?.let { openAssignStudents(it) }
            },

            onStudiesClick = { item ->
                openAssignStudies(item)
            },

            onDeleteClick = { item ->
                showDeleteDialog(item)
            }
        )

        recyclerView.adapter = adapter

        setupToolbarActions()
        loadData()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    // =============================
    // 🔥 DATA OPTIMIZADA
    // =============================
    private fun loadData() {

        viewLifecycleOwner.lifecycleScope.launch {

            val processed = withContext(Dispatchers.Default) {

                val rawCourses = repository.getCourseItems()

                val input = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val output = SimpleDateFormat("d MMM", Locale("es", "ES"))

                val today = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                rawCourses.map { item ->

                    var startFormatted = "--"
                    var endFormatted = "--"
                    var state = CourseState.SIN_FIJAR

                    try {
                        val start = item.startDate?.let { input.parse(it) }
                        val end = item.endDate?.let { input.parse(it) }

                        if (start != null && end != null) {

                            startFormatted = output.format(start)
                            endFormatted = output.format(end)

                            val calStart = Calendar.getInstance().apply { time = start }
                            val calEnd = Calendar.getInstance().apply { time = end }

                            when {
                                today.before(calStart) -> state = CourseState.PENDIENTE
                                today.after(calEnd) -> state = CourseState.FINALIZADO
                                else -> state = CourseState.ACTIVO
                            }
                        }

                    } catch (_: Exception) {}

                    item.copy(
                        startFormatted = startFormatted,
                        endFormatted = endFormatted,
                        state = state
                    )
                }
            }

            adapter.submitList(processed)
        }
    }

    // =============================
    // ACCIONES
    // =============================
    private fun openAssignStudents(groupId: Int) {
        AssignStudentsBottomSheet(groupId.toLong())
            .show(parentFragmentManager, "AssignStudents")
    }

    private fun openAssignStudies(item: CourseItem) {

        val groupId = item.groupId ?: return
        val start = item.startDate ?: return
        val schedule = item.groupName ?: return

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        val startDate = Calendar.getInstance().apply {
            time = sdf.parse(start)!!
        }

        val selectedDays = parseDays(schedule)

        AssignStudiesBottomSheet(
            groupId = groupId.toLong(),
            startDate = startDate,
            selectedDays = selectedDays
        ).show(parentFragmentManager, "AssignStudies")
    }

    private fun parseDays(schedule: String): Set<Int> {

        val map = mapOf(
            "Lunes" to Calendar.MONDAY,
            "Martes" to Calendar.TUESDAY,
            "Miércoles" to Calendar.WEDNESDAY,
            "Jueves" to Calendar.THURSDAY,
            "Viernes" to Calendar.FRIDAY,
            "Sábado" to Calendar.SATURDAY,
            "Domingo" to Calendar.SUNDAY
        )

        return map.filterKeys { schedule.contains(it) }
            .values
            .toSet()
    }

    // =============================
    // DELETE
    // =============================
    private fun showDeleteDialog(item: CourseItem) {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar curso")
            .setMessage("¿Querés eliminar \"${item.courseTitle}\"?")
            .setPositiveButton("Eliminar") { _, _ ->
                deleteCourse(item)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun deleteCourse(item: CourseItem) {
        val position = courses.indexOf(item)

        repository.deleteCourse(item.courseId)
        courses.remove(item)
        adapter.removeItem(item)

        Snackbar.make(requireView(), "Curso eliminado", Snackbar.LENGTH_LONG)
            .setAction("Deshacer") {

                val newId = repository.insertCourse(item)
                val restoredItem = item.copy(courseId = newId.toInt())

                courses.add(position, restoredItem)
                adapter.submitList(courses.toList())
            }
            .show()
    }

    // =============================
    // TOOLBAR
    // =============================
    private fun setupToolbarActions() {
        toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_new -> {
                    CreateCourseBottomSheet()
                        .show(parentFragmentManager, "CreateCourse")
                    true
                }
                else -> false
            }
        }
    }
}
/*
   // =============================
    // 🎯 COLLAPSING ANIMATIONS
    // =============================
    private fun setupCollapsingEffects() {

        var isTitleVisible = false

        appBar.addOnOffsetChangedListener(AppBarLayout.OnOffsetChangedListener { appBarLayout, offset ->

            val totalScroll = appBarLayout.totalScrollRange
            val progress = kotlin.math.abs(offset).toFloat() / totalScroll

            headerImage.alpha = 0.5f - (progress * 1.2f).coerceAtMost(1f)
            largeTitle.alpha = 1f - progress

            val scale = 1f - (progress * 0.2f)
            largeTitle.scaleX = scale
            largeTitle.scaleY = scale

            if (progress > 0.95f && !isTitleVisible) {
                toolbar.title = "Mis cursos"
                isTitleVisible = true
            } else if (progress < 0.95f && isTitleVisible) {
                toolbar.title = ""
                isTitleVisible = false
            }

            toolbar.elevation = if (progress > 0.9f) 8f else 0f
        })
    }
 */