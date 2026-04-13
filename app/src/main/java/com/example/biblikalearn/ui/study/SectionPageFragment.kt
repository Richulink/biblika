package com.example.biblikalearn.ui.study

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Typeface
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.StudySection
import com.google.android.material.button.MaterialButton
import java.util.Locale

class SectionPageFragment : Fragment() {

    private lateinit var section: StudySection
    private var onEdit: ((StudySection) -> Unit)? = null
    private var onDelete: ((StudySection) -> Unit)? = null

    // 👇 Instancia de TextToSpeech
    private var tts: TextToSpeech? = null
    private var isSpeaking = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        section = requireArguments().getParcelable("section")!!

        // Inicializar TTS en español
        tts = TextToSpeech(requireContext()) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale("es", "AR"))
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Toast.makeText(requireContext(), "Idioma no soportado", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_section_page, container, false)

        val titleView = view.findViewById<TextView>(R.id.sectionTitle)
        val contentView = view.findViewById<TextView>(R.id.sectionContent)

        // Mostrar con estilos aplicados
        titleView.text = parseTagsToSpannable(section.title)
        contentView.text = parseTagsToSpannable(section.content)

        // Botón Editar
        view.findViewById<ImageButton>(R.id.btnEdit).setOnClickListener { onEdit?.invoke(section) }

        // Botón Eliminar
        view.findViewById<ImageButton>(R.id.btnDelete).setOnClickListener { onDelete?.invoke(section) }

        // Botón Copiar
        view.findViewById<ImageButton>(R.id.btnCopy).setOnClickListener {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("sectionContent", contentView.text.toString())
            clipboard.setPrimaryClip(clip)
            Toast.makeText(requireContext(), "Texto copiado al portapapeles", Toast.LENGTH_SHORT).show()
        }

        // Botón Play
        val btnPlay = view.findViewById<ImageButton>(R.id.btnPlay)
        val btnPause = view.findViewById<ImageButton>(R.id.btnPause)

        btnPlay.setOnClickListener {
            if (!isSpeaking) {
                tts?.speak(contentView.text.toString(), TextToSpeech.QUEUE_FLUSH, null, null)
                isSpeaking = true
                btnPlay.visibility = View.GONE
                btnPause.visibility = View.VISIBLE
            }
        }

        // Botón Pause
        btnPause.setOnClickListener {
            if (isSpeaking) {
                tts?.stop()
                isSpeaking = false
                btnPause.visibility = View.GONE
                btnPlay.visibility = View.VISIBLE
            }
        }

        return view
    }

    override fun onDestroy() {
        super.onDestroy()
        tts?.stop()
        tts?.shutdown()
    }

    companion object {
        fun newInstance(
            section: StudySection,
            onEdit: (StudySection) -> Unit,
            onDelete: (StudySection) -> Unit
        ): SectionPageFragment {
            val fragment = SectionPageFragment()
            val args = Bundle()
            args.putParcelable("section", section)
            fragment.arguments = args
            fragment.onEdit = onEdit
            fragment.onDelete = onDelete
            return fragment
        }
    }

    /** Utilidad para convertir etiquetas en spans */
    private fun parseTagsToSpannable(rawText: String?): SpannableStringBuilder {
        if (rawText.isNullOrEmpty()) return SpannableStringBuilder("")

        val spannable = SpannableStringBuilder(rawText)

        // Bold y Italic
        applyTagSpans(spannable, "<b>", "<b/>", Typeface.BOLD)
        applyTagSpans(spannable, "<i>", "<i/>", Typeface.ITALIC)

        // 👇 Subrayado
        applyUnderlineSpans(spannable, "<u>", "<u/>")

        return spannable
    }

    private fun applyTagSpans(
        s: SpannableStringBuilder,
        openTag: String,
        closeTag: String,
        style: Int
    ) {
        val regex = Regex("$openTag([\\s\\S]*?)$closeTag") // soporta saltos de línea
        val matches = regex.findAll(s).toList().asReversed() // 👈 recorrer en orden inverso
        for (match in matches) {
            val innerStart = match.range.first + openTag.length
            val innerEnd = match.range.last + 1 - closeTag.length
            if (innerStart < innerEnd) {
                s.setSpan(StyleSpan(style), innerStart, innerEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            // eliminar tags para que no se vean
            s.delete(match.range.last + 1 - closeTag.length, match.range.last + 1)
            s.delete(match.range.first, match.range.first + openTag.length)
        }
    }

    private fun applyUnderlineSpans(
        s: SpannableStringBuilder,
        openTag: String,
        closeTag: String
    ) {
        val regex = Regex("$openTag([\\s\\S]*?)$closeTag") // soporta saltos de línea
        val matches = regex.findAll(s).toList().asReversed() // 👈 recorrer en orden inverso
        for (match in matches) {
            val innerStart = match.range.first + openTag.length
            val innerEnd = match.range.last + 1 - closeTag.length
            if (innerStart < innerEnd) {
                s.setSpan(UnderlineSpan(), innerStart, innerEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            // eliminar tags para que no se vean
            s.delete(match.range.last + 1 - closeTag.length, match.range.last + 1)
            s.delete(match.range.first, match.range.first + openTag.length)
        }
    }
}