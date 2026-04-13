package com.example.biblikalearn.ui.study

import android.graphics.Typeface
import android.text.Editable
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.TextWatcher
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast

class RichEditTextHelper(
    private val editText: EditText,
    private val btnBold: ImageButton,
    private val btnItalic: ImageButton,
    private val btnUnderline: ImageButton // 👈 nuevo botón
) {

    init {
        setupBoldButton()
        setupItalicButton()
        setupUnderlineButton() // 👈 inicializar subrayado
    }

    private fun setupBoldButton() {
        btnBold.setOnClickListener {
            toggleStyle(Typeface.BOLD)
        }
    }

    private fun setupItalicButton() {
        btnItalic.setOnClickListener {
            toggleStyle(Typeface.ITALIC)
        }
    }

    private fun setupUnderlineButton() {
        btnUnderline.setOnClickListener {
            toggleUnderline()
        }
    }

    private fun toggleStyle(style: Int) {
        val start = editText.selectionStart
        val end = editText.selectionEnd
        val spannable = editText.text as Spannable

        if (start < end) {
            val spans = spannable.getSpans(start, end, StyleSpan::class.java)
            var hasStyle = false
            for (span in spans) {
                if (span.style == style) {
                    spannable.removeSpan(span)
                    hasStyle = true
                }
            }
            if (!hasStyle) {
                spannable.setSpan(
                    StyleSpan(style),
                    start,
                    end,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        } else {
            Toast.makeText(editText.context, "Selecciona texto para aplicar estilo", Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleUnderline() {
        val start = editText.selectionStart
        val end = editText.selectionEnd
        val spannable = editText.text as Spannable

        if (start < end) {
            val spans = spannable.getSpans(start, end, UnderlineSpan::class.java)
            var hasUnderline = false
            for (span in spans) {
                spannable.removeSpan(span)
                hasUnderline = true
            }
            if (!hasUnderline) {
                spannable.setSpan(
                    UnderlineSpan(),
                    start,
                    end,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        } else {
            Toast.makeText(editText.context, "Selecciona texto para aplicar estilo", Toast.LENGTH_SHORT).show()
        }
    }

    /** Convierte spans visibles en tags para guardar en DB */
    fun getTextWithTags(): String {
        val spannable = editText.text as Spannable
        val result = SpannableStringBuilder(spannable)

        // Bold/Italic
        val styleSpans = result.getSpans(0, result.length, StyleSpan::class.java)
        for (span in styleSpans) {
            val start = result.getSpanStart(span)
            val end = result.getSpanEnd(span)
            val openTag = if (span.style == Typeface.BOLD) "<b>" else "<i>"
            val closeTag = if (span.style == Typeface.BOLD) "<b/>" else "<i/>"
            result.insert(end, closeTag)
            result.insert(start, openTag)
            result.removeSpan(span)
        }

        // Underline
        val underlineSpans = result.getSpans(0, result.length, UnderlineSpan::class.java)
        for (span in underlineSpans) {
            val start = result.getSpanStart(span)
            val end = result.getSpanEnd(span)
            result.insert(end, "<u/>")
            result.insert(start, "<u>")
            result.removeSpan(span)
        }

        return result.toString()
    }

    /** Carga texto con tags y aplica spans, eliminando las etiquetas */
    fun loadContentWithTags(rawText: String) {
        val spannable = SpannableStringBuilder(rawText)
        applyTagSpans(spannable, "<b>", "<b/>", Typeface.BOLD)
        applyTagSpans(spannable, "<i>", "<i/>", Typeface.ITALIC)
        applyUnderlineSpans(spannable, "<u>", "<u/>")
        editText.text = spannable
    }

    private fun applyTagSpans(
        s: SpannableStringBuilder,
        openTag: String,
        closeTag: String,
        style: Int
    ) {
        val regex = Regex("$openTag([\\s\\S]*?)$closeTag")
        regex.findAll(s).forEach { match ->
            val innerStart = match.range.first + openTag.length
            val innerEnd = match.range.last + 1 - closeTag.length
            if (innerStart < innerEnd) {
                s.setSpan(StyleSpan(style), innerStart, innerEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            s.delete(match.range.last + 1 - closeTag.length, match.range.last + 1)
            s.delete(match.range.first, match.range.first + openTag.length)
        }
    }

    private fun applyUnderlineSpans(
        s: SpannableStringBuilder,
        openTag: String,
        closeTag: String
    ) {
        val regex = Regex("$openTag([\\s\\S]*?)$closeTag")
        regex.findAll(s).forEach { match ->
            val innerStart = match.range.first + openTag.length
            val innerEnd = match.range.last + 1 - closeTag.length
            if (innerStart < innerEnd) {
                s.setSpan(UnderlineSpan(), innerStart, innerEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            s.delete(match.range.last + 1 - closeTag.length, match.range.last + 1)
            s.delete(match.range.first, match.range.first + openTag.length)
        }
    }
}