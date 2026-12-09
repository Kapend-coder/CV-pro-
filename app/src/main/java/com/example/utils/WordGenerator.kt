package com.example.utils

import android.content.Context
import com.example.data.CVEntity
import com.example.data.CVJsonHelper
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.nio.charset.StandardCharsets
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object WordGenerator {

    fun buildCVDocumentXml(
        cv: CVEntity,
        isPremium: Boolean,
        isPro: Boolean
    ): String {
        val cleanNom = cv.nom.ifBlank { "VOTRE NOM" }
        val cleanTitre = cv.titre.trim()
        val extras = CVJsonHelper.parseExtras(cv.certificationsJson)
        val theme = com.example.ui.theme.CVModelRegistry.getTheme(cv.selectedModelId)
        val isCongolese = theme.layoutStyle == com.example.ui.theme.CVLayoutStyle.CONGOLESE_CLASSIC

        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n")
        sb.append("<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\">\n")
        sb.append("<w:body>\n")

        if (isCongolese) {
            sb.append(createHeadingParagraph("CURRICULUM VITAE", "0B5588", 34, true, "center"))
            if (cleanTitre.isNotBlank()) {
                sb.append(createParagraph(cleanTitre, "334155", 20, false, false, "center"))
            }
        } else {
            sb.append(createHeadingParagraph(cleanNom.uppercase(), "0F3554", 36, true, "center"))
            if (cleanTitre.isNotBlank()) {
                sb.append(createParagraph(cleanTitre, "1D4E89", 24, true, false, "center"))
            }
            val contactLine = listOf(cv.tel, cv.email, cv.adresse).filter { it.isNotBlank() }.joinToString("  |  ")
            if (contactLine.isNotBlank()) {
                sb.append(createParagraph(contactLine, "475569", 18, false, false, "center"))
            }
            sb.append(createDivider())
        }

        if (!isPremium && !isPro) {
            sb.append(createParagraph("[ Généré avec CV Pro - Version Gratuite - Abonnez-vous pour enlever ce filigrane ]", "999999", 16, true, true, "center"))
        }

        var romanIdx = 0
        val romans = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII")
        fun headingTitle(base: String): String {
            return if (isCongolese) {
                val r = romans.getOrElse(romanIdx) { "${romanIdx + 1}" }
                romanIdx++
                "$r. $base"
            } else base
        }

        if (isCongolese) {
            val idRows = buildList {
                if (cv.nom.isNotBlank()) add("Nom complet" to cv.nom)
                if (extras.sexe.isNotBlank()) add("Sexe" to extras.sexe)
                if (cv.dateNaissance.isNotBlank()) add("Lieu / Date de naissance" to cv.dateNaissance)
                if (extras.etatCivil.isNotBlank()) add("État - civil" to extras.etatCivil)
                if (extras.province.isNotBlank()) add("Province d'origine" to extras.province)
                if (extras.nationalite.isNotBlank()) add("Nationalité" to extras.nationalite)
                if (cv.adresse.isNotBlank()) add("Adresse" to cv.adresse)
                if (cv.tel.isNotBlank()) add("Téléphone" to cv.tel)
                if (cv.email.isNotBlank()) add("E-mail" to cv.email)
            }
            if (idRows.isNotEmpty()) {
                sb.append(createSectionHeading(headingTitle("IDENTITÉS")))
                idRows.forEach { (k, v) ->
                    sb.append(createParagraph("$k : $v", "111827", 20, false, false, "left"))
                }
            }
        }

        if (cv.profil.isNotBlank()) {
            sb.append(createSectionHeading(headingTitle(if (isCongolese) "PROFIL" else "PROFIL PROFESSIONNEL")))
            sb.append(createParagraph(cv.profil, "111827", 20, false, false, "left"))
            if (!isCongolese) sb.append(createDivider())
        }

        val forms = CVJsonHelper.parseFormations(cv.formationsJson)
        val exps = CVJsonHelper.parseExperiences(cv.experiencesJson)
        val skills = CVJsonHelper.parseStringList(cv.competencesJson, emptyList())
        val langs = CVJsonHelper.parseStringList(cv.languesJson, emptyList())

        if (forms.isNotEmpty() && isCongolese) {
            sb.append(createSectionHeading(headingTitle("ÉTUDES FAITES")))
            for (f in forms) {
                val hdr = listOf(f.diplome, f.ecole).filter { it.isNotBlank() }.joinToString(" — ")
                if (hdr.isNotBlank()) sb.append(createParagraph(hdr, "111827", 21, true, false, "left"))
                if (f.annee.isNotBlank()) sb.append(createParagraph("Année : ${f.annee}", "334155", 18, false, true, "left"))
                if (f.description.isNotBlank()) sb.append(createParagraph(f.description, "334155", 18, false, false, "left"))
            }
        }

        if (exps.isNotEmpty()) {
            sb.append(createSectionHeading(headingTitle("EXPÉRIENCES PROFESSIONNELLES")))
            for (exp in exps) {
                val place = listOf(exp.entreprise, exp.ville).filter { it.isNotBlank() }.joinToString(", ")
                val header = listOf(exp.poste, place).filter { it.isNotBlank() }.joinToString(" — ")
                if (header.isNotBlank()) sb.append(createParagraph(header, "111827", 21, true, false, "left"))
                if (exp.dateDebutFin.isNotBlank()) sb.append(createParagraph("Période : ${exp.dateDebutFin}", "334155", 18, false, true, "left"))
                if (exp.description.isNotBlank()) {
                    for (line in exp.description.split("\n")) {
                        if (line.isNotBlank()) sb.append(createBulletParagraph(line.trim()))
                    }
                }
                sb.append(createSpacing())
            }
            if (!isCongolese) sb.append(createDivider())
        }

        if (forms.isNotEmpty() && !isCongolese) {
            sb.append(createSectionHeading(headingTitle("FORMATIONS & DIPLÔMES")))
            for (f in forms) {
                val hdr = listOf(f.diplome, f.ecole).filter { it.isNotBlank() }.joinToString(" — ")
                if (hdr.isNotBlank()) sb.append(createParagraph(hdr, "111827", 21, true, false, "left"))
                if (f.annee.isNotBlank()) sb.append(createParagraph("Année : ${f.annee}", "334155", 18, false, true, "left"))
                if (f.description.isNotBlank()) sb.append(createParagraph(f.description, "475569", 18, false, false, "left"))
                sb.append(createSpacing())
            }
            sb.append(createDivider())
        }

        if (skills.isNotEmpty()) {
            sb.append(createSectionHeading(headingTitle(if (isCongolese) "AUTRES CONNAISSANCES" else "COMPÉTENCES CLÉS")))
            for (skill in skills) {
                sb.append(createBulletParagraph(skill))
            }
            if (!isCongolese) sb.append(createDivider())
        }

        if (extras.references.isNotEmpty()) {
            sb.append(createSectionHeading(headingTitle("PERSONNES DE RÉFÉRENCES")))
            for (ref in extras.references) {
                sb.append(createBulletParagraph(ref))
            }
        }

        if (langs.isNotEmpty()) {
            sb.append(createSectionHeading(headingTitle(if (isCongolese) "LANGUES" else "LANGUES MAÎTRISÉES")))
            for (lang in langs) {
                sb.append(createBulletParagraph(lang))
            }
        }

        if (isCongolese && cv.nom.isNotBlank()) {
            sb.append(createSpacing())
            sb.append(createParagraph("Je certifie sur mon honneur que les renseignements fournis ci-haut sont sincères et dignes de confiance.", "111827", 19, false, false, "left"))
            sb.append(createParagraph(cv.nom, "111827", 20, true, false, "right"))
        }

        sb.append("</w:body>\n")
        sb.append("</w:document>")
        return sb.toString()
    }

    fun writeCVWord(
        cv: CVEntity,
        isPremium: Boolean,
        isPro: Boolean,
        outputStream: OutputStream
    ) {
        val xml = buildCVDocumentXml(cv, isPremium, isPro)
        writeDocxToStream(outputStream, xml)
    }

    fun generateCVWord(
        context: Context,
        cv: CVEntity,
        isPremium: Boolean,
        isPro: Boolean
    ): File {
        val cleanNom = cv.nom.ifBlank { "VOTRE NOM" }
        val outputDir = PdfGenerator.getOutputDir(context)
        val sanitizedNom = cleanNom.replace("[^a-zA-Z0-9]".toRegex(), "_")
        val outFile = File(outputDir, "CV_${sanitizedNom}.docx")
        val fos = FileOutputStream(outFile)
        writeCVWord(cv, isPremium, isPro, fos)
        fos.close()
        return outFile
    }

    fun buildLettreDocumentXml(
        cv: CVEntity,
        lettreTexte: String,
        isPro: Boolean
    ): String {
        val cleanNom = cv.nom.ifBlank { "CANDIDAT" }

        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n")
        sb.append("<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\">\n")
        sb.append("<w:body>\n")

        // Candidat Header
        sb.append(createHeadingParagraph(cleanNom.uppercase(), "0A3D62", 32, true, "left"))
        sb.append(createParagraph("${cv.tel} | ${cv.email} | ${cv.adresse}", "64748B", 18, false, false, "left"))
        sb.append(createDivider())

        // Watermark if not pro
        if (!isPro) {
            sb.append(createParagraph("[ Version Gratuite - Abonnement Pack Pro requis pour enlever ce filigrane ]", "999999", 16, true, true, "center"))
            sb.append(createSpacing())
        }

        // Paragraphs of the letter
        val paras = lettreTexte.split("\n\n")
        for (p in paras) {
            val lines = p.split("\n")
            for (line in lines) {
                val trimmed = line.trim()
                if (trimmed.startsWith("Objet :") || trimmed.startsWith("Objet:")) {
                    sb.append(createParagraph(trimmed, "0A3D62", 22, true, false, "left"))
                } else if (trimmed.contains("Kolwezi, le") || trimmed.contains(", le")) {
                    sb.append(createParagraph(trimmed, "64748B", 20, false, true, "right"))
                } else {
                    sb.append(createParagraph(trimmed, "1E293B", 20, false, false, "left"))
                }
            }
            sb.append(createSpacing())
        }

        sb.append("</w:body>\n")
        sb.append("</w:document>")
        return sb.toString()
    }

    fun writeLettreWord(
        cv: CVEntity,
        lettreTexte: String,
        isPro: Boolean,
        outputStream: OutputStream
    ) {
        val xml = buildLettreDocumentXml(cv, lettreTexte, isPro)
        writeDocxToStream(outputStream, xml)
    }

    fun generateLettreWord(
        context: Context,
        cv: CVEntity,
        entreprise: String,
        poste: String,
        ville: String,
        lettreTexte: String,
        isPro: Boolean
    ): File {
        val cleanNom = cv.nom.ifBlank { "CANDIDAT" }
        val outputDir = PdfGenerator.getOutputDir(context)
        val sanitizedNom = cleanNom.replace("[^a-zA-Z0-9]".toRegex(), "_")
        val outFile = File(outputDir, "Lettre_Motivation_${sanitizedNom}.docx")
        val fos = FileOutputStream(outFile)
        writeLettreWord(cv, lettreTexte, isPro, fos)
        fos.close()
        return outFile
    }

    private fun createSectionHeading(title: String): String {
        return "<w:p><w:pPr><w:spacing w:before=\"200\" w:after=\"80\"/><w:jc w:val=\"left\"/></w:pPr>" +
                "<w:r><w:rPr><w:rFonts w:ascii=\"Arial\" w:hAnsi=\"Arial\"/><w:b/><w:color w:val=\"0A3D62\"/><w:sz w:val=\"26\"/></w:rPr>" +
                "<w:t>${escapeXml(title)}</w:t></w:r></w:p>\n"
    }

    private fun createHeadingParagraph(text: String, hexColor: String, szHalfPt: Int, bold: Boolean, align: String): String {
        val boldTag = if (bold) "<w:b/>" else ""
        return "<w:p><w:pPr><w:spacing w:before=\"100\" w:after=\"60\"/><w:jc w:val=\"$align\"/></w:pPr>" +
                "<w:r><w:rPr><w:rFonts w:ascii=\"Arial\" w:hAnsi=\"Arial\"/>$boldTag<w:color w:val=\"$hexColor\"/><w:sz w:val=\"$szHalfPt\"/></w:rPr>" +
                "<w:t>${escapeXml(text)}</w:t></w:r></w:p>\n"
    }

    private fun createParagraph(text: String, hexColor: String, szHalfPt: Int, bold: Boolean, italic: Boolean, align: String): String {
        val boldTag = if (bold) "<w:b/>" else ""
        val italicTag = if (italic) "<w:i/>" else ""
        return "<w:p><w:pPr><w:spacing w:before=\"40\" w:after=\"40\"/><w:jc w:val=\"$align\"/></w:pPr>" +
                "<w:r><w:rPr><w:rFonts w:ascii=\"Arial\" w:hAnsi=\"Arial\"/>$boldTag$italicTag<w:color w:val=\"$hexColor\"/><w:sz w:val=\"$szHalfPt\"/></w:rPr>" +
                "<w:t xml:space=\"preserve\">${escapeXml(text)}</w:t></w:r></w:p>\n"
    }

    private fun createBulletParagraph(text: String): String {
        return "<w:p><w:pPr><w:pStyle w:val=\"ListParagraph\"/><w:spacing w:before=\"20\" w:after=\"20\"/><w:ind w:left=\"360\"/></w:pPr>" +
                "<w:r><w:rPr><w:rFonts w:ascii=\"Arial\" w:hAnsi=\"Arial\"/><w:color w:val=\"0B5588\"/><w:sz w:val=\"20\"/></w:rPr>" +
                "<w:t>• </w:t></w:r>" +
                "<w:r><w:rPr><w:rFonts w:ascii=\"Arial\" w:hAnsi=\"Arial\"/><w:color w:val=\"111827\"/><w:sz w:val=\"20\"/></w:rPr>" +
                "<w:t xml:space=\"preserve\">${escapeXml(text)}</w:t></w:r></w:p>\n"
    }

    private fun createDivider(): String {
        return "<w:p><w:pPr><w:pBdr><w:bottom w:val=\"single\" w:sz=\"8\" w:space=\"4\" w:color=\"CBD5E1\"/></w:pBdr></w:pPr></w:p>\n"
    }

    private fun createSpacing(): String {
        return "<w:p><w:pPr><w:spacing w:before=\"60\" w:after=\"60\"/></w:pPr></w:p>\n"
    }

    private fun escapeXml(text: String): String {
        return text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }

    private fun writeDocxToStream(outputStream: OutputStream, documentXml: String) {
        val zos = ZipOutputStream(outputStream)

        // 1. [Content_Types].xml
        val contentTypesXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>"""
        writeZipEntry(zos, "[Content_Types].xml", contentTypesXml)

        // 2. _rels/.rels
        val relsXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""
        writeZipEntry(zos, "_rels/.rels", relsXml)

        // 3. word/document.xml
        writeZipEntry(zos, "word/document.xml", documentXml)

        zos.finish()
        zos.flush()
    }

    private fun writeZipEntry(zos: ZipOutputStream, entryName: String, content: String) {
        val entry = ZipEntry(entryName)
        zos.putNextEntry(entry)
        val bytes = content.toByteArray(StandardCharsets.UTF_8)
        zos.write(bytes, 0, bytes.size)
        zos.closeEntry()
    }
}
