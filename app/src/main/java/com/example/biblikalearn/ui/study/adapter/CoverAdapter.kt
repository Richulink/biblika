package com.example.biblikalearn.ui.study.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.biblikalearn.R

class CoverAdapter(
    private val covers: List<Int>,
    private val currentSelectedIndex: Int,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<CoverAdapter.CoverViewHolder>() {

    inner class CoverViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.coverImage)
        val selectedBorder: View = view.findViewById(R.id.selectedBorder)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CoverViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cover, parent, false)
        return CoverViewHolder(view)
    }

    override fun onBindViewHolder(holder: CoverViewHolder, position: Int) {

        Glide.with(holder.view.context)
            .load(covers[position])
            .into(holder.image)

        // =========================
        // ✔ FIX: comparar posición real
        // =========================
        val isSelected = position == currentSelectedIndex

        holder.selectedBorder.visibility =
            if (isSelected) View.VISIBLE else View.GONE

        holder.view.setOnClickListener {
            onClick(position)
        }
    }

    override fun getItemCount() = covers.size
}