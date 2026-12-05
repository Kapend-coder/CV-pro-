package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.data.CVEntity
import com.example.data.CVJsonHelper
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryBlue
import com.example.utils.PdfGenerator
import com.example.utils.WordGenerator
import com.example.viewmodel.CVViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreen(
    navController: NavController,
    viewModel: CVViewModel
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val cv by viewModel.cvState.collectAsState()
    val isPremium by viewModel.isPremium.collectAsState()
    val isPro by viewModel.isPro.collectAsState()
    val modelTheme = com.example.ui.theme.CVModelRegistry.getTheme(cv.selectedModelId)

    val sanitizedNom = cv.nom.ifBlank { "Candidat" }.replace("[^a-zA-Z0-9]".toRegex(), "_")

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { os ->
                            PdfGenerator.writeCVPdf(context, cv, isPremium, isPro, os)
                        }
                    }
                    Toast.makeText(context, "CV PDF enregistré avec succès dans l'emplacement sélectionné !", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Erreur enregistrement : ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val saveWordLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { os ->
                            WordGenerator.writeCVWord(cv, isPremium, isPro, os)
                        }
                    }
                    Toast.makeText(context, "CV Word (.docx) enregistré dans l'emplacement sélectionné !", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Erreur enregistrement Word : ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun sharePdf() {
        coroutineScope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    PdfGenerator.generateCVPdf(context, cv, isPremium, isPro)
                }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Mon CV - ${cv.nom}")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Partager mon CV PDF"))
            } catch (e: Exception) {
                Toast.makeText(context, "Erreur génération: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun downloadPdf() {
        savePdfLauncher.launch("CV_${sanitizedNom}.pdf")
    }

    fun downloadWord() {
        if (!isPremium && !isPro) {
            navController.navigate("payment")
            return
        }
        saveWordLauncher.launch("CV_${sanitizedNom}.docx")
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Aperçu CV",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.testTag("preview_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { sharePdf() },
                        modifier = Modifier.testTag("preview_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Partager",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = PrimaryBlue
                )
            )
        },
        bottomBar = {
            Surface(
                shadowElevation = 10.dp,
                color = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Bouton 1 : Télécharger PDF (toujours activé)
                        Button(
                            onClick = { downloadPdf() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_download_pdf")
                        ) {
                            Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Télécharger PDF", fontSize = 12.sp)
                        }

                        // Bouton 2 : Télécharger Word.docx
                        val wordEnabled = isPremium || isPro
                        Button(
                            onClick = { downloadWord() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (wordEnabled) SecondaryBlue else Color(0xFF475569),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF475569),
                                disabledContentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_download_word")
                        ) {
                            Icon(imageVector = Icons.Default.TextSnippet, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (wordEnabled) "Word (.docx)" else "Word (2000 FC 🔒)",
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Indicateur choix libre du dossier
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📁 Emplacement au choix (Téléchargements, Documents, Carte SD...)",
                            fontSize = 11.sp,
                            color = Color(0xFF334155),
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Bouton 3 : Créer Lettre de Motivation
                    OutlinedButton(
                        onClick = { navController.navigate("lettre") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_create_cover_letter")
                    ) {
                        Text("Créer Lettre de Motivation", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE2E8F0))
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Rendered CV Sheet matching the provided template
            Card(
                shape = RoundedCornerShape(4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(4.dp))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header Bar: Nom + Titre poste
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(modelTheme.primaryCompose)
                            .padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        Column {
                            Text(
                                text = cv.nom.ifBlank { "VOTRE NOM" }.uppercase(),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = cv.titre.ifBlank { "Poste recherché" },
                                fontSize = 14.sp,
                                color = Color(0xFFE2E8F0),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Gold / Orange Accent Divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(modelTheme.accentCompose)
                    )

                    // 2 Columns: Left (35% Blue) & Right (65% White)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        // Left Column (35%)
                        Column(
                            modifier = Modifier
                                .weight(0.35f)
                                .fillMaxHeight()
                                .background(modelTheme.primaryCompose)
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (modelTheme.showPhoto) {
                                // Photo Ronde 90dp
                                Box(
                                    modifier = Modifier
                                        .size(90.dp)
                                        .clip(CircleShape)
                                        .border(2.5.dp, modelTheme.accentCompose, CircleShape)
                                        .background(modelTheme.secondaryCompose),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (cv.photoPath.isNotBlank()) {
                                        AsyncImage(
                                            model = cv.photoPath,
                                            contentDescription = "Photo Candidat",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        val initials = cv.nom.split(" ")
                                            .mapNotNull { it.firstOrNull()?.uppercase() }
                                            .take(2)
                                            .joinToString("")
                                        Text(
                                            text = if (initials.isNotBlank()) initials else "CV",
                                            color = Color.White,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))
                            } else {
                                Spacer(modifier = Modifier.height(6.dp))
                            }

                            // Section CONTACT
                            LeftPreviewSectionTitle("CONTACT", modelTheme.sidebarAccentCompose)
                            ContactRow(Icons.Default.Phone, cv.tel.ifBlank { "+243 000 000 000" }, modelTheme.sidebarAccentCompose)
                            ContactRow(Icons.Default.Email, cv.email.ifBlank { "contact@email.cd" }, modelTheme.sidebarAccentCompose)
                            ContactRow(Icons.Default.LocationOn, cv.adresse.ifBlank { "Kolwezi, RDC" }, modelTheme.sidebarAccentCompose)
                            if (cv.dateNaissance.isNotBlank()) {
                                ContactRow(Icons.Default.Cake, cv.dateNaissance, modelTheme.sidebarAccentCompose)
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Section COMPÉTENCES
                            LeftPreviewSectionTitle("COMPÉTENCES", modelTheme.sidebarAccentCompose)
                            val defaultComps = listOf("Développement Mobile", "Gestion de Stock", "Bases de données SQL", "Maintenance Système", "Travail en équipe", "Rigueur & Méthode")
                            val skills = CVJsonHelper.parseStringList(cv.competencesJson, defaultComps)
                            skills.forEach { skill ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text("• ", color = modelTheme.sidebarAccentCompose, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(skill, color = Color(0xFFF8FAFC), fontSize = 10.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Section LANGUES
                            LeftPreviewSectionTitle("LANGUES", modelTheme.sidebarAccentCompose)
                            val defaultLangs = listOf("Français (Courant)", "Swahili (Langue maternelle)", "Anglais (Professionnel)")
                            val langs = CVJsonHelper.parseStringList(cv.languesJson, defaultLangs)
                            langs.forEach { lang ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text("• ", color = modelTheme.sidebarAccentCompose, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(lang, color = Color(0xFFF8FAFC), fontSize = 10.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        // Right Column (65%)
                        Column(
                            modifier = Modifier
                                .weight(0.65f)
                                .fillMaxHeight()
                                .background(Color.White)
                                .padding(16.dp)
                        ) {
                            // Section PROFIL
                            RightPreviewSectionTitle("PROFIL PROFESSIONNEL", modelTheme.primaryCompose, modelTheme.accentCompose)
                            Text(
                                text = cv.profil.ifBlank {
                                    "Professionnel dynamique et motivé, avec une expérience confirmée et orienté résultats."
                                },
                                fontSize = 11.sp,
                                color = Color(0xFF1E293B),
                                lineHeight = 15.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Section EXPÉRIENCE
                            RightPreviewSectionTitle("EXPÉRIENCES PROFESSIONNELLES", modelTheme.primaryCompose, modelTheme.accentCompose)
                            val exps = CVJsonHelper.parseExperiences(cv.experiencesJson)
                            exps.forEach { exp ->
                                Column(modifier = Modifier.padding(bottom = 10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = exp.poste.ifBlank { "Poste occupé" },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            color = modelTheme.primaryCompose
                                        )
                                        Text(
                                            text = exp.dateDebutFin.ifBlank { "2022 - Présent" },
                                            fontSize = 10.sp,
                                            color = Color(0xFF475569)
                                        )
                                    }
                                    Text(
                                        text = "${exp.entreprise.ifBlank { "Entreprise" }} — ${exp.ville.ifBlank { "Kolwezi" }}",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = modelTheme.secondaryCompose
                                    )
                                    if (exp.description.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        val lines = exp.description.split("\n")
                                        lines.forEach { line ->
                                            if (line.isNotBlank()) {
                                                Row(
                                                    modifier = Modifier.padding(vertical = 1.dp),
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    Text("• ", color = modelTheme.secondaryCompose, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                    Text(
                                                        text = line.trim(),
                                                        fontSize = 10.sp,
                                                        color = Color(0xFF1E293B),
                                                        lineHeight = 13.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Section FORMATION
                            RightPreviewSectionTitle("FORMATION & ÉDUCATION", modelTheme.primaryCompose, modelTheme.accentCompose)
                            val forms = CVJsonHelper.parseFormations(cv.formationsJson)
                            forms.forEach { f ->
                                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = f.diplome.ifBlank { "Diplôme" },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = modelTheme.primaryCompose
                                        )
                                        Text(
                                            text = f.annee.ifBlank { "2020" },
                                            fontSize = 10.sp,
                                            color = Color(0xFF475569)
                                        )
                                    }
                                    Text(
                                        text = f.ecole.ifBlank { "Établissement" },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = modelTheme.secondaryCompose
                                    )
                                    if (f.description.isNotBlank()) {
                                        Text(
                                            text = f.description,
                                            fontSize = 9.5.sp,
                                            color = Color(0xFF334155)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Watermark indicator if Free version
                    if (!isPremium && !isPro) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9))
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Généré avec CV Pro - Version Gratuite - Passez Premium pour enlever",
                                fontSize = 10.sp,
                                color = Color(0xFF475569),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun LeftPreviewSectionTitle(title: String, accentColor: Color = AccentOrange) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
        Text(
            text = title,
            color = accentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(accentColor.copy(alpha = 0.5f))
        )
    }
}

@Composable
private fun RightPreviewSectionTitle(
    title: String,
    titleColor: Color = PrimaryBlue,
    accentColor: Color = AccentOrange
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
        Text(
            text = title,
            color = titleColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(2.dp)
                    .background(accentColor)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(Color(0xFFE2E8F0))
            )
        }
    }
}

@Composable
private fun ContactRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    iconTint: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = Color.White,
            fontSize = 9.5.sp,
            maxLines = 2
        )
    }
}
