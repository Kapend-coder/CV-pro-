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
        val cleanTitre = cv.titre.ifBlank { "Poste recherché" }

        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n")
        sb.append("<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\">\n")
        sb.append("<w:body>\n")

        // Title / Header
        sb.append(createHeadingParagraph(cleanNom.uppercase(), "0A3D62", 36, true, "center"))
        sb.append(createParagraph(cleanTitre, "0052CC", 24, true, false, "center"))
        sb.append(createParagraph("${cv.tel}  |  ${cv.email}  |  ${cv.adresse}", "64748B", 18, false, false, "center"))
        sb.append(createDivider())

        // Watermark if not premium/pro
        if (!isPremium && !isPro) {
            sb.append(createParagraph("[ Généré avec CV Pro - Version Gratuite - Abonnez-vous pour enlever ce filigrane ]", "999999", 16, true, true, "center"))
        }

        // Section: Profil
        sb.append(createSectionHeading("PROFIL PROFESSIONNEL"))
        sb.append(createParagraph(cv.profil.ifBlank { "Professionnel dynamique et motivé." }, "1E293B", 20, false, false, "left"))
        sb.append(createDivider())

        // Section: Compétences
        sb.append(createSectionHeading("COMPÉTENCES CLÉS"))
        val defaultComps = listOf("Développement Mobile", "Gestion de Stock", "Bases de données SQL", "Maintenance Système", "Travail en équipe", "Rigueur & Méthode")
        val skills = CVJsonHelper.parseStringList(cv.competencesJson, defaultComps)
        for (skill in skills) {
            sb.append(createBulletParagraph(skill))
        }
        sb.append(createDivider())

        // Section: Expériences
        sb.append(createSectionHeading("EXPÉRIENCES PROFESSIONNELLES"))
        val exps = CVJsonHelper.parseExperiences(cv.experiencesJson)
        for (exp in exps) {
            sb.append(createParagraph("${exp.poste} — ${exp.entreprise} (${exp.ville})", "0A3D62", 22, true, false, "left"))
            sb.append(createParagraph("Période : ${exp.dateDebutFin}", "0052CC", 18, false, true, "left"))
            if (exp.description.isNotBlank()) {
                val lines = exp.description.split("\n")
                for (line in lines) {
                    if (line.isNotBlank()) {
                        sb.append(createBulletParagraph(line.trim()))
                    }
                }
            }
            sb.append(createSpacing())
        }
        sb.append(createDivider())

        // Section: Formations
        sb.append(createSectionHeading("FORMATIONS & DIPLÔMES"))
        val forms = CVJsonHelper.parseFormations(cv.formationsJson)
        for (f in forms) {
            sb.append(createParagraph("${f.diplome} — ${f.ecole}", "0A3D62", 22, true, false, "left"))
            sb.append(createParagraph("Année : ${f.annee}", "0052CC", 18, false, true, "left"))
            if (f.description.isNotBlank()) {
                sb.append(createParagraph(f.description, "64748B", 18, false, false, "left"))
            }
            sb.append(createSpacing())
        }
        sb.append(createDivider())

        // Section: Langues
        sb.append(createSectionHeading("LANGUES MAÎTRISÉES"))
        val defaultLang = listOf("Français (Courant)", "Swahili (Langue maternelle)", "Anglais (Professionnel)")
        val langs = CVJsonHelper.parseStringList(cv.languesJson, defaultLang)
        for (lang in langs) {
            sb.append(createBulletParagraph(lang))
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
                "<w:r><w:rPr><w:rFonts w:ascii=\"Arial\" w:hAnsi=\"Arial\"/><w:color w:val=\"FF7A00\"/><w:sz w:val=\"20\"/></w:rPr>" +
                "<w:t>• </w:t></w:r>" +
                "<w:r><w:rPr><w:rFonts w:ascii=\"Arial\" w:hAnsi=\"Arial\"/><w:color w:val=\"334155\"/><w:sz w:val=\"20\"/></w:rPr>" +
                "<w:t xml:space=\"preserve\">${escapeXml(text)}</w:t></w:r></w:p>\n"
    }

    private fun createDivider(): String {
        return "<w:p><w:pPr><w:pBdr><w:bottom w:val=\"single\" w:sz=\"12\" w:space=\"4\" w:color=\"0052CC\"/></w:pBdr></w:pPr></w:p>\n"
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
