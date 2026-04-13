package com.example.biblikalearn.ui.study.sheeties

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.StudySection
import com.example.biblikalearn.ui.study.RichEditTextHelper
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class CreateSectionBottomSheet(
    private val studyId: Int,
    private val section: StudySection?,
    private val onSave: (StudySection) -> Unit
) : BottomSheetDialogFragment() {

    private lateinit var richHelper: RichEditTextHelper

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return BottomSheetDialog(requireContext(), R.style.FullScreenBottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_create_section_bottom_sheet, container, false)

        val editTitle = view.findViewById<EditText>(R.id.editSectionTitle)
        val editContent = view.findViewById<EditText>(R.id.editSectionContent)
        val btnSave = view.findViewById<ImageButton>(R.id.btnSaveSection)
        val btnCancel = view.findViewById<ImageButton>(R.id.btnCancelSection)
        val btnBold = view.findViewById<ImageButton>(R.id.btnBold)
        val btnItalic = view.findViewById<ImageButton>(R.id.btnItalic)
        val btnUnderline = view.findViewById<ImageButton>(R.id.btnUnderline)
        // Inicializar helper para bold/italic
        richHelper = RichEditTextHelper(editContent, btnBold, btnItalic, btnUnderline)

        // Precargar datos si se está editando
        section?.let {
            editTitle.setText(it.title)
            it.content?.let { raw -> richHelper.loadContentWithTags(raw) }
        }

        btnSave.setOnClickListener {
            val title = editTitle.text?.toString()?.trim()
            val contentWithTags = richHelper.getTextWithTags()

            if (!title.isNullOrEmpty()) {
                val updated = StudySection(
                    id = section?.id ?: 0,
                    studyId = studyId,
                    orderIndex = section?.orderIndex ?: 0,
                    title = title,
                    content = contentWithTags
                )
                onSave(updated)
                dismiss()
            } else {
                editTitle.error = "El título es obligatorio"
                Toast.makeText(requireContext(), "El título es obligatorio", Toast.LENGTH_SHORT).show()
            }
        }

        btnCancel.setOnClickListener { dismiss() }

        return view
    }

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

/*
para la negrita
class CreateSectionBottomSheet(
    private val studyId: Int,
    private val section: StudySection?,
    private val onSave: (StudySection) -> Unit
) : BottomSheetDialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return BottomSheetDialog(requireContext(), R.style.FullScreenBottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_create_section_bottom_sheet, container, false)

        val editTitle = view.findViewById<EditText>(R.id.editSectionTitle)
        val editContent = view.findViewById<EditText>(R.id.editSectionContent)
        val btnSave = view.findViewById<ImageButton>(R.id.btnSaveSection)
        val btnCancel = view.findViewById<ImageButton>(R.id.btnCancelSection)
        val btnBold = view.findViewById<ImageButton>(R.id.btnBold) // nuevo botón en tu layout

        section?.let {
            editTitle.setText(it.title)
            // Si guardaste como HTML, lo restaurás así:
            editContent.setText(Html.fromHtml(it.content, Html.FROM_HTML_MODE_LEGACY))
        }

        // Toggle negrita sobre selección
        btnBold.setOnClickListener {
            val start = editContent.selectionStart
            val end = editContent.selectionEnd
            if (start < end) {
                val spannable = editContent.text as SpannableStringBuilder
                val spans = spannable.getSpans(start, end, StyleSpan::class.java)
                if (spans.isNotEmpty()) {
                    spans.forEach { spannable.removeSpan(it) }
                } else {
                    spannable.setSpan(
                        StyleSpan(Typeface.BOLD),
                        start,
                        end,
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }
            }
        }

        btnSave.setOnClickListener {
            val title = editTitle.text?.toString()?.trim()
            val spannable = editContent.text as Spannable
            val htmlContent = Html.toHtml(spannable, Html.TO_HTML_PARAGRAPH_LINES_INDIVIDUAL)

            if (!title.isNullOrEmpty()) {
                val updated = StudySection(
                    id = section?.id ?: 0,
                    studyId = studyId,
                    orderIndex = section?.orderIndex ?: 0,
                    title = title,
                    content = htmlContent // guardás el HTML enriquecido
                )
                onSave(updated)
                dismiss()
            } else {
                Toast.makeText(requireContext(), "El título es obligatorio", Toast.LENGTH_SHORT).show()
            }
        }

        btnCancel.setOnClickListener { dismiss() }

        return view
    }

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
 */