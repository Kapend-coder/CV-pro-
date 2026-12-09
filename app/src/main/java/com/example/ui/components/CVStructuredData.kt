package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CVEntity
import com.example.data.CVExtraData
import com.example.data.CVJsonHelper
import com.example.data.ExperienceItem
import com.example.data.FormationItem
import com.example.ui.theme.CVModelTheme

data class StructuredCVData(
    val fullName: String,
    val initials: String,
    val jobTitle: String,
    val phone: String,
    val email: String,
    val address: String,
    val birthDate: String,
    val photoPath: String,
    val profileSummary: String,
    val experiences: List<ExperienceItem>,
    val formations: List<FormationItem>,
    val skills: List<String>,
    val languages: List<String>,
    val extras: CVExtraData = CVExtraData()
) {
    val isCompletelyEmpty: Boolean
        get() = fullName.isBlank() &&
            jobTitle.isBlank() &&
            phone.isBlank() &&
            email.isBlank() &&
            address.isBlank() &&
            birthDate.isBlank() &&
            profileSummary.isBlank() &&
            experiences.isEmpty() &&
            formations.isEmpty() &&
            skills.isEmpty() &&
            languages.isEmpty() &&
            extras.references.isEmpty()

    companion object {
        fun fromEntity(cv: CVEntity): StructuredCVData {
            val cleanName = cv.nom.trim()
            val initials = cleanName
                .split(" ")
                .filter { it.isNotBlank() }
                .mapNotNull { it.firstOrNull()?.uppercase() }
                .take(2)
                .joinToString("")
                .ifBlank { "CV" }

            return StructuredCVData(
                fullName = cleanName,
                initials = initials,
                jobTitle = cv.titre.trim(),
                phone = cv.tel.trim(),
                email = cv.email.trim(),
                address = cv.adresse.trim(),
                birthDate = cv.dateNaissance.trim(),
                photoPath = cv.photoPath.trim(),
                profileSummary = cv.profil.trim(),
                experiences = CVJsonHelper.parseExperiences(cv.experiencesJson),
                formations = CVJsonHelper.parseFormations(cv.formationsJson),
                skills = CVJsonHelper.parseStringList(cv.competencesJson, emptyList()),
                languages = CVJsonHelper.parseStringList(cv.languesJson, emptyList()),
                extras = CVJsonHelper.parseExtras(cv.certificationsJson)
            )
        }
    }
}

@Composable
internal fun CVAvatar(
    photoPath: String,
    initials: String,
    theme: CVModelTheme,
    size: Dp = 84.dp,
    isRoundedRect: Boolean = false
) {
    val shape = if (isRoundedRect) RoundedCornerShape(12.dp) else CircleShape
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .border(1.5.dp, theme.accentCompose, shape)
            .background(theme.secondaryCompose),
        contentAlignment = Alignment.Center
    ) {
        if (photoPath.isNotBlank()) {
            AsyncImage(
                model = photoPath,
                contentDescription = "Photo Candidat",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials,
                color = Color.White,
                fontSize = (size.value * 0.28f).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
internal fun CVSidebarSectionTitle(title: String, accentColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
    ) {
        Text(
            text = title,
            color = accentColor,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(accentColor.copy(alpha = 0.45f))
        )
    }
}

@Composable
internal fun CVMainSectionTitle(
    title: String,
    titleColor: Color,
    accentColor: Color,
    fullLineAccent: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
    ) {
        Text(
            text = title,
            color = titleColor,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .then(if (fullLineAccent) Modifier.fillMaxWidth() else Modifier.width(34.dp))
                    .height(1.8.dp)
                    .background(accentColor)
            )
            if (!fullLineAccent) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(Color(0xFFE2E8F0))
                )
            }
        }
    }
}

@Composable
internal fun CVContactLine(
    icon: ImageVector,
    text: String,
    iconTint: Color,
    textColor: Color = Color.White
) {
    if (text.isBlank()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = textColor,
            fontSize = 9.5.sp,
            maxLines = 2
        )
    }
}

@Composable
internal fun CVExperienceBlock(
    exp: ExperienceItem,
    theme: CVModelTheme
) {
    Column(modifier = Modifier.padding(bottom = 9.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = exp.poste.ifBlank { "Poste occupé" },
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = theme.primaryCompose,
                modifier = Modifier.weight(1f).padding(end = 6.dp)
            )
            if (exp.dateDebutFin.isNotBlank()) {
                Text(
                    text = exp.dateDebutFin,
                    fontSize = 9.5.sp,
                    color = Color(0xFF475569)
                )
            }
        }
        val companyLine = listOf(exp.entreprise, exp.ville).filter { it.isNotBlank() }.joinToString(" — ")
        if (companyLine.isNotBlank()) {
            Text(
                text = companyLine,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = theme.secondaryCompose
            )
        }
        if (exp.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            exp.description.split("\n").filter { it.isNotBlank() }.forEach { line ->
                Row(
                    modifier = Modifier.padding(vertical = 1.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text("• ", color = theme.secondaryCompose, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = line.trim(),
                        fontSize = 9.5.sp,
                        color = Color(0xFF1E293B),
                        lineHeight = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
internal fun CVFormationBlock(
    formation: FormationItem,
    theme: CVModelTheme
) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = formation.diplome.ifBlank { "Diplôme" },
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                color = theme.primaryCompose,
                modifier = Modifier.weight(1f).padding(end = 6.dp)
            )
            if (formation.annee.isNotBlank()) {
                Text(
                    text = formation.annee,
                    fontSize = 9.5.sp,
                    color = Color(0xFF475569)
                )
            }
        }
        if (formation.ecole.isNotBlank()) {
            Text(
                text = formation.ecole,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Medium,
                color = theme.secondaryCompose
            )
        }
        if (formation.description.isNotBlank()) {
            Text(
                text = formation.description,
                fontSize = 9.sp,
                color = Color(0xFF334155),
                lineHeight = 12.sp
            )
        }
    }
}
