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

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        // Aplica estilo de pantalla completa sin bordes redondeados
        return BottomSheetDialog(requireContext(), R.style.FullScreenBottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_create_section_bottom_sheet, container, false)

        // Usar EditText en lugar de TextInputEditText
        val editTitle = view.findViewById<EditText>(R.id.editSectionTitle)
        val editContent = view.findViewById<EditText>(R.id.editSectionContent)
        val btnSave = view.findViewById<ImageButton>(R.id.btnSaveSection)
        val btnCancel = view.findViewById<ImageButton>(R.id.btnCancelSection)

        section?.let {
            editTitle.setText(it.title)
            editContent.setText(it.content)
        }

        btnSave.setOnClickListener {
            val title = editTitle.text?.toString()?.trim()
            val content = editContent.text?.toString()?.trim()

            if (!title.isNullOrEmpty()) {
                val updated = StudySection(
                    id = section?.id ?: 0,
                    studyId = studyId,
                    orderIndex = section?.orderIndex ?: 0,
                    title = title,
                    content = content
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
            behavior.isDraggable = false   // evita que se colapse con swipe
        }
    }
}
