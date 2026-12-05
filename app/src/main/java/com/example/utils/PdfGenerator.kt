package com.example.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import com.example.data.CVEntity
import com.example.data.CVJsonHelper
import java.io.File
import java.io.FileOutputStream

object PdfGenerator {

    private const val PAGE_WIDTH = 595 // A4 standard width (pt)
    private const val PAGE_HEIGHT = 842 // A4 standard height (pt)

    fun buildCVPdfDocument(
        context: Context,
        cv: CVEntity,
        isPremium: Boolean,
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
        val sidebarAccentColor = theme.sidebarAccentAndroid
        val lightBlueBg = Color.rgb(
            (Color.red(primaryColor) + 20).coerceAtMost(255),
            (Color.green(primaryColor) + 20).coerceAtMost(255),
            (Color.blue(primaryColor) + 30).coerceAtMost(255)
        )
        val textDark = Color.rgb(30, 41, 59)
        val textMuted = Color.rgb(100, 116, 139)
        val white = Color.WHITE

        // 1. Left Column (35% width = ~208pt)
        val colLeftWidth = 208f
        paint.color = primaryColor
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, colLeftWidth, PAGE_HEIGHT.toFloat(), paint)

        // Subtle dark separation line on right edge of left column
        paint.color = Color.rgb(
            (Color.red(primaryColor) - 15).coerceAtLeast(0),
            (Color.green(primaryColor) - 15).coerceAtLeast(0),
            (Color.blue(primaryColor) - 15).coerceAtLeast(0)
        )
        paint.strokeWidth = 2f
        canvas.drawLine(colLeftWidth, 0f, colLeftWidth, PAGE_HEIGHT.toFloat(), paint)

        // 2. Right Background
        paint.color = white
        paint.style = Paint.Style.FILL
        canvas.drawRect(colLeftWidth, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), paint)

        // 3. Top Header on Right Column (or span top)
        paint.color = primaryColor
        canvas.drawRect(colLeftWidth, 0f, PAGE_WIDTH.toFloat(), 110f, paint)

        // Header accent stripe
        paint.color = accentColor
        canvas.drawRect(colLeftWidth, 107f, PAGE_WIDTH.toFloat(), 110f, paint)

        // User Name in Header
        paint.color = white
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 20f
        val cleanNom = cv.nom.ifBlank { "VOTRE NOM" }
        canvas.drawText(cleanNom.uppercase(), colLeftWidth + 24f, 48f, paint)

        // Title / Poste in Header
        paint.color = Color.rgb(220, 235, 255)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 12f
        val cleanTitre = cv.titre.ifBlank { "Poste recherché" }
        canvas.drawText(cleanTitre, colLeftWidth + 24f, 72f, paint)

        // Left Column Content: Photo + Contact + Skills + Languages
        var leftY = 40f

        if (theme.showPhoto) {
            // Photo circle
            val photoCenterX = colLeftWidth / 2f
            val photoRadius = 38f
            val photoCenterY = leftY + photoRadius

            var photoDrawn = false
            if (cv.photoPath.isNotBlank()) {
                try {
                    val bitmap: Bitmap? = if (cv.photoPath.startsWith("content://") || cv.photoPath.startsWith("file://")) {
                        val input = context.contentResolver.openInputStream(Uri.parse(cv.photoPath))
                        BitmapFactory.decodeStream(input)
                    } else {
                        BitmapFactory.decodeFile(cv.photoPath)
                    }
                    if (bitmap != null) {
                        canvas.save()
                        val path = Path().apply {
                            addCircle(photoCenterX, photoCenterY, photoRadius, Path.Direction.CCW)
                        }
                        canvas.clipPath(path)
                        val srcRect = Rect(0, 0, bitmap.width, bitmap.height)
                        val dstRect = RectF(
                            photoCenterX - photoRadius,
                            photoCenterY - photoRadius,
                            photoCenterX + photoRadius,
                            photoCenterY + photoRadius
                        )
                        canvas.drawBitmap(bitmap, srcRect, dstRect, paint)
                        canvas.restore()
                        photoDrawn = true
                    }
                } catch (_: Exception) {}
            }

            if (!photoDrawn) {
                paint.color = lightBlueBg
                canvas.drawCircle(photoCenterX, photoCenterY, photoRadius, paint)
                paint.color = white
                paint.textSize = 28f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                val initials = cleanNom.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("")
                val initToDraw = if (initials.isNotBlank()) initials else "CV"
                val textBounds = Rect()
                paint.getTextBounds(initToDraw, 0, initToDraw.length, textBounds)
                canvas.drawText(
                    initToDraw,
                    photoCenterX - textBounds.width() / 2f,
                    photoCenterY + textBounds.height() / 2f,
                    paint
                )
            }

            // Photo border
            paint.color = accentColor
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2.5f
            canvas.drawCircle(photoCenterX, photoCenterY, photoRadius, paint)
            paint.style = Paint.Style.FILL

            leftY = photoCenterY + photoRadius + 24f
        } else {
            leftY = 50f
        }

        // Left Section: CONTACT
        leftY = drawLeftSectionTitle(canvas, "CONTACT", leftY, colLeftWidth, sidebarAccentColor)
        paint.color = white
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

        val contacts = listOf(
            "Tél: " + cv.tel.ifBlank { "+243 000 000 000" },
            "Email: " + cv.email.ifBlank { "contact@email.cd" },
            "Adresse: " + cv.adresse.ifBlank { "Kolwezi, RDC" },
            "Né(e) le: " + cv.dateNaissance.ifBlank { "15/05/1998" }
        )

        for (c in contacts) {
            leftY = drawWrappedText(canvas, c, 18f, leftY, colLeftWidth - 36f, paint, 13f)
            leftY += 3f
        }

        leftY += 14f

        // Left Section: COMPÉTENCES
        leftY = drawLeftSectionTitle(canvas, "COMPÉTENCES", leftY, colLeftWidth, sidebarAccentColor)
        val defaultComps = listOf("Développement Mobile", "Gestion de Stock", "Bases de données SQL", "Maintenance Système", "Travail en équipe", "Rigueur & Méthode")
        val skills = CVJsonHelper.parseStringList(cv.competencesJson, defaultComps)
        paint.textSize = 9f
        for (skill in skills.take(8)) {
            paint.color = sidebarAccentColor
            canvas.drawCircle(22f, leftY - 3f, 2.5f, paint)
            paint.color = Color.rgb(248, 250, 252)
            leftY = drawWrappedText(canvas, skill, 30f, leftY, colLeftWidth - 44f, paint, 12f)
            leftY += 2f
        }

        leftY += 14f

        // Left Section: LANGUES
        leftY = drawLeftSectionTitle(canvas, "LANGUES", leftY, colLeftWidth, sidebarAccentColor)
        val defaultLang = listOf("Français (Courant)", "Swahili (Langue maternelle)", "Anglais (Professionnel)")
        val langs = CVJsonHelper.parseStringList(cv.languesJson, defaultLang)
        for (lang in langs) {
            paint.color = sidebarAccentColor
            canvas.drawCircle(22f, leftY - 3f, 2.5f, paint)
            paint.color = Color.rgb(248, 250, 252)
            leftY = drawWrappedText(canvas, lang, 30f, leftY, colLeftWidth - 44f, paint, 12f)
            leftY += 3f
        }

        // 4. Right Column Content: Profil + Expériences + Formations
        var rightY = 135f
        val rightX = colLeftWidth + 24f
        val rightWidth = PAGE_WIDTH - rightX - 24f

        // PROFIL
        rightY = drawRightSectionTitle(canvas, "PROFIL PROFESSIONNEL", rightX, rightY, rightWidth, primaryColor, accentColor)
        paint.color = textDark
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        val profilText = cv.profil.ifBlank {
            "Professionnel dynamique et motivé, orienté résultats et doté d'une forte capacité d'adaptation."
        }
        rightY = drawWrappedText(canvas, profilText, rightX, rightY, rightWidth, paint, 13f)
        rightY += 18f

        // EXPÉRIENCES PROFESSIONNELLES
        rightY = drawRightSectionTitle(canvas, "EXPÉRIENCES PROFESSIONNELLES", rightX, rightY, rightWidth, primaryColor, accentColor)
        val exps = CVJsonHelper.parseExperiences(cv.experiencesJson)
        for (exp in exps) {
            if (rightY > PAGE_HEIGHT - 120) break
            // Poste & Dates
            paint.color = primaryColor
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 10.5f
            canvas.drawText(exp.poste.ifBlank { "Poste" }, rightX, rightY, paint)

            paint.color = Color.rgb(71, 85, 105)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            paint.textSize = 9f
            val dateStr = exp.dateDebutFin.ifBlank { "2022 - Présent" }
            val dateW = paint.measureText(dateStr)
            canvas.drawText(dateStr, rightX + rightWidth - dateW, rightY, paint)
            rightY += 13f

            // Entreprise - Ville
            paint.color = secondaryColor
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 9.5f
            val companyLoc = "${exp.entreprise.ifBlank { "Entreprise" }} | ${exp.ville.ifBlank { "Kolwezi" }}"
            canvas.drawText(companyLoc, rightX, rightY, paint)
            rightY += 12f

            // Description
            if (exp.description.isNotBlank()) {
                paint.color = textDark
                paint.textSize = 8.5f
                val lines = exp.description.split("\n")
                for (line in lines) {
                    if (line.isNotBlank()) {
                        paint.color = secondaryColor
                        canvas.drawCircle(rightX + 4f, rightY - 2.5f, 2f, paint)
                        paint.color = textDark
                        rightY = drawWrappedText(canvas, line.trim(), rightX + 12f, rightY, rightWidth - 14f, paint, 11f)
                    }
                }
            }
            rightY += 10f
        }

        rightY += 6f

        // FORMATION & DIPLÔMES
        if (rightY < PAGE_HEIGHT - 140) {
            rightY = drawRightSectionTitle(canvas, "FORMATION & ÉDUCATION", rightX, rightY, rightWidth, primaryColor, accentColor)
            val forms = CVJsonHelper.parseFormations(cv.formationsJson)
            for (f in forms) {
                if (rightY > PAGE_HEIGHT - 70) break
                paint.color = primaryColor
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 10f
                canvas.drawText(f.diplome.ifBlank { "Diplôme" }, rightX, rightY, paint)

                paint.color = Color.rgb(71, 85, 105)
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                paint.textSize = 9f
                val yrStr = f.annee.ifBlank { "2020" }
                val yrW = paint.measureText(yrStr)
                canvas.drawText(yrStr, rightX + rightWidth - yrW, rightY, paint)
                rightY += 12f

                paint.color = secondaryColor
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 9f
                canvas.drawText(f.ecole.ifBlank { "Établissement" }, rightX, rightY, paint)
                rightY += 11f

                if (f.description.isNotBlank()) {
                    paint.color = textDark
                    paint.textSize = 8.5f
                    rightY = drawWrappedText(canvas, f.description, rightX, rightY, rightWidth, paint, 11f)
                }
                rightY += 8f
            }
        }

        // Filigrane si gratuit (pas premium et pas pro)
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
        outputStream: java.io.OutputStream
    ) {
        val document = buildCVPdfDocument(context, cv, isPremium, isPro)
        document.writeTo(outputStream)
        outputStream.flush()
        document.close()
    }

    fun generateCVPdf(
        context: Context,
        cv: CVEntity,
        isPremium: Boolean,
        isPro: Boolean
    ): File {
        val document = buildCVPdfDocument(context, cv, isPremium, isPro)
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

        // Header band
        paint.color = primaryColor
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 95f, paint)

        // Header accent stripe
        paint.color = accentColor
        canvas.drawRect(0f, 92f, PAGE_WIDTH.toFloat(), 95f, paint)

        // Header: User Name
        paint.color = white
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 20f
        val cleanNom = cv.nom.ifBlank { "CANDIDAT" }
        canvas.drawText(cleanNom.uppercase(), 40f, 42f, paint)

        // Header: Contact in one line
        paint.color = Color.rgb(220, 235, 255)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 9.5f
        val subHeader = "${cv.tel}  •  ${cv.email}  •  ${cv.adresse}"
        canvas.drawText(subHeader, 40f, 68f, paint)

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

    private fun drawLeftSectionTitle(
        canvas: Canvas,
        title: String,
        startY: Float,
        colWidth: Float,
        sidebarAccentColor: Int
    ): Float {
        val paint = Paint().apply {
            isAntiAlias = true
            color = sidebarAccentColor
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(title, 18f, startY, paint)
        paint.color = Color.argb(
            130,
            Color.red(sidebarAccentColor),
            Color.green(sidebarAccentColor),
            Color.blue(sidebarAccentColor)
        )
        paint.strokeWidth = 1f
        canvas.drawLine(18f, startY + 4f, colWidth - 18f, startY + 4f, paint)
        return startY + 18f
    }

    private fun drawRightSectionTitle(
        canvas: Canvas,
        title: String,
        startX: Float,
        startY: Float,
        width: Float,
        primaryColor: Int,
        accentColor: Int
    ): Float {
        val paint = Paint().apply {
            isAntiAlias = true
            color = primaryColor
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(title, startX, startY, paint)
        // Accent bar underneath
        paint.color = accentColor
        paint.strokeWidth = 2f
        canvas.drawLine(startX, startY + 4f, startX + 45f, startY + 4f, paint)
        paint.color = Color.rgb(203, 213, 225)
        paint.strokeWidth = 0.8f
        canvas.drawLine(startX + 45f, startY + 4f, startX + width, startY + 4f, paint)
        return startY + 18f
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
