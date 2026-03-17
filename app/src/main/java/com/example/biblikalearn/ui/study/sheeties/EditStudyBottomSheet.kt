package com.example.biblikalearn.ui.study.sheeties

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.Study
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class EditStudyBottomSheet(
    private val study: Study,
    private val onSave: (Study) -> Unit
) : BottomSheetDialogFragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_edit_study_bottom_sheet, container, false)

        val editTitle = view.findViewById<TextInputEditText>(R.id.editStudyTitle)
        val editDescription = view.findViewById<TextInputEditText>(R.id.editStudyDescription)
        val editTags = view.findViewById<TextInputEditText>(R.id.editStudyTags)
        val btnSave = view.findViewById<MaterialButton>(R.id.btnSaveStudy)
        val btnCancel = view.findViewById<MaterialButton>(R.id.btnCancel)

        editTitle.setText(study.title)
        editDescription.setText(study.description)
        editTags.setText(study.tags)

        btnSave.setOnClickListener {
            val updated = study.copy(
                title = editTitle.text?.toString() ?: study.title,
                description = editDescription.text?.toString(),
                tags = editTags.text?.toString()
            )
            onSave(updated)
            dismiss()
        }

        btnCancel.setOnClickListener { dismiss() }

        return view
    }
}
