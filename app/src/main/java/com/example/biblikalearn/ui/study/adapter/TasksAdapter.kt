package com.example.biblikalearn.ui.study.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.study.data.Task
import com.google.android.material.textview.MaterialTextView

class TasksAdapter(
    private val onDelete: (Task) -> Unit,
    private val onToggle: (Task, Boolean) -> Unit
) : ListAdapter<Task, TasksAdapter.TaskViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val checkBox: CheckBox = itemView.findViewById(R.id.checkTask)
        private val title: MaterialTextView = itemView.findViewById(R.id.textTaskTitle)

        fun bind(task: Task) {
            title.text = task.title
            checkBox.isChecked = task.completed

            checkBox.setOnCheckedChangeListener { _, isChecked ->
                onToggle(task, isChecked)
            }

            itemView.setOnLongClickListener {
                AlertDialog.Builder(itemView.context)
                    .setTitle("Eliminar tarea")
                    .setMessage("¿Querés borrar esta tarea?")
                    .setPositiveButton("Sí") { _, _ -> onDelete(task) }
                    .setNegativeButton("Cancelar", null)
                    .show()
                true
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Task, newItem: Task) = oldItem == newItem
    }
}