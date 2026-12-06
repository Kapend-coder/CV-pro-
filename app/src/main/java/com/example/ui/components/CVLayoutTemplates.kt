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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CVEntity
import com.example.ui.theme.CVLayoutStyle
import com.example.ui.theme.CVModelTheme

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

@Composable
private fun SidebarLeftCVLayout(
    data: StructuredCVData,
    theme: CVModelTheme
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(theme.primaryCompose)
                .padding(horizontal = 18.dp, vertical = 20.dp)
        ) {
            Column {
                Text(
                    text = data.fullName.uppercase(),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = data.jobTitle,
                    fontSize = 13.sp,
                    color = Color(0xFFE2E8F0),
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(theme.accentCompose)
        )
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
                    CVAvatar(photoPath = data.photoPath, initials = data.initials, theme = theme, size = 84.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                CVSidebarSectionTitle("CONTACT", theme.sidebarAccentCompose)
                CVContactLine(Icons.Default.Phone, data.phone, theme.sidebarAccentCompose)
                CVContactLine(Icons.Default.Email, data.email, theme.sidebarAccentCompose)
                CVContactLine(Icons.Default.LocationOn, data.address, theme.sidebarAccentCompose)
                if (data.birthDate.isNotBlank()) {
                    CVContactLine(Icons.Default.Cake, data.birthDate, theme.sidebarAccentCompose)
                }

                Spacer(modifier = Modifier.height(14.dp))
                CVSidebarSectionTitle("COMPÉTENCES", theme.sidebarAccentCompose)
                data.skills.forEach { skill ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        Text("• ", color = theme.sidebarAccentCompose, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(skill, color = Color(0xFFF8FAFC), fontSize = 9.5.sp)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                CVSidebarSectionTitle("LANGUES", theme.sidebarAccentCompose)
                data.languages.forEach { lang ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        Text("• ", color = theme.sidebarAccentCompose, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(lang, color = Color(0xFFF8FAFC), fontSize = 9.5.sp)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(0.65f)
                    .fillMaxHeight()
                    .background(Color.White)
                    .padding(14.dp)
            ) {
                CVMainSectionTitle("PROFIL PROFESSIONNEL", theme.primaryCompose, theme.accentCompose)
                Text(text = data.profileSummary, fontSize = 10.5.sp, color = Color(0xFF1E293B), lineHeight = 14.5.sp)

                Spacer(modifier = Modifier.height(14.dp))
                CVMainSectionTitle("EXPÉRIENCES PROFESSIONNELLES", theme.primaryCompose, theme.accentCompose)
                data.experiences.forEach { CVExperienceBlock(it, theme) }

                Spacer(modifier = Modifier.height(6.dp))
                CVMainSectionTitle("FORMATION & ÉDUCATION", theme.primaryCompose, theme.accentCompose)
                data.formations.forEach { CVFormationBlock(it, theme) }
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
        // Full-width Banner with integrated portrait & contact details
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
                    size = 76.dp,
                    isRoundedRect = true
                )
                Spacer(modifier = Modifier.width(14.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = data.fullName.uppercase(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = data.jobTitle,
                    fontSize = 12.5.sp,
                    color = theme.sidebarAccentCompose,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${data.phone}  •  ${data.email}",
                    fontSize = 9.5.sp,
                    color = Color(0xFFE2E8F0)
                )
                Text(
                    text = if (data.birthDate.isNotBlank()) "${data.address}  •  Né(e) le ${data.birthDate}" else data.address,
                    fontSize = 9.5.sp,
                    color = Color(0xFFE2E8F0)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(theme.accentCompose)
        )

        // Two Balanced Light Columns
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
                CVMainSectionTitle("COMPÉTENCES", theme.primaryCompose, theme.accentCompose)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    data.skills.forEach { skill ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = theme.primaryCompose.copy(alpha = 0.1f),
                            border = androidx.compose.foundation.BorderStroke(0.6.dp, theme.primaryCompose.copy(alpha = 0.25f))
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

                Spacer(modifier = Modifier.height(16.dp))
                CVMainSectionTitle("LANGUES", theme.primaryCompose, theme.accentCompose)
                data.languages.forEach { lang ->
                    Row(modifier = Modifier.padding(vertical = 2.5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(6.dp)
                                .background(theme.accentCompose, RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(lang, fontSize = 9.5.sp, color = Color(0xFF1E293B))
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
                CVMainSectionTitle("PROFIL PROFESSIONNEL", theme.primaryCompose, theme.accentCompose)
                Text(text = data.profileSummary, fontSize = 10.sp, color = Color(0xFF1E293B), lineHeight = 14.sp)

                Spacer(modifier = Modifier.height(14.dp))
                CVMainSectionTitle("EXPÉRIENCES", theme.primaryCompose, theme.accentCompose)
                data.experiences.forEach { CVExperienceBlock(it, theme) }

                Spacer(modifier = Modifier.height(6.dp))
                CVMainSectionTitle("FORMATIONS", theme.primaryCompose, theme.accentCompose)
                data.formations.forEach { CVFormationBlock(it, theme) }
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
                    text = data.fullName.uppercase(),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.primaryCompose,
                    letterSpacing = 0.6.sp
                )
                Text(
                    text = data.jobTitle,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.secondaryCompose
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = "${data.phone}  |  ${data.email}  |  ${data.address}",
                    fontSize = 9.5.sp,
                    color = Color(0xFF334155)
                )
            }
            if (theme.showPhoto) {
                Spacer(modifier = Modifier.width(12.dp))
                CVAvatar(photoPath = data.photoPath, initials = data.initials, theme = theme, size = 62.dp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(thickness = 2.dp, color = theme.primaryCompose)
        Spacer(modifier = Modifier.height(12.dp))

        CVMainSectionTitle("RÉSUMÉ PROFESSIONNEL", theme.primaryCompose, theme.primaryCompose, fullLineAccent = true)
        Text(text = data.profileSummary, fontSize = 10.sp, color = Color(0xFF0F172A), lineHeight = 14.sp)

        Spacer(modifier = Modifier.height(12.dp))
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
        CVMainSectionTitle("EXPÉRIENCE PROFESSIONNELLE", theme.primaryCompose, theme.primaryCompose, fullLineAccent = true)
        data.experiences.forEach { CVExperienceBlock(it, theme) }

        Spacer(modifier = Modifier.height(6.dp))
        CVMainSectionTitle("FORMATION ACADÉMIQUE", theme.primaryCompose, theme.primaryCompose, fullLineAccent = true)
        data.formations.forEach { CVFormationBlock(it, theme) }

        Spacer(modifier = Modifier.height(6.dp))
        CVMainSectionTitle("LANGUES", theme.primaryCompose, theme.primaryCompose, fullLineAccent = true)
        Text(
            text = data.languages.joinToString("   •   "),
            fontSize = 9.5.sp,
            color = Color(0xFF0F172A)
        )
    }
}

@Composable
private fun SidebarRightEditorialCVLayout(
    data: StructuredCVData,
    theme: CVModelTheme
) {
    Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
        // Editorial Top Header with thick left accent bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(48.dp)
                    .background(theme.accentCompose, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = data.fullName.uppercase(),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = theme.primaryCompose,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = data.jobTitle,
                    fontSize = 12.sp,
                    color = theme.secondaryCompose,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = Color(0xFFE2E8F0))

        // Main Body on LEFT (64%), Light Tinted Sidebar on RIGHT (36%)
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
                CVMainSectionTitle("À PROPOS", theme.primaryCompose, theme.accentCompose)
                Text(text = data.profileSummary, fontSize = 10.sp, color = Color(0xFF1E293B), lineHeight = 14.sp)

                Spacer(modifier = Modifier.height(14.dp))
                CVMainSectionTitle("PARCOURS PROFESSIONNEL", theme.primaryCompose, theme.accentCompose)
                data.experiences.forEach { CVExperienceBlock(it, theme) }

                Spacer(modifier = Modifier.height(6.dp))
                CVMainSectionTitle("ÉTUDES & DIPLÔMES", theme.primaryCompose, theme.accentCompose)
                data.formations.forEach { CVFormationBlock(it, theme) }
            }

            Column(
                modifier = Modifier
                    .weight(0.36f)
                    .fillMaxHeight()
                    .background(theme.primaryCompose.copy(alpha = 0.06f))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (theme.showPhoto) {
                    CVAvatar(photoPath = data.photoPath, initials = data.initials, theme = theme, size = 78.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                }

                CVSidebarSectionTitle("COORDONNÉES", theme.primaryCompose)
                CVContactLine(Icons.Default.Phone, data.phone, theme.accentCompose, Color(0xFF0F172A))
                CVContactLine(Icons.Default.Email, data.email, theme.accentCompose, Color(0xFF0F172A))
                CVContactLine(Icons.Default.LocationOn, data.address, theme.accentCompose, Color(0xFF0F172A))
                if (data.birthDate.isNotBlank()) {
                    CVContactLine(Icons.Default.Cake, data.birthDate, theme.accentCompose, Color(0xFF0F172A))
                }

                Spacer(modifier = Modifier.height(14.dp))
                CVSidebarSectionTitle("SAVOIR-FAIRE", theme.primaryCompose)
                data.skills.forEach { skill ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        Text("▪ ", color = theme.accentCompose, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(skill, color = Color(0xFF0F172A), fontSize = 9.5.sp)
                    }
                }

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
        // Europass Top Header Band
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, theme.primaryCompose.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                .background(theme.primaryCompose.copy(alpha = 0.05f), RoundedCornerShape(6.dp))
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
                    text = data.fullName.uppercase(),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.primaryCompose
                )
                Text(
                    text = data.jobTitle,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.secondaryCompose
                )
                Spacer(modifier = Modifier.height(6.dp))
                CVContactLine(Icons.Default.LocationOn, data.address, theme.primaryCompose, Color(0xFF1E293B))
                CVContactLine(Icons.Default.Phone, data.phone, theme.primaryCompose, Color(0xFF1E293B))
                CVContactLine(Icons.Default.Email, data.email, theme.primaryCompose, Color(0xFF1E293B))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        EuropassGridRow(label = "PROFIL", theme = theme) {
            Text(text = data.profileSummary, fontSize = 9.8.sp, color = Color(0xFF1E293B), lineHeight = 13.5.sp)
        }

        EuropassGridRow(label = "EXPÉRIENCE", theme = theme) {
            data.experiences.forEach { CVExperienceBlock(it, theme) }
        }

        EuropassGridRow(label = "FORMATION", theme = theme) {
            data.formations.forEach { CVFormationBlock(it, theme) }
        }

        EuropassGridRow(label = "COMPÉTENCES", theme = theme) {
            data.skills.forEach { skill ->
                Text(text = "• $skill", fontSize = 9.5.sp, color = Color(0xFF0F172A), modifier = Modifier.padding(vertical = 1.dp))
            }
        }

        EuropassGridRow(label = "LANGUES", theme = theme, showDivider = false) {
            data.languages.forEach { lang ->
                Text(text = "• $lang", fontSize = 9.5.sp, color = Color(0xFF0F172A), modifier = Modifier.padding(vertical = 1.dp))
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
                        .width(28.dp)
                        .height(2.dp)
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
