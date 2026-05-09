package com.example.biblikalearn.ui.courses.sheeties

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Spinner
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.courses.adapter.StudySelectAdapter
import com.example.biblikalearn.ui.data.SectionItem
import com.example.biblikalearn.ui.data.StudyWithSections
import com.example.biblikalearn.ui.data.WeekDay
import com.example.biblikalearn.ui.db.BibleRepository
import com.example.biblikalearn.ui.db.StudyDatabaseHelper
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CreateCourseBottomSheet : BottomSheetDialogFragment() {

    private lateinit var repository: BibleRepository

    // UI
    private lateinit var recycler: RecyclerView
    private lateinit var adapter: StudySelectAdapter

    private lateinit var inputTitle: EditText
    private lateinit var inputStart: EditText
    private lateinit var inputEnd: EditText
    private lateinit var inputCapacity: EditText
    private lateinit var inputTime: EditText

    private lateinit var inputLocationName: EditText
    private lateinit var inputLocationAddress: EditText
    private lateinit var inputLocationType: Spinner

    private lateinit var containerDays: LinearLayout
    private lateinit var btnSave: Button

    // 🧠 SOURCE OF TRUTH (NO UI TEXT)
    private var startDate: Calendar? = null
    private var endDate: Calendar? = null

    private val selectedDays = mutableSetOf<Int>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.sheet_create_course, container, false)

        val helper = StudyDatabaseHelper(requireContext())
        repository = BibleRepository(helper)

        // bind

        inputTitle = view.findViewById(R.id.inputTitle)
        inputStart = view.findViewById(R.id.inputStart)
        inputEnd = view.findViewById(R.id.inputEnd)
        inputCapacity = view.findViewById(R.id.inputCapacity)
        inputTime = view.findViewById(R.id.inputTime)

        inputLocationName = view.findViewById(R.id.inputLocationName)
        inputLocationAddress = view.findViewById(R.id.inputLocationAddress)
        inputLocationType = view.findViewById(R.id.inputLocationType)

        containerDays = view.findViewById(R.id.containerDays)
        recycler = view.findViewById(R.id.recyclerStudies)
        btnSave = view.findViewById(R.id.btnSave)

        val btnCancel = view.findViewById<ImageButton>(R.id.btnCancelSection)
        btnCancel.setOnClickListener { dismiss() }

        recycler.layoutManager = LinearLayoutManager(requireContext())

        adapter = StudySelectAdapter(

            onStudyToggle = { item ->
                item.isSelected = !item.isSelected

                // sincroniza secciones con estudio
                item.sections.forEach { it.isSelected = item.isSelected }

                adapter.notifyDataSetChanged()
                recalculateEndDate()
            },

            onSectionToggle = {
                recalculateEndDate() // 👈 AHORA SE ACTUALIZA EN TIEMPO REAL
            }
        )


        recycler.adapter = adapter

        setupLocationType()
        setupDays()
        setupDatePicker()
        setupTimePicker()
        loadStudies()
        setupActions()

        return view
    }

    // =============================
    // 📍 SPINNER
    // =============================
    private fun setupLocationType() {
        val types = listOf("Presencial", "Online", "Casa")

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            types
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        inputLocationType.adapter = adapter
    }

    // =============================
    // 📅 DÍAS
    // =============================
    private fun setupDays() {

        val days = listOf(
            "Lunes" to Calendar.MONDAY,
            "Martes" to Calendar.TUESDAY,
            "Miércoles" to Calendar.WEDNESDAY,
            "Jueves" to Calendar.THURSDAY,
            "Viernes" to Calendar.FRIDAY,
            "Sábado" to Calendar.SATURDAY,
            "Domingo" to Calendar.SUNDAY
        )

        days.forEach { (label, value) ->

            val check = CheckBox(requireContext()).apply {
                text = label
            }

            check.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) selectedDays.add(value)
                else selectedDays.remove(value)

                recalculateEndDate()
            }

            containerDays.addView(check)
        }
    }

    // =============================
    // 📅 START DATE
    // =============================
    private fun setupDatePicker() {

        inputStart.setOnClickListener {

            val cal = Calendar.getInstance()

            DatePickerDialog(
                requireContext(),
                { _, y, m, d ->

                    startDate = Calendar.getInstance().apply {
                        set(y, m, d)
                        clearTime()
                    }

                    inputStart.setText(formatDisplayDate(startDate!!))
                    recalculateEndDate()
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    // =============================
    // 🧠 END DATE CALCULATION
    // =============================
    private fun recalculateEndDate() {

        val start = startDate ?: return
        if (selectedDays.isEmpty()) return

        val totalSections = adapter.getItems()
            .sumOf { study ->
                study.sections.count { it.isSelected }
            }

        if (totalSections == 0) {
            inputEnd.setText("")
            endDate = null
            return
        }

        val cal = start.clone() as Calendar

        var classes = 0

        while (classes < totalSections) {

            if (selectedDays.contains(cal.get(Calendar.DAY_OF_WEEK))) {
                classes++
            }

            if (classes < totalSections) {
                cal.add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        endDate = cal
        inputEnd.setText(formatDisplayDate(cal))
    }
    // =============================
    // 📚 STUDIES
    // =============================
    private fun loadStudies() {

        val studies = repository.getStudies()

        val list = studies.map { study ->

            val sections = repository.getSections(study.id).map {
                SectionItem(
                    id = it.id,
                    title = it.title,
                    isSelected = false
                )
            }.toMutableList()

            StudyWithSections(
                study = study,
                sections = sections,
                isSelected = false
            )
        }

        adapter.submitList(list)
    }

    // =============================
    // 💾 SAVE
    // =============================
    private fun setupActions() {
        btnSave.setOnClickListener {

            val title = inputTitle.text.toString().trim()
            val capacity = inputCapacity.text.toString().toIntOrNull() ?: 0
            val time = inputTime.text.toString().trim()

            val locationName = inputLocationName.text.toString().trim()
            val locationAddress = inputLocationAddress.text.toString().trim()
            val locationType = inputLocationType.selectedItem.toString()

            if (title.isEmpty()) {
                inputTitle.error = "Requerido"
                return@setOnClickListener
            }

            if (locationName.isEmpty()) {
                inputLocationName.error = "Requerido"
                return@setOnClickListener
            }

            if (locationAddress.isEmpty()) {
                inputLocationAddress.error = "Requerido"
                return@setOnClickListener
            }

            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            val start = startDate?.let { sdf.format(it.time) }
            val end = endDate?.let { sdf.format(it.time) }

            // 🧠 HORARIO
            val dayLabels = mapOf(
                Calendar.MONDAY to "Lunes",
                Calendar.TUESDAY to "Martes",
                Calendar.WEDNESDAY to "Miércoles",
                Calendar.THURSDAY to "Jueves",
                Calendar.FRIDAY to "Viernes",
                Calendar.SATURDAY to "Sábado",
                Calendar.SUNDAY to "Domingo"
            )

            val selectedLabels = selectedDays.mapNotNull { dayLabels[it] }

            val scheduleText =
                if (selectedLabels.isNotEmpty() && time.isNotEmpty()) {
                    selectedLabels.joinToString(", ") + " · " + time
                } else time

            // 🔥 DB
            val courseId = repository.createCourse(title, null)

            val locationId = repository.createLocation(
                name = locationName,
                address = locationAddress,
                type = locationType
            )

            val groupId = repository.createGroup(
                courseId = courseId,
                name = scheduleText,
                startDate = start,
                endDate = end,
                capacity = capacity,
                locationId = locationId
            )

            // asignaciones
            val items = adapter.getItems()
            items.filter { it.isSelected }.forEach { item ->
                repository.assignStudy(groupId, item.study.id.toLong())

                item.sections.filter { it.isSelected }.forEach { section ->
                    repository.assignSectionToGroup(
                        groupId,
                        item.study.id.toLong(),
                        section.id.toLong()
                    )
                }
            }

            dismiss()
        }
    }

    // =============================
    // 🕒 TIME PICKER
    // =============================
    private fun setupTimePicker() {

        inputTime.inputType = InputType.TYPE_NULL
        inputTime.keyListener = null

        inputTime.setOnClickListener {

            val cal = Calendar.getInstance()

            TimePickerDialog(
                requireContext(),
                { _, h, m ->

                    val formatted = if (m == 0) {
                        String.format("%02dhs", h)
                    } else {
                        String.format("%02d:%02dhs", h, m)
                    }

                    inputTime.setText(formatted)
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                true
            ).show()
        }
    }

    // =============================
    // 🎨 HELPERS
    // =============================
    private fun formatDisplayDate(cal: Calendar): String {
        val sdf = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
        return sdf.format(cal.time)
    }

    private fun Calendar.clearTime() {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    // =============================
    // FULLSCREEN
    // =============================
    override fun onStart() {
        super.onStart()
        val bottomSheet = dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            it.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
            behavior.isDraggable = false
        }
    }


}