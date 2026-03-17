package com.example.biblikalearn.ui.learn.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.example.biblikalearn.databinding.ItemLearnBinding
import com.example.biblikalearn.ui.data.ItemWithLevel
import jp.wasabeef.glide.transformations.BlurTransformation

class LearnPagerAdapter(
    private val items: List<ItemWithLevel>,
    private val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<LearnPagerAdapter.LearnViewHolder>() {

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

            /*
            Glide.with(holder.binding.root.context)
            .load(item.imageRes)
            .into(holder.binding.itemImage)

            Glide.with(holder.binding.root.context)
            .load(item.imageRes)
            .apply(RequestOptions.bitmapTransform(CropCircleTransformation()))
            .into(holder.binding.itemImageCircle)
             */

        Glide.with(holder.binding.root.context)
            .load(item.imageRes)
            .apply(RequestOptions.bitmapTransform(BlurTransformation(70)))
            .into(holder.binding.itemImage)

        Glide.with(holder.binding.root.context)
            .load(item.imageRes)
            .into(holder.binding.itemImageCircle)



        // ✅ Cambiar texto del botón según el nivel
        if (itemWithLevel.currentLevel > 1) {
            holder.binding.selectButton.text = "Continuar"
        } else {
            holder.binding.selectButton.text = "Empezar"
        }

        // ✅ Click en el botón dispara el callback
        holder.binding.selectButton.setOnClickListener {
            onItemClick(item.id)
        }
    }

    override fun getItemCount(): Int = items.size
}

