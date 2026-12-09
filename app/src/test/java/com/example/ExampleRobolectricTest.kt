package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CVEntity
import com.example.data.CVJsonHelper
import com.example.ui.theme.CVLayoutStyle
import com.example.ui.theme.CVModelRegistry
import com.example.utils.BackupManager
import com.example.utils.BackupPayload
import com.example.utils.CVDocumentImporter
import com.example.utils.DocumentAnalysisHelper
import com.example.utils.GitHubUpdateChecker
import com.example.utils.SupportedDocFormat
import com.example.utils.UpdateCheckResult
import com.example.utils.WordGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("CV Pro", appName)
  }

  @Test
  fun `all CV layout styles are represented in model registry`() {
    val usedLayouts = CVModelRegistry.models.map { it.layoutStyle }.toSet()
    assertEquals(CVLayoutStyle.entries.toSet(), usedLayouts)

    val congolese = CVModelRegistry.getTheme(15)
    assertFalse(congolese.showPhoto)
    assertTrue(congolese.isFree)
    assertEquals(CVLayoutStyle.CONGOLESE_CLASSIC, congolese.layoutStyle)
  }

  @Test
  fun `parseCVFromText extracts structured CV fields and preserves chosen model`() {
    val sampleRawText = """
      Marie-Claire MBUYI
      Comptable Principale & Auditrice
      +243 812 345 678 | marie.mbuyi@exemple.cd
      Adresse : Lubumbashi, Haut-Katanga, RDC
      Né(e) le : 12/08/1995

      PROFIL PROFESSIONNEL
      Comptable certifiée avec 6 ans d'expérience en audit financier et fiscalité OHADA.

      EXPÉRIENCES PROFESSIONNELLES
      Chef Comptable — Groupe Katanga Mining (Lubumbashi)
      2022 - Présent
      • Supervision des états financiers mensuels OHADA
      • Pilotage des déclarations fiscales et audits annuels

      Assistante Audit — Cabinet Fiduciaire (Kolwezi)
      2019 - 2022
      • Contrôle des pièces justificatives et rapprochements bancaires

      FORMATIONS & DIPLÔMES
      Master en Comptabilité et Finance — Université de Lubumbashi
      2017 - 2019

      COMPÉTENCES
      Comptabilité OHADA, Audit interne, Fiscalité, Excel avancé, Sage Saari

      LANGUES
      Français (Courant), Anglais (Professionnel), Swahili (Courant)
    """.trimIndent()

    val existing = CVEntity(selectedModelId = 7, photoPath = "content://photo/1")
    val parsed = CVDocumentImporter.parseCVFromText(sampleRawText, existing)

    assertEquals(7, parsed.selectedModelId)
    assertEquals("content://photo/1", parsed.photoPath)
    assertEquals("Marie-Claire MBUYI", parsed.nom)
    assertEquals("Comptable Principale & Auditrice", parsed.titre)
    assertEquals("+243 812 345 678", parsed.tel)
    assertEquals("marie.mbuyi@exemple.cd", parsed.email)
    assertEquals("Lubumbashi, Haut-Katanga, RDC", parsed.adresse)
    assertEquals("12/08/1995", parsed.dateNaissance)
    assertTrue(parsed.profil.contains("OHADA"))

    val exps = CVJsonHelper.parseExperiences(parsed.experiencesJson)
    assertEquals(2, exps.size)
    assertEquals("Chef Comptable", exps[0].poste)
    assertEquals("Groupe Katanga Mining", exps[0].entreprise)
    assertEquals("Lubumbashi", exps[0].ville)
    assertEquals("2022 - Présent", exps[0].dateDebutFin)

    val forms = CVJsonHelper.parseFormations(parsed.formationsJson)
    assertEquals(1, forms.size)
    assertEquals("Master en Comptabilité et Finance", forms[0].diplome)
    assertEquals("Université de Lubumbashi", forms[0].ecole)
    assertEquals("2017 - 2019", forms[0].annee)

    val skills = CVJsonHelper.parseStringList(parsed.competencesJson, emptyList())
    assertTrue(skills.contains("Comptabilité OHADA"))
    assertTrue(skills.contains("Sage Saari"))

    val langs = CVJsonHelper.parseStringList(parsed.languesJson, emptyList())
    assertEquals(3, langs.size)
  }

  @Test
  fun `docx round-trip extracts text and preserves chosen model`() {
    val source = CVEntity(
      nom = "Patrick ILUNGA",
      titre = "Ingénieur Électromécanicien",
      tel = "+243 990 112 233",
      email = "patrick.ilunga@exemple.cd",
      adresse = "Kolwezi, RDC",
      profil = "Spécialiste maintenance industrielle et haute tension.",
      selectedModelId = 12
    )
    val baos = ByteArrayOutputStream()
    WordGenerator.writeCVWord(source, isPremium = true, isPro = true, outputStream = baos)

    val extractedText = CVDocumentImporter.extractTextFromDocxStream(
      ByteArrayInputStream(baos.toByteArray())
    )
    assertTrue(extractedText.contains("PATRICK ILUNGA"))
    assertTrue(extractedText.contains("Ingénieur Électromécanicien"))

    val targetExisting = CVEntity(selectedModelId = 15)
    val adapted = CVDocumentImporter.parseCVFromText(extractedText, targetExisting)
    assertEquals(15, adapted.selectedModelId)
    assertEquals("patrick.ilunga@exemple.cd", adapted.email)
    assertTrue(adapted.profil.contains("haute tension"))
  }

  @Test
  fun `parseCVFromText extracts Congolese Roman numeral sections and extras`() {
    val congoleseText = """
      CURRICULUM VITAE
      I. IDENTITES
      Nom : KABONGO
      Post nom : MWAMBA
      Prénom : JEAN
      Sexe : MASCULIN
      Lieu et date de naissance : KOLWEZI, LE 10/03/1996
      Etat - civil : CELIBATAIRE
      Province d'origine : LUALABA
      Nationalité : CONGOLAISE
      Adresse : Q. Mutoshi, Kolwezi
      Téléphone : +243 970 123 456
      E-mail : jean.kabongo@exemple.cd

      II. ETUDES FAITES
      Licence en Informatique — Université de Kolwezi
      2021

      III. EXPERIENCES PROFESSIONNELLES
      Informaticien — Société Minière (Kolwezi)
      2022 - 2025
      • Administration réseau et support utilisateurs

      IV. AUTRE CONNAISSANCES
      • Base de données, Bureautique

      V. PERSONNES DE REFFERENCES
      • M. Ilunga Paul, Directeur IT : +243 991 000 111

      VI. LANGUES
      • Français, Swahili, Anglais
    """.trimIndent()

    val parsed = CVDocumentImporter.parseCVFromText(congoleseText, CVEntity(selectedModelId = 15))
    assertEquals("KABONGO MWAMBA JEAN", parsed.nom)
    assertEquals("+243 970 123 456", parsed.tel)
    assertEquals("jean.kabongo@exemple.cd", parsed.email)
    val extras = CVJsonHelper.parseExtras(parsed.certificationsJson)
    assertEquals("MASCULIN", extras.sexe)
    assertEquals("CELIBATAIRE", extras.etatCivil)
    assertEquals("LUALABA", extras.province)
    assertEquals("CONGOLAISE", extras.nationalite)
    assertEquals(1, extras.references.size)
    assertEquals(1, CVJsonHelper.parseFormations(parsed.formationsJson).size)
    assertEquals(1, CVJsonHelper.parseExperiences(parsed.experiencesJson).size)
    assertEquals(3, CVJsonHelper.parseStringList(parsed.languesJson).size)
  }

  @Test
  fun `extractTextFromXlsxStream extracts shared strings and numeric cells`() {
    val baos = ByteArrayOutputStream()
    ZipOutputStream(baos).use { zos ->
      zos.putNextEntry(ZipEntry("xl/sharedStrings.xml"))
      zos.write(
        """
        <sst xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
          <si><t>Produit</t></si>
          <si><t>Montant</t></si>
          <si><t>SmartSolution Kit</t></si>
        </sst>
        """.trimIndent().toByteArray(Charsets.UTF_8)
      )
      zos.closeEntry()

      zos.putNextEntry(ZipEntry("xl/worksheets/sheet1.xml"))
      zos.write(
        """
        <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
          <sheetData>
            <row r="1">
              <c r="A1" t="s"><v>0</v></c>
              <c r="B1" t="s"><v>1</v></c>
            </row>
            <row r="2">
              <c r="A2" t="s"><v>2</v></c>
              <c r="B2"><v>4500</v></c>
            </row>
          </sheetData>
        </worksheet>
        """.trimIndent().toByteArray(Charsets.UTF_8)
      )
      zos.closeEntry()
    }

    val extracted = DocumentAnalysisHelper.extractTextFromXlsxStream(
      ByteArrayInputStream(baos.toByteArray())
    )
    assertTrue(extracted.contains("Produit | Montant"))
    assertTrue(extracted.contains("SmartSolution Kit | 4500"))
  }

  @Test
  fun `extractTextFromPptxStream extracts slides in numeric order`() {
    val baos = ByteArrayOutputStream()
    ZipOutputStream(baos).use { zos ->
      zos.putNextEntry(ZipEntry("ppt/slides/slide2.xml"))
      zos.write(
        """
        <p:sld xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main"
               xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main">
          <p:cSld><p:spTree><p:sp><p:txBody>
            <a:p><a:r><a:t>Conclusion et Budget</a:t></a:r></a:p>
          </p:txBody></p:sp></p:spTree></p:cSld>
        </p:sld>
        """.trimIndent().toByteArray(Charsets.UTF_8)
      )
      zos.closeEntry()

      zos.putNextEntry(ZipEntry("ppt/slides/slide1.xml"))
      zos.write(
        """
        <p:sld xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main"
               xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main">
          <p:cSld><p:spTree><p:sp><p:txBody>
            <a:p><a:r><a:t>Rapport Annuel 2026</a:t></a:r></a:p>
          </p:txBody></p:sp></p:spTree></p:cSld>
        </p:sld>
        """.trimIndent().toByteArray(Charsets.UTF_8)
      )
      zos.closeEntry()
    }

    val extracted = DocumentAnalysisHelper.extractTextFromPptxStream(
      ByteArrayInputStream(baos.toByteArray())
    )
    val idx1 = extracted.indexOf("Diapositive 1")
    val idx2 = extracted.indexOf("Diapositive 2")
    assertTrue(idx1 >= 0 && idx2 > idx1)
    assertTrue(extracted.contains("Rapport Annuel 2026"))
    assertTrue(extracted.contains("Conclusion et Budget"))
  }

  @Test
  fun `parseReleaseJson extracts direct apk download url and detects newer CI release`() {
    val json = """
      {
        "tag_name": "v1.0.5",
        "html_url": "https://github.com/arsenekapend/cv-pro/releases/tag/v1.0.5",
        "body": "Améliorations de stabilité",
        "assets": [
          {
            "name": "CV_Pro_v1.0.5_Installation.apk",
            "browser_download_url": "https://github.com/arsenekapend/cv-pro/releases/download/v1.0.5/CV_Pro_v1.0.5_Installation.apk"
          }
        ]
      }
    """.trimIndent()

    val res = GitHubUpdateChecker.parseReleaseJson(json, "arsenekapend/cv-pro", "1.0.2")
    assertTrue(res is UpdateCheckResult.UpdateAvailable)
    val info = (res as UpdateCheckResult.UpdateAvailable).info
    assertEquals("1.0.5", info.latestVersion)
    assertEquals(
      "https://github.com/arsenekapend/cv-pro/releases/download/v1.0.5/CV_Pro_v1.0.5_Installation.apk",
      info.apkDownloadUrl
    )
  }

  @Test
  fun `prepareDocumentFromBytes detects Office formats inside generic octet-stream ZIP`() {
    val xlsxBaos = ByteArrayOutputStream()
    ZipOutputStream(xlsxBaos).use { zos ->
      zos.putNextEntry(ZipEntry("xl/worksheets/sheet1.xml"))
      zos.write(
        """
        <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
          <sheetData>
            <row r="1"><c r="A1"><v>2026</v></c></row>
          </sheetData>
        </worksheet>
        """.trimIndent().toByteArray(Charsets.UTF_8)
      )
      zos.closeEntry()
    }

    val payload = DocumentAnalysisHelper.prepareDocumentFromBytes(
      rawBytes = xlsxBaos.toByteArray(),
      fileName = "fichier_sans_extension",
      mimeType = "application/octet-stream"
    )
    assertEquals(SupportedDocFormat.EXCEL, payload.format)
    assertNotNull(payload.extractedText)
    assertTrue(payload.extractedText!!.contains("2026"))
  }

  @Test
  fun `backup round-trip restores CV letter and valid active subscription`() {
    val futureExpiry = System.currentTimeMillis() + 15L * 24 * 60 * 60 * 1000L
    val source = BackupPayload(
      cv = CVEntity(
        nom = "Arsène Kapend",
        titre = "Ingénieur Logiciel",
        email = "arsenekapendakalend@gmail.com",
        selectedModelId = 5
      ),
      entrepriseCible = "Kamoa Copper",
      posteVise = "Développeur Senior",
      villeLettre = "Kolwezi",
      lettreTexte = "Contenu lettre test",
      isPremium = true,
      isPro = true,
      expirationTimestamp = futureExpiry
    )

    val json = BackupManager.serializeBackup(source)
    val (restored, subValid) = BackupManager.parseBackup(json, CVEntity())

    assertTrue(subValid)
    assertTrue(restored.isPremium)
    assertTrue(restored.isPro)
    assertEquals(futureExpiry, restored.expirationTimestamp)
    assertEquals("Arsène Kapend", restored.cv.nom)
    assertEquals(5, restored.cv.selectedModelId)
    assertEquals("Kamoa Copper", restored.entrepriseCible)
  }

  @Test
  fun `backup rejects tampered subscription signature while restoring CV`() {
    val futureExpiry = System.currentTimeMillis() + 15L * 24 * 60 * 60 * 1000L
    val freeBackup = BackupManager.serializeBackup(
      BackupPayload(
        cv = CVEntity(nom = "Test User", email = "test@exemple.cd"),
        entrepriseCible = "Entreprise",
        posteVise = "Poste",
        villeLettre = "Kolwezi",
        lettreTexte = "Lettre",
        isPremium = false,
        isPro = false,
        expirationTimestamp = 0L
      )
    )
    val tampered = freeBackup
      .replace("\"isPremium\": false", "\"isPremium\": true")
      .replace("\"isPro\": false", "\"isPro\": true")
      .replace("\"expirationTimestamp\": 0", "\"expirationTimestamp\": $futureExpiry")

    val (restored, subValid) = BackupManager.parseBackup(tampered, CVEntity())
    assertFalse(subValid)
    assertFalse(restored.isPremium)
    assertFalse(restored.isPro)
    assertEquals("Test User", restored.cv.nom)
  }
}
