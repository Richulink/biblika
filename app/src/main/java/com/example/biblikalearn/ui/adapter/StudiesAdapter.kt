package com.example.biblikalearn.ui.adapter

import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.text.Spannable
import android.text.SpannableString
import android.text.format.DateUtils
import android.text.style.ForegroundColorSpan
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.core.view.forEach
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.Study
import com.example.biblikalearn.ui.db.BibleRepository
import com.example.biblikalearn.ui.study.adapter.TasksAdapter
import com.example.biblikalearn.ui.study.data.Task
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import java.util.concurrent.TimeUnit

class StudiesAdapter(
    private val onClick: (Study) -> Unit,
    private val onEdit: (Study) -> Unit,
    private val onDelete: (Study) -> Unit,
    private val onDeleteTask: (Task) -> Unit,
    private val onToggleTask: (Task, Boolean) -> Unit,
    private val repository: BibleRepository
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
        private val tags: TextView = itemView.findViewById(R.id.textTags)
        private val date: TextView = itemView.findViewById(R.id.textDate)
        private val sectionsCount: TextView = itemView.findViewById(R.id.textSectionsCount)
        private val btnEdit: ImageButton = itemView.findViewById(R.id.btnEditStudy)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteStudy)
        // private val btnAddTask: LinearLayout = itemView.findViewById(R.id.btnAddTask)
        private val foreground: LinearLayout = itemView.findViewById(R.id.foregroundCard)
        private val backgroundActionsSide: View = itemView.findViewById(R.id.backgroundActionsSide)
        private val tasksRecycler: RecyclerView = itemView.findViewById(R.id.recyclerTasks)
        private val btnMore: ImageButton = itemView.findViewById(R.id.btnMore)

        private var tasksAdapter: TasksAdapter? = null

        fun bind(study: Study) {
            title.text = study.title
            tags.text = study.tags ?: ""

            date.text = formatRelativeTime(study.createdAt)

            // Mostrar cantidad de secciones solo si hay al menos una
            val count = repository.getSectionCount(study.id)
            if (count > 0) {
                sectionsCount.visibility = View.VISIBLE
                sectionsCount.text = " •  $count secciones"
            } else {
                sectionsCount.visibility = View.GONE
            }

            foreground.setOnClickListener { onClick(study) }



            btnEdit.setOnClickListener { onEdit(study) }
            btnDelete.setOnClickListener {
                AlertDialog.Builder(itemView.context)
                    .setTitle("Eliminar estudio")
                    .setMessage("¿Estás seguro de que querés borrar este estudio?")
                    .setPositiveButton("Sí") { _, _ -> onDelete(study) }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }

            tasksAdapter = TasksAdapter(
                onDelete = { task ->
                    onDeleteTask(task)
                    val updatedTasks = repository.getTasksForStudy(task.studyId)
                    tasksAdapter?.submitList(updatedTasks)
                },
                onToggle = { task, isChecked ->
                    onToggleTask(task, isChecked)
                    val updatedTasks = repository.getTasksForStudy(task.studyId)
                    tasksAdapter?.submitList(updatedTasks)
                }
            )

            tasksRecycler.layoutManager = LinearLayoutManager(itemView.context)
            tasksRecycler.adapter = tasksAdapter

// Crear DividerItemDecoration con orientación vertical
            val divider = DividerItemDecoration(itemView.context, LinearLayoutManager.VERTICAL)

// Asignar el drawable personalizado (res/drawable/divider.xml)
            ContextCompat.getDrawable(itemView.context, R.drawable.divider)?.let { drawable ->
                divider.setDrawable(drawable)
            }

// Agregarlo al RecyclerView
            tasksRecycler.addItemDecoration(divider)


            val tasks = repository.getTasksForStudy(study.id)
            tasksAdapter?.submitList(tasks)

            btnMore.setOnClickListener { view ->

                val popup = PopupMenu(view.context, view)
                popup.menuInflater.inflate(R.menu.menu_study, popup.menu)

                val theme = view.context.theme

// Texto
                val textValue = TypedValue()
                theme.resolveAttribute(R.attr.text_2, textValue, true)
                val textColor = textValue.data

                popup.menu.forEach { menuItem ->
                    val spannable = SpannableString(menuItem.title)
                    spannable.setSpan(
                        ForegroundColorSpan(textColor),
                        0, spannable.length,
                        Spannable.SPAN_INCLUSIVE_INCLUSIVE
                    )
                    menuItem.title = spannable
                }

                popup.setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.action_add_task -> {
                            val input = EditText(itemView.context).apply { hint = "Título de la tarea" }
                            AlertDialog.Builder(itemView.context)
                                .setTitle("Nueva tarea")
                                .setView(input)
                                .setPositiveButton("Crear") { _, _ ->
                                    val title = input.text.toString().trim()
                                    if (title.isNotEmpty()) {
                                        repository.addTask(study.id, title)
                                        val updatedTasks = repository.getTasksForStudy(study.id)
                                        tasksAdapter?.submitList(updatedTasks)
                                    }
                                }
                                .setNegativeButton("Cancelar", null)
                                .show()
                            true
                        }
                        R.id.action_edit -> {
                            onEdit(study)
                            true
                        }
                        R.id.action_delete -> {
                            val dialogView = LayoutInflater.from(itemView.context)
                                .inflate(R.layout.dialog_delete_study, null)

                            AlertDialog.Builder(itemView.context)
                                .setTitle("Eliminar estudio")
                                .setView(dialogView)
                                .setPositiveButton("Sí") { _, _ ->
                                    val checkBox = dialogView.findViewById<CheckBox>(R.id.checkAlsoDeleteTasks)
                                    onDelete(study) // acá podés usar el estado del checkbox
                                }
                                .setNegativeButton("Cancelar", null)
                                .show()

                            true
                        }
                        else -> false
                    }
                }
                popup.show()
            }


        }

        private fun dpToPx(context: Context, dp: Int): Float {
            return dp * context.resources.displayMetrics.density
        }

        private fun formatRelativeTime(timestamp: Long): String {
            val diffMillis = System.currentTimeMillis() - timestamp
            val diffDays = TimeUnit.MILLISECONDS.toDays(diffMillis)

            return when {
                diffDays == 0L -> "Hoy"
                diffDays == 1L -> "Hace un día"
                diffDays < 7L -> "Hace $diffDays días"
                diffDays < 14L -> "Hace una semana"
                diffDays < 21L -> "Hace dos semanas"
                diffDays < 28L -> "Hace tres semanas"
                diffDays < 35L -> "Hace cuatro semanas"
                diffDays < 60L -> "Hace un mes"
                diffDays < 90L -> "Hace dos meses"
                diffDays < 120L -> "Hace tres meses"
                diffDays < 365L -> "Hace ${diffDays / 30} meses"
                diffDays < 730L -> "Hace un año"
                else -> "Hace ${diffDays / 365} años"
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Study>() {
        override fun areItemsTheSame(oldItem: Study, newItem: Study) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Study, newItem: Study) = oldItem == newItem
    }
}




/*
           itemView.setOnLongClickListener {
               val maxTranslation = dpToPx(itemView.context, 130)
               if (foreground.translationX == 0f) {
                   backgroundActionsSide.visibility = View.VISIBLE
                   foreground.animate().translationX(-maxTranslation).setDuration(300).start()
               } else {
                   foreground.animate().translationX(0f).setDuration(300).start()
                   itemView.postDelayed({ backgroundActionsSide.visibility = View.GONE }, 300)
               }
               true
           }
            */