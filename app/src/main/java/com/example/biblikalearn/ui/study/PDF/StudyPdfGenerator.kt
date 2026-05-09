package com.example.biblikalearn.ui.study.PDF

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.PathParser
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.StudySection
import com.example.biblikalearn.ui.study.data.CoverManager
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

class StudyPdfGenerator(
    private val context: Context,
    private val studyTitle: String,
    private val studyDescription: String,
    private val studyDate: String,
    private val studyTags: String,
    private val studyImageCover: Int?,
    private val studyFontIndex: Int?,
    private val studyFontSize: String?,
    private val sections: List<StudySection>
) {

    // =========================
    // FUENTES
    // =========================

    private val fontCaveatBold: Typeface =
        ResourcesCompat.getFont(context, R.font.caveat_bold)!!

    private val fontCinzelExtraBold: Typeface =
        ResourcesCompat.getFont(context, R.font.cinzel_extrabold)!!

    private val fontCinzelMedium: Typeface =
        ResourcesCompat.getFont(context, R.font.cinzel_medium)!!

    private val fontSerif: Typeface =
        Typeface.create(Typeface.SERIF, Typeface.NORMAL)

    private val studyColor = Color.BLACK

    // =========================
    // HELPERS
    // =========================

    private fun getTitleTypeface(): Typeface {
        return when (studyFontIndex ?: 0) {

            0 -> fontCinzelExtraBold
            1 -> fontCaveatBold
            2 -> Typeface.DEFAULT_BOLD
            3 -> Typeface.SANS_SERIF
            4 -> Typeface.MONOSPACE

            else -> fontCinzelExtraBold
        }
    }

    private fun getTitleSize(): Float {

        return when (studyFontSize ?: "medium") {

            "small" -> 58f
            "medium" -> 76f
            "large" -> 92f

            else -> 76f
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

    private fun createPaint(): Paint {

        return Paint().apply {

            typeface = fontSerif

            isAntiAlias = true

            color = studyColor

            textSkewX = 0f
        }
    }

    // =========================
    // GENERATE
    // =========================

    fun generate() {

        val pdfDocument = PdfDocument()

        val paint = createPaint()

        val margin = 40f
        val bottomMargin = 40f

        var pageNumber = 1

        val pageInfo =
            PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()

        var page = pdfDocument.startPage(pageInfo)

        var canvas = page.canvas

        val pageWidth = pageInfo.pageWidth.toFloat()

        val pageHeight = pageInfo.pageHeight.toFloat()

        val maxWidth = pageWidth - (margin * 2)

        drawCover(
            canvas = canvas,
            paint = paint,
            pageInfo = pageInfo,
            pageHeight = pageHeight
        )

        pdfDocument.finishPage(page)

        // =========================
        // SECCIONES
        // =========================

        pageNumber++

        val firstSecPageInfo =
            PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()

        var secPage = pdfDocument.startPage(firstSecPageInfo)

        var secCanvas = secPage.canvas

        var secY = margin + 80f

        val sectionIndex = mutableListOf<Pair<String, Int>>()

        val result = drawSections(
            pdfDocument = pdfDocument,
            paint = paint,
            sections = sections,
            sectionIndex = sectionIndex,
            margin = margin,
            bottomMargin = bottomMargin,
            pageWidth = pageWidth,
            pageHeight = pageHeight,
            maxWidth = maxWidth,
            secPage = secPage,
            secCanvas = secCanvas,
            secYStart = secY,
            pageNumberStart = pageNumber
        )

        secPage = result.page
        pageNumber = result.pageNumber

        pdfDocument.finishPage(secPage)

        // =========================
        // ÍNDICE
        // =========================

        drawIndex(
            pdfDocument = pdfDocument,
            paint = paint,
            sectionIndex = sectionIndex,
            margin = margin,
            pageWidth = pageWidth,
            pageNumber = pageNumber
        )

        // =========================
        // GUARDAR
        // =========================

        saveAndOpen(pdfDocument)
    }

    // =========================
    // COVER
    // =========================

    private fun drawCover(
        canvas: Canvas,
        paint: Paint,
        pageInfo: PdfDocument.PageInfo,
        pageHeight: Float
    ) {
        val pageWidth = pageInfo.pageWidth.toFloat()
        val centerX = pageWidth / 2f

        // =========================
        // FONDO
        // =========================

        val coverIndex = studyImageCover ?: 0

        val drawableRes = CoverManager.getDrawableRes(coverIndex)

        val bitmap = BitmapFactory.decodeResource(
            context.resources,
            drawableRes
        )

        canvas.drawBitmap(
            bitmap,
            null,
            Rect(0, 0, pageWidth.toInt(), pageHeight.toInt()),
            null
        )

        // =========================
        // ESTADO AISLADO DEL PAINT (CLAVE)
        // =========================

        val localPaint = Paint(paint).apply {
            isAntiAlias = true
            isUnderlineText = false
            textSkewX = 0f
        }

        val textColor = if (coverIndex >= 13) Color.WHITE else Color.BLACK
        localPaint.color = textColor

        // =========================
        // FONT DINÁMICA (RECONOCE CAMBIOS)
        // =========================

        localPaint.typeface = when (studyFontIndex ?: 0) {
            0 -> fontCinzelExtraBold
            1 -> fontCaveatBold
            2 -> Typeface.DEFAULT_BOLD
            3 -> Typeface.SANS_SERIF
            4 -> Typeface.MONOSPACE
            else -> fontCinzelExtraBold
        }

        localPaint.textSize = when (studyFontSize ?: "medium") {
            "small" -> 58f
            "medium" -> 76f
            "large" -> 92f
            else -> 76f
        }

        localPaint.letterSpacing =
            if (studyFontIndex == 1) 0f else 0.05f

        localPaint.isFakeBoldText = false

        // =========================
        // TÍTULO
        // =========================

        val titleLines = wrapTextLines(
            studyTitle,
            localPaint,
            pageWidth - 160f
        )

        val titleBlockHeight =
            titleLines.size * (localPaint.textSize + 8f)

        var yPos = (pageHeight / 2f) - (titleBlockHeight / 2f)

        titleLines.forEach { line ->

            val textWidth = localPaint.measureText(line)

            canvas.drawText(
                line,
                centerX - (textWidth / 2f),
                yPos,
                localPaint
            )

            yPos += localPaint.textSize + 8f
        }

        // =========================
        // LINEA
        // =========================

        yPos += 6f

        localPaint.strokeWidth = 1.5f

        canvas.drawLine(
            centerX - 70f,
            yPos,
            centerX + 70f,
            yPos,
            localPaint
        )

        // =========================
        // DESCRIPCIÓN
        // =========================

        yPos += 28f

        localPaint.textSize = 18f
        localPaint.typeface = fontSerif
        localPaint.letterSpacing = 0f

        wrapTextLines(
            studyDescription,
            localPaint,
            pageWidth - 200f
        ).forEach { line ->

            val textWidth = localPaint.measureText(line)

            canvas.drawText(
                line,
                centerX - (textWidth / 2f),
                yPos,
                localPaint
            )

            yPos += 22f
        }

        // =========================
        // TAGS
        // =========================

        yPos += 20f

        localPaint.textSize = 16f
        localPaint.typeface = Typeface.create(fontSerif, Typeface.ITALIC)

        val tagsWidth = localPaint.measureText(studyTags)

        canvas.drawText(
            studyTags,
            centerX - (tagsWidth / 2f),
            yPos,
            localPaint
        )

        // =========================
        // LOGO
        // =========================

        val circleRadius = 27f
        val circleCenterY = pageHeight - 80f

        val circlePaint = Paint().apply {
            isAntiAlias = true
            color = Color.WHITE
            style = Paint.Style.FILL
        }

        canvas.drawCircle(centerX, circleCenterY, circleRadius, circlePaint)

        val strokePaint = Paint().apply {
            isAntiAlias = true
            color = Color.LTGRAY
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }

        canvas.drawCircle(centerX, circleCenterY, circleRadius, strokePaint)

        val iconSize = 60f
        val iconTop = circleCenterY - (iconSize / 2f)

        drawBiblikaIcon(canvas, pageInfo, iconTop, iconSize)
    }

    // =========================
    // SECTIONS
    // =========================

    private fun drawSections(
        pdfDocument: PdfDocument,
        paint: Paint,
        sections: List<StudySection>,
        sectionIndex: MutableList<Pair<String, Int>>,
        margin: Float,
        bottomMargin: Float,
        pageWidth: Float,
        pageHeight: Float,
        maxWidth: Float,
        secPage: PdfDocument.Page,
        secCanvas: Canvas,
        secYStart: Float,
        pageNumberStart: Int
    ): SectionResult {

        var page = secPage
        var canvas = secCanvas
        var y = secYStart
        var pageNumber = pageNumberStart

        for (section in sections) {

            sectionIndex.add(
                Pair(
                    section.title ?: "",
                    pageNumber
                )
            )

            // =========================
            // TITLE
            // =========================

            paint.textSize = 18f

            paint.isFakeBoldText = true

            paint.typeface = fontCinzelMedium

            wrapTextLines(
                section.title ?: "",
                paint,
                maxWidth
            ).forEach {

                if (y + 30f > pageHeight - bottomMargin) {

                    pdfDocument.finishPage(page)

                    pageNumber++

                    val newPageInfo =
                        PdfDocument.PageInfo.Builder(
                            595,
                            842,
                            pageNumber
                        ).create()

                    page = pdfDocument.startPage(newPageInfo)

                    canvas = page.canvas

                    y = margin + 80f
                }

                val textWidth =
                    paint.measureText(it)

                val xPos =
                    (pageWidth - textWidth) / 2f

                canvas.drawText(
                    it,
                    xPos,
                    y,
                    paint
                )

                y += 30f
            }

            y += 30f

            // =========================
            // CONTENT
            // =========================

            paint.textSize = 12f

            paint.isFakeBoldText = false

            paint.typeface = fontSerif

            val fragments =
                parseParagraphWithTags(
                    section.content ?: ""
                )

            var xPos = margin

            for (fragment in fragments) {

                paint.typeface = when {

                    fragment.bold && fragment.italic ->
                        Typeface.create(
                            fontSerif,
                            Typeface.BOLD_ITALIC
                        )

                    fragment.bold ->
                        Typeface.create(
                            fontSerif,
                            Typeface.BOLD
                        )

                    fragment.italic ->
                        Typeface.create(
                            fontSerif,
                            Typeface.ITALIC
                        )

                    else -> fontSerif
                }

                paint.isUnderlineText =
                    fragment.underline

                val lines =
                    fragment.text.split("\n")

                for ((i, line) in lines.withIndex()) {

                    val words = line.split(" ")

                    for (word in words) {

                        val wordWidth =
                            paint.measureText("$word ")

                        if (xPos + wordWidth > margin + maxWidth) {

                            y += 20f

                            xPos = margin
                        }

                        if (y + 24f > pageHeight - bottomMargin) {

                            val pageLabel = "$pageNumber"

                            val textWidth =
                                paint.measureText(pageLabel)

                            val centerX =
                                (pageWidth - textWidth) / 2f

                            canvas.drawText(
                                pageLabel,
                                centerX,
                                pageHeight - 20f,
                                paint
                            )

                            pdfDocument.finishPage(page)

                            pageNumber++

                            val newPageInfo =
                                PdfDocument.PageInfo.Builder(
                                    595,
                                    842,
                                    pageNumber
                                ).create()

                            page = pdfDocument.startPage(newPageInfo)

                            canvas = page.canvas

                            y = margin + 60f

                            xPos = margin
                        }

                        canvas.drawText(
                            "$word ",
                            xPos,
                            y,
                            paint
                        )

                        xPos += wordWidth
                    }

                    if (i < lines.lastIndex) {

                        y += 20f

                        xPos = margin
                    }
                }
            }

            y += 20f
        }

        return SectionResult(
            page,
            canvas,
            y,
            pageNumber
        )
    }

    // =========================
    // TAG PARSER
    // =========================

    private fun parseParagraphWithTags(
        paragraph: String
    ): List<StyledFragment> {

        val fragments =
            mutableListOf<StyledFragment>()

        val regex =
            Regex("(<b>|<i>|<u>|<b/>|<i/>|<u/>)")

        val tokens =
            regex.split(paragraph)

        val matches =
            regex.findAll(paragraph)
                .map { it.value }
                .toList()

        var bold = false
        var italic = false
        var underline = false

        for ((index, token) in tokens.withIndex()) {

            if (token.isNotEmpty()) {

                fragments.add(
                    StyledFragment(
                        token,
                        bold,
                        italic,
                        underline
                    )
                )
            }

            if (index < matches.size) {

                when (matches[index]) {

                    "<b>" -> bold = true
                    "<b/>" -> bold = false

                    "<i>" -> italic = true
                    "<i/>" -> italic = false

                    "<u>" -> underline = true
                    "<u/>" -> underline = false
                }
            }
        }

        return fragments
    }

    data class StyledFragment(
        val text: String,
        val bold: Boolean = false,
        val italic: Boolean = false,
        val underline: Boolean = false
    )

    // =========================
    // INDEX
    // =========================

    private fun drawIndex(
        pdfDocument: PdfDocument,
        paint: Paint,
        sectionIndex: List<Pair<String, Int>>,
        margin: Float,
        pageWidth: Float,
        pageNumber: Int
    ) {

        val indexPageInfo =
            PdfDocument.PageInfo.Builder(
                595,
                842,
                pageNumber + 1
            ).create()

        val page =
            pdfDocument.startPage(indexPageInfo)

        val canvas = page.canvas

        var y = 50f

        paint.textSize = 18f

        paint.isFakeBoldText = true

        paint.typeface = fontSerif

        canvas.drawText(
            "Índice",
            margin,
            y,
            paint
        )

        y += 30f

        paint.textSize = 14f

        paint.isFakeBoldText = false

        sectionIndex.forEach { (title, pageNum) ->

            wrapTextLines(
                "pág. $pageNum $title .......... ",
                paint,
                pageWidth - (margin * 2)
            ).forEach {

                canvas.drawText(
                    it,
                    margin,
                    y,
                    paint
                )

                y += 20f
            }
        }

        pdfDocument.finishPage(page)
    }

    // =========================
    // SAVE
    // =========================

    private fun saveAndOpen(
        pdfDocument: PdfDocument
    ) {

        val safeTitle =
            studyTitle.replace(
                "[^a-zA-Z0-9_\\- ]".toRegex(),
                "_"
            )

        val fileName = "$safeTitle.pdf"

        var uri: Uri? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            val values = ContentValues().apply {

                put(
                    MediaStore.MediaColumns.DISPLAY_NAME,
                    fileName
                )

                put(
                    MediaStore.MediaColumns.MIME_TYPE,
                    "application/pdf"
                )

                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS
                )
            }

            uri =
                context.contentResolver.insert(
                    MediaStore.Files.getContentUri("external"),
                    values
                )

            uri?.let {

                context.contentResolver
                    .openOutputStream(it)
                    ?.use { out ->

                        pdfDocument.writeTo(out)
                    }
            }

        } else {

            val file = File(
                Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS
                ),
                fileName
            )

            uri = Uri.fromFile(file)

            pdfDocument.writeTo(
                FileOutputStream(file)
            )
        }

        pdfDocument.close()

        uri?.let {

            val intent = Intent(Intent.ACTION_VIEW).apply {

                setDataAndType(
                    it,
                    "application/pdf"
                )

                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }

            context.startActivity(intent)
        }
    }

    // =========================
    // RESULT
    // =========================

    private data class SectionResult(
        val page: PdfDocument.Page,
        val canvas: Canvas,
        val yPos: Float,
        val pageNumber: Int
    )

    // =========================
    // ICON
    // =========================



    private fun drawBiblikaIcon(
        canvas: Canvas,
        pageInfo: PdfDocument.PageInfo,
        iconTop: Float,
        iconSize: Float
    ) {
        val paintIcon = Paint().apply {
            style = Paint.Style.FILL
            color = Color.BLACK // por defecto negro
            isAntiAlias = true
        }

        val iconX = (pageInfo.pageWidth - iconSize) / 2f
        val scaleX = iconSize / 1000f
        val scaleY = iconSize / 1000f

        canvas.save()
        canvas.translate(iconX, iconTop)
        canvas.scale(scaleX, scaleY)

        val path1 = PathParser.createPathFromPathData(
            "M307.8,499.9c0.6,17.1 4.9,33.1 13.4,47.9c-12.9,-43.8 -7.5,-84.9 17.5,-122.7c-0.3,9.9 -1.6,20.3 -0.7,30.5c0.9,10.1 4,20.1 6.7,30c-8.4,-57.5 17.8,-98.6 62.4,-129.5c-8.9,13.9 -13.4,28.2 -14.8,43.5c1.1,-2.9 2.2,-5.9 3.4,-8.7c12.2,-27.2 32.9,-46.3 58.2,-61c22.3,-12.9 46.7,-20.1 71.7,-25.4c1.1,-0.2 2.3,-0 4,-0c-15.2,12.6 -25.4,28 -31.9,45.6c6,-7.7 11.7,-16 18.5,-23.5c15.3,-17 35.4,-25.1 57.5,-29.2c23.2,-4.4 46.5,-8.5 68.8,-16.9c16.4,-6.2 31.6,-14.2 42.3,-28.6c3.4,-4.6 5.9,-9.8 8.6,-14.2c4.4,41.1 -19.8,90 -69.7,106.7c20.3,-3.3 38.2,-11.7 54.3,-25.2c-2.7,5.4 -5.1,11.1 -8.3,16.3c-13.1,21.3 -31.2,36.7 -55.6,43.3c-10.5,2.8 -21.5,4.1 -32.3,4.7c-14.3,0.8 -28.6,0.2 -43,0.2c-2.3,0 -4.6,0 -6.9,0.4c29.7,1.7 59.2,9.1 90.5,3.1c-4.2,2.7 -7.5,4.9 -10.9,6.9c-3.4,2 -7,3.8 -10.5,5.6c-18.6,9.3 -38.5,13.7 -58.8,17c-32.3,5.4 -64.2,12.6 -94.1,26.9c-2.1,1 -4.1,2.1 -5.9,3.6c28.7,-11.1 58.7,-15.1 90.1,-19c-27.9,17.4 -54.5,34.5 -81.6,50.8c-12.5,7.5 -26.1,13 -39,20c-7.1,3.9 -13.5,9 -20.2,13.6c-0.7,0.5 -1.2,1.4 -1.5,2.3c18.5,-13.2 40.5,-18.1 61.9,-26.9c-14.4,17.8 -32.4,29.4 -50.7,40.7c-9.1,5.6 -17.1,13 -25.6,19.7c-1.1,0.9 -1.9,2.1 -2.6,3.6c13.9,-12.2 29.4,-20.2 48.1,-21.3c-24.5,11.7 -41.9,30.7 -56.2,53.2c9.2,-10.9 19.8,-19.6 34.5,-22.1c-27.3,17.4 -41.5,41.9 -41.7,74.6c-0.9,-8.7 -2.4,-17.5 -2.7,-26.2c-2.2,-59.4 18.9,-110.5 56.9,-155c40.6,-47.5 92.2,-79.4 149.7,-102.7c21.8,-8.8 43.8,-17.2 63.8,-29.8c1.8,-1.1 3.6,-2.3 5,-4.2c-2.7,1.4 -5.2,3.1 -8,4.2c-16.5,6.4 -32.8,12.9 -49.5,18.8c-37.9,13.4 -76.1,26.1 -111.2,46c-47.5,26.8 -86.4,62.3 -110.9,111.9c-11.8,23.9 -19.1,49.3 -21.8,75.9c-2.5,25 -0.9,49.6 5.6,74.1C310.2,621 291.2,565.3 307.8,499.9z"
        )
        canvas.drawPath(path1, paintIcon)

        val path2 = PathParser.createPathFromPathData(
            "M445.2,742.8c9.1,-3.8 18.2,-7.6 27.3,-11.3c31,-12.3 62.5,-23.8 93.1,-37.2c21.5,-9.4 39,-24.2 47.7,-47.1c5.7,-15.2 6.5,-30.9 2.2,-46.5c-4.6,-16.7 -16,-27.3 -33.1,-29.8c-30.8,-4.6 -59.6,2.2 -86.2,18.4c1.2,-0.2 2.3,-0.5 3.8,-0.8c0.1,1.9 0.2,3.6 0.2,5.2c-0.1,24.7 0.1,49.3 -0.6,74c-0.4,16.1 -6.8,30.4 -17.8,42.2c-18.9,20.4 -42.6,32.2 -70.1,38c4.5,-5 8.9,-9.3 12.5,-14.2c7.7,-10.5 11.3,-22.6 11.4,-35.4c0.3,-58.7 0.2,-117.3 0.1,-176c-0,-4.3 1.1,-7.3 4.1,-10.5c18,-19 38.1,-35.5 60,-51.1c0,2.1 0,3.5 0,4.9c-0,31.8 -0.1,63.7 0.1,95.5c0,5 -0.9,8.6 -5.9,10.5c-1.8,0.7 -3.3,2 -5.1,3.2c0.4,0.3 0.7,0.7 0.8,0.6c21.6,-10.5 43.4,-20.6 64.7,-31.6c19.6,-10.1 33.9,-25.5 40.7,-46.9c3.5,-11.1 3.6,-22.5 0.5,-33.9c-3.9,-14.3 -15.4,-24 -30.5,-25.3c-9.4,-0.8 -18.8,-1 -28.3,-1.5c10.2,-6.6 21.3,-11.9 33.6,-14c21.2,-3.7 42,-3.2 61.2,8.1c20.1,11.9 30.1,29.9 28.7,53.1c-1.2,20.5 -11.4,36.7 -28.2,48.7c-14.9,10.7 -31.4,17.3 -49.2,21.5c6.9,0 13.9,-0.2 20.8,0c15.6,0.5 31.1,2 45.8,8c22,8.9 34.8,28.2 35.2,51.9c0.5,34.5 -15.8,59.8 -42.5,79.6c-23.4,17.5 -50.2,27.5 -78.4,33.3c-22.7,4.6 -45.7,7.8 -68.6,11.2c-16.5,2.4 -33.2,4.1 -49.8,6.1C445.3,743.3 445.3,743.1 445.2,742.8z"
        )
        canvas.drawPath(path2, paintIcon)

        val path3 =
            PathParser.createPathFromPathData("M510,369.9c-11.3,6.8 -22.6,13.5 -33.8,20.6c-46.6,29.6 -84.9,67 -109,117.6c-14.4,30.2 -21.2,62 -19.5,95.4c1.1,21.2 6.1,41.6 14.3,61.1c0.9,2.1 1.7,4.3 2.6,6.6c-5.2,2.7 -10.3,5.3 -16.1,8.2c-1.9,-8 -3.8,-15.8 -5.5,-23.6c-5.9,-26.5 -7.5,-53.4 -5.2,-80.3c2.9,-33.1 13.6,-63.9 31.4,-92.1c23.9,-38 56.7,-66.8 94.7,-89.8c14,-8.5 28.8,-15.5 43.3,-23.2c0.8,-0.4 1.7,-0.6 2.6,-0.9C509.9,369.7 510,369.8 510,369.9z")
        canvas.drawPath(path3, paintIcon)

        val path4 =
            PathParser.createPathFromPathData("M355.6,692.1c5.6,-2.4 10.9,-4.6 15.3,-6.5c7.3,9 13.4,18.3 21.4,25.5c6.4,5.7 7.6,12.1 8.4,19.6c1.2,11 2.9,22 4.3,32.9c0.4,3.2 0.8,6.5 1.2,10.3c-0.8,-0.6 -1.4,-0.8 -1.4,-1.1c-3.5,-14.4 -13.2,-24.3 -25.4,-31.2c-9.2,-5.2 -13.9,-12.1 -16,-22.1C361.5,710.5 358.4,701.6 355.6,692.1zM383.8,728.6c1.5,2 3.4,4.4 5.1,7c1.9,2.9 3.5,5.9 5.2,8.8c-0.5,-3.9 -2,-7.3 -3.1,-10.8c-0.8,-2.6 -0.8,-5.4 -1.4,-8.1c-0.3,-1.2 -1.1,-2.4 -1.9,-3.4c-2.1,-2.4 -4.4,-4.7 -6.5,-7.1c-1.7,-2 -3.2,-4.2 -4.8,-6.3c-0.2,0.1 -0.3,0.3 -0.5,0.4C378.5,715.5 381.1,721.9 383.8,728.6z")
        canvas.drawPath(path4, paintIcon)

        canvas.restore()
    }
}


/*


  private fun drawTitleNormal(
        canvas: Canvas,
        paint: Paint,
        margin: Float,
        maxWidth: Float,
        yStart: Float
    ): Float {

        var yPos = yStart

        paint.textSize = 28f
        paint.isFakeBoldText = true
        paint.typeface = fontCinzelExtraBold

        wrapTextLines(studyTitle, paint, maxWidth - 40f).forEach {
            canvas.drawText(it, margin + 20f, yPos, paint)
            yPos += 35f
        }

        return yPos
    }
    
    
    
    
    
    
    
        // texto centrado
          var textY = boxTop + padding + lineHeight - 10f

        titleLines.forEach { line ->
            val textWidth = paint.measureText(line)
            val textX = boxLeft + (boxWidth - textWidth) / 2
            canvas.drawText(line, textX, textY, paint)
            textY += lineHeight
        }

        yPos = boxBottom + 50f
    */


// rectángulo
/*
 val rectPaint = Paint().apply {
     style = Paint.Style.STROKE
     strokeWidth = 1.5f
     color = studyColor
     isAntiAlias = true
 }
   canvas.drawRoundRect(boxLeft, boxTop, boxRight, boxBottom, 20f, 20f, rectPaint)
 */

/*
private fun drawPlumaIcon(canvas: Canvas, pageInfo: PdfDocument.PageInfo, posY: Float) {
        val paintIcon = Paint().apply {
            style = Paint.Style.FILL
            color = Color.BLACK // por defecto negro
            isAntiAlias = true
        }

        val iconSize = 100f
        val iconX = (pageInfo.pageWidth - iconSize) / 2f
        val iconY = posY - iconSize - 20f // centrado arriba del título

        // Escalar según viewport original del vector (37.58 x 38)
        val scaleX = iconSize / 37.58f
        val scaleY = iconSize / 38f

        canvas.save()
        canvas.translate(iconX, iconY)
        canvas.scale(scaleX, scaleY)

        val path1 = PathParser.createPathFromPathData(
            "M11.3,17.07a3.82,3.82 0,0 0,0.51 1.83,5.33 5.33,0 0,1 0.67,-4.69 11.16,11.16 0,0 0,0 1.16,5.79 5.79,0 0,0 0.26,1.15A4.86,4.86 0,0 1,15.1 11.57a3.48,3.48 0,0 0,-0.57 1.66c0,-0.11 0.08,-0.22 0.13,-0.33a5.13,5.13 0,0 1,2.23 -2.33,8.87 8.87,0 0,1 2.74,-1h0.15a4,4 0,0 0,-1.22 1.74c0.23,-0.29 0.45,-0.61 0.71,-0.9a3.77,3.77 0,0 1,2.2 -1.12,14.84 14.84,0 0,0 2.63,-0.64 3.48,3.48 0,0 0,1.62 -1.1A5.09,5.09 0,0 0,26.04 7a3.93,3.93 0,0 1,-2.66 4.08,4.22 4.22,0 0,0 2.07,-1c-0.1,0.21 -0.19,0.43 -0.31,0.63a3.59,3.59 0,0 1,-2.13 1.65,5.71 5.71,0 0,1 -1.24,0.18c-0.54,0 -1.09,0 -1.64,0a1.23,1.23 0,0 0,-0.27 0,13.3 13.3,0 0,0 3.46,0.12c-0.16,0.1 -0.28,0.19 -0.41,0.26l-0.4,0.22A8.06,8.06 0,0 1,20.22 13.88a13.25,13.25 0,0 0,-3.6 1,1.09 1.09,0 0,0 -0.23,0.14 14.12,14.12 0,0 1,3.45 -0.73c-1.07,0.67 -2.09,1.32 -3.12,1.94 -0.48,0.29 -1,0.5 -1.49,0.77a8.13,8.13 0,0 0,-0.78 0.52,0.2 0.2,0 0,0 -0.06,0.09 11.18,11.18 0,0 1,2.37 -1,7.4 7.4,0 0,1 -1.94,1.56 11.57,11.57 0,0 0,-1 0.75,0.5 0.5,0 0,0 -0.1,0.14 3,3 0,0 1,1.84 -0.82,5.34 5.34,0 0,0 -2.15,2 2.25,2.25 0,0 1,1.32 -0.85A3.23,3.23 0,0 0,13.22 22.29c0,-0.34 -0.09,-0.67 -0.11,-1a8.43,8.43 0,0 1,2.18 -5.92,14.47 14.47,0 0,1 5.73,-3.93 15.91,15.91 0,0 0,2.44 -1.14,1 1,0 0,0 0.19,-0.16c-0.11,0 -0.2,0.12 -0.31,0.16L21.43,11A25.48,25.48 0,0 0,17.22 12.77a10,10 0,0 0,-4.24 4.28A8.57,8.57 0,0 0,12.09 20a8,8 0,0 0,0.22 2.83A6.5,6.5 0,0 1,11.3 17.07Z"
        )
        canvas.drawPath(path1, paintIcon)

        val path2 = PathParser.createPathFromPathData(
            "M19.03,12.09l-1.29,0.79a10.84,10.84 0,0 0,-4.17 4.5A7.44,7.44 0,0 0,12.83 21a7,7 0,0 0,0.54 2.34,1.86 1.86,0 0,1 0.1,0.25l-0.61,0.31c-0.07,-0.3 -0.15,-0.6 -0.21,-0.9A9.9,9.9 0,0 1,12.45 20a7.87,7.87 0,0 1,1.2 -3.53A10.71,10.71 0,0 1,17.27 13c0.54,-0.32 1.1,-0.59 1.66,-0.89l0.1,0Z"
        )
        canvas.drawPath(path2, paintIcon)

        val path3 =
            PathParser.createPathFromPathData("M13.13,24.42l0.58,-0.25a10.11,10.11 0,0 0,0.82 1,1 1,0 0,1 0.32,0.75c0,0.42 0.11,0.84 0.17,1.26 0,0.12 0,0.24 0,0.39l-0.05,0a1.9,1.9 0,0 0,-1 -1.19,1.2 1.2,0 0,1 -0.62,-0.85C13.35,25.12 13.22,24.78 13.13,24.42ZM14.22,25.81c0,0.08 0.13,0.17 0.19,0.27l0.2,0.34A2.9,2.9 0,0 0,14.48 26c0,-0.1 0,-0.2 0,-0.3a0.29,0.29 0,0 0,-0.08 -0.13c-0.08,-0.1 -0.17,-0.18 -0.25,-0.28l-0.18,-0.24 0,0Z")
        canvas.drawPath(path3, paintIcon)

        canvas.restore()
    }
 */

/*
section.content?.split("\n")?.forEach { paragraph ->   // 👉 Divide el contenido de la sección en párrafos usando el salto de línea como separador.
    for (line in wrapTextLines(paragraph, paint, maxWidth)) {   // 👉 Para cada párrafo, lo envuelve en varias líneas si excede el ancho máximo permitido.

        if (y + 24f > pageHeight - bottomMargin) {   // 👉 Verifica si al dibujar la siguiente línea se pasaría del límite inferior de la página.

            val pageLabel = "$pageNumber"   // 👉 Prepara el número de página como texto.
            val textWidth = paint.measureText(pageLabel)   // 👉 Calcula el ancho del número de página.
            val xPos = (pageWidth - textWidth) / 2   // 👉 Centra horizontalmente el número de página.

            canvas.drawText(pageLabel, xPos, pageHeight - 20f, paint)   // 👉 Dibuja el número de página al pie.

            pdfDocument.finishPage(page)   // 👉 Finaliza la página actual.
            pageNumber++   // 👉 Incrementa el contador de páginas.

            val newPageInfo =
                PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()   // 👉 Crea la info de la nueva página.
            page = pdfDocument.startPage(newPageInfo)   // 👉 Inicia la nueva página.
            canvas = page.canvas   // 👉 Obtiene el canvas de la nueva página.

            y = margin + 80f   // 👉 Reinicia la posición vertical para empezar a dibujar en la nueva página.
        }

        canvas.drawText(line, margin, y, paint)   // 👉 Dibuja la línea de texto en la posición actual.
        y += 18f   // 👉 Avanza la posición vertical: este es el ESPACIO ENTRE LÍNEA Y LÍNEA DEL CONTENIDO.
    }
}
 */