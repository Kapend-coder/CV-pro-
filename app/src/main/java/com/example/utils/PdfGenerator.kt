package com.example.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.example.data.CVEntity
import com.example.ui.theme.CVLayoutStyle
import com.example.ui.theme.CVModelRegistry
import java.io.File
import java.io.FileOutputStream

object PdfGenerator {

    private const val PAGE_WIDTH = 595 // A4 standard width (pt)
    private const val PAGE_HEIGHT = 842 // A4 standard height (pt)

    fun buildCVPdfDocument(
        context: Context,
        cv: CVEntity,
        isPremium: Boolean,
        isPro: Boolean,
        layoutStyle: CVLayoutStyle = CVModelRegistry.getTheme(cv.selectedModelId).layoutStyle
    ): PdfDocument {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val theme = CVModelRegistry.getTheme(cv.selectedModelId)
        PdfCVLayouts.renderCVPage(context, canvas, cv, theme, layoutStyle)

        if (!isPremium && !isPro) {
            drawWatermark(canvas, "Généré avec CV Pro - Version Gratuite - Passez Premium pour enlever")
        }

        document.finishPage(page)
        return document
    }

    fun writeCVPdf(
        context: Context,
        cv: CVEntity,
        isPremium: Boolean,
        isPro: Boolean,
        outputStream: java.io.OutputStream,
        layoutStyle: CVLayoutStyle = CVModelRegistry.getTheme(cv.selectedModelId).layoutStyle
    ) {
        val document = buildCVPdfDocument(context, cv, isPremium, isPro, layoutStyle)
        document.writeTo(outputStream)
        outputStream.flush()
        document.close()
    }

    fun generateCVPdf(
        context: Context,
        cv: CVEntity,
        isPremium: Boolean,
        isPro: Boolean,
        layoutStyle: CVLayoutStyle = CVModelRegistry.getTheme(cv.selectedModelId).layoutStyle
    ): File {
        val document = buildCVPdfDocument(context, cv, isPremium, isPro, layoutStyle)
        val cleanNom = cv.nom.ifBlank { "VOTRE NOM" }
        val outputDir = getOutputDir(context)
        val sanitizedNom = cleanNom.replace("[^a-zA-Z0-9]".toRegex(), "_")
        val outFile = File(outputDir, "CV_${sanitizedNom}.pdf")
        val fos = FileOutputStream(outFile)
        document.writeTo(fos)
        fos.flush()
        fos.close()
        document.close()
        return outFile
    }

    fun buildLettrePdfDocument(
        context: Context,
        cv: CVEntity,
        lettreTexte: String,
        isPro: Boolean
    ): PdfDocument {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply { isAntiAlias = true }
        val theme = com.example.ui.theme.CVModelRegistry.getTheme(cv.selectedModelId)
        val primaryColor = theme.primaryAndroid
        val secondaryColor = theme.secondaryAndroid
        val accentColor = theme.accentAndroid
        val textDark = Color.rgb(30, 41, 59)
        val white = Color.WHITE

        // Clean background
        paint.color = white
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), paint)

        val cleanNom = cv.nom.ifBlank { "CANDIDAT" }
        val subHeader = listOf(cv.tel, cv.email, cv.adresse)
            .filter { it.isNotBlank() }
            .joinToString("  •  ")

        if (theme.layoutStyle == CVLayoutStyle.CONGOLESE_CLASSIC) {
            paint.color = primaryColor
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 19f
            canvas.drawText(cleanNom.uppercase(), 45f, 48f, paint)

            if (subHeader.isNotBlank()) {
                paint.color = Color.rgb(51, 65, 85)
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 9.5f
                canvas.drawText(subHeader, 45f, 68f, paint)
            }
            paint.color = primaryColor
            paint.strokeWidth = 1.5f
            canvas.drawLine(45f, 82f, PAGE_WIDTH - 45f, 82f, paint)
        } else {
            paint.color = primaryColor
            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 95f, paint)

            paint.color = accentColor
            canvas.drawRect(0f, 92f, PAGE_WIDTH.toFloat(), 95f, paint)

            paint.color = white
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 20f
            canvas.drawText(cleanNom.uppercase(), 40f, 42f, paint)

            if (subHeader.isNotBlank()) {
                paint.color = Color.rgb(220, 235, 255)
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 9.5f
                canvas.drawText(subHeader, 40f, 68f, paint)
            }
        }

        // Letter Body Content
        var currY = 135f
        val marginX = 45f
        val textWidth = PAGE_WIDTH - 2 * marginX

        // Body text rendering
        paint.color = textDark
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

        val paragraphs = lettreTexte.split("\n\n")
        for (para in paragraphs) {
            val lines = para.split("\n")
            for (line in lines) {
                if (line.trim().startsWith("Objet :") || line.trim().startsWith("Objet:")) {
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    paint.color = primaryColor
                    currY = drawWrappedText(canvas, line.trim(), marginX, currY, textWidth, paint, 14f)
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    paint.color = textDark
                } else if (line.contains("Kolwezi, le") || line.contains(", le")) {
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                    val w = paint.measureText(line.trim())
                    canvas.drawText(line.trim(), PAGE_WIDTH - marginX - w, currY, paint)
                    currY += 15f
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                } else {
                    currY = drawWrappedText(canvas, line.trim(), marginX, currY, textWidth, paint, 14f)
                }
            }
            currY += 8f
        }

        // Filigrane si gratuit ou non pro
        if (!isPro) {
            drawWatermark(canvas, "Version Gratuite - Abonnement Pack Pro requis pour enlever le filigrane")
        }

        document.finishPage(page)
        return document
    }

    fun writeLettrePdf(
        context: Context,
        cv: CVEntity,
        lettreTexte: String,
        isPro: Boolean,
        outputStream: java.io.OutputStream
    ) {
        val document = buildLettrePdfDocument(context, cv, lettreTexte, isPro)
        document.writeTo(outputStream)
        outputStream.flush()
        document.close()
    }

    fun generateLettrePdf(
        context: Context,
        cv: CVEntity,
        entreprise: String,
        poste: String,
        ville: String,
        lettreTexte: String,
        isPro: Boolean
    ): File {
        val document = buildLettrePdfDocument(context, cv, lettreTexte, isPro)
        val cleanNom = cv.nom.ifBlank { "CANDIDAT" }
        val outputDir = getOutputDir(context)
        val sanitizedNom = cleanNom.replace("[^a-zA-Z0-9]".toRegex(), "_")
        val outFile = File(outputDir, "Lettre_Motivation_${sanitizedNom}.pdf")
        val fos = FileOutputStream(outFile)
        document.writeTo(fos)
        fos.flush()
        fos.close()
        document.close()
        return outFile
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ): Float {
        var currentY = startY
        val words = text.split(" ")
        var currentLine = StringBuilder()

        for (word in words) {
            val candidate = if (currentLine.isEmpty()) word else "${currentLine} $word"
            if (paint.measureText(candidate) <= maxWidth) {
                currentLine = StringBuilder(candidate)
            } else {
                if (currentLine.isNotEmpty()) {
                    canvas.drawText(currentLine.toString(), x, currentY, paint)
                    currentY += lineHeight
                }
                currentLine = StringBuilder(word)
            }
        }
        if (currentLine.isNotEmpty()) {
            canvas.drawText(currentLine.toString(), x, currentY, paint)
            currentY += lineHeight
        }
        return currentY
    }

    private fun drawWatermark(canvas: Canvas, watermarkText: String) {
        val paint = Paint().apply {
            isAntiAlias = true
            color = Color.rgb(71, 85, 105)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textWidth = paint.measureText(watermarkText)
        val x = (PAGE_WIDTH - textWidth) / 2f
        val y = PAGE_HEIGHT - 20f

        // Draw light background bar
        val bgPaint = Paint().apply {
            color = Color.argb(230, 241, 245, 249)
            style = Paint.Style.FILL
        }
        canvas.drawRect(x - 10f, y - 12f, x + textWidth + 10f, y + 4f, bgPaint)
        canvas.drawText(watermarkText, x, y, paint)
    }

    fun getOutputDir(context: Context): File {
        val downloadDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "CVPro")
        if (!downloadDir.exists()) {
            downloadDir.mkdirs()
        }
        return downloadDir
    }
}
