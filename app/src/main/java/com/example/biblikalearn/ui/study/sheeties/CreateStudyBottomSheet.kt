package com.example.biblikalearn.ui.study.sheeties

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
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
        return BottomSheetDialog(requireContext(), R.style.FullScreenBottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_create_study_bottom_sheet, container, false)

        val editTitle = view.findViewById<TextInputEditText>(R.id.editStudyTitle)
        val editDescription = view.findViewById<TextInputEditText>(R.id.editStudyDescription)
        val spinnerTags = view.findViewById<Spinner>(R.id.spinnerStudyTags)
        val btnSave = view.findViewById<ImageButton>(R.id.btnSaveStudy)
        val btnCancel = view.findViewById<ImageButton>(R.id.btnCancel)

        val titleCounter = view.findViewById<TextView>(R.id.titleCounter)
        val descriptionCounter = view.findViewById<TextView>(R.id.descriptionCounter)

        // Lista de categorías
        val categories = listOf("estudios", "notas", "reflexiones")
        val adapterTags = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        adapterTags.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTags.adapter = adapterTags

        // Selección por defecto: "estudios"
        spinnerTags.setSelection(categories.indexOf("estudios"))

        // Configurar contadores
        setupCounter(editTitle, titleCounter)
        setupCounter(editDescription, descriptionCounter)

        btnSave.setOnClickListener {
            val title = editTitle.text?.toString()?.trim().orEmpty()
            val description = editDescription.text?.toString()?.trim().orEmpty()
            val tags = spinnerTags.selectedItem?.toString()?.trim().orEmpty()

            if (title.isNotEmpty()) {
                onSave(title, description.ifEmpty { null }, tags.ifEmpty { null })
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
        }
    }

    private fun setupCounter(editText: TextInputEditText, counterView: TextView) {
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val length = s?.length ?: 0
                counterView.text = "$length/56"
                counterView.setTextColor(if (length >= 56) Color.RED else Color.DKGRAY)

                // Evitar que se escriba más de 56
                if (length > 56) {
                    editText.setText(s?.substring(0, 56))
                    editText.setSelection(56)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
}