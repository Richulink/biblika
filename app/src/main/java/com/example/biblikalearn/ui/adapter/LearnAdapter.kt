package com.example.biblikalearn.ui.adapter

import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.biblikalearn.databinding.ItemLearnBinding
import com.example.biblikalearn.ui.data.ItemWithLevel

class LearnAdapter(
    private val items: List<ItemWithLevel>,
    private val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<LearnAdapter.LearnViewHolder>() {

    inner class LearnViewHolder(val binding: ItemLearnBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LearnViewHolder {
        val binding = ItemLearnBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LearnViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LearnViewHolder, position: Int) {
        val itemWithLevel = items[position]
        val item = itemWithLevel.learnItem

        holder.binding.itemTitle.text = item.title
        holder.binding.itemDescription.text = item.description
        holder.binding.itemLevel.text = "${itemWithLevel.currentLevel}/${itemWithLevel.maxLevel}"

        Glide.with(holder.binding.root.context)
            .load(item.imageRes)
            .into(holder.binding.itemImage)

        // Animación al presionar y soltar + navegación
        holder.binding.root.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start()
                    true
                }
                MotionEvent.ACTION_UP -> {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(100)
                        .withEndAction { onItemClick(item.id) }
                        .start()
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                    true
                }
                else -> false
            }
        }
    }

    override fun getItemCount(): Int = items.size
}
