package com.example.biblikalearn.ui.study.adapter

import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.StudySection
import com.example.biblikalearn.ui.study.PDF.StudyPdfGenerator
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

class SectionsAdapter(
    private val onEdit: (StudySection) -> Unit,
    private val onDelete: (StudySection) -> Unit
) : ListAdapter<StudySection, SectionsAdapter.SectionViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SectionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_section, parent, false)
        return SectionViewHolder(view)
    }

    override fun onBindViewHolder(holder: SectionViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class SectionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.textSectionTitle)
        private val content: TextView = itemView.findViewById(R.id.textSectionContent)
        private val btnEdit: ImageButton = itemView.findViewById(R.id.btnEditSection)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteSection)
        private val backgroundActions: LinearLayout =
            itemView.findViewById(R.id.backgroundActionsSide)
        private val foreground: LinearLayout = itemView.findViewById(R.id.foregroundCard)
        private val date: TextView = itemView.findViewById(R.id.textSectionDate)
        private val tags: TextView = itemView.findViewById(R.id.textSectionTags)

        // Header
        private val headerCard: LinearLayout = itemView.findViewById(R.id.foregroundCardHeader)
        private val headerTitle: TextView = itemView.findViewById(R.id.studyTitle)
        private val headerContent: TextView = itemView.findViewById(R.id.stutySubtitleContent)
        private val headerIndex: TextView = itemView.findViewById(R.id.textIndexes)

        init {

            itemView.setOnLongClickListener {
                val section = getItem(bindingAdapterPosition)
                if (section.id == -1) {
                 /*
                    createStudyPdf(
                        itemView.context,
                        headerTitle.text.toString(),
                        headerContent.text.toString(),
                        date.text.toString(),
                        tags.text.toString(),
                        currentList.filter { it.id != -1 }
                    )
                  */

                    val generator = StudyPdfGenerator(
                        itemView.context,
                        headerTitle.text.toString(),
                        headerContent.text.toString(),
                        date.text.toString(),
                        tags.text.toString(),
                        currentList.filter { it.id != -1 }
                    )
                    generator.generate()

                    Toast.makeText(
                        itemView.context, "PDF se guardo en descargas",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnLongClickListener true
                }

                backgroundActions.visibility = View.VISIBLE
                val maxTranslation = dpToPx(itemView.context, 70)
                if (foreground.translationX == 0f) {
                    foreground.animate().translationX(-maxTranslation).setDuration(200).start()
                } else {
                    backgroundActions.visibility = View.GONE
                    foreground.animate().translationX(0f).setDuration(200).start()
                }
                true
            }


        }

        private fun dpToPx(context: Context, dp: Int): Float {
            return dp * context.resources.displayMetrics.density
        }

        fun bind(section: StudySection, position: Int) {
            if (section.id == -1) {
                headerCard.visibility = View.VISIBLE
                foreground.visibility = View.GONE

                headerTitle.text = section.title ?: ""
                headerContent.text = section.content ?: ""

                val builder = StringBuilder()
                var counter = 1
                for (item in currentList) {
                    if (item.id != -1) {
                        builder.append("${counter}............ ${item.title}\n\n")
                        counter++
                    }
                }
                headerIndex.text = builder.toString().trimEnd()

                btnEdit.visibility = View.GONE
                btnDelete.visibility = View.GONE
            } else {
                headerCard.visibility = View.GONE
                foreground.visibility = View.VISIBLE

                title.text = section.title ?: ""
                content.text = section.content ?: ""

                btnEdit.visibility = View.VISIBLE
                btnDelete.visibility = View.VISIBLE
                btnEdit.setOnClickListener { onEdit(section) }
                btnDelete.setOnClickListener {
                    AlertDialog.Builder(itemView.context)
                        .setTitle("Eliminar sección")
                        .setMessage("¿Estás seguro de que querés borrar esta sección?")
                        .setPositiveButton("Sí") { _, _ -> onDelete(section) }
                        .setNegativeButton("Cancelar", null)
                        .show()
                }
            }
        }
    }
    private fun wrapTextLines(
        text: String,
        paint: Paint,
        maxWidth: Float
    ): List<String> {
        val lines = mutableListOf<String>()
        val words = text.split(" ")
        val sb = StringBuilder()
        var currentWidth = 0f

        for (word in words) {
            val wordWidth = paint.measureText("$word ")
            if (currentWidth + wordWidth > maxWidth) {
                lines.add(sb.toString().trim())
                sb.clear()
                sb.append(word).append(" ")
                currentWidth = wordWidth
            } else {
                sb.append(word).append(" ")
                currentWidth += wordWidth
            }
        }

        if (sb.isNotEmpty()) {
            lines.add(sb.toString().trim())
        }

        return lines
    }

    fun createStudyPdf(
        context: Context,
        studyTitle: String,
        studyDescription: String,
        studyDate: String,
        studyTags: String,
        sections: List<StudySection>
    ) {
        // 🔹 Declaración de fuentes y color
        val fontSerif: Typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        val fontCinzelExtraBold: Typeface = ResourcesCompat.getFont(context, R.font.cinzel_extrabold)!!
        val fontCinzelMedium: Typeface = ResourcesCompat.getFont(context, R.font.cinzel_medium)!!
        val studyColor: Int = Color.BLACK

        val pdfDocument = PdfDocument()
        val paint = Paint().apply {
            typeface = fontSerif
            isAntiAlias = true
            color = studyColor
            textSkewX = 0f
        }

        val margin = 40f; val bottomMargin = 40f; var pageNumber = 1
        val calendar = Calendar.getInstance()
        val formattedDate = "${calendar.get(Calendar.DAY_OF_MONTH)}/${calendar.get(Calendar.MONTH)+1}/${calendar.get(Calendar.YEAR)}"
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas
        val pageWidth = pageInfo.pageWidth.toFloat(); val pageHeight = pageInfo.pageHeight.toFloat(); val maxWidth = pageWidth - (margin*2)

        // Portada
        paint.textSize = 14f; paint.isFakeBoldText = false
        canvas.drawText(formattedDate, margin, 50f, paint)
        paint.textSize = 28f; paint.isFakeBoldText = true; paint.typeface = fontCinzelExtraBold
        var yPos = pageHeight/2 - 60f
        wrapTextLines(studyTitle, paint, maxWidth).forEach { line -> canvas.drawText(line, margin, yPos, paint); yPos += 35f }
        paint.textSize = 20f; paint.isFakeBoldText = false; paint.typeface = fontSerif
        wrapTextLines(studyDescription, paint, maxWidth).forEach { line -> canvas.drawText(line, margin, yPos, paint); yPos += 28f }
        paint.textSize = 16f
        wrapTextLines(studyTags, paint, maxWidth).forEach { line -> canvas.drawText(line, margin, yPos, paint); yPos += 24f }

        val iconDrawable = ContextCompat.getDrawable(context, R.drawable.biblika)
        val iconSize = 200; val iconLeft = ((pageWidth - iconSize) / 2).toInt(); val iconTop = (pageHeight - 260).toInt()
        val iconRight = iconLeft + iconSize; val iconBottom = iconTop + iconSize
        iconDrawable?.setBounds(iconLeft, iconTop, iconRight, iconBottom); iconDrawable?.draw(canvas)
        paint.textSize = 14f; paint.isFakeBoldText = true
        val logoText = "Biblika.com"; val textX = (pageWidth - paint.measureText(logoText)) / 2; val textY = iconBottom + 10f
        canvas.drawText(logoText, textX, textY, paint)
        pdfDocument.finishPage(page)

        // Secciones
        val sectionIndex = mutableListOf<Pair<String, Int>>()
        for (section in sections) {
            val secPageInfo = PdfDocument.PageInfo.Builder(595, 842, ++pageNumber).create()
            var secPage = pdfDocument.startPage(secPageInfo)
            var secCanvas = secPage.canvas
            val maxSecWidth = secPageInfo.pageWidth.toFloat() - (margin*2); var secY = margin + 200f
            sectionIndex.add(Pair(section.title ?: "", pageNumber))
            paint.textSize = 20f; paint.isFakeBoldText = true; paint.typeface = fontCinzelMedium
            wrapTextLines(section.title ?: "", paint, maxSecWidth).forEach { line -> secCanvas.drawText(line, margin, secY, paint); secY += 30f }
            secY += 30f
            paint.textSize = 14f; paint.isFakeBoldText = false; paint.typeface = fontSerif
            section.content?.split("\n")?.forEach { paragraph ->
                for (line in wrapTextLines(paragraph, paint, maxSecWidth)) {
                    if (secY + 20f > secPageInfo.pageHeight - bottomMargin) {
                        val pageLabel = "$pageNumber"; val textWidth = paint.measureText(pageLabel)
                        val xPos = (secPageInfo.pageWidth - textWidth)/2; val yPos = secPageInfo.pageHeight - 20f
                        paint.textSize = 12f; paint.isFakeBoldText = false
                        secCanvas.drawText(pageLabel, xPos, yPos, paint)
                        pdfDocument.finishPage(secPage)
                        val newPageInfo = PdfDocument.PageInfo.Builder(595, 842, ++pageNumber).create()
                        secPage = pdfDocument.startPage(newPageInfo); secCanvas = secPage.canvas
                        paint.textSize = 14f; paint.isFakeBoldText = false; paint.typeface = fontSerif; secY = 60f
                    }
                    secCanvas.drawText(line, margin, secY, paint); secY += 24f // 🔹 separación ajustada
                }
                secY += 10f // 🔹 margen entre párrafos
            }
            val pageLabel = "$pageNumber"; val textWidth = paint.measureText(pageLabel)
            val xPos = (secPageInfo.pageWidth - textWidth)/2; val yPos = secPageInfo.pageHeight - 20f
            paint.textSize = 12f; paint.isFakeBoldText = false
            secCanvas.drawText(pageLabel, xPos, yPos, paint)
            pdfDocument.finishPage(secPage)
        }

        // Índice
        val indexPageInfo = PdfDocument.PageInfo.Builder(595, 842, ++pageNumber).create()
        val indexPage = pdfDocument.startPage(indexPageInfo); val indexCanvas = indexPage.canvas; var indexY = 50f
        paint.textSize = 18f; paint.isFakeBoldText = true; paint.typeface = fontSerif
        indexCanvas.drawText("Índice de secciones", margin, indexY, paint); indexY += 30f
        paint.textSize = 14f; paint.isFakeBoldText = false
        sectionIndex.forEach { (title, startPage) ->
            wrapTextLines("$title .......... pág. $startPage", paint, pageWidth - (margin*2)).forEach { line ->
                indexCanvas.drawText(line, margin, indexY, paint); indexY += 20f
            }
        }
        pdfDocument.finishPage(indexPage)

        val safeTitle = studyTitle.replace("[^a-zA-Z0-9_\\- ]".toRegex(), "_"); val fileName = "$safeTitle.pdf"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            context.contentResolver.insert(MediaStore.Files.getContentUri("external"), contentValues)?.let {
                context.contentResolver.openOutputStream(it)?.use { output -> pdfDocument.writeTo(output) }
            }
        } else {
            val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            pdfDocument.writeTo(FileOutputStream(File(downloads, fileName)))
        }
        pdfDocument.close()
    }




    class DiffCallback : DiffUtil.ItemCallback<StudySection>() {
        override fun areItemsTheSame(oldItem: StudySection, newItem: StudySection) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: StudySection, newItem: StudySection) =
            oldItem == newItem
    }


}
