package com.example.biblikalearn.ui.study

import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.viewpager2.widget.ViewPager2
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.StudySection
import com.example.biblikalearn.ui.db.BibleRepository
import com.example.biblikalearn.ui.db.ExamDatabaseHelper
import com.example.biblikalearn.ui.db.StudyDatabaseHelper
import com.example.biblikalearn.ui.learn.LearnFragment
import com.example.biblikalearn.ui.study.PDF.StudyPdfGenerator
import com.example.biblikalearn.ui.study.adapter.SectionPageAdapter
import com.example.biblikalearn.ui.study.adapter.SectionsAdapter
import com.example.biblikalearn.ui.study.data.StudyRepository
import com.example.biblikalearn.ui.study.sheeties.CreateSectionBottomSheet
import com.google.android.material.appbar.MaterialToolbar

class StudyDetailFragment : Fragment() {

    private lateinit var repository: BibleRepository

    private var studyId: Int = -1

    // 🔥 ahora estos se cargan desde DB (no de arguments)
    private var studyTitle: String = ""
    private var studyDescription: String = ""
    private var studyCreatedAt: Long = 0L
    private var studyTags: String = ""

    private var studyImageCover: Int = 0
    private var studyFontIndex: Int = 0
    private var studyFontSize: String = "medium"

    private var studySections: List<StudySection> = emptyList()

    private lateinit var adapter: SectionPageAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val args = requireArguments()

        studyId = args.getInt("studyId")

        repository = BibleRepository(StudyDatabaseHelper(requireContext()))

        Log.d("StudyDetailFragment", "onCreate -> studyId=$studyId (ARGS solo id)")
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_study_detail, container, false)

        val pager = view.findViewById<ViewPager2>(R.id.viewPagerSections)

        setupPager(pager)

        adapter = SectionPageAdapter(
            this,
            studyTitle,
            studyDescription,
            emptyList(),
            emptyList(),
            onEdit = { section ->
                val bottomSheet = CreateSectionBottomSheet(studyId, section) { updated ->
                    repository.updateSection(updated)
                    reloadSections()
                }
                bottomSheet.show(parentFragmentManager, "EditSectionBottomSheet")
            },
            onDelete = { section ->
                val dialogView = LayoutInflater.from(requireContext())
                    .inflate(R.layout.dialog_confirm_delete, null)

                val dialog = AlertDialog.Builder(requireContext())
                    .setView(dialogView)
                    .create()

                dialogView.findViewById<Button>(R.id.btnCancel).setOnClickListener {
                    dialog.dismiss()
                }

                dialogView.findViewById<Button>(R.id.btnAccept).setOnClickListener {
                    repository.deleteSection(section.id)
                    reloadSections()
                    dialog.dismiss()
                }

                dialog.show()
            }
        )

        pager.adapter = adapter

        // 🔥 CRÍTICO: cargar SIEMPRE desde DB
        loadStudyFromDb()

        reloadSections()

        val toolbar = view.findViewById<MaterialToolbar>(R.id.headerToolbarDetail)

        toolbar.title = studyTitle
        toolbar.subtitle = studyDescription

        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {

                R.id.action_add -> {
                    val bottomSheet = CreateSectionBottomSheet(studyId, null) { newSection ->
                        repository.saveSection(studyId, newSection.title, newSection.content)
                        reloadSections()
                    }
                    bottomSheet.show(parentFragmentManager, "CreateSectionBottomSheet")
                    true
                }

                R.id.action_generate_pdf -> {
                    generatePdfForStudy()
                    true
                }

                R.id.action_save_study -> {

                    val repo = StudyRepository(requireContext())

                    repo.saveStudy(
                        studyId = studyId,
                        studyTitle = studyTitle,
                        studyDescription = studyDescription,
                        studyCreatedAt = studyCreatedAt,
                        studyTags = studyTags,
                        studyImageCover = studyImageCover,
                        fontIndex = studyFontIndex,
                        fontSize = studyFontSize,
                        sections = studySections
                    )

                    Toast.makeText(
                        requireContext(),
                        "Estudio guardado/actualizado",
                        Toast.LENGTH_SHORT
                    ).show()

                    true
                }

                else -> false
            }
        }

        return view
    }

    // =========================
    // 🔥 CARGA REAL DESDE DB
    // =========================

    private fun loadStudyFromDb() {

        val study = repository.getStudyById(studyId)

        studyTitle = study.title
        studyDescription = study.description ?: ""
        studyCreatedAt = study.createdAt
        studyTags = study.tags ?: ""

        studyImageCover = study.imageCover
        studyFontIndex = study.fontIndex
        studyFontSize = study.fontSize

        Log.d("StudyDetailFragment", """
            🔥 STUDY CARGADO DESDE DB:
            id=$studyId
            title=$studyTitle
            fontIndex=$studyFontIndex
            fontSize=$studyFontSize
            cover=$studyImageCover
        """.trimIndent())
    }

    // =========================
    // RELOAD SECCIONES
    // =========================

    private fun reloadSections() {

        val sections = repository.getSections(studyId)

        studySections = sections

        val indexes = sections.mapIndexed { i, s -> "${i + 1}. ${s.title}" }

        adapter.submitSections(sections, indexes)

        Log.d("StudyDetailFragment", "Sections loaded=${sections.size}")
    }

    // =========================
    // PDF
    // =========================

    private fun generatePdfForStudy() {

        val study = repository.getStudyById(studyId)

        Log.d("PDF_DEBUG", """
            USANDO PARA PDF:
            fontIndex=${study.fontIndex}
            fontSize=${study.fontSize}
        """.trimIndent())

        val generator = StudyPdfGenerator(
            context = requireContext(),
            studyTitle = study.title,
            studyDescription = study.description ?: "",
            studyDate = study.createdAt.toString(),
            studyTags = study.tags ?: "",
            studyImageCover = study.imageCover,
            studyFontIndex = study.fontIndex,
            studyFontSize = study.fontSize,
            sections = repository.getSections(studyId)
        )

        generator.generate()
    }

    private fun setupPager(pager: ViewPager2) {

        pager.setPageTransformer { page, position ->
            when {
                position < -1 -> page.alpha = 0f

                position <= 0 -> {
                    page.alpha = 1f
                    page.translationX = 0f
                    page.scaleX = 1f
                    page.scaleY = 1f
                    page.elevation = 10f
                }

                position <= 1 -> {
                    page.alpha = 1 - position
                    page.translationX = page.width * -position
                    val scaleFactor =
                        0.75f + (1 - kotlin.math.abs(position)) * (1 - 0.75f)
                    page.scaleX = scaleFactor
                    page.scaleY = scaleFactor
                    page.elevation = 0f
                }

                else -> page.alpha = 0f
            }
        }
    }

    companion object {
        private const val MIN_SCALE = 0.75f
    }
}

/*
   // Log completo del estudio
        Log.d("StudyDetailFragment", "===== Estudio =====")
        Log.d("StudyDetailFragment", "Título: $studyTitle")
        Log.d("StudyDetailFragment", "Descripción: $studyDescription")
        Log.d("StudyDetailFragment", "Tags: $studyTags")
        Log.d("StudyDetailFragment", "Creado en: $studyCreatedAt")
        Log.d("StudyDetailFragment", "Total de secciones: ${sections.size}")

        sections.forEachIndexed { index, section ->
            Log.d("StudyDetailFragment", "----- Sección ${index + 1} -----")
            Log.d("StudyDetailFragment", "ID: ${section.id}")
            Log.d("StudyDetailFragment", "Título: ${section.title}")
            Log.d("StudyDetailFragment", "Contenido:\n${section.content}")
        }
 */