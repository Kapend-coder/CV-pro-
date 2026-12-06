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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TextSnippet
import androidx.compose.material.icons.automirrored.filled.ViewQuilt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.example.ui.components.CVDocumentSheet
import com.example.ui.theme.CVLayoutStyle
import com.example.ui.theme.CVModelRegistry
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
fun PreviewScreen(
    navController: NavController,
    viewModel: CVViewModel
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val cv by viewModel.cvState.collectAsState()
    val isPremium by viewModel.isPremium.collectAsState()
    val isPro by viewModel.isPro.collectAsState()
    val layoutOverride by viewModel.selectedLayoutOverride.collectAsState()
    val modelTheme = CVModelRegistry.getTheme(cv.selectedModelId)
    val activeLayoutStyle = layoutOverride ?: modelTheme.layoutStyle

    val sanitizedNom = cv.nom.ifBlank { "Candidat" }.replace("[^a-zA-Z0-9]".toRegex(), "_")

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { os ->
                            PdfGenerator.writeCVPdf(context, cv, isPremium, isPro, os, activeLayoutStyle)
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
                    PdfGenerator.generateCVPdf(context, cv, isPremium, isPro, activeLayoutStyle)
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
                            Icon(imageVector = Icons.AutoMirrored.Filled.TextSnippet, contentDescription = null, modifier = Modifier.size(16.dp))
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
            // Interactive Jetpack Compose Layout Structure Selector
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ViewQuilt,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Mise en page du CV (Compose → PDF)",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )
                            Text(
                                text = "${activeLayoutStyle.label} • ${activeLayoutStyle.subtitle}",
                                fontSize = 10.5.sp,
                                color = Color(0xFF475569)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(CVLayoutStyle.entries) { style ->
                            val isSelected = style == activeLayoutStyle
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.selectLayoutStyle(style) },
                                label = {
                                    Text(
                                        text = style.label,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                leadingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryBlue,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                ),
                                modifier = Modifier.testTag("layout_chip_${style.id}")
                            )
                        }
                    }
                }
            }

            // Rendered CV Sheet using Jetpack Compose layout templates
            CVDocumentSheet(
                cv = cv,
                modelTheme = modelTheme,
                layoutStyle = activeLayoutStyle,
                isPremium = isPremium,
                isPro = isPro
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
