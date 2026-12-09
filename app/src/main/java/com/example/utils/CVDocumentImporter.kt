package com.example.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.CVEntity
import com.example.data.CVExtraData
import com.example.data.CVJsonHelper
import com.example.data.ExperienceItem
import com.example.data.FormationItem
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.BufferedInputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.text.Normalizer
import java.util.zip.ZipInputStream

data class ImportedCVResult(
    val cv: CVEntity,
    val sourceFileName: String,
    val extractedCharCount: Int,
    val experiencesFound: Int,
    val formationsFound: Int,
    val skillsFound: Int
)

object CVDocumentImporter {

    @Volatile
    private var pdfBoxInitialized = false

    private enum class SectionType {
        HEADER,
        PROFIL,
        EXPERIENCE,
        FORMATION,
        COMPETENCES,
        LANGUES,
        REFERENCES,
        OTHER
    }

    fun importFromUri(
        context: Context,
        uri: Uri,
        existing: CVEntity
    ): ImportedCVResult {
        val fileName = queryDisplayName(context, uri)
        val mimeType = context.contentResolver.getType(uri)?.lowercase().orEmpty()
        val rawText = extractTextFromUri(context, uri, fileName, mimeType)
        if (rawText.isBlank() || rawText.trim().length < 15) {
            throw IllegalArgumentException(
                "Aucun texte lisible trouvé dans « $fileName ». Vérifiez que le PDF n'est pas uniquement une image scannée."
            )
        }
        val parsed = parseCVFromText(rawText, existing)
        val expCount = CVJsonHelper.parseExperiences(parsed.experiencesJson).size
        val formCount = CVJsonHelper.parseFormations(parsed.formationsJson).size
        val skillCount = CVJsonHelper.parseStringList(parsed.competencesJson, emptyList()).size
        return ImportedCVResult(
            cv = parsed,
            sourceFileName = fileName,
            extractedCharCount = rawText.length,
            experiencesFound = expCount,
            formationsFound = formCount,
            skillsFound = skillCount
        )
    }

    private fun queryDisplayName(context: Context, uri: Uri): String {
        try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) {
                            val name = cursor.getString(idx)
                            if (!name.isNullOrBlank()) return name
                        }
                    }
                }
        } catch (_: Exception) {
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "CV_importe" } ?: "CV_importe"
    }

    private fun extractTextFromUri(
        context: Context,
        uri: Uri,
        fileName: String,
        mimeType: String
    ): String {
        val lowerName = fileName.lowercase()
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Impossible d'ouvrir le fichier sélectionné.")

        if (bytes.isEmpty()) {
            throw IllegalArgumentException("Le fichier sélectionné est vide.")
        }

        val isPdfSignature = bytes.size >= 4 &&
            bytes[0] == '%'.code.toByte() &&
            bytes[1] == 'P'.code.toByte() &&
            bytes[2] == 'D'.code.toByte() &&
            bytes[3] == 'F'.code.toByte()

        val isZipSignature = bytes.size >= 2 &&
            bytes[0] == 'P'.code.toByte() &&
            bytes[1] == 'K'.code.toByte()

        return when {
            isPdfSignature || mimeType.contains("pdf") || lowerName.endsWith(".pdf") -> {
                extractTextFromPdfBytes(context, bytes)
            }
            isZipSignature || mimeType.contains("wordprocessingml") || lowerName.endsWith(".docx") -> {
                if (!isZipSignature) {
                    throw IllegalArgumentException(
                        "Ce fichier Word n'est pas un fichier .docx valide. Enregistrez-le au format .docx ou .pdf."
                    )
                }
                extractTextFromDocxStream(ByteArrayInputStream(bytes))
            }
            lowerName.endsWith(".doc") || mimeType == "application/msword" -> {
                throw IllegalArgumentException(
                    "L'ancien format Word (.doc) n'est pas supporté. Enregistrez le CV en .docx ou .pdf puis réessayez."
                )
            }
            mimeType.startsWith("text/") || lowerName.endsWith(".txt") -> {
                bytes.toString(Charsets.UTF_8)
            }
            else -> {
                throw IllegalArgumentException(
                    "Format non supporté ($fileName). Veuillez choisir un CV au format PDF (.pdf) ou Word (.docx)."
                )
            }
        }
    }

    private fun extractTextFromPdfBytes(context: Context, bytes: ByteArray): String {
        if (!pdfBoxInitialized) {
            PDFBoxResourceLoader.init(context.applicationContext)
            pdfBoxInitialized = true
        }
        return PDDocument.load(ByteArrayInputStream(bytes)).use { document ->
            val stripper = PDFTextStripper().apply {
                sortByPosition = true
            }
            stripper.getText(document)
        }
    }

    fun extractTextFromDocxStream(inputStream: InputStream): String {
        var documentXmlBytes: ByteArray? = null
        ZipInputStream(BufferedInputStream(inputStream)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory && entry.name.equals("word/document.xml", ignoreCase = true)) {
                    val out = ByteArrayOutputStream()
                    zis.copyTo(out)
                    documentXmlBytes = out.toByteArray()
                    break
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        val xmlBytes = documentXmlBytes
            ?: throw IllegalArgumentException("Document Word (.docx) invalide : contenu word/document.xml introuvable.")

        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = true
        }
        val parser = factory.newPullParser()
        parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")

        val result = StringBuilder()
        val currentParagraph = StringBuilder()
        var insideTextTag = false

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            val tagName = parser.name?.substringAfter(':') ?: ""
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (tagName) {
                        "p" -> currentParagraph.clear()
                        "t", "delText", "instrText" -> {
                            if (tagName == "t") insideTextTag = true
                        }
                        "br", "cr" -> currentParagraph.append('\n')
                        "tab" -> currentParagraph.append("  ")
                    }
                }
                XmlPullParser.TEXT -> {
                    if (insideTextTag) {
                        currentParagraph.append(parser.text.orEmpty())
                    }
                }
                XmlPullParser.END_TAG -> {
                    when (tagName) {
                        "t" -> insideTextTag = false
                        "p" -> {
                            val line = currentParagraph.toString().trim()
                            if (line.isNotEmpty()) {
                                result.append(line).append('\n')
                            }
                            currentParagraph.clear()
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return result.toString()
    }

    fun parseCVFromText(rawText: String, existing: CVEntity): CVEntity {
        val cleanedLines = rawText
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .lines()
            .map { line -> line.replace('\u00A0', ' ').replace(Regex("[ \\t]+"), " ").trim() }
            .filter { line ->
                line.isNotBlank() &&
                    !line.contains("Généré avec CV Pro", ignoreCase = true) &&
                    !line.contains("Version Gratuite - Abonnez-vous", ignoreCase = true)
            }

        if (cleanedLines.isEmpty()) return existing

        val emailRegex = Regex("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}")
        val phoneRegex = Regex("(?:\\+|00)\\d[\\d\\s\\-().]{6,18}\\d|\\b0\\d(?:[\\s.\\-]?\\d{2,3}){3,4}\\b")

        val fullText = cleanedLines.joinToString("\n")
        val extractedEmail = emailRegex.find(fullText)?.value?.trim().orEmpty()
        val extractedPhone = phoneRegex.find(fullText)?.value?.trim()
            ?.replace(Regex("\\s{2,}"), " ")
            .orEmpty()

        val sectionBuckets = mutableMapOf<SectionType, MutableList<String>>(
            SectionType.HEADER to mutableListOf(),
            SectionType.PROFIL to mutableListOf(),
            SectionType.EXPERIENCE to mutableListOf(),
            SectionType.FORMATION to mutableListOf(),
            SectionType.COMPETENCES to mutableListOf(),
            SectionType.LANGUES to mutableListOf(),
            SectionType.REFERENCES to mutableListOf(),
            SectionType.OTHER to mutableListOf()
        )

        var currentSection = SectionType.HEADER
        for (line in cleanedLines) {
            val detected = detectSectionHeading(line)
            if (detected != null) {
                currentSection = detected.first
                val inlineRemainder = detected.second
                if (inlineRemainder.isNotBlank()) {
                    sectionBuckets[currentSection]?.add(inlineRemainder)
                }
            } else {
                sectionBuckets[currentSection]?.add(line)
            }
        }

        val headerLines = sectionBuckets[SectionType.HEADER].orEmpty()
        val contactSearchLines = if (headerLines.isNotEmpty()) headerLines else cleanedLines.take(12)

        var parsedName = ""
        var parsedPostNom = ""
        var parsedPrenom = ""
        var parsedTitle = ""
        var parsedAddress = ""
        var parsedBirthDate = ""
        var parsedSexe = ""
        var parsedEtatCivil = ""
        var parsedProvince = ""
        var parsedNationalite = ""

        val birthPrefixRegex = Regex(
            "^(?:lieu\\s+et\\s+date\\s+de\\s+naissance|n[ée](?:\\(?e\\)?)?\\s+le|date\\s+de\\s+naissance|naissance|dob|birth\\s*(?:date|day)?)\\s*[:\\-]?\\s*(.+)$",
            RegexOption.IGNORE_CASE
        )
        val addressPrefixRegex = Regex(
            "^(?:adresse|address|localisation|ville|r[ée]sidence|lieu)\\s*[:\\-]?\\s*(.+)$",
            RegexOption.IGNORE_CASE
        )
        val namePrefixRegex = Regex("^(?:nom(?:\\s+complet)?|full\\s+name|name)\\s*[:\\-]\\s*(.+)$", RegexOption.IGNORE_CASE)
        val postNomPrefixRegex = Regex("^post[\\s\\-–—]*nom\\s*[:\\-]\\s*(.+)$", RegexOption.IGNORE_CASE)
        val prenomPrefixRegex = Regex("^pr[ée]nom\\s*[:\\-]\\s*(.+)$", RegexOption.IGNORE_CASE)
        val sexePrefixRegex = Regex("^(?:sexe|genre|gender)\\s*[:\\-]\\s*(.+)$", RegexOption.IGNORE_CASE)
        val etatCivilPrefixRegex = Regex("^[ée]tat[\\s\\-–—]*civil\\s*[:\\-]\\s*(.+)$", RegexOption.IGNORE_CASE)
        val provincePrefixRegex = Regex("^province(?:\\s+d['’]?origine)?\\s*[:\\-]\\s*(.+)$", RegexOption.IGNORE_CASE)
        val natPrefixRegex = Regex("^nationalit[ée]\\s*[:\\-]\\s*(.+)$", RegexOption.IGNORE_CASE)
        val skipParentLineRegex = Regex("^(?:nom\\s+du\\s+p[èe]re|nom\\s+de\\s+la\\s+m[èe]re|territoire)\\s*[:\\-]", RegexOption.IGNORE_CASE)
        val titlePrefixRegex = Regex("^(?:titre|poste(?:\\s+vis[ée]|\\s+recherch[ée])?|profession|title|role)\\s*[:\\-]\\s*(.+)$", RegexOption.IGNORE_CASE)
        val emailPrefixRegex = Regex("^(?:e-?mail|courriel)\\s*[:\\-]\\s*", RegexOption.IGNORE_CASE)
        val phonePrefixRegex = Regex("^(?:t[ée]l(?:[ée]phone)?|phone|mobile|gsm|whatsapp)\\s*[:\\-]\\s*", RegexOption.IGNORE_CASE)

        val candidateHeaderTextLines = mutableListOf<String>()

        for (line in contactSearchLines) {
            if (skipParentLineRegex.containsMatchIn(line)) continue

            postNomPrefixRegex.find(line)?.let { match ->
                if (parsedPostNom.isBlank()) parsedPostNom = match.groupValues[1].trim()
                return@let
            }
            if (postNomPrefixRegex.containsMatchIn(line)) continue

            prenomPrefixRegex.find(line)?.let { match ->
                if (parsedPrenom.isBlank()) parsedPrenom = match.groupValues[1].trim()
                return@let
            }
            if (prenomPrefixRegex.containsMatchIn(line)) continue

            sexePrefixRegex.find(line)?.let { match ->
                if (parsedSexe.isBlank()) parsedSexe = match.groupValues[1].trim()
                return@let
            }
            if (sexePrefixRegex.containsMatchIn(line)) continue

            etatCivilPrefixRegex.find(line)?.let { match ->
                if (parsedEtatCivil.isBlank()) parsedEtatCivil = match.groupValues[1].trim()
                return@let
            }
            if (etatCivilPrefixRegex.containsMatchIn(line)) continue

            provincePrefixRegex.find(line)?.let { match ->
                if (parsedProvince.isBlank()) parsedProvince = match.groupValues[1].trim()
                return@let
            }
            if (provincePrefixRegex.containsMatchIn(line)) continue

            natPrefixRegex.find(line)?.let { match ->
                if (parsedNationalite.isBlank()) parsedNationalite = match.groupValues[1].trim()
                return@let
            }
            if (natPrefixRegex.containsMatchIn(line)) continue

            birthPrefixRegex.find(line)?.let { match ->
                if (parsedBirthDate.isBlank()) parsedBirthDate = match.groupValues[1].trim()
                return@let
            }
            if (birthPrefixRegex.containsMatchIn(line)) continue

            addressPrefixRegex.find(line)?.let { match ->
                if (parsedAddress.isBlank()) parsedAddress = match.groupValues[1].trim()
                return@let
            }
            if (addressPrefixRegex.containsMatchIn(line)) continue

            namePrefixRegex.find(line)?.let { match ->
                if (parsedName.isBlank()) parsedName = match.groupValues[1].trim()
                return@let
            }
            if (namePrefixRegex.containsMatchIn(line)) continue

            titlePrefixRegex.find(line)?.let { match ->
                if (parsedTitle.isBlank()) parsedTitle = match.groupValues[1].trim()
                return@let
            }
            if (titlePrefixRegex.containsMatchIn(line)) continue

            // Strip emails, phones, and contact labels to see if descriptive header text remains
            var remainder = line
                .replace(emailRegex, "")
                .replace(phoneRegex, "")
                .replace(emailPrefixRegex, "")
                .replace(phonePrefixRegex, "")
                .replace(Regex("^(?:contact|coordonn[ée]es)\\s*[:\\-]?\\s*", RegexOption.IGNORE_CASE), "")

            val pipeSegments = remainder
                .split('|', '•', '·', ';')
                .map { it.trim().trim('-', ',', '/', ':') }
                .filter { it.length >= 2 }

            for (seg in pipeSegments) {
                val lowerSeg = normalizeForMatch(seg)
                if (lowerSeg == "cv" || lowerSeg == "curriculum vitae" || lowerSeg == "resume") continue
                if (looksLikeAddress(seg) && parsedAddress.isBlank() && candidateHeaderTextLines.isNotEmpty()) {
                    parsedAddress = seg
                } else {
                    candidateHeaderTextLines.add(seg)
                }
            }
        }

        if (parsedPostNom.isNotBlank() || parsedPrenom.isNotBlank()) {
            parsedName = listOf(parsedName, parsedPostNom, parsedPrenom)
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .trim()
        }
        if (parsedName.isBlank() && candidateHeaderTextLines.isNotEmpty()) {
            parsedName = candidateHeaderTextLines.first()
                .replace(Regex("\\s{2,}"), " ")
                .take(80)
        }
        if (parsedTitle.isBlank() && candidateHeaderTextLines.size >= 2) {
            val second = candidateHeaderTextLines[1]
            if (!looksLikeAddress(second) && !second.equals(parsedName, ignoreCase = true)) {
                parsedTitle = second.take(110)
            }
        }
        if (parsedAddress.isBlank()) {
            parsedAddress = candidateHeaderTextLines.drop(1).firstOrNull { looksLikeAddress(it) }.orEmpty()
        }

        val profilLines = sectionBuckets[SectionType.PROFIL].orEmpty()
        val parsedProfil = profilLines.joinToString(" ").replace(Regex("\\s{2,}"), " ").trim()

        val expLines = sectionBuckets[SectionType.EXPERIENCE].orEmpty()
        val parsedExperiences = parseExperiences(expLines)

        val formLines = sectionBuckets[SectionType.FORMATION].orEmpty()
        val parsedFormations = parseFormations(formLines)

        val skillLines = sectionBuckets[SectionType.COMPETENCES].orEmpty()
        val parsedSkills = parseTagList(skillLines)

        val langLines = sectionBuckets[SectionType.LANGUES].orEmpty()
        val parsedLanguages = parseTagList(langLines)

        val refLines = sectionBuckets[SectionType.REFERENCES].orEmpty()
            .map { it.replace(bulletPrefixRegex, "").trim() }
            .filter { it.length >= 3 }

        val existingExtras = CVJsonHelper.parseExtras(existing.certificationsJson)
        val mergedExtras = CVExtraData(
            sexe = parsedSexe.ifBlank { existingExtras.sexe },
            etatCivil = parsedEtatCivil.ifBlank { existingExtras.etatCivil },
            nationalite = parsedNationalite.ifBlank { existingExtras.nationalite },
            province = parsedProvince.ifBlank { existingExtras.province },
            references = if (refLines.isNotEmpty()) refLines else existingExtras.references
        )

        val hasSubstantialImport = parsedExperiences.isNotEmpty() ||
            parsedFormations.isNotEmpty() ||
            parsedSkills.isNotEmpty() ||
            parsedProfil.isNotBlank() ||
            extractedEmail.isNotBlank()

        return existing.copy(
            nom = parsedName.ifBlank { existing.nom },
            titre = parsedTitle.ifBlank { if (hasSubstantialImport) "" else existing.titre },
            tel = extractedPhone.ifBlank { if (hasSubstantialImport) "" else existing.tel },
            email = extractedEmail.ifBlank { if (hasSubstantialImport) "" else existing.email },
            adresse = parsedAddress.ifBlank { if (hasSubstantialImport) "" else existing.adresse },
            dateNaissance = parsedBirthDate.ifBlank { if (hasSubstantialImport) "" else existing.dateNaissance },
            profil = parsedProfil.ifBlank { if (hasSubstantialImport) "" else existing.profil },
            experiencesJson = when {
                parsedExperiences.isNotEmpty() -> CVJsonHelper.serializeExperiences(parsedExperiences)
                hasSubstantialImport -> "[]"
                else -> existing.experiencesJson
            },
            formationsJson = when {
                parsedFormations.isNotEmpty() -> CVJsonHelper.serializeFormations(parsedFormations)
                hasSubstantialImport -> "[]"
                else -> existing.formationsJson
            },
            competencesJson = when {
                parsedSkills.isNotEmpty() -> CVJsonHelper.serializeStringList(parsedSkills)
                hasSubstantialImport -> "[]"
                else -> existing.competencesJson
            },
            languesJson = when {
                parsedLanguages.isNotEmpty() -> CVJsonHelper.serializeStringList(parsedLanguages)
                hasSubstantialImport -> "[]"
                else -> existing.languesJson
            },
            certificationsJson = CVJsonHelper.serializeExtras(mergedExtras)
        )
    }

    private fun detectSectionHeading(rawLine: String): Pair<SectionType, String>? {
        val cleaned = rawLine
            .trimStart('#', '*', '-', '•', '▪', ' ')
            .replace(Regex("^(?:[IVX]{1,5}|\\d{1,2})\\s*[.)\\-]\\s+", RegexOption.IGNORE_CASE), "")
            .trim()
        if (cleaned.length > 55) return null

        val colonIdx = cleaned.indexOf(':')
        val headingPart = if (colonIdx in 2..36) cleaned.substring(0, colonIdx).trim() else cleaned
        val remainder = if (colonIdx in 2..36) cleaned.substring(colonIdx + 1).trim() else ""

        val norm = normalizeForMatch(headingPart)
        if (norm.isBlank()) return null

        val type = when {
            norm in setOf("identites", "identite", "etat civil", "etat-civil", "informations personnelles") ->
                SectionType.HEADER

            norm in setOf(
                "profil", "profil professionnel", "resume", "resume professionnel",
                "a propos", "a propos de moi", "presentation", "summary",
                "professional summary", "profile", "about", "about me", "objectif", "objective"
            ) -> SectionType.PROFIL

            norm in setOf(
                "experience", "experiences", "experience professionnelle",
                "experiences professionnelles", "parcours professionnel",
                "work experience", "professional experience", "employment",
                "employment history", "career history", "stages et experiences"
            ) -> SectionType.EXPERIENCE

            norm in setOf(
                "formation", "formations", "formations & diplomes", "formations et diplomes",
                "education", "etudes", "etudes faites", "etudes & formations", "etudes et formations",
                "diplomes", "parcours academique", "academic background", "scolarite"
            ) -> SectionType.FORMATION

            norm in setOf(
                "competences", "competence", "competences cles", "competences techniques",
                "competences professionnelles", "savoir-faire", "savoir faire",
                "autre connaissances", "autres connaissances", "connaissances",
                "skills", "technical skills", "core competencies", "expertise", "atouts"
            ) -> SectionType.COMPETENCES

            norm in setOf(
                "langues", "langue", "langues parlees", "langues maitrisees", "languages"
            ) -> SectionType.LANGUES

            norm in setOf(
                "references", "personnes de references", "personnes de refferences", "personne de reference"
            ) -> SectionType.REFERENCES

            norm in setOf(
                "centres d'interet", "centres dinteret", "interets", "loisirs",
                "hobbies", "interests", "certifications", "projets",
                "activites extraprofessionnelles", "mes valeurs", "publications"
            ) -> SectionType.OTHER

            else -> null
        } ?: return null

        return type to remainder
    }

    private val periodRegex = Regex(
        "(?:(?:janv?|fevr?|fév|mars|avr|mai|juin|juil|aout|août|sept?|oct|nov|dec|déc|jan|feb|mar|apr|may|jun|jul|aug|sep)\\.?\\s+)?(?:19|20)\\d{2}\\s*(?:[-–—/]|au|to|à)\\s*(?:(?:(?:janv?|fevr?|fév|mars|avr|mai|juin|juil|aout|août|sept?|oct|nov|dec|déc|jan|feb|mar|apr|may|jun|jul|aug|sep)\\.?\\s+)?(?:19|20)\\d{2}|pr[ée]sent|aujourd['’]?hui|actuel(?:lement)?|en cours|now|current|present)",
        RegexOption.IGNORE_CASE
    )
    private val singleYearRegex = Regex("\\b(?:19|20)\\d{2}\\b")
    private val bulletPrefixRegex = Regex("^[•▪·✓✔➢➤\\-*+]\\s+")

    internal fun parseExperiences(lines: List<String>): List<ExperienceItem> {
        if (lines.isEmpty()) return emptyList()

        val items = mutableListOf<ExperienceItem>()
        var currentPoste = ""
        var currentCompany = ""
        var currentVille = ""
        var currentDate = ""
        val currentDesc = mutableListOf<String>()

        fun flushCurrent() {
            if (currentPoste.isNotBlank() || currentCompany.isNotBlank() || currentDesc.isNotEmpty()) {
                items.add(
                    ExperienceItem(
                        poste = currentPoste.ifBlank { currentCompany.ifBlank { "Expérience professionnelle" } },
                        entreprise = currentCompany,
                        ville = currentVille,
                        dateDebutFin = currentDate,
                        description = currentDesc.joinToString("\n")
                    )
                )
            }
            currentPoste = ""
            currentCompany = ""
            currentVille = ""
            currentDate = ""
            currentDesc.clear()
        }

        for (raw in lines) {
            val isBullet = bulletPrefixRegex.containsMatchIn(raw)
            val clean = raw.replace(bulletPrefixRegex, "").trim()
            if (clean.isBlank()) continue

            val strippedPeriodLabel = clean
                .replace(Regex("^(?:p[ée]riode|period|dates?)\\s*[:\\-]\\s*", RegexOption.IGNORE_CASE), "")
                .trim()

            val periodMatch = periodRegex.find(strippedPeriodLabel)
            val hasExplicitSeparator = !isBullet && (
                clean.contains(" — ") ||
                    clean.contains(" – ") ||
                    clean.contains(" | ") ||
                    clean.contains(" chez ", ignoreCase = true) ||
                    clean.contains(" @ ")
                )

            // Period-only or date-label line belonging to the current experience header
            if (!isBullet && currentPoste.isNotBlank() && currentDate.isBlank() &&
                periodMatch != null && clean.length <= periodMatch.value.length + 14
            ) {
                currentDate = periodMatch.value.trim()
                continue
            }

            val startsNewByHeader = !isBullet && (
                hasExplicitSeparator ||
                    (periodMatch != null && (currentDesc.isNotEmpty() || currentPoste.isBlank() || currentDate.isNotBlank())) ||
                    (currentDesc.isNotEmpty() && clean.length in 4..80 && !clean.endsWith("."))
                )

            if (startsNewByHeader) {
                if (currentPoste.isNotBlank() && (currentDesc.isNotEmpty() || hasExplicitSeparator || currentDate.isNotBlank())) {
                    flushCurrent()
                }

                var headerText = clean
                if (periodMatch != null) {
                    currentDate = periodMatch.value.trim()
                    headerText = headerText.replace(periodMatch.value, " ")
                        .trim(' ', '-', '–', '—', '|', ',', '(', ')')
                }

                // Extract optional trailing city in parentheses e.g. "SmartTech (Kolwezi)"
                val parenCity = Regex("\\(([^()]{2,28})\\)\\s*$").find(headerText)
                if (parenCity != null && !parenCity.groupValues[1].any { it.isDigit() }) {
                    currentVille = parenCity.groupValues[1].trim()
                    headerText = headerText.removeRange(parenCity.range).trim()
                }

                val parts = when {
                    headerText.contains(" — ") -> headerText.split(" — ", limit = 2)
                    headerText.contains(" – ") -> headerText.split(" – ", limit = 2)
                    headerText.contains(" | ") -> headerText.split(" | ", limit = 2)
                    headerText.contains(" chez ", ignoreCase = true) -> headerText.split(Regex("\\s+chez\\s+", RegexOption.IGNORE_CASE), limit = 2)
                    headerText.contains(" @ ") -> headerText.split(" @ ", limit = 2)
                    headerText.contains(" - ") -> headerText.split(" - ", limit = 2)
                    else -> listOf(headerText)
                }.map { it.trim() }.filter { it.isNotBlank() }

                when (parts.size) {
                    0 -> Unit
                    1 -> {
                        if (currentPoste.isBlank()) currentPoste = parts[0]
                        else if (currentCompany.isBlank()) currentCompany = parts[0]
                        else currentDesc.add(parts[0])
                    }
                    else -> {
                        currentPoste = parts[0]
                        currentCompany = parts[1]
                    }
                }
            } else {
                // If we don't have a company yet and line is short non-bullet right after poste, use it as company
                if (!isBullet && currentPoste.isNotBlank() && currentCompany.isBlank() && currentDesc.isEmpty() && clean.length <= 55 && !clean.endsWith(".")) {
                    currentCompany = clean
                } else if (currentPoste.isBlank()) {
                    currentPoste = clean
                } else {
                    currentDesc.add(clean)
                }
            }
        }
        flushCurrent()
        return items
    }

    internal fun parseFormations(lines: List<String>): List<FormationItem> {
        if (lines.isEmpty()) return emptyList()

        val items = mutableListOf<FormationItem>()
        var currentDiplome = ""
        var currentEcole = ""
        var currentAnnee = ""
        val currentDesc = mutableListOf<String>()

        fun flushCurrent() {
            if (currentDiplome.isNotBlank() || currentEcole.isNotBlank() || currentDesc.isNotEmpty()) {
                items.add(
                    FormationItem(
                        diplome = currentDiplome.ifBlank { currentEcole.ifBlank { "Formation" } },
                        ecole = currentEcole,
                        annee = currentAnnee,
                        description = currentDesc.joinToString(" ")
                    )
                )
            }
            currentDiplome = ""
            currentEcole = ""
            currentAnnee = ""
            currentDesc.clear()
        }

        for (raw in lines) {
            val isBullet = bulletPrefixRegex.containsMatchIn(raw)
            val clean = raw.replace(bulletPrefixRegex, "").trim()
            if (clean.isBlank()) continue

            val strippedYearLabel = clean
                .replace(Regex("^(?:ann[ée]e|year|p[ée]riode|dates?)\\s*[:\\-]\\s*", RegexOption.IGNORE_CASE), "")
                .trim()
            val yearMatch = periodRegex.find(strippedYearLabel) ?: singleYearRegex.find(strippedYearLabel)

            // Year-only line belonging to current formation
            if (!isBullet && currentDiplome.isNotBlank() && currentAnnee.isBlank() &&
                yearMatch != null && strippedYearLabel.length <= yearMatch.value.length + 10
            ) {
                currentAnnee = yearMatch.value.trim()
                continue
            }

            val hasSep = !isBullet && (
                clean.contains(" — ") ||
                    clean.contains(" – ") ||
                    clean.contains(" | ") ||
                    clean.contains(" - ")
                )

            val startsNew = !isBullet && (
                hasSep ||
                    (yearMatch != null && (currentDiplome.isBlank() || currentAnnee.isNotBlank() || currentDesc.isNotEmpty()))
                )

            if (startsNew || currentDiplome.isBlank()) {
                if (currentDiplome.isNotBlank() && (hasSep || currentAnnee.isNotBlank() || currentDesc.isNotEmpty())) {
                    flushCurrent()
                }
                var text = clean
                if (yearMatch != null) {
                    currentAnnee = yearMatch.value.trim()
                    text = text.replace(yearMatch.value, " ")
                        .trim(' ', '-', '–', '—', '|', ',', '(', ')')
                }
                val parts = when {
                    text.contains(" — ") -> text.split(" — ", limit = 2)
                    text.contains(" – ") -> text.split(" – ", limit = 2)
                    text.contains(" | ") -> text.split(" | ", limit = 2)
                    text.contains(" - ") -> text.split(" - ", limit = 2)
                    else -> listOf(text)
                }.map { it.trim() }.filter { it.isNotBlank() }

                if (parts.isNotEmpty()) currentDiplome = parts[0]
                if (parts.size > 1) currentEcole = parts[1]
            } else if (!isBullet && currentEcole.isBlank() && clean.length <= 70 && !clean.endsWith(".")) {
                currentEcole = clean
            } else {
                currentDesc.add(clean)
            }
        }
        flushCurrent()
        return items
    }

    internal fun parseTagList(lines: List<String>): List<String> {
        if (lines.isEmpty()) return emptyList()
        val results = mutableListOf<String>()
        val seen = HashSet<String>()
        for (line in lines) {
            val cleaned = line.replace(bulletPrefixRegex, "").trim()
            if (cleaned.isBlank()) continue
            val parts = cleaned.split(Regex("[,;|•·▪]"))
            for (part in parts) {
                val item = part.replace(bulletPrefixRegex, "").trim()
                if (item.length in 2..65) {
                    val key = normalizeForMatch(item)
                    if (seen.add(key)) {
                        results.add(item)
                    }
                }
            }
        }
        return results.take(18)
    }

    private fun looksLikeAddress(text: String): Boolean {
        val norm = normalizeForMatch(text)
        val cues = listOf(
            "rdc", "congo", "kinshasa", "kolwezi", "lubumbashi", "lualaba", "haut-katanga",
            "paris", "lyon", "marseille", "bruxelles", "montreal", "abidjan", "dakar", "douala",
            "yaounde", "kigali", "nairobi", "avenue", "rue", "commune", "quartier", "boulevard",
            "france", "belgique", "canada", "suisse", "maroc", "senegal", "cote d'ivoire",
            "cameroon", "cameroun", "city", "street"
        )
        return cues.any { norm.contains(it) } ||
            (text.contains(",") && text.length in 6..55 && !text.contains("@"))
    }

    private fun normalizeForMatch(input: String): String {
        val decomposed = Normalizer.normalize(input.trim().lowercase(), Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("\\s+"), " ")
            .trim(':', '-', ' ', '.')
    }
}
