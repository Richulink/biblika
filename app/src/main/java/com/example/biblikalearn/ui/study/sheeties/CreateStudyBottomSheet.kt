package com.example.biblikalearn.ui.study.sheeties

import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.Toast
import com.example.biblikalearn.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class CreateStudyBottomSheet(
    private val onSave: (title: String, description: String?, tags: String?) -> Unit
) : BottomSheetDialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        // Aplica el estilo de pantalla completa
        return BottomSheetDialog(requireContext(), R.style.FullScreenBottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_create_study_bottom_sheet, container, false)

        val editTitle = view.findViewById<TextInputEditText>(R.id.editStudyTitle)
        val editDescription = view.findViewById<TextInputEditText>(R.id.editStudyDescription)
        val editTags = view.findViewById<TextInputEditText>(R.id.editStudyTags)
        val btnSave = view.findViewById<ImageButton>(R.id.btnSaveStudy)
        val btnCancel = view.findViewById<ImageButton>(R.id.btnCancel)

        btnSave.setOnClickListener {
            val title = editTitle.text?.toString()?.trim().orEmpty()
            val description = editDescription.text?.toString()?.trim().orEmpty()
            val tags = editTags.text?.toString()?.trim().orEmpty()

            if (title.isNotEmpty()) {
                onSave(title, description.ifEmpty { null }, tags.ifEmpty { null })
                dismiss()
            } else {
                Toast.makeText(requireContext(), "El título es obligatorio", Toast.LENGTH_SHORT).show()
            }
        }

        btnCancel.setOnClickListener {
            dismiss()
        }

        return view
    }

    override fun onStart() {
        super.onStart()
        val bottomSheet = dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            it.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
        }
    }
}

