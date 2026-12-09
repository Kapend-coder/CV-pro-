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
import android.net.Uri
import com.example.data.CVEntity
import com.example.ui.components.StructuredCVData
import com.example.ui.theme.CVLayoutStyle
import com.example.ui.theme.CVModelTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal object PdfCVLayouts {
    private const val PAGE_WIDTH = 595f
    private const val PAGE_HEIGHT = 842f
    private val romanNumerals = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX")

    fun renderCVPage(
        context: Context,
        canvas: Canvas,
        cv: CVEntity,
        theme: CVModelTheme,
        layoutStyle: CVLayoutStyle
    ) {
        val data = StructuredCVData.fromEntity(cv)
        when (layoutStyle) {
            CVLayoutStyle.CONGOLESE_CLASSIC -> renderCongoleseClassic(canvas, data, theme)
            CVLayoutStyle.SIDEBAR_LEFT -> renderSidebarLeft(context, canvas, data, theme)
            CVLayoutStyle.TOP_BANNER_TWO_COLUMN -> renderTopBannerTwoCol(context, canvas, data, theme)
            CVLayoutStyle.ATS_SINGLE_COLUMN -> renderAtsSingleCol(context, canvas, data, theme)
            CVLayoutStyle.SIDEBAR_RIGHT_EDITORIAL -> renderSidebarRightEditorial(context, canvas, data, theme)
            CVLayoutStyle.EUROPASS_STRUCTURED -> renderEuropassStructured(context, canvas, data, theme)
        }
    }

    private fun renderCongoleseClassic(
        canvas: Canvas,
        data: StructuredCVData,
        theme: CVModelTheme
    ) {
        val paint = Paint().apply { isAntiAlias = true }
        val sectionBlue = theme.primaryAndroid
        val inkBlack = Color.rgb(17, 24, 39)
        val marginX = 44f
        val contentW = PAGE_WIDTH - marginX * 2

        paint.color = Color.WHITE
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, PAGE_WIDTH, PAGE_HEIGHT, paint)

        // Centered CURRICULUM VITAE header
        paint.color = sectionBlue
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 19f
        val title = "CURRICULUM VITAE"
        val titleW = paint.measureText(title)
        canvas.drawText(title, (PAGE_WIDTH - titleW) / 2f, 44f, paint)

        var currY = 60f
        if (data.jobTitle.isNotBlank()) {
            paint.color = Color.rgb(51, 65, 85)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 10.5f
            val jobW = paint.measureText(data.jobTitle)
            canvas.drawText(data.jobTitle, (PAGE_WIDTH - jobW) / 2f, currY, paint)
            currY += 18f
        } else {
            currY += 8f
        }

        var sectionIndex = 0
        fun drawRomanSectionHeading(heading: String, y: Float): Float {
            val roman = romanNumerals.getOrElse(sectionIndex) { "${sectionIndex + 1}" }
            sectionIndex++
            paint.color = sectionBlue
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 11f
            val romanLabel = "$roman."
            canvas.drawText(romanLabel, marginX, y, paint)
            val titleX = marginX + 26f
            canvas.drawText(heading, titleX, y, paint)
            val headingW = paint.measureText(heading)
            paint.strokeWidth = 0.9f
            canvas.drawLine(titleX, y + 2.5f, titleX + headingW, y + 2.5f, paint)
            return y + 16f
        }

        val identityRows = buildList {
            if (data.fullName.isNotBlank()) add("Nom complet" to data.fullName)
            if (data.extras.sexe.isNotBlank()) add("Sexe" to data.extras.sexe)
            if (data.birthDate.isNotBlank()) add("Lieu / Date de naissance" to data.birthDate)
            if (data.extras.etatCivil.isNotBlank()) add("État - civil" to data.extras.etatCivil)
            if (data.extras.province.isNotBlank()) add("Province d'origine" to data.extras.province)
            if (data.extras.nationalite.isNotBlank()) add("Nationalité" to data.extras.nationalite)
            if (data.address.isNotBlank()) add("Adresse" to data.address)
            if (data.phone.isNotBlank()) add("Téléphone" to data.phone)
            if (data.email.isNotBlank()) add("E-mail" to data.email)
        }

        if (identityRows.isNotEmpty()) {
            currY = drawRomanSectionHeading("IDENTITÉS", currY)
            val labelX = marginX + 18f
            val colonX = marginX + 165f
            val valueX = marginX + 178f
            val valueW = PAGE_WIDTH - valueX - marginX

            for ((label, value) in identityRows) {
                paint.color = inkBlack
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 9.5f
                canvas.drawText(label, labelX, currY, paint)
                canvas.drawText(":", colonX, currY, paint)

                val isEmail = label == "E-mail"
                paint.color = if (isEmail) sectionBlue else inkBlack
                paint.typeface = if (label == "Nom complet") {
                    Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                } else {
                    Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                }
                currY = drawWrappedText(canvas, value, valueX, currY, valueW, paint, 12.5f)
                currY += 1f
            }
            currY += 8f
        }

        if (data.profileSummary.isNotBlank() && currY < PAGE_HEIGHT - 120f) {
            currY = drawRomanSectionHeading("PROFIL", currY)
            paint.color = inkBlack
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 9.5f
            currY = drawWrappedText(canvas, data.profileSummary, marginX + 18f, currY, contentW - 18f, paint, 13f)
            currY += 8f
        }

        if (data.formations.isNotEmpty() && currY < PAGE_HEIGHT - 120f) {
            currY = drawRomanSectionHeading("ÉTUDES FAITES", currY)
            for (f in data.formations) {
                if (currY > PAGE_HEIGHT - 95f) break
                paint.color = inkBlack
                paint.textSize = 9.5f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText("▪", marginX + 18f, currY, paint)
                val titleLine = listOf(f.diplome, f.annee.takeIf { it.isNotBlank() }?.let { "($it)" })
                    .filterNotNull()
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                if (titleLine.isNotBlank()) {
                    currY = drawWrappedText(canvas, titleLine, marginX + 32f, currY, contentW - 32f, paint, 12.5f)
                }
                if (f.ecole.isNotBlank()) {
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    currY = drawWrappedText(canvas, "Établissement : ${f.ecole}", marginX + 32f, currY, contentW - 32f, paint, 12f)
                }
                if (f.description.isNotBlank()) {
                    paint.color = Color.rgb(51, 65, 85)
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    currY = drawWrappedText(canvas, "Mention / Option : ${f.description}", marginX + 32f, currY, contentW - 32f, paint, 12f)
                }
                currY += 4f
            }
            currY += 6f
        }

        if (data.experiences.isNotEmpty() && currY < PAGE_HEIGHT - 110f) {
            currY = drawRomanSectionHeading("EXPÉRIENCES PROFESSIONNELLES", currY)
            for (exp in data.experiences) {
                if (currY > PAGE_HEIGHT - 90f) break
                paint.color = inkBlack
                paint.textSize = 9.5f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText("▪", marginX + 18f, currY, paint)

                val headerParts = buildList {
                    if (exp.dateDebutFin.isNotBlank()) add(exp.dateDebutFin)
                    if (exp.poste.isNotBlank()) add(exp.poste)
                    if (exp.entreprise.isNotBlank()) {
                        val loc = if (exp.ville.isNotBlank()) " (${exp.ville})" else ""
                        add("${exp.entreprise}$loc")
                    }
                }
                if (headerParts.isNotEmpty()) {
                    currY = drawWrappedText(canvas, headerParts.joinToString(" : "), marginX + 32f, currY, contentW - 32f, paint, 12.5f)
                }
                if (exp.description.isNotBlank()) {
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    paint.color = Color.rgb(31, 41, 55)
                    paint.textSize = 9f
                    for (line in exp.description.split("\n")) {
                        if (line.isNotBlank() && currY < PAGE_HEIGHT - 80f) {
                            currY = drawWrappedText(canvas, "- ${line.trim()}", marginX + 42f, currY, contentW - 42f, paint, 11.5f)
                        }
                    }
                }
                currY += 4f
            }
            currY += 6f
        }

        if (data.skills.isNotEmpty() && currY < PAGE_HEIGHT - 95f) {
            currY = drawRomanSectionHeading("AUTRES CONNAISSANCES", currY)
            paint.color = inkBlack
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 9.5f
            for (skill in data.skills.take(10)) {
                if (currY > PAGE_HEIGHT - 75f) break
                currY = drawWrappedText(canvas, "•  $skill", marginX + 22f, currY, contentW - 22f, paint, 12f)
            }
            currY += 6f
        }

        if (data.extras.references.isNotEmpty() && currY < PAGE_HEIGHT - 85f) {
            currY = drawRomanSectionHeading("PERSONNES DE RÉFÉRENCES", currY)
            paint.color = inkBlack
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 9.2f
            for (ref in data.extras.references.take(5)) {
                if (currY > PAGE_HEIGHT - 70f) break
                currY = drawWrappedText(canvas, "•  $ref", marginX + 22f, currY, contentW - 22f, paint, 12f)
            }
            currY += 6f
        }

        if (data.languages.isNotEmpty() && currY < PAGE_HEIGHT - 75f) {
            currY = drawRomanSectionHeading("LANGUES", currY)
            paint.color = inkBlack
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 9.5f
            for (lang in data.languages) {
                if (currY > PAGE_HEIGHT - 60f) break
                currY = drawWrappedText(canvas, "▪  $lang", marginX + 22f, currY, contentW - 22f, paint, 12f)
            }
            currY += 8f
        }

        if (currY < PAGE_HEIGHT - 55f) {
            paint.color = inkBlack
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 9.2f
            currY = drawWrappedText(
                canvas,
                "        Je certifie sur mon honneur que les renseignements fournis ci-haut sont sincères et dignes de confiance.",
                marginX,
                currY + 4f,
                contentW,
                paint,
                12.5f
            )
            currY += 10f
            val todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH).format(Date())
            val cityHint = data.address.substringAfterLast(",").trim().ifBlank { data.address }.ifBlank { ".........." }
            val dateText = "Fait à $cityHint, le $todayStr"
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            canvas.drawText(dateText, PAGE_WIDTH - marginX - paint.measureText(dateText), currY, paint)
            if (data.fullName.isNotBlank()) {
                currY += 14f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText(data.fullName, PAGE_WIDTH - marginX - paint.measureText(data.fullName), currY, paint)
            }
        }
    }

    private fun renderSidebarLeft(
        context: Context,
        canvas: Canvas,
        data: StructuredCVData,
        theme: CVModelTheme
    ) {
        val paint = Paint().apply { isAntiAlias = true }
        val primary = theme.primaryAndroid
        val secondary = theme.secondaryAndroid
        val accent = theme.accentAndroid
        val sidebarAccent = theme.sidebarAccentAndroid
        val colLeftWidth = 204f

        paint.color = primary
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, colLeftWidth, PAGE_HEIGHT, paint)

        paint.color = Color.WHITE
        canvas.drawRect(colLeftWidth, 0f, PAGE_WIDTH, PAGE_HEIGHT, paint)

        var leftY = 38f
        if (theme.showPhoto) {
            drawPortrait(context, canvas, data, theme, colLeftWidth / 2f, leftY + 38f, 38f, isRoundedRect = false)
            leftY += 100f
        } else {
            leftY = 44f
        }

        val contacts = buildList {
            if (data.phone.isNotBlank()) add("Tél: ${data.phone}")
            if (data.email.isNotBlank()) add("Email: ${data.email}")
            if (data.address.isNotBlank()) add("Adresse: ${data.address}")
            if (data.birthDate.isNotBlank()) add("Né(e) le: ${data.birthDate}")
        }
        if (contacts.isNotEmpty()) {
            leftY = drawSidebarSectionTitle(canvas, "CONTACT", 18f, leftY, colLeftWidth - 36f, sidebarAccent)
            paint.color = Color.WHITE
            paint.textSize = 9.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            contacts.forEach { c ->
                leftY = drawWrappedText(canvas, c, 18f, leftY, colLeftWidth - 36f, paint, 13f)
                leftY += 3f
            }
        }

        if (data.skills.isNotEmpty()) {
            leftY += 14f
            leftY = drawSidebarSectionTitle(canvas, "COMPÉTENCES", 18f, leftY, colLeftWidth - 36f, sidebarAccent)
            paint.textSize = 9f
            data.skills.take(8).forEach { skill ->
                paint.color = sidebarAccent
                canvas.drawCircle(22f, leftY - 3f, 2.3f, paint)
                paint.color = Color.rgb(248, 250, 252)
                leftY = drawWrappedText(canvas, skill, 30f, leftY, colLeftWidth - 44f, paint, 12f)
                leftY += 2f
            }
        }

        if (data.languages.isNotEmpty()) {
            leftY += 14f
            leftY = drawSidebarSectionTitle(canvas, "LANGUES", 18f, leftY, colLeftWidth - 36f, sidebarAccent)
            data.languages.forEach { lang ->
                paint.color = sidebarAccent
                canvas.drawCircle(22f, leftY - 3f, 2.3f, paint)
                paint.color = Color.rgb(248, 250, 252)
                leftY = drawWrappedText(canvas, lang, 30f, leftY, colLeftWidth - 44f, paint, 12f)
                leftY += 3f
            }
        }

        val rightX = colLeftWidth + 24f
        val rightWidth = PAGE_WIDTH - rightX - 24f

        // Sober white header on right column
        paint.color = primary
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 20f
        canvas.drawText(data.fullName.ifBlank { "VOTRE NOM" }.uppercase(), rightX, 48f, paint)

        var bodyStartY = 66f
        if (data.jobTitle.isNotBlank()) {
            paint.color = secondary
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 12f
            canvas.drawText(data.jobTitle, rightX, 68f, paint)
            bodyStartY = 82f
        }
        paint.color = accent
        paint.strokeWidth = 2f
        canvas.drawLine(rightX, bodyStartY, rightX + rightWidth, bodyStartY, paint)

        drawMainExperiencesAndEducation(canvas, data, primary, secondary, accent, rightX, bodyStartY + 22f, rightWidth)
    }

    private fun renderTopBannerTwoCol(
        context: Context,
        canvas: Canvas,
        data: StructuredCVData,
        theme: CVModelTheme
    ) {
        val paint = Paint().apply { isAntiAlias = true }
        val primary = theme.primaryAndroid
        val secondary = theme.secondaryAndroid
        val accent = theme.accentAndroid
        val sidebarAccent = theme.sidebarAccentAndroid

        paint.color = Color.WHITE
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, PAGE_WIDTH, PAGE_HEIGHT, paint)

        val bannerHeight = 112f
        paint.color = primary
        canvas.drawRect(0f, 0f, PAGE_WIDTH, bannerHeight, paint)
        paint.color = accent
        canvas.drawRect(0f, bannerHeight - 3f, PAGE_WIDTH, bannerHeight, paint)

        var textStartX = 28f
        if (theme.showPhoto) {
            drawPortrait(context, canvas, data, theme, 64f, 54f, 34f, isRoundedRect = true)
            textStartX = 114f
        }

        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 20f
        canvas.drawText(data.fullName.ifBlank { "VOTRE NOM" }.uppercase(), textStartX, 42f, paint)

        if (data.jobTitle.isNotBlank()) {
            paint.color = sidebarAccent
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 11.5f
            canvas.drawText(data.jobTitle, textStartX, 60f, paint)
        }

        paint.color = Color.rgb(226, 232, 240)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 9.2f
        val line1 = listOf(data.phone, data.email).filter { it.isNotBlank() }.joinToString("  •  ")
        if (line1.isNotBlank()) {
            canvas.drawText(line1, textStartX, 79f, paint)
        }
        val line2 = listOf(
            data.address,
            data.birthDate.takeIf { it.isNotBlank() }?.let { "Né(e) le $it" }
        ).filterNotNull().filter { it.isNotBlank() }.joinToString("  •  ")
        if (line2.isNotBlank()) {
            canvas.drawText(line2, textStartX, 93f, paint)
        }

        val colLeftWidth = 214f
        paint.color = Color.rgb(248, 250, 252)
        canvas.drawRect(0f, bannerHeight, colLeftWidth, PAGE_HEIGHT, paint)
        paint.color = Color.rgb(226, 232, 240)
        paint.strokeWidth = 1f
        canvas.drawLine(colLeftWidth, bannerHeight, colLeftWidth, PAGE_HEIGHT, paint)

        var leftY = bannerHeight + 24f
        if (data.skills.isNotEmpty()) {
            leftY = drawMainSectionTitle(canvas, "COMPÉTENCES", 20f, leftY, colLeftWidth - 36f, primary, accent)
            paint.textSize = 9f
            data.skills.take(10).forEach { skill ->
                paint.color = Color.argb(20, Color.red(primary), Color.green(primary), Color.blue(primary))
                val pillRect = RectF(20f, leftY - 10f, colLeftWidth - 20f, leftY + 5f)
                canvas.drawRoundRect(pillRect, 4f, 4f, paint)
                paint.color = primary
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText(skill, 26f, leftY + 1f, paint)
                leftY += 20f
            }
            leftY += 12f
        }

        if (data.languages.isNotEmpty()) {
            leftY = drawMainSectionTitle(canvas, "LANGUES", 20f, leftY, colLeftWidth - 36f, primary, accent)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            data.languages.forEach { lang ->
                paint.color = accent
                canvas.drawRect(20f, leftY - 6f, 25f, leftY - 1f, paint)
                paint.color = Color.rgb(30, 41, 59)
                leftY = drawWrappedText(canvas, lang, 32f, leftY, colLeftWidth - 48f, paint, 12.5f)
                leftY += 3f
            }
        }

        val rightX = colLeftWidth + 22f
        val rightWidth = PAGE_WIDTH - rightX - 24f
        drawMainExperiencesAndEducation(canvas, data, primary, secondary, accent, rightX, bannerHeight + 24f, rightWidth)
    }

    private fun renderAtsSingleCol(
        context: Context,
        canvas: Canvas,
        data: StructuredCVData,
        theme: CVModelTheme
    ) {
        val paint = Paint().apply { isAntiAlias = true }
        val primary = theme.primaryAndroid
        val secondary = theme.secondaryAndroid
        val marginX = 36f
        val contentW = PAGE_WIDTH - marginX * 2

        paint.color = Color.WHITE
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, PAGE_WIDTH, PAGE_HEIGHT, paint)

        if (theme.showPhoto) {
            drawPortrait(context, canvas, data, theme, PAGE_WIDTH - marginX - 30f, 54f, 28f, isRoundedRect = false)
        }

        paint.color = primary
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 21f
        canvas.drawText(data.fullName.ifBlank { "VOTRE NOM" }.uppercase(), marginX, 46f, paint)

        if (data.jobTitle.isNotBlank()) {
            paint.color = secondary
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 12f
            canvas.drawText(data.jobTitle, marginX, 64f, paint)
        }

        val contactJoined = listOf(data.phone, data.email, data.address).filter { it.isNotBlank() }.joinToString("  |  ")
        if (contactJoined.isNotBlank()) {
            paint.color = Color.rgb(51, 65, 85)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 9.5f
            canvas.drawText(contactJoined, marginX, 82f, paint)
        }

        paint.color = primary
        paint.strokeWidth = 1.6f
        canvas.drawLine(marginX, 94f, PAGE_WIDTH - marginX, 94f, paint)

        var currY = 116f
        if (data.profileSummary.isNotBlank()) {
            currY = drawMainSectionTitle(canvas, "RÉSUMÉ PROFESSIONNEL", marginX, currY, contentW, primary, primary, fullAccent = true)
            paint.color = Color.rgb(15, 23, 42)
            paint.textSize = 9.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            currY = drawWrappedText(canvas, data.profileSummary, marginX, currY, contentW, paint, 13f)
            currY += 14f
        }

        if (data.skills.isNotEmpty()) {
            currY = drawMainSectionTitle(canvas, "COMPÉTENCES CLÉS", marginX, currY, contentW, primary, primary, fullAccent = true)
            val halfW = contentW / 2f
            var skillY = currY
            data.skills.take(8).forEachIndexed { idx, skill ->
                val sx = if (idx % 2 == 0) marginX else marginX + halfW
                paint.color = Color.rgb(15, 23, 42)
                paint.textSize = 9.2f
                canvas.drawText("• $skill", sx, skillY, paint)
                if (idx % 2 == 1 || idx == data.skills.take(8).lastIndex) {
                    skillY += 13f
                }
            }
            currY = skillY + 12f
        }

        if (data.experiences.isNotEmpty()) {
            currY = drawExperiencesBlock(canvas, data, primary, secondary, marginX, currY, contentW, "EXPÉRIENCE PROFESSIONNELLE")
            currY += 6f
        }
        if (data.formations.isNotEmpty() && currY < PAGE_HEIGHT - 120f) {
            currY = drawFormationsBlock(canvas, data, primary, secondary, marginX, currY, contentW, "FORMATION ACADÉMIQUE")
            currY += 8f
        }
        if (data.languages.isNotEmpty() && currY < PAGE_HEIGHT - 55f) {
            currY = drawMainSectionTitle(canvas, "LANGUES", marginX, currY, contentW, primary, primary, fullAccent = true)
            paint.color = Color.rgb(15, 23, 42)
            paint.textSize = 9.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            drawWrappedText(canvas, data.languages.joinToString("   •   "), marginX, currY, contentW, paint, 13f)
        }
    }

    private fun renderSidebarRightEditorial(
        context: Context,
        canvas: Canvas,
        data: StructuredCVData,
        theme: CVModelTheme
    ) {
        val paint = Paint().apply { isAntiAlias = true }
        val primary = theme.primaryAndroid
        val secondary = theme.secondaryAndroid
        val accent = theme.accentAndroid

        paint.color = Color.WHITE
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, PAGE_WIDTH, PAGE_HEIGHT, paint)

        val headerBottom = 94f
        paint.color = accent
        canvas.drawRect(28f, 26f, 33f, 74f, paint)

        paint.color = primary
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 21f
        canvas.drawText(data.fullName.ifBlank { "VOTRE NOM" }.uppercase(), 46f, 48f, paint)

        if (data.jobTitle.isNotBlank()) {
            paint.color = secondary
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 11.5f
            canvas.drawText(data.jobTitle, 46f, 68f, paint)
        }

        paint.color = Color.rgb(226, 232, 240)
        paint.strokeWidth = 1f
        canvas.drawLine(0f, headerBottom, PAGE_WIDTH, headerBottom, paint)

        val splitX = PAGE_WIDTH - 210f
        paint.color = Color.argb(12, Color.red(primary), Color.green(primary), Color.blue(primary))
        canvas.drawRect(splitX, headerBottom, PAGE_WIDTH, PAGE_HEIGHT, paint)

        drawMainExperiencesAndEducation(
            canvas, data, primary, secondary, accent,
            startX = 28f,
            startY = headerBottom + 24f,
            width = splitX - 48f,
            profileTitle = "À PROPOS",
            expTitle = "PARCOURS PROFESSIONNEL",
            eduTitle = "ÉTUDES & DIPLÔMES"
        )

        var rightY = headerBottom + 26f
        val rx = splitX + 18f
        val rw = PAGE_WIDTH - rx - 18f
        if (theme.showPhoto) {
            drawPortrait(context, canvas, data, theme, splitX + (PAGE_WIDTH - splitX) / 2f, rightY + 34f, 34f, isRoundedRect = false)
            rightY += 92f
        }

        val rightContacts = listOfNotNull(
            data.phone.takeIf { it.isNotBlank() }?.let { "Tél: $it" },
            data.email.takeIf { it.isNotBlank() }?.let { "Email: $it" },
            data.address.takeIf { it.isNotBlank() }?.let { "Adresse: $it" },
            data.birthDate.takeIf { it.isNotBlank() }?.let { "Né(e) le: $it" }
        )
        if (rightContacts.isNotEmpty()) {
            rightY = drawSidebarSectionTitle(canvas, "COORDONNÉES", rx, rightY, rw, primary)
            paint.color = Color.rgb(15, 23, 42)
            paint.textSize = 9.2f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            rightContacts.forEach {
                rightY = drawWrappedText(canvas, it, rx, rightY, rw, paint, 12.5f)
                rightY += 3f
            }
            rightY += 12f
        }

        if (data.skills.isNotEmpty()) {
            rightY = drawSidebarSectionTitle(canvas, "SAVOIR-FAIRE", rx, rightY, rw, primary)
            data.skills.take(8).forEach { skill ->
                paint.color = accent
                canvas.drawRect(rx, rightY - 5f, rx + 4f, rightY - 1f, paint)
                paint.color = Color.rgb(15, 23, 42)
                rightY = drawWrappedText(canvas, skill, rx + 10f, rightY, rw - 10f, paint, 12f)
                rightY += 2f
            }
            rightY += 12f
        }

        if (data.languages.isNotEmpty()) {
            rightY = drawSidebarSectionTitle(canvas, "LANGUES", rx, rightY, rw, primary)
            data.languages.forEach { lang ->
                paint.color = accent
                canvas.drawRect(rx, rightY - 5f, rx + 4f, rightY - 1f, paint)
                paint.color = Color.rgb(15, 23, 42)
                rightY = drawWrappedText(canvas, lang, rx + 10f, rightY, rw - 10f, paint, 12f)
                rightY += 2f
            }
        }
    }

    private fun renderEuropassStructured(
        context: Context,
        canvas: Canvas,
        data: StructuredCVData,
        theme: CVModelTheme
    ) {
        val paint = Paint().apply { isAntiAlias = true }
        val primary = theme.primaryAndroid
        val secondary = theme.secondaryAndroid
        val accent = theme.accentAndroid
        val marginX = 32f
        val contentW = PAGE_WIDTH - marginX * 2

        paint.color = Color.WHITE
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, PAGE_WIDTH, PAGE_HEIGHT, paint)

        val boxRect = RectF(marginX, 26f, PAGE_WIDTH - marginX, 122f)
        paint.color = Color.argb(12, Color.red(primary), Color.green(primary), Color.blue(primary))
        canvas.drawRoundRect(boxRect, 6f, 6f, paint)
        paint.color = Color.argb(65, Color.red(primary), Color.green(primary), Color.blue(primary))
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        canvas.drawRoundRect(boxRect, 6f, 6f, paint)
        paint.style = Paint.Style.FILL

        var infoX = marginX + 16f
        if (theme.showPhoto) {
            drawPortrait(context, canvas, data, theme, marginX + 48f, 74f, 32f, isRoundedRect = true)
            infoX = marginX + 94f
        }

        paint.color = primary
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 18f
        canvas.drawText(data.fullName.ifBlank { "VOTRE NOM" }.uppercase(), infoX, 52f, paint)

        if (data.jobTitle.isNotBlank()) {
            paint.color = secondary
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 10.5f
            canvas.drawText(data.jobTitle, infoX, 68f, paint)
        }

        paint.color = Color.rgb(30, 41, 59)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 9f
        val addrPhone = listOf(data.address, data.phone).filter { it.isNotBlank() }.joinToString("  •  ")
        if (addrPhone.isNotBlank()) {
            canvas.drawText(addrPhone, infoX, 86f, paint)
        }
        if (data.email.isNotBlank()) {
            canvas.drawText(data.email, infoX, 100f, paint)
        }

        val railX = marginX
        val detailX = marginX + 150f
        val detailW = contentW - 150f
        var currY = 148f

        fun drawRailLabel(label: String, y: Float) {
            paint.color = primary
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 10f
            canvas.drawText(label, railX, y, paint)
            paint.color = accent
            canvas.drawRect(railX, y + 4f, railX + 34f, y + 5.8f, paint)
        }

        fun drawDivider(y: Float): Float {
            paint.color = Color.rgb(226, 232, 240)
            paint.strokeWidth = 0.8f
            canvas.drawLine(marginX, y, PAGE_WIDTH - marginX, y, paint)
            return y + 16f
        }

        if (data.profileSummary.isNotBlank()) {
            drawRailLabel("PROFIL", currY)
            paint.color = Color.rgb(30, 41, 59)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 9.5f
            currY = drawWrappedText(canvas, data.profileSummary, detailX, currY, detailW, paint, 13f)
            currY = drawDivider(currY + 6f)
        }

        if (data.experiences.isNotEmpty()) {
            drawRailLabel("EXPÉRIENCE", currY)
            currY = drawExperiencesListOnly(canvas, data, primary, secondary, detailX, currY, detailW)
            currY = drawDivider(currY + 4f)
        }

        if (data.formations.isNotEmpty() && currY < PAGE_HEIGHT - 120f) {
            drawRailLabel("FORMATION", currY)
            currY = drawFormationsListOnly(canvas, data, primary, secondary, detailX, currY, detailW)
            currY = drawDivider(currY + 4f)
        }

        if (data.skills.isNotEmpty() && currY < PAGE_HEIGHT - 80f) {
            drawRailLabel("COMPÉTENCES", currY)
            paint.color = Color.rgb(15, 23, 42)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 9.2f
            currY = drawWrappedText(canvas, data.skills.take(8).joinToString("  •  "), detailX, currY, detailW, paint, 13f)
            currY = drawDivider(currY + 6f)
        }

        if (data.languages.isNotEmpty() && currY < PAGE_HEIGHT - 45f) {
            drawRailLabel("LANGUES", currY)
            paint.color = Color.rgb(15, 23, 42)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 9.2f
            drawWrappedText(canvas, data.languages.joinToString("  •  "), detailX, currY, detailW, paint, 13f)
        }
    }

    private fun drawMainExperiencesAndEducation(
        canvas: Canvas,
        data: StructuredCVData,
        primary: Int,
        secondary: Int,
        accent: Int,
        startX: Float,
        startY: Float,
        width: Float,
        profileTitle: String = "PROFIL PROFESSIONNEL",
        expTitle: String = "EXPÉRIENCES PROFESSIONNELLES",
        eduTitle: String = "FORMATION & ÉDUCATION"
    ) {
        val paint = Paint().apply { isAntiAlias = true }
        var currY = startY
        if (data.profileSummary.isNotBlank()) {
            currY = drawMainSectionTitle(canvas, profileTitle, startX, currY, width, primary, accent)
            paint.color = Color.rgb(30, 41, 59)
            paint.textSize = 9.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            currY = drawWrappedText(canvas, data.profileSummary, startX, currY, width, paint, 13f)
            currY += 14f
        }

        if (data.experiences.isNotEmpty()) {
            currY = drawExperiencesBlock(canvas, data, primary, secondary, startX, currY, width, expTitle, accent)
            currY += 6f
        }

        if (data.formations.isNotEmpty() && currY < PAGE_HEIGHT - 130f) {
            drawFormationsBlock(canvas, data, primary, secondary, startX, currY, width, eduTitle, accent)
        }
    }

    private fun drawExperiencesBlock(
        canvas: Canvas,
        data: StructuredCVData,
        primary: Int,
        secondary: Int,
        startX: Float,
        startY: Float,
        width: Float,
        title: String,
        accent: Int = primary
    ): Float {
        val yAfterTitle = drawMainSectionTitle(canvas, title, startX, startY, width, primary, accent)
        return drawExperiencesListOnly(canvas, data, primary, secondary, startX, yAfterTitle, width)
    }

    private fun drawExperiencesListOnly(
        canvas: Canvas,
        data: StructuredCVData,
        primary: Int,
        secondary: Int,
        startX: Float,
        startY: Float,
        width: Float
    ): Float {
        val paint = Paint().apply { isAntiAlias = true }
        var currY = startY
        for (exp in data.experiences) {
            if (currY > PAGE_HEIGHT - 120f) break
            paint.color = primary
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 10.5f
            canvas.drawText(exp.poste.ifBlank { "Poste" }, startX, currY, paint)

            if (exp.dateDebutFin.isNotBlank()) {
                paint.color = Color.rgb(71, 85, 105)
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                paint.textSize = 9f
                canvas.drawText(exp.dateDebutFin, startX + width - paint.measureText(exp.dateDebutFin), currY, paint)
            }
            currY += 13f

            val companyLine = listOf(exp.entreprise, exp.ville).filter { it.isNotBlank() }.joinToString(" | ")
            if (companyLine.isNotBlank()) {
                paint.color = secondary
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 9.5f
                canvas.drawText(companyLine, startX, currY, paint)
                currY += 12f
            }

            if (exp.description.isNotBlank()) {
                paint.textSize = 8.5f
                for (line in exp.description.split("\n")) {
                    if (line.isNotBlank()) {
                        paint.color = secondary
                        canvas.drawCircle(startX + 4f, currY - 2.5f, 2f, paint)
                        paint.color = Color.rgb(30, 41, 59)
                        currY = drawWrappedText(canvas, line.trim(), startX + 12f, currY, width - 14f, paint, 11f)
                    }
                }
            }
            currY += 9f
        }
        return currY
    }

    private fun drawFormationsBlock(
        canvas: Canvas,
        data: StructuredCVData,
        primary: Int,
        secondary: Int,
        startX: Float,
        startY: Float,
        width: Float,
        title: String,
        accent: Int = primary
    ): Float {
        val yAfterTitle = drawMainSectionTitle(canvas, title, startX, startY, width, primary, accent)
        return drawFormationsListOnly(canvas, data, primary, secondary, startX, yAfterTitle, width)
    }

    private fun drawFormationsListOnly(
        canvas: Canvas,
        data: StructuredCVData,
        primary: Int,
        secondary: Int,
        startX: Float,
        startY: Float,
        width: Float
    ): Float {
        val paint = Paint().apply { isAntiAlias = true }
        var currY = startY
        for (f in data.formations) {
            if (currY > PAGE_HEIGHT - 65f) break
            paint.color = primary
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 10f
            canvas.drawText(f.diplome.ifBlank { "Diplôme" }, startX, currY, paint)

            if (f.annee.isNotBlank()) {
                paint.color = Color.rgb(71, 85, 105)
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                paint.textSize = 9f
                canvas.drawText(f.annee, startX + width - paint.measureText(f.annee), currY, paint)
            }
            currY += 12f

            if (f.ecole.isNotBlank()) {
                paint.color = secondary
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 9f
                canvas.drawText(f.ecole, startX, currY, paint)
                currY += 11f
            }

            if (f.description.isNotBlank()) {
                paint.color = Color.rgb(30, 41, 59)
                paint.textSize = 8.5f
                currY = drawWrappedText(canvas, f.description, startX, currY, width, paint, 11f)
            }
            currY += 8f
        }
        return currY
    }

    private fun drawPortrait(
        context: Context,
        canvas: Canvas,
        data: StructuredCVData,
        theme: CVModelTheme,
        centerX: Float,
        centerY: Float,
        radius: Float,
        isRoundedRect: Boolean
    ) {
        val paint = Paint().apply { isAntiAlias = true }
        var drawn = false
        val dstRect = RectF(centerX - radius, centerY - radius, centerX + radius, centerY + radius)

        if (data.photoPath.isNotBlank()) {
            try {
                val bitmap: Bitmap? = if (data.photoPath.startsWith("content://") || data.photoPath.startsWith("file://")) {
                    context.contentResolver.openInputStream(Uri.parse(data.photoPath))?.use {
                        BitmapFactory.decodeStream(it)
                    }
                } else {
                    BitmapFactory.decodeFile(data.photoPath)
                }
                if (bitmap != null) {
                    canvas.save()
                    val path = Path().apply {
                        if (isRoundedRect) {
                            addRoundRect(dstRect, 10f, 10f, Path.Direction.CCW)
                        } else {
                            addCircle(centerX, centerY, radius, Path.Direction.CCW)
                        }
                    }
                    canvas.clipPath(path)
                    canvas.drawBitmap(bitmap, Rect(0, 0, bitmap.width, bitmap.height), dstRect, paint)
                    canvas.restore()
                    drawn = true
                }
            } catch (_: Exception) {}
        }

        if (!drawn) {
            paint.color = theme.secondaryAndroid
            if (isRoundedRect) {
                canvas.drawRoundRect(dstRect, 10f, 10f, paint)
            } else {
                canvas.drawCircle(centerX, centerY, radius, paint)
            }
            paint.color = Color.WHITE
            paint.textSize = radius * 0.65f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val bounds = Rect()
            paint.getTextBounds(data.initials, 0, data.initials.length, bounds)
            canvas.drawText(data.initials, centerX - bounds.width() / 2f, centerY + bounds.height() / 2f, paint)
        }

        paint.color = theme.accentAndroid
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.8f
        if (isRoundedRect) {
            canvas.drawRoundRect(dstRect, 10f, 10f, paint)
        } else {
            canvas.drawCircle(centerX, centerY, radius, paint)
        }
    }

    private fun drawSidebarSectionTitle(
        canvas: Canvas,
        title: String,
        startX: Float,
        startY: Float,
        width: Float,
        accentColor: Int
    ): Float {
        val paint = Paint().apply {
            isAntiAlias = true
            color = accentColor
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(title, startX, startY, paint)
        paint.color = Color.argb(120, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
        paint.strokeWidth = 1f
        canvas.drawLine(startX, startY + 4f, startX + width, startY + 4f, paint)
        return startY + 18f
    }

    private fun drawMainSectionTitle(
        canvas: Canvas,
        title: String,
        startX: Float,
        startY: Float,
        width: Float,
        primaryColor: Int,
        accentColor: Int,
        fullAccent: Boolean = false
    ): Float {
        val paint = Paint().apply {
            isAntiAlias = true
            color = primaryColor
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(title, startX, startY, paint)
        paint.color = accentColor
        paint.strokeWidth = 1.8f
        val barEnd = if (fullAccent) startX + width else startX + 38f
        canvas.drawLine(startX, startY + 4f, barEnd, startY + 4f, paint)
        if (!fullAccent) {
            paint.color = Color.rgb(226, 232, 240)
            paint.strokeWidth = 0.8f
            canvas.drawLine(barEnd, startY + 4f, startX + width, startY + 4f, paint)
        }
        return startY + 18f
    }

    internal fun drawWrappedText(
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
            val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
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
}
