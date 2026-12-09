package com.example

import com.example.data.CVEntity
import com.example.ui.components.StructuredCVData
import com.example.ui.theme.CVLayoutStyle
import com.example.ui.theme.CVModelRegistry
import com.example.utils.ActivationCodeManager
import com.example.utils.CodePackType
import com.example.utils.GitHubUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun testActivationCodeGenerationAndVerification() {
        // Universal demo codes
        assertEquals(CodePackType.CV_2000, ActivationCodeManager.verifyCode("CV2000"))
        assertEquals(CodePackType.PACK_5000, ActivationCodeManager.verifyCode("PACK5000"))

        // Test generated sequential codes
        val codeCv1 = ActivationCodeManager.getCode(CodePackType.CV_2000, 1)
        val verifiedCv1 = ActivationCodeManager.verifyCode(codeCv1)
        assertEquals(CodePackType.CV_2000, verifiedCv1)

        val codePro100 = ActivationCodeManager.getCode(CodePackType.PACK_5000, 100)
        val verifiedPro100 = ActivationCodeManager.verifyCode(codePro100)
        assertEquals(CodePackType.PACK_5000, verifiedPro100)

        val codeCv2500 = ActivationCodeManager.getCode(CodePackType.CV_2000, 2500)
        val verifiedCv2500 = ActivationCodeManager.verifyCode(codeCv2500)
        assertEquals(CodePackType.CV_2000, verifiedCv2500)

        // Invalid codes should return null
        assertNull(ActivationCodeManager.verifyCode("INVALID_CODE"))
        assertNull(ActivationCodeManager.verifyCode("CV2-9999-XYZ"))
        assertNull(ActivationCodeManager.verifyCode("CV2-0001-WRONG"))
    }

    @Test
    fun testGitHubVersionComparison() {
        assertEquals("1.2", GitHubUpdateChecker.normalizeVersion("v1.2"))
        assertEquals("2.0.1", GitHubUpdateChecker.normalizeVersion(" V2.0.1 "))

        assertTrue(GitHubUpdateChecker.isNewerVersion("v1.1", "1.0"))
        assertTrue(GitHubUpdateChecker.isNewerVersion("1.10", "1.2"))
        assertTrue(GitHubUpdateChecker.isNewerVersion("1.0.1", "1.0"))
        assertTrue(GitHubUpdateChecker.isNewerVersion("1.0.10", "1.0.2"))
        assertFalse(GitHubUpdateChecker.isNewerVersion("v1.0", "1.0"))
        assertFalse(GitHubUpdateChecker.isNewerVersion("0.9", "1.0"))
    }

    @Test
    fun testGitHubRepoNormalization() {
        assertEquals("arsenekapend/cv-pro", GitHubUpdateChecker.normalizeRepoInput("arsenekapend/cv-pro"))
        assertEquals("arsenekapend/cv-pro", GitHubUpdateChecker.normalizeRepoInput("https://github.com/arsenekapend/cv-pro"))
        assertEquals("arsenekapend/cv-pro", GitHubUpdateChecker.normalizeRepoInput("https://github.com/arsenekapend/cv-pro.git"))
        assertEquals("arsenekapend/cv-pro", GitHubUpdateChecker.normalizeRepoInput("https://github.com/arsenekapend/cv-pro/releases/latest"))
        assertEquals("", GitHubUpdateChecker.normalizeRepoInput(""))
        assertEquals("", GitHubUpdateChecker.normalizeRepoInput("just-a-word"))
    }

    @Test
    fun testStructuredCVDataAndLayoutStyles() {
        val blank = StructuredCVData.fromEntity(CVEntity())
        assertTrue(blank.isCompletelyEmpty)
        assertTrue(blank.experiences.isEmpty())
        assertTrue(blank.formations.isEmpty())
        assertTrue(blank.skills.isEmpty())
        assertTrue(blank.languages.isEmpty())

        val structured = StructuredCVData.fromEntity(
            CVEntity(nom = "Jean Kabongo", titre = "Ingénieur Civil", email = "jean@exemple.cd")
        )
        assertEquals("Jean Kabongo", structured.fullName)
        assertEquals("JK", structured.initials)
        assertFalse(structured.isCompletelyEmpty)
        assertEquals(6, CVLayoutStyle.entries.size)
    }
}
