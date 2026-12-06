package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CVEntity
import com.example.data.CVJsonHelper
import com.example.ui.theme.CVLayoutStyle
import com.example.ui.theme.CVModelRegistry
import com.example.utils.CVDocumentImporter
import com.example.utils.WordGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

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
}
