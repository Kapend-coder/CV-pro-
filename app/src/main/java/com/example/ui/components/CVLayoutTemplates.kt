package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CVEntity
import com.example.ui.theme.CVLayoutStyle
import com.example.ui.theme.CVModelTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CVDocumentSheet(
    cv: CVEntity,
    modelTheme: CVModelTheme,
    layoutStyle: CVLayoutStyle,
    isPremium: Boolean,
    isPro: Boolean,
    modifier: Modifier = Modifier
) {
    val data = remember(cv) { StructuredCVData.fromEntity(cv) }

    Card(
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(6.dp))
            .testTag("cv_sheet_${layoutStyle.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            when (layoutStyle) {
                CVLayoutStyle.CONGOLESE_CLASSIC -> CongoleseClassicCVLayout(data, modelTheme)
                CVLayoutStyle.SIDEBAR_LEFT -> SidebarLeftCVLayout(data, modelTheme)
                CVLayoutStyle.TOP_BANNER_TWO_COLUMN -> TopBannerTwoColumnCVLayout(data, modelTheme)
                CVLayoutStyle.ATS_SINGLE_COLUMN -> AtsSingleColumnCVLayout(data, modelTheme)
                CVLayoutStyle.SIDEBAR_RIGHT_EDITORIAL -> SidebarRightEditorialCVLayout(data, modelTheme)
                CVLayoutStyle.EUROPASS_STRUCTURED -> EuropassStructuredCVLayout(data, modelTheme)
            }

            if (!isPremium && !isPro) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF1F5F9))
                        .padding(vertical = 8.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Généré avec CV Pro - Version Gratuite - Passez Premium pour enlever",
                        fontSize = 9.5.sp,
                        color = Color(0xFF475569),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

private val romanNumerals = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX")

@Composable
private fun CongoleseClassicCVLayout(
    data: StructuredCVData,
    theme: CVModelTheme
) {
    val sectionBlue = theme.primaryCompose
    val inkBlack = Color(0xFF111827)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        // Centered classic title
        Text(
            text = "CURRICULUM VITAE",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = sectionBlue,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        if (data.jobTitle.isNotBlank()) {
            Text(
                text = data.jobTitle,
                fontSize = 11.sp,
                color = Color(0xFF334155),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))

        if (data.isCompletelyEmpty) {
            CongoleseSectionHeader(roman = "I", title = "IDENTITÉS", color = sectionBlue)
            Text(
                text = "Votre CV est actuellement vierge. Remplissez vos informations dans le formulaire ou importez un CV PDF / Word pour générer automatiquement ce modèle sobre sans photo.",
                fontSize = 10.sp,
                color = Color(0xFF64748B),
                lineHeight = 14.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )
            return@Column
        }

        var sectionIndex = 0
        fun nextRoman(): String {
            val r = romanNumerals.getOrElse(sectionIndex) { "${sectionIndex + 1}" }
            sectionIndex++
            return r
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
            CongoleseSectionHeader(roman = nextRoman(), title = "IDENTITÉS", color = sectionBlue)
            Column(
                modifier = Modifier.padding(start = 14.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.5.dp)
            ) {
                identityRows.forEach { (label, value) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = label,
                            fontSize = 9.5.sp,
                            color = inkBlack,
                            modifier = Modifier.weight(0.40f)
                        )
                        Text(
                            text = ": ",
                            fontSize = 9.5.sp,
                            color = inkBlack
                        )
                        val isEmail = label == "E-mail"
                        Text(
                            text = value,
                            fontSize = 9.5.sp,
                            fontWeight = if (label == "Nom complet") FontWeight.Bold else FontWeight.Medium,
                            color = if (isEmail) sectionBlue else inkBlack,
                            textDecoration = if (isEmail) TextDecoration.Underline else TextDecoration.None,
                            modifier = Modifier.weight(0.58f)
                        )
                    }
                }
            }
        }

        if (data.profileSummary.isNotBlank()) {
            CongoleseSectionHeader(roman = nextRoman(), title = "PROFIL", color = sectionBlue)
            Text(
                text = data.profileSummary,
                fontSize = 9.5.sp,
                color = inkBlack,
                lineHeight = 13.5.sp,
                modifier = Modifier.padding(start = 14.dp, bottom = 10.dp)
            )
        }

        if (data.formations.isNotEmpty()) {
            CongoleseSectionHeader(roman = nextRoman(), title = "ÉTUDES FAITES", color = sectionBlue)
            Column(
                modifier = Modifier.padding(start = 14.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                data.formations.forEach { f ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                            Text("▪  ", fontSize = 9.5.sp, color = inkBlack, fontWeight = FontWeight.Bold)
                            Column(modifier = Modifier.weight(1f)) {
                                val titleLine = listOf(f.diplome, f.annee.takeIf { it.isNotBlank() }?.let { "($it)" })
                                    .filterNotNull()
                                    .filter { it.isNotBlank() }
                                    .joinToString(" ")
                                if (titleLine.isNotBlank()) {
                                    Text(
                                        text = titleLine,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = inkBlack
                                    )
                                }
                                if (f.ecole.isNotBlank()) {
                                    Text(
                                        text = "Établissement : ${f.ecole}",
                                        fontSize = 9.2.sp,
                                        color = inkBlack
                                    )
                                }
                                if (f.description.isNotBlank()) {
                                    Text(
                                        text = "Mention / Option : ${f.description}",
                                        fontSize = 9.sp,
                                        color = Color(0xFF334155)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (data.experiences.isNotEmpty()) {
            CongoleseSectionHeader(roman = nextRoman(), title = "EXPÉRIENCES PROFESSIONNELLES", color = sectionBlue)
            Column(
                modifier = Modifier.padding(start = 14.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                data.experiences.forEach { exp ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Text("▪  ", fontSize = 9.5.sp, color = inkBlack, fontWeight = FontWeight.Bold)
                        Column(modifier = Modifier.weight(1f)) {
                            val headerParts = buildList {
                                if (exp.dateDebutFin.isNotBlank()) add(exp.dateDebutFin)
                                if (exp.poste.isNotBlank()) add(exp.poste)
                                if (exp.entreprise.isNotBlank()) {
                                    val loc = if (exp.ville.isNotBlank()) " (${exp.ville})" else ""
                                    add("${exp.entreprise}$loc")
                                }
                            }
                            Text(
                                text = headerParts.joinToString(" : "),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = inkBlack,
                                lineHeight = 13.sp
                            )
                            if (exp.description.isNotBlank()) {
                                exp.description.split("\n").filter { it.isNotBlank() }.forEach { line ->
                                    Text(
                                        text = "- ${line.trim()}",
                                        fontSize = 9.sp,
                                        color = Color(0xFF1F2937),
                                        lineHeight = 12.5.sp,
                                        modifier = Modifier.padding(start = 8.dp, top = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (data.skills.isNotEmpty()) {
            CongoleseSectionHeader(roman = nextRoman(), title = "AUTRES CONNAISSANCES", color = sectionBlue)
            Column(
                modifier = Modifier.padding(start = 18.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                data.skills.forEach { skill ->
                    Text(
                        text = "•  $skill",
                        fontSize = 9.5.sp,
                        color = inkBlack
                    )
                }
            }
        }

        if (data.extras.references.isNotEmpty()) {
            CongoleseSectionHeader(roman = nextRoman(), title = "PERSONNES DE RÉFÉRENCES", color = sectionBlue)
            Column(
                modifier = Modifier.padding(start = 18.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                data.extras.references.forEach { ref ->
                    Text(
                        text = "•  $ref",
                        fontSize = 9.3.sp,
                        color = inkBlack,
                        lineHeight = 13.sp
                    )
                }
            }
        }

        if (data.languages.isNotEmpty()) {
            CongoleseSectionHeader(roman = nextRoman(), title = "LANGUES", color = sectionBlue)
            Column(
                modifier = Modifier.padding(start = 18.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                data.languages.forEach { lang ->
                    Text(
                        text = "▪  $lang",
                        fontSize = 9.5.sp,
                        color = inkBlack
                    )
                }
            }
        }

        // Sworn declaration & signature footer
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "        Je certifie sur mon honneur que les renseignements fournis ci-haut sont sincères et dignes de confiance.",
            fontSize = 9.2.sp,
            color = inkBlack,
            lineHeight = 13.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        val todayStr = remember { SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH).format(Date()) }
        val cityHint = data.address.substringAfterLast(",").trim().ifBlank { data.address }.ifBlank { ".........." }
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "Fait à $cityHint, le $todayStr",
                fontSize = 9.2.sp,
                fontStyle = FontStyle.Italic,
                color = inkBlack
            )
            if (data.fullName.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = data.fullName,
                    fontSize = 9.8.sp,
                    fontWeight = FontWeight.Bold,
                    color = inkBlack
                )
            }
        }
    }
}

@Composable
private fun CongoleseSectionHeader(
    roman: String,
    title: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$roman.",
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier.width(24.dp)
        )
        Text(
            text = title,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
            textDecoration = TextDecoration.Underline
        )
    }
}

@Composable
private fun EmptyCVHintBanner() {
    Text(
        text = "Aucune donnée renseignée pour le moment. Remplissez le formulaire ou importez un CV PDF / Word.",
        fontSize = 10.sp,
        color = Color(0xFF64748B),
        lineHeight = 14.sp
    )
}

@Composable
private fun SidebarLeftCVLayout(
    data: StructuredCVData,
    theme: CVModelTheme
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Column(
            modifier = Modifier
                .weight(0.35f)
                .fillMaxHeight()
                .background(theme.primaryCompose)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (theme.showPhoto) {
                CVAvatar(photoPath = data.photoPath, initials = data.initials, theme = theme, size = 82.dp)
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (data.phone.isNotBlank() || data.email.isNotBlank() || data.address.isNotBlank() || data.birthDate.isNotBlank()) {
                CVSidebarSectionTitle("CONTACT", theme.sidebarAccentCompose)
                CVContactLine(Icons.Default.Phone, data.phone, theme.sidebarAccentCompose)
                CVContactLine(Icons.Default.Email, data.email, theme.sidebarAccentCompose)
                CVContactLine(Icons.Default.LocationOn, data.address, theme.sidebarAccentCompose)
                CVContactLine(Icons.Default.Cake, data.birthDate, theme.sidebarAccentCompose)
            }

            if (data.skills.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                CVSidebarSectionTitle("COMPÉTENCES", theme.sidebarAccentCompose)
                data.skills.forEach { skill ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        Text("• ", color = theme.sidebarAccentCompose, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(skill, color = Color(0xFFF8FAFC), fontSize = 9.5.sp)
                    }
                }
            }

            if (data.languages.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                CVSidebarSectionTitle("LANGUES", theme.sidebarAccentCompose)
                data.languages.forEach { lang ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        Text("• ", color = theme.sidebarAccentCompose, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(lang, color = Color(0xFFF8FAFC), fontSize = 9.5.sp)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.65f)
                .fillMaxHeight()
                .background(Color.White)
                .padding(16.dp)
        ) {
            Text(
                text = data.fullName.ifBlank { "VOTRE NOM" }.uppercase(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = theme.primaryCompose,
                letterSpacing = 0.8.sp
            )
            if (data.jobTitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = data.jobTitle,
                    fontSize = 12.sp,
                    color = theme.secondaryCompose,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(theme.accentCompose)
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (data.isCompletelyEmpty) {
                EmptyCVHintBanner()
            } else {
                if (data.profileSummary.isNotBlank()) {
                    CVMainSectionTitle("PROFIL PROFESSIONNEL", theme.primaryCompose, theme.accentCompose)
                    Text(text = data.profileSummary, fontSize = 10.sp, color = Color(0xFF1E293B), lineHeight = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (data.experiences.isNotEmpty()) {
                    CVMainSectionTitle("EXPÉRIENCES PROFESSIONNELLES", theme.primaryCompose, theme.accentCompose)
                    data.experiences.forEach { CVExperienceBlock(it, theme) }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (data.formations.isNotEmpty()) {
                    CVMainSectionTitle("FORMATION & ÉDUCATION", theme.primaryCompose, theme.accentCompose)
                    data.formations.forEach { CVFormationBlock(it, theme) }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TopBannerTwoColumnCVLayout(
    data: StructuredCVData,
    theme: CVModelTheme
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(theme.primaryCompose)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (theme.showPhoto) {
                CVAvatar(
                    photoPath = data.photoPath,
                    initials = data.initials,
                    theme = theme,
                    size = 74.dp,
                    isRoundedRect = true
                )
                Spacer(modifier = Modifier.width(14.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = data.fullName.ifBlank { "VOTRE NOM" }.uppercase(),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 0.8.sp
                )
                if (data.jobTitle.isNotBlank()) {
                    Text(
                        text = data.jobTitle,
                        fontSize = 12.sp,
                        color = theme.sidebarAccentCompose,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                val contactLine1 = listOf(data.phone, data.email).filter { it.isNotBlank() }.joinToString("  •  ")
                if (contactLine1.isNotBlank()) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(text = contactLine1, fontSize = 9.5.sp, color = Color(0xFFE2E8F0))
                }
                val contactLine2 = listOf(
                    data.address,
                    data.birthDate.takeIf { it.isNotBlank() }?.let { "Né(e) le $it" }
                ).filterNotNull().filter { it.isNotBlank() }.joinToString("  •  ")
                if (contactLine2.isNotBlank()) {
                    Text(text = contactLine2, fontSize = 9.5.sp, color = Color(0xFFE2E8F0))
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(theme.accentCompose)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.36f)
                    .fillMaxHeight()
                    .background(Color(0xFFF8FAFC))
                    .padding(12.dp)
            ) {
                if (data.skills.isNotEmpty()) {
                    CVMainSectionTitle("COMPÉTENCES", theme.primaryCompose, theme.accentCompose)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        data.skills.forEach { skill ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = theme.primaryCompose.copy(alpha = 0.08f),
                                border = androidx.compose.foundation.BorderStroke(0.6.dp, theme.primaryCompose.copy(alpha = 0.22f))
                            ) {
                                Text(
                                    text = skill,
                                    fontSize = 9.sp,
                                    color = theme.primaryCompose,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                if (data.languages.isNotEmpty()) {
                    CVMainSectionTitle("LANGUES", theme.primaryCompose, theme.accentCompose)
                    data.languages.forEach { lang ->
                        Row(modifier = Modifier.padding(vertical = 2.5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(5.dp)
                                    .height(5.dp)
                                    .background(theme.accentCompose, RoundedCornerShape(1.5.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(lang, fontSize = 9.5.sp, color = Color(0xFF1E293B))
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(Color(0xFFE2E8F0))
            )

            Column(
                modifier = Modifier
                    .weight(0.64f)
                    .fillMaxHeight()
                    .background(Color.White)
                    .padding(14.dp)
            ) {
                if (data.isCompletelyEmpty) {
                    EmptyCVHintBanner()
                } else {
                    if (data.profileSummary.isNotBlank()) {
                        CVMainSectionTitle("PROFIL PROFESSIONNEL", theme.primaryCompose, theme.accentCompose)
                        Text(text = data.profileSummary, fontSize = 10.sp, color = Color(0xFF1E293B), lineHeight = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (data.experiences.isNotEmpty()) {
                        CVMainSectionTitle("EXPÉRIENCES", theme.primaryCompose, theme.accentCompose)
                        data.experiences.forEach { CVExperienceBlock(it, theme) }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    if (data.formations.isNotEmpty()) {
                        CVMainSectionTitle("FORMATIONS", theme.primaryCompose, theme.accentCompose)
                        data.formations.forEach { CVFormationBlock(it, theme) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AtsSingleColumnCVLayout(
    data: StructuredCVData,
    theme: CVModelTheme
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = data.fullName.ifBlank { "VOTRE NOM" }.uppercase(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.primaryCompose,
                    letterSpacing = 0.6.sp
                )
                if (data.jobTitle.isNotBlank()) {
                    Text(
                        text = data.jobTitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = theme.secondaryCompose
                    )
                }
                val contactJoined = listOf(data.phone, data.email, data.address).filter { it.isNotBlank() }.joinToString("  |  ")
                if (contactJoined.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = contactJoined,
                        fontSize = 9.5.sp,
                        color = Color(0xFF334155)
                    )
                }
            }
            if (theme.showPhoto) {
                Spacer(modifier = Modifier.width(12.dp))
                CVAvatar(photoPath = data.photoPath, initials = data.initials, theme = theme, size = 62.dp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(thickness = 1.5.dp, color = theme.primaryCompose)
        Spacer(modifier = Modifier.height(12.dp))

        if (data.isCompletelyEmpty) {
            EmptyCVHintBanner()
            return@Column
        }

        if (data.profileSummary.isNotBlank()) {
            CVMainSectionTitle("RÉSUMÉ PROFESSIONNEL", theme.primaryCompose, theme.primaryCompose, fullLineAccent = true)
            Text(text = data.profileSummary, fontSize = 10.sp, color = Color(0xFF0F172A), lineHeight = 14.sp)
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (data.skills.isNotEmpty()) {
            CVMainSectionTitle("COMPÉTENCES CLÉS", theme.primaryCompose, theme.primaryCompose, fullLineAccent = true)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                data.skills.forEach { skill ->
                    Text(
                        text = "• $skill",
                        fontSize = 9.5.sp,
                        color = Color(0xFF0F172A),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (data.experiences.isNotEmpty()) {
            CVMainSectionTitle("EXPÉRIENCE PROFESSIONNELLE", theme.primaryCompose, theme.primaryCompose, fullLineAccent = true)
            data.experiences.forEach { CVExperienceBlock(it, theme) }
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (data.formations.isNotEmpty()) {
            CVMainSectionTitle("FORMATION ACADÉMIQUE", theme.primaryCompose, theme.primaryCompose, fullLineAccent = true)
            data.formations.forEach { CVFormationBlock(it, theme) }
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (data.languages.isNotEmpty()) {
            CVMainSectionTitle("LANGUES", theme.primaryCompose, theme.primaryCompose, fullLineAccent = true)
            Text(
                text = data.languages.joinToString("   •   "),
                fontSize = 9.5.sp,
                color = Color(0xFF0F172A)
            )
        }
    }
}

@Composable
private fun SidebarRightEditorialCVLayout(
    data: StructuredCVData,
    theme: CVModelTheme
) {
    Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(44.dp)
                    .background(theme.accentCompose, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = data.fullName.ifBlank { "VOTRE NOM" }.uppercase(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = theme.primaryCompose,
                    letterSpacing = 0.8.sp
                )
                if (data.jobTitle.isNotBlank()) {
                    Text(
                        text = data.jobTitle,
                        fontSize = 12.sp,
                        color = theme.secondaryCompose,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = Color(0xFFE2E8F0))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.64f)
                    .fillMaxHeight()
                    .background(Color.White)
                    .padding(14.dp)
            ) {
                if (data.isCompletelyEmpty) {
                    EmptyCVHintBanner()
                } else {
                    if (data.profileSummary.isNotBlank()) {
                        CVMainSectionTitle("À PROPOS", theme.primaryCompose, theme.accentCompose)
                        Text(text = data.profileSummary, fontSize = 10.sp, color = Color(0xFF1E293B), lineHeight = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (data.experiences.isNotEmpty()) {
                        CVMainSectionTitle("PARCOURS PROFESSIONNEL", theme.primaryCompose, theme.accentCompose)
                        data.experiences.forEach { CVExperienceBlock(it, theme) }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    if (data.formations.isNotEmpty()) {
                        CVMainSectionTitle("ÉTUDES & DIPLÔMES", theme.primaryCompose, theme.accentCompose)
                        data.formations.forEach { CVFormationBlock(it, theme) }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(0.36f)
                    .fillMaxHeight()
                    .background(theme.primaryCompose.copy(alpha = 0.05f))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (theme.showPhoto) {
                    CVAvatar(photoPath = data.photoPath, initials = data.initials, theme = theme, size = 76.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                }

                if (data.phone.isNotBlank() || data.email.isNotBlank() || data.address.isNotBlank() || data.birthDate.isNotBlank()) {
                    CVSidebarSectionTitle("COORDONNÉES", theme.primaryCompose)
                    CVContactLine(Icons.Default.Phone, data.phone, theme.accentCompose, Color(0xFF0F172A))
                    CVContactLine(Icons.Default.Email, data.email, theme.accentCompose, Color(0xFF0F172A))
                    CVContactLine(Icons.Default.LocationOn, data.address, theme.accentCompose, Color(0xFF0F172A))
                    CVContactLine(Icons.Default.Cake, data.birthDate, theme.accentCompose, Color(0xFF0F172A))
                }

                if (data.skills.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    CVSidebarSectionTitle("SAVOIR-FAIRE", theme.primaryCompose)
                    data.skills.forEach { skill ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Text("▪ ", color = theme.accentCompose, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(skill, color = Color(0xFF0F172A), fontSize = 9.5.sp)
                        }
                    }
                }

                if (data.languages.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    CVSidebarSectionTitle("LANGUES", theme.primaryCompose)
                    data.languages.forEach { lang ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Text("▪ ", color = theme.accentCompose, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(lang, color = Color(0xFF0F172A), fontSize = 9.5.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EuropassStructuredCVLayout(
    data: StructuredCVData,
    theme: CVModelTheme
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, theme.primaryCompose.copy(alpha = 0.22f), RoundedCornerShape(6.dp))
                .background(theme.primaryCompose.copy(alpha = 0.04f), RoundedCornerShape(6.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (theme.showPhoto) {
                CVAvatar(
                    photoPath = data.photoPath,
                    initials = data.initials,
                    theme = theme,
                    size = 74.dp,
                    isRoundedRect = true
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = data.fullName.ifBlank { "VOTRE NOM" }.uppercase(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.primaryCompose
                )
                if (data.jobTitle.isNotBlank()) {
                    Text(
                        text = data.jobTitle,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = theme.secondaryCompose
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                CVContactLine(Icons.Default.LocationOn, data.address, theme.primaryCompose, Color(0xFF1E293B))
                CVContactLine(Icons.Default.Phone, data.phone, theme.primaryCompose, Color(0xFF1E293B))
                CVContactLine(Icons.Default.Email, data.email, theme.primaryCompose, Color(0xFF1E293B))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (data.isCompletelyEmpty) {
            EmptyCVHintBanner()
            return@Column
        }

        if (data.profileSummary.isNotBlank()) {
            EuropassGridRow(label = "PROFIL", theme = theme) {
                Text(text = data.profileSummary, fontSize = 9.8.sp, color = Color(0xFF1E293B), lineHeight = 13.5.sp)
            }
        }

        if (data.experiences.isNotEmpty()) {
            EuropassGridRow(label = "EXPÉRIENCE", theme = theme) {
                data.experiences.forEach { CVExperienceBlock(it, theme) }
            }
        }

        if (data.formations.isNotEmpty()) {
            EuropassGridRow(label = "FORMATION", theme = theme) {
                data.formations.forEach { CVFormationBlock(it, theme) }
            }
        }

        if (data.skills.isNotEmpty()) {
            EuropassGridRow(label = "COMPÉTENCES", theme = theme) {
                data.skills.forEach { skill ->
                    Text(text = "• $skill", fontSize = 9.5.sp, color = Color(0xFF0F172A), modifier = Modifier.padding(vertical = 1.dp))
                }
            }
        }

        if (data.languages.isNotEmpty()) {
            EuropassGridRow(label = "LANGUES", theme = theme, showDivider = false) {
                data.languages.forEach { lang ->
                    Text(text = "• $lang", fontSize = 9.5.sp, color = Color(0xFF0F172A), modifier = Modifier.padding(vertical = 1.dp))
                }
            }
        }
    }
}

@Composable
private fun EuropassGridRow(
    label: String,
    theme: CVModelTheme,
    showDivider: Boolean = true,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier
                    .weight(0.28f)
                    .padding(end = 8.dp)
            ) {
                Text(
                    text = label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.primaryCompose,
                    letterSpacing = 0.4.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .width(26.dp)
                        .height(1.8.dp)
                        .background(theme.accentCompose)
                )
            }
            Column(modifier = Modifier.weight(0.72f)) {
                content()
            }
        }
        if (showDivider) {
            HorizontalDivider(thickness = 0.8.dp, color = Color(0xFFE2E8F0))
        }
    }
}
