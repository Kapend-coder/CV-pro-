package com.example.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.BufferedInputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.zip.ZipInputStream

enum class SupportedDocFormat(val label: String, val extension: String) {
    PDF("PDF", "pdf"),
    WORD("Word (.docx)", "docx"),
    EXCEL("Excel (.xlsx)", "xlsx"),
    POWERPOINT("PowerPoint (.pptx)", "pptx"),
    TEXT("Texte", "txt")
}

data class PreparedDocumentPayload(
    val fileName: String,
    val format: SupportedDocFormat,
    val originalMimeType: String,
    val originalSizeBytes: Long,
    val geminiBytes: ByteArray,
    val geminiMimeType: String,
    val previewSnippet: String,
    val extractedText: String? = null
)

object DocumentAnalysisHelper {

    private const val MAX_INLINE_PDF_BYTES = 18 * 1024 * 1024 // Keep base64 payload safely under 20MB
    private const val MAX_EXTRACTED_TEXT_CHARS = 180_000

    @Volatile
    private var pdfBoxInitialized = false

    fun prepareDocument(context: Context, uri: Uri): PreparedDocumentPayload {
        val fileName = queryDisplayName(context, uri)
        val mimeType = context.contentResolver.getType(uri)?.lowercase().orEmpty()
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Impossible d'ouvrir le fichier sélectionné.")

        return prepareDocumentFromBytes(
            rawBytes = rawBytes,
            fileName = fileName,
            mimeType = mimeType
        )
    }

    internal fun prepareDocumentFromBytes(
        rawBytes: ByteArray,
        fileName: String,
        mimeType: String
    ): PreparedDocumentPayload {
        if (rawBytes.isEmpty()) {
            throw IllegalArgumentException("Le fichier sélectionné est vide.")
        }

        val lowerName = fileName.lowercase()
        val isPdfSignature = rawBytes.size >= 4 &&
            rawBytes[0] == '%'.code.toByte() &&
            rawBytes[1] == 'P'.code.toByte() &&
            rawBytes[2] == 'D'.code.toByte() &&
            rawBytes[3] == 'F'.code.toByte()
        val isZipSignature = rawBytes.size >= 2 &&
            rawBytes[0] == 'P'.code.toByte() &&
            rawBytes[1] == 'K'.code.toByte()

        val zipDetectedFormat = if (isZipSignature) detectOfficeFormatInZip(rawBytes) else null

        return when {
            isPdfSignature || mimeType.contains("pdf") || lowerName.endsWith(".pdf") -> {
                if (rawBytes.size > MAX_INLINE_PDF_BYTES) {
                    throw IllegalArgumentException(
                        "Le PDF dépasse la limite d'envoi direct (18 Mo max). Réduisez la taille du fichier."
                    )
                }
                PreparedDocumentPayload(
                    fileName = fileName,
                    format = SupportedDocFormat.PDF,
                    originalMimeType = "application/pdf",
                    originalSizeBytes = rawBytes.size.toLong(),
                    geminiBytes = rawBytes,
                    geminiMimeType = "application/pdf",
                    previewSnippet = "Document PDF prêt pour l'analyse (${formatSize(rawBytes.size.toLong())}).",
                    extractedText = null
                )
            }

            mimeType.contains("wordprocessingml") || lowerName.endsWith(".docx") || zipDetectedFormat == SupportedDocFormat.WORD -> {
                if (!isZipSignature) {
                    throw IllegalArgumentException("Fichier Word (.docx) invalide ou corrompu.")
                }
                val text = CVDocumentImporter.extractTextFromDocxStream(ByteArrayInputStream(rawBytes))
                buildTextPayload(
                    fileName = fileName,
                    format = SupportedDocFormat.WORD,
                    originalMime = "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    originalSize = rawBytes.size.toLong(),
                    extractedText = text
                )
            }

            mimeType.contains("spreadsheetml") || lowerName.endsWith(".xlsx") || zipDetectedFormat == SupportedDocFormat.EXCEL -> {
                if (!isZipSignature) {
                    throw IllegalArgumentException("Fichier Excel (.xlsx) invalide ou corrompu.")
                }
                val text = extractTextFromXlsxStream(ByteArrayInputStream(rawBytes))
                buildTextPayload(
                    fileName = fileName,
                    format = SupportedDocFormat.EXCEL,
                    originalMime = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    originalSize = rawBytes.size.toLong(),
                    extractedText = text
                )
            }

            mimeType.contains("presentationml") || lowerName.endsWith(".pptx") || zipDetectedFormat == SupportedDocFormat.POWERPOINT -> {
                if (!isZipSignature) {
                    throw IllegalArgumentException("Fichier PowerPoint (.pptx) invalide ou corrompu.")
                }
                val text = extractTextFromPptxStream(ByteArrayInputStream(rawBytes))
                buildTextPayload(
                    fileName = fileName,
                    format = SupportedDocFormat.POWERPOINT,
                    originalMime = "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                    originalSize = rawBytes.size.toLong(),
                    extractedText = text
                )
            }

            lowerName.endsWith(".doc") || lowerName.endsWith(".xls") || lowerName.endsWith(".ppt") -> {
                throw IllegalArgumentException(
                    "Ancien format Office (.doc/.xls/.ppt) non supporté. Enregistrez en .docx, .xlsx, .pptx ou .pdf."
                )
            }

            mimeType.startsWith("text/") || lowerName.endsWith(".txt") || lowerName.endsWith(".csv") -> {
                val text = rawBytes.toString(Charsets.UTF_8)
                buildTextPayload(
                    fileName = fileName,
                    format = SupportedDocFormat.TEXT,
                    originalMime = mimeType.ifBlank { "text/plain" },
                    originalSize = rawBytes.size.toLong(),
                    extractedText = text
                )
            }

            else -> {
                throw IllegalArgumentException(
                    "Format non supporté ($fileName). Formats acceptés : PDF (.pdf), Word (.docx), Excel (.xlsx), PowerPoint (.pptx)."
                )
            }
        }
    }

    private fun detectOfficeFormatInZip(zipBytes: ByteArray): SupportedDocFormat? {
        return try {
            ZipInputStream(BufferedInputStream(ByteArrayInputStream(zipBytes))).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val name = entry.name.lowercase()
                    when {
                        name == "word/document.xml" -> return SupportedDocFormat.WORD
                        name == "xl/workbook.xml" || name.startsWith("xl/worksheets/") -> return SupportedDocFormat.EXCEL
                        name == "ppt/presentation.xml" || name.startsWith("ppt/slides/") -> return SupportedDocFormat.POWERPOINT
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    fun extractPdfTextBytesFallback(context: Context, bytes: ByteArray): String {
        if (!pdfBoxInitialized) {
            PDFBoxResourceLoader.init(context.applicationContext)
            pdfBoxInitialized = true
        }
        val text = PDDocument.load(ByteArrayInputStream(bytes)).use { document ->
            PDFTextStripper().apply { sortByPosition = true }.getText(document)
        }.trim()
        return if (text.length > MAX_EXTRACTED_TEXT_CHARS) {
            text.take(MAX_EXTRACTED_TEXT_CHARS)
        } else {
            text
        }
    }

    private fun buildTextPayload(
        fileName: String,
        format: SupportedDocFormat,
        originalMime: String,
        originalSize: Long,
        extractedText: String
    ): PreparedDocumentPayload {
        val trimmed = extractedText.trim()
        if (trimmed.isEmpty()) {
            throw IllegalArgumentException("Aucun texte exploitable trouvé dans « $fileName ».")
        }
        val capped = if (trimmed.length > MAX_EXTRACTED_TEXT_CHARS) {
            trimmed.take(MAX_EXTRACTED_TEXT_CHARS) + "\n[Contenu tronqué pour respecter la limite d'envoi]"
        } else {
            trimmed
        }
        val textBytes = capped.toByteArray(Charsets.UTF_8)
        return PreparedDocumentPayload(
            fileName = fileName,
            format = format,
            originalMimeType = originalMime,
            originalSizeBytes = originalSize,
            geminiBytes = textBytes,
            geminiMimeType = "text/plain",
            previewSnippet = capped.lines().filter { it.isNotBlank() }.take(4).joinToString(" • ").take(180),
            extractedText = capped
        )
    }

    fun extractTextFromXlsxStream(inputStream: InputStream): String {
        val zipEntries = mutableMapOf<String, ByteArray>()
        ZipInputStream(BufferedInputStream(inputStream)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory && (
                        entry.name.equals("xl/sharedStrings.xml", ignoreCase = true) ||
                            (entry.name.startsWith("xl/worksheets/sheet", ignoreCase = true) &&
                                entry.name.endsWith(".xml", ignoreCase = true))
                        )
                ) {
                    val out = ByteArrayOutputStream()
                    zis.copyTo(out)
                    zipEntries[entry.name.lowercase()] = out.toByteArray()
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val sharedStrings = zipEntries["xl/sharedstrings.xml"]?.let { parseSharedStrings(it) } ?: emptyList()
        val sheetNames = zipEntries.keys
            .filter { it.startsWith("xl/worksheets/sheet") }
            .sortedBy { name ->
                Regex("sheet(\\d+)\\.xml").find(name)?.groupValues?.get(1)?.toIntOrNull() ?: Int.MAX_VALUE
            }

        if (sheetNames.isEmpty()) {
            throw IllegalArgumentException("Document Excel (.xlsx) invalide : aucune feuille trouvée.")
        }

        val sb = StringBuilder()
        sheetNames.forEachIndexed { index, key ->
            val sheetBytes = zipEntries[key] ?: return@forEachIndexed
            val rows = parseWorksheetRows(sheetBytes, sharedStrings)
            if (rows.isNotEmpty()) {
                sb.append("=== Feuille ").append(index + 1).append(" ===\n")
                rows.forEach { row ->
                    sb.append(row.joinToString(" | ")).append('\n')
                }
                sb.append('\n')
            }
        }
        return sb.toString()
    }

    private fun parseSharedStrings(xmlBytes: ByteArray): List<String> {
        val result = mutableListOf<String>()
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = true }
        val parser = factory.newPullParser()
        parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")

        val currentSi = StringBuilder()
        var insideSi = false
        var insideT = false
        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            val tag = parser.name?.substringAfter(':') ?: ""
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (tag) {
                        "si" -> {
                            insideSi = true
                            currentSi.clear()
                        }
                        "t" -> if (insideSi) insideT = true
                    }
                }
                XmlPullParser.TEXT -> {
                    if (insideSi && insideT) currentSi.append(parser.text.orEmpty())
                }
                XmlPullParser.END_TAG -> {
                    when (tag) {
                        "t" -> insideT = false
                        "si" -> {
                            result.add(currentSi.toString().trim())
                            insideSi = false
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return result
    }

    private fun parseWorksheetRows(xmlBytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = true }
        val parser = factory.newPullParser()
        parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")

        var currentRow = mutableListOf<String>()
        var currentCellType = ""
        var currentCellValue = StringBuilder()
        var insideRow = false
        var insideCell = false
        var insideValueOrText = false

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            val tag = parser.name?.substringAfter(':') ?: ""
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (tag) {
                        "row" -> {
                            insideRow = true
                            currentRow = mutableListOf()
                        }
                        "c" -> if (insideRow) {
                            insideCell = true
                            currentCellType = parser.getAttributeValue(null, "t").orEmpty()
                            currentCellValue.clear()
                        }
                        "v", "t" -> if (insideCell) {
                            insideValueOrText = true
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    if (insideCell && insideValueOrText) {
                        currentCellValue.append(parser.text.orEmpty())
                    }
                }
                XmlPullParser.END_TAG -> {
                    when (tag) {
                        "v", "t" -> insideValueOrText = false
                        "c" -> {
                            if (insideCell) {
                                val rawVal = currentCellValue.toString().trim()
                                val resolved = if (currentCellType == "s") {
                                    val idx = rawVal.toIntOrNull()
                                    if (idx != null && idx in sharedStrings.indices) sharedStrings[idx] else rawVal
                                } else {
                                    rawVal
                                }
                                if (resolved.isNotBlank()) {
                                    currentRow.add(resolved)
                                }
                            }
                            insideCell = false
                        }
                        "row" -> {
                            if (insideRow && currentRow.isNotEmpty()) {
                                rows.add(currentRow)
                            }
                            insideRow = false
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return rows
    }

    fun extractTextFromPptxStream(inputStream: InputStream): String {
        val slides = mutableMapOf<Int, ByteArray>()
        ZipInputStream(BufferedInputStream(inputStream)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    val match = Regex("ppt/slides/slide(\\d+)\\.xml", RegexOption.IGNORE_CASE).matchEntire(entry.name)
                    if (match != null) {
                        val slideNum = match.groupValues[1].toIntOrNull()
                        if (slideNum != null) {
                            val out = ByteArrayOutputStream()
                            zis.copyTo(out)
                            slides[slideNum] = out.toByteArray()
                        }
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        if (slides.isEmpty()) {
            throw IllegalArgumentException("Document PowerPoint (.pptx) invalide : aucune diapositive trouvée.")
        }

        val sb = StringBuilder()
        slides.toSortedMap().forEach { (slideNumber, xmlBytes) ->
            val slideText = parseSlideXml(xmlBytes)
            if (slideText.isNotBlank()) {
                sb.append("=== Diapositive ").append(slideNumber).append(" ===\n")
                sb.append(slideText).append("\n\n")
            }
        }
        return sb.toString()
    }

    private fun parseSlideXml(xmlBytes: ByteArray): String {
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = true }
        val parser = factory.newPullParser()
        parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")

        val out = StringBuilder()
        val paragraph = StringBuilder()
        var insideT = false

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            val tag = parser.name?.substringAfter(':') ?: ""
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (tag) {
                        "p" -> paragraph.clear()
                        "t" -> insideT = true
                        "br" -> paragraph.append('\n')
                    }
                }
                XmlPullParser.TEXT -> {
                    if (insideT) paragraph.append(parser.text.orEmpty())
                }
                XmlPullParser.END_TAG -> {
                    when (tag) {
                        "t" -> insideT = false
                        "p" -> {
                            val line = paragraph.toString().trim()
                            if (line.isNotEmpty()) {
                                out.append(line).append('\n')
                            }
                            paragraph.clear()
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return out.toString().trim()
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
        return uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "Document" } ?: "Document"
    }

    fun formatSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes o"
            bytes < 1024 * 1024 -> "${bytes / 1024} Ko"
            else -> String.format("%.1f Mo", bytes / (1024f * 1024f))
        }
    }
}
