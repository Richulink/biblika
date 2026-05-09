package com.example.biblikalearn.ui.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.Study
import com.example.biblikalearn.ui.db.BibleRepository
import com.example.biblikalearn.ui.study.adapter.SectionChipAdapter
import com.example.biblikalearn.ui.study.adapter.TasksAdapter
import com.example.biblikalearn.ui.study.data.CoverManager
import com.example.biblikalearn.ui.study.data.Task
import com.example.biblikalearn.ui.study.sheeties.CoverBottomSheet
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
        private val textTitleOverlay: TextView = itemView.findViewById(R.id.textTitleOverlay)
        private val textDescription: TextView = itemView.findViewById(R.id.textDescriptionOverlay)
        private val date: TextView = itemView.findViewById(R.id.textDate)
        private val sectionsCount: TextView = itemView.findViewById(R.id.textSectionsCount)
        private val btnMore: ImageButton = itemView.findViewById(R.id.btnMore)
        private val foreground: LinearLayout = itemView.findViewById(R.id.foregroundCard)
        private val tasksRecycler: RecyclerView = itemView.findViewById(R.id.recyclerTasks)
        private val coverImage: ImageView = itemView.findViewById(R.id.coverImage)

        private var tasksAdapter: TasksAdapter? = null

        fun bind(study: Study) {

            // =========================
            // TEXTOS
            // =========================
            title.text = study.title
            textTitleOverlay.text = study.title
            textDescription.text = study.description ?: ""
            date.text = formatRelativeTime(study.createdAt)

            // =========================
            // LOG DEBUG
            // =========================
            Log.d(
                "STUDY_BIND_DEBUG",
                """
                id=${study.id}
                fontIndex=${study.fontIndex}
                imageCover=${study.imageCover}
                fontSize=${study.fontSize}
                """.trimIndent()
            )

            // =========================
            // COVER IMAGE
            // =========================
            val coverIndex = study.imageCover
            val drawableRes = CoverManager.getDrawableRes(coverIndex)

            Glide.with(itemView.context)
                .load(drawableRes)
                .placeholder(R.drawable.acua_variante5)
                .into(coverImage)

            // =========================
            // DETECTAR SOLID (COLOR UI)
            // =========================
            val resName = try {
                itemView.context.resources.getResourceEntryName(drawableRes)
            } catch (e: Exception) {
                ""
            }

            val isSolid = resName.startsWith("solid")

            Log.d(
                "COVER_STYLE_DEBUG",
                "studyId=${study.id} resName=$resName isSolid=$isSolid"
            )

            if (isSolid) {

                textTitleOverlay.setTextColor(
                    ContextCompat.getColor(itemView.context, android.R.color.white)
                )

                textDescription.setTextColor(
                    ContextCompat.getColor(itemView.context, android.R.color.white)
                )

            } else {

                textTitleOverlay.setTextColor(
                    ContextCompat.getColor(itemView.context, R.color.text_3_light)
                )

                textDescription.setTextColor(
                    ContextCompat.getColor(itemView.context, R.color.text_3_light)
                )
            }

            // =========================
            // APLICAR FUENTE
            // =========================
            val fontRes = CoverManager.fonts.getOrNull(study.fontIndex)

            if (fontRes != null) {
                val typeface = ResourcesCompat.getFont(itemView.context, fontRes)
                textTitleOverlay.typeface = typeface

                Log.d(
                    "FONT_APPLY",
                    "studyId=${study.id} fontIndex=${study.fontIndex} OK"
                )
            }

            // =========================
            // CLICK COVER
            // =========================
            coverImage.setOnClickListener {

                Log.d(
                    "STUDY_CLICK_DEBUG",
                    """
                    CLICK:
                    id=${study.id}
                    fontIndex=${study.fontIndex}
                    coverIndex=${study.imageCover}
                    """.trimIndent()
                )

                val fragment = CoverBottomSheet(
                    currentCoverIndex = study.imageCover,
                    currentFontIndex = study.fontIndex,
                    currentFontSize = study.fontSize ?: "medium",

                    onSelect = { selected ->

                        Log.d(
                            "COVER_FLOW",
                            """
                            OUTPUT:
                            studyId=${study.id}
                            coverIndex=${selected.coverIndex}
                            fontIndex=${selected.fontIndex}
                            fontSize=${selected.fontSize}
                            """.trimIndent()
                        )

                        repository.updateStudyCover(
                            studyId = study.id,
                            coverIndex = selected.coverIndex,
                            fontIndex = selected.fontIndex,
                            fontSize = selected.fontSize
                        )

                        val updated = repository.getStudiesByTag("estudios")

                        Log.d(
                            "COVER_FLOW",
                            "REFRESH fontIndexes=${updated.map { it.fontIndex }}"
                        )

                        submitList(updated.toList())
                    },

                    onPreview = null
                )

                fragment.show(
                    (itemView.context as AppCompatActivity)
                        .supportFragmentManager,
                    "CoverBottomSheet"
                )
            }

            // =========================
            // SECCIONES
            // =========================
            val count = repository.getSectionCount(study.id)

            sectionsCount.visibility =
                if (count > 0) View.VISIBLE else View.GONE

            sectionsCount.text =
                if (count > 0) " • $count secciones" else ""

            // =========================
            // CLICK CARD
            // =========================
            foreground.setOnClickListener {
                onClick(study)
            }

            // =========================
            // TASKS
            // =========================
            if (tasksAdapter == null) {

                tasksAdapter = TasksAdapter(
                    onDelete = { task ->
                        onDeleteTask(task)
                        val updated = repository.getTasksForStudy(task.studyId)
                        tasksAdapter?.submitList(updated)
                        updateTasksVisibility(updated)
                    },
                    onToggle = { task, isChecked ->
                        onToggleTask(task, isChecked)
                        val updated = repository.getTasksForStudy(task.studyId)
                        tasksAdapter?.submitList(updated)
                        updateTasksVisibility(updated)
                    }
                )

                tasksRecycler.layoutManager =
                    LinearLayoutManager(itemView.context)

                tasksRecycler.adapter = tasksAdapter
            }

            val tasks = repository.getTasksForStudy(study.id)
            tasksAdapter?.submitList(tasks)
            updateTasksVisibility(tasks)

            // =========================
            // MENU
            // =========================
            btnMore.setOnClickListener { view ->

                val popup = PopupMenu(view.context, view)
                popup.menuInflater.inflate(R.menu.menu_study, popup.menu)

                popup.setOnMenuItemClickListener { item ->

                    when (item.itemId) {

                        R.id.action_add_task -> {

                            val input = EditText(itemView.context)

                            AlertDialog.Builder(itemView.context)
                                .setTitle("Nueva tarea")
                                .setView(input)
                                .setPositiveButton("Crear") { _, _ ->
                                    val text = input.text.toString().trim()
                                    if (text.isNotEmpty()) {
                                        repository.addTask(study.id, text)

                                        val updated =
                                            repository.getTasksForStudy(study.id)

                                        tasksAdapter?.submitList(updated)
                                        updateTasksVisibility(updated)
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
                            onDelete(study)
                            true
                        }

                        else -> false
                    }
                }

                popup.show()
            }
        }

        private fun updateTasksVisibility(tasks: List<Task>) {
            tasksRecycler.visibility =
                if (tasks.isEmpty()) View.GONE else View.VISIBLE
        }

        private fun formatRelativeTime(timestamp: Long): String {
            val diffMillis = System.currentTimeMillis() - timestamp
            val diffDays = TimeUnit.MILLISECONDS.toDays(diffMillis)

            return when {
                diffDays == 0L -> "Hoy"
                diffDays == 1L -> "Hace un día"
                diffDays < 7L -> "Hace $diffDays días"
                diffDays < 30L -> "Hace ${diffDays / 7} semanas"
                diffDays < 365L -> "Hace ${diffDays / 30} meses"
                else -> "Hace ${diffDays / 365} años"
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Study>() {
        override fun areItemsTheSame(oldItem: Study, newItem: Study) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Study, newItem: Study) =
            oldItem == newItem
    }
}
/*
    private val iconStudy: ImageView = itemView.findViewById(R.id.iconStudy)
        private val iconNote: ImageView = itemView.findViewById(R.id.iconNote)

            iconStudy.visibility = if (tagText.contains("estudios")) View.VISIBLE else View.GONE
            iconNote.visibility = if (tagText.contains("notas")) View.VISIBLE else View.GONE
 */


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


/*
  // ------------------------
            // SECCIONES (vertical)
            // ------------------------
            if (sectionsAdapter == null) {
                sectionsAdapter = SectionChipAdapter { section ->
                    section.title?.let { Log.d("SectionClick", it) }
                }

                sectionsRecycler.layoutManager =
                    LinearLayoutManager(itemView.context, LinearLayoutManager.VERTICAL, false)

                sectionsRecycler.adapter = sectionsAdapter
            }

            val sections = repository.getSections(study.id)
            sectionsAdapter?.submitList(sections)
            sectionsRecycler.visibility = if (sections.isEmpty()) View.GONE else View.VISIBLE
 */