package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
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
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryBlue
import com.example.utils.PdfGenerator
import com.example.utils.WordGenerator
import com.example.viewmodel.CVViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LettreScreen(
    navController: NavController,
    viewModel: CVViewModel
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val cv by viewModel.cvState.collectAsState()
    val isPro by viewModel.isPro.collectAsState()
    val entreprise by viewModel.entrepriseCible.collectAsState()
    val poste by viewModel.posteVisé.collectAsState()
    val ville by viewModel.villeLettre.collectAsState()
    val lettreTexte by viewModel.lettreTexte.collectAsState()

    val sanitizedNom = cv.nom.ifBlank { "Candidat" }.replace("[^a-zA-Z0-9]".toRegex(), "_")

    val saveLettrePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { os ->
                            PdfGenerator.writeLettrePdf(context, cv, lettreTexte, isPro, os)
                        }
                    }
                    Toast.makeText(context, "Lettre PDF enregistrée dans le dossier choisi !", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Erreur enregistrement : ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val saveLettreWordLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { os ->
                            WordGenerator.writeLettreWord(cv, lettreTexte, isPro, os)
                        }
                    }
                    Toast.makeText(context, "Lettre Word (.docx) enregistrée dans le dossier choisi !", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Erreur enregistrement Word : ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun downloadLettrePdf() {
        if (!isPro) {
            navController.navigate("payment")
            return
        }
        saveLettrePdfLauncher.launch("Lettre_Motivation_${sanitizedNom}.pdf")
    }

    fun downloadLettreWord() {
        if (!isPro) {
            navController.navigate("payment")
            return
        }
        saveLettreWordLauncher.launch("Lettre_Motivation_${sanitizedNom}.docx")
    }

    fun shareLettre() {
        coroutineScope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    PdfGenerator.generateLettrePdf(context, cv, entreprise, poste, ville, lettreTexte, isPro)
                }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Lettre de Motivation - ${cv.nom}")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Partager la Lettre"))
            } catch (e: Exception) {
                Toast.makeText(context, "Erreur partage: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Lettre de Motivation",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.testTag("lettre_back_button")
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
                        onClick = { shareLettre() },
                        modifier = Modifier.testTag("lettre_share_button")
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
                shadowElevation = 8.dp,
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
                        // Bouton Télécharger Lettre PDF
                        Button(
                            onClick = { downloadLettrePdf() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPro) PrimaryBlue else Color(0xFF475569),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_download_lettre_pdf")
                        ) {
                            Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isPro) "Lettre PDF" else "PDF (5000 FC 🔒)", fontSize = 11.sp)
                        }

                        // Bouton Télécharger Lettre Word
                        Button(
                            onClick = { downloadLettreWord() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPro) SecondaryBlue else Color(0xFF475569),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_download_lettre_word")
                        ) {
                            Icon(imageVector = Icons.Default.TextSnippet, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isPro) "Lettre Word" else "Word (5000 FC 🔒)", fontSize = 11.sp)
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

                    if (!isPro) {
                        OutlinedButton(
                            onClick = { navController.navigate("payment") },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Débloquer le Pack Complet (5000 FC) ⚡", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF1F5F9))
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Formulaire haut
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Paramètres de la candidature",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = entreprise,
                        onValueChange = { viewModel.setEntrepriseCible(it) },
                        label = { Text("Entreprise cible (ex: Kamoa Copper SA, COMMUS, KCC...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_lettre_entreprise")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = poste,
                        onValueChange = { viewModel.setPosteVisé(it) },
                        label = { Text("Poste visé (ex: Assistant IT, Électricien, Mécanicien...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_lettre_poste")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = ville,
                        onValueChange = { viewModel.setVilleLettre(it) },
                        label = { Text("Ville (ex: Kolwezi)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_lettre_ville")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.regenerateLettre() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentOrange,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("btn_generate_lettre_auto")
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Générer automatiquement (Modèle Pro Offline)", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Édition du texte
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Texte de la lettre (Modifiable)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = lettreTexte,
                        onValueChange = { viewModel.setLettreTexte(it) },
                        label = { Text("Corps de la lettre") },
                        minLines = 8,
                        modifier = Modifier.fillMaxWidth().testTag("input_lettre_texte")
                    )
                }
            }

            // Aperçu Visuel Rendu (Format Feuille)
            Text(
                text = "Aperçu de la lettre de motivation :",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = PrimaryBlue
            )

            Card(
                shape = RoundedCornerShape(4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(4.dp))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    val modelTheme = com.example.ui.theme.CVModelRegistry.getTheme(cv.selectedModelId)
                    val contactSummary = listOf(cv.tel, cv.email, cv.adresse)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                    val isCongolese = modelTheme.layoutStyle == com.example.ui.theme.CVLayoutStyle.CONGOLESE_CLASSIC

                    if (isCongolese) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White)
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                        ) {
                            Text(
                                text = cv.nom.ifBlank { "VOTRE NOM" }.uppercase(),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = modelTheme.primaryCompose
                            )
                            if (contactSummary.isNotBlank()) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = contactSummary,
                                    fontSize = 10.5.sp,
                                    color = Color(0xFF334155)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .height(1.5.dp)
                                .background(modelTheme.primaryCompose)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(modelTheme.primaryCompose)
                                .padding(18.dp)
                        ) {
                            Column {
                                Text(
                                    text = cv.nom.ifBlank { "VOTRE NOM" }.uppercase(),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                if (contactSummary.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = contactSummary,
                                        fontSize = 11.sp,
                                        color = Color(0xFFF1F5F9)
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(modelTheme.accentCompose)
                        )
                    }

                    // Corps de la lettre
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = lettreTexte,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = Color(0xFF0F172A)
                        )
                    }

                    // Filigrane si gratuit ou non pro
                    if (!isPro) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9))
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Version Gratuite - Pack Complet 5000 FC requis pour enlever le filigrane",
                                fontSize = 10.sp,
                                color = Color(0xFF475569),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
