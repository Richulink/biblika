package com.example.biblikalearn.ui.courses.adapter

import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.CourseItem
import com.example.biblikalearn.ui.data.CourseState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CourseAdapter(
    private val onStudentsClick: (CourseItem) -> Unit,
    private val onStudiesClick: (CourseItem) -> Unit,
    private val onDeleteClick: (CourseItem) -> Unit
) : RecyclerView.Adapter<CourseAdapter.ViewHolder>() {

    private val items = mutableListOf<CourseItem>()

    fun submitList(data: List<CourseItem>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }

    fun removeItem(item: CourseItem) {
        val index = items.indexOf(item)
        if (index != -1) {
            items.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.txtTitle)
        val group: TextView = view.findViewById(R.id.txtGroup)

        val students: TextView = view.findViewById(R.id.txtStudents)
        val studies: TextView = view.findViewById(R.id.txtStudies)

        val txtStart: TextView = view.findViewById(R.id.txtStart)

        val tvPendiente: TextView = view.findViewById(R.id.tvPendiente)
        val tvActivo: TextView = view.findViewById(R.id.tvActivo)
        val tvFinalizado: TextView = view.findViewById(R.id.tvFinalizado)
        val tvSinFijar: TextView = view.findViewById(R.id.tvSinFijar)

        val btnStudents: LinearLayout = view.findViewById(R.id.btnStudents)
        val btnStudies: LinearLayout = view.findViewById(R.id.btnStudies)

        val btnMenu: ImageView = view.findViewById(R.id.btnMenu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_course, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.title.text = item.courseTitle
        holder.group.text = item.groupName ?: "Sin programación"

        holder.txtStart.text = "${item.startFormatted} — ${item.endFormatted}"

        holder.students.text = "${item.studentsCount} estudiantes"
        holder.studies.text = "${item.studiesCount} secciones"

        // estados
        holder.tvPendiente.visibility = View.GONE
        holder.tvActivo.visibility = View.GONE
        holder.tvFinalizado.visibility = View.GONE
        holder.tvSinFijar.visibility = View.GONE

        when (item.state) {
            CourseState.PENDIENTE -> holder.tvPendiente.visibility = View.VISIBLE
            CourseState.ACTIVO -> holder.tvActivo.visibility = View.VISIBLE
            CourseState.FINALIZADO -> holder.tvFinalizado.visibility = View.VISIBLE
            CourseState.SIN_FIJAR -> holder.tvSinFijar.visibility = View.VISIBLE
        }

        holder.btnStudents.setOnClickListener {
            item.groupId?.let { onStudentsClick(item) }
        }

        holder.btnStudies.setOnClickListener {
            item.groupId?.let { onStudiesClick(item) }
        }

        holder.btnMenu.setOnClickListener {
            showPopupMenu(it, item)
        }
    }

    override fun getItemCount(): Int = items.size

    private fun showPopupMenu(view: View, item: CourseItem) {
        val popup = PopupMenu(view.context, view)
        popup.menu.add("Eliminar curso")

        popup.setOnMenuItemClickListener {
            if (it.title == "Eliminar curso") {
                onDeleteClick(item)
                true
            } else false
        }

        popup.show()
    }
}