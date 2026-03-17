package com.example.biblikalearn.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.Study
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date

class StudiesAdapter(
    private val onClick: (Study) -> Unit,
    private val onEdit: (Study) -> Unit,
    private val onDelete: (Study) -> Unit
) : ListAdapter<Study, StudiesAdapter.StudyViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_study, parent, false)
        return StudyViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudyViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class StudyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.textTitle)
        private val description: TextView = itemView.findViewById(R.id.textDescription)
        private val tags: TextView = itemView.findViewById(R.id.textTags)
        private val date: TextView = itemView.findViewById(R.id.textDate)
        private val btnEdit: ImageButton = itemView.findViewById(R.id.btnEditStudy)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteStudy)
        private val foreground: LinearLayout = itemView.findViewById(R.id.foregroundCard)
        private val backgroundActionsSide: View = itemView.findViewById(R.id.backgroundActionsSide)

        fun bind(study: Study) {
            title.text = study.title
            description.text = study.description ?: ""
            tags.text = ""
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val formattedDate = dateFormat.format(Date(study.createdAt))
            date.text = formattedDate

            itemView.setOnClickListener { onClick(study) }

            itemView.setOnLongClickListener {
                val maxTranslation = dpToPx(itemView.context, 130)
                if (foreground.translationX == 0f) {
                    backgroundActionsSide.visibility = View.VISIBLE
                    foreground.animate()
                        .translationX(-maxTranslation)
                        .setDuration(300)
                        .start()
                } else {
                    foreground.animate()
                        .translationX(0f)
                        .setDuration(300)
                        .start()
                    itemView.postDelayed({
                        backgroundActionsSide.visibility = View.GONE
                    }, 300) // espera 600ms antes de ocultar la botonera
                }
                true
            }


            btnEdit.setOnClickListener { onEdit(study) }
            btnDelete.setOnClickListener {
                AlertDialog.Builder(itemView.context)
                    .setTitle("Eliminar estudio")
                    .setMessage("¿Estás seguro de que querés borrar este estudio?")
                    .setPositiveButton("Sí") { _, _ -> onDelete(study) }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        }

        // Función auxiliar para convertir dp a px
        private fun dpToPx(context: Context, dp: Int): Float {
            return dp * context.resources.displayMetrics.density
        }
    }


    class DiffCallback : DiffUtil.ItemCallback<Study>() {
        override fun areItemsTheSame(oldItem: Study, newItem: Study) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Study, newItem: Study) = oldItem == newItem
    }
}