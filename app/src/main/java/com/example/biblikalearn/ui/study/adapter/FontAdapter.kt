package com.example.biblikalearn.ui.study.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R

class FontAdapter(
    private val fonts: List<Int>,
    private var currentSelectedIndex: Int,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<FontAdapter.FontViewHolder>() {

    inner class FontViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(R.id.textFontPreview)
        val container: View = view
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FontViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_font, parent, false)

        return FontViewHolder(view)
    }

    override fun onBindViewHolder(holder: FontViewHolder, position: Int) {

        val context = holder.view.context

        // =========================
        // FUENTE
        // =========================
        val typeface = ResourcesCompat.getFont(
            context,
            fonts[position]
        )

        holder.text.typeface = typeface

        // UI (solo visual)
        holder.text.text = "Titulo del estudio ${position + 1}"

        // =========================
        // ESTADO SELECCIONADO
        // =========================
        val isSelected = position == currentSelectedIndex

        holder.container.alpha = if (isSelected) 1f else 0.4f
        holder.container.scaleX = if (isSelected) 1.08f else 1f
        holder.container.scaleY = if (isSelected) 1.08f else 1f

        holder.container.setBackgroundResource(
            if (isSelected) R.drawable.cover_selected_border
            else android.R.color.transparent
        )

        // =========================
        // CLICK
        // =========================
        holder.view.setOnClickListener {

            val selectedIndex = holder.adapterPosition

            if (selectedIndex == RecyclerView.NO_POSITION) return@setOnClickListener

            currentSelectedIndex = selectedIndex
            notifyDataSetChanged()

            // 🔥 AQUÍ VA EL LOG
            Log.d(
                "TEST_FONT",
                "CLICK UI = ${selectedIndex + 1} / INDEX REAL = $selectedIndex"
            )

            onClick(selectedIndex)
        }
    }

    override fun getItemCount(): Int = fonts.size

    // =========================
    // ACTUALIZACIÓN EXTERNA
    // =========================
    fun updateSelected(index: Int) {
        currentSelectedIndex = index
        notifyDataSetChanged()
    }
}