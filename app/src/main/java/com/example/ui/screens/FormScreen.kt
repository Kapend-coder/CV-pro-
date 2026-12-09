package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.data.CVJsonHelper
import com.example.data.ExperienceItem
import com.example.data.FormationItem
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.CVModelRegistry
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryBlue
import com.example.viewmodel.CVViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FormScreen(
    navController: NavController,
    viewModel: CVViewModel,
    modelId: Int = 1
) {
    val cv by viewModel.cvState.collectAsState()
    val isImportingCV by viewModel.isImportingCV.collectAsState()
    var currentStep by remember { mutableIntStateOf(1) }
    val context = LocalContext.current
    val activeModelTheme = CVModelRegistry.getTheme(cv.selectedModelId)
    val selectedModelName = activeModelTheme.name
    val supportsPhoto = activeModelTheme.showPhoto

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.updatePhotoPath(it.toString())
        }
    }

    val importCvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importCVFromUri(context, uri) { result ->
                result.onSuccess { imported ->
                    Toast.makeText(
                        context,
                        "Informations importées depuis ${imported.sourceFileName} (${imported.experiencesFound} exp., ${imported.formationsFound} form.) !",
                        Toast.LENGTH_LONG
                    ).show()
                }.onFailure { err ->
                    Toast.makeText(
                        context,
                        err.localizedMessage ?: "Erreur lors de l'importation du CV.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Tes informations - Étape $currentStep/5",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (currentStep > 1) {
                                currentStep--
                            } else {
                                navController.popBackStack()
                            }
                        },
                        modifier = Modifier.testTag("form_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour",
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 1) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("form_previous_button")
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Précédent", color = PrimaryBlue, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }

                    Button(
                        onClick = {
                            if (currentStep < 5) {
                                currentStep++
                            } else {
                                navController.navigate("preview")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (currentStep == 5) AccentOrange else PrimaryBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("form_next_button")
                    ) {
                        Text(if (currentStep == 5) "Aperçu CV" else "Suivant")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (currentStep == 5) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(padding)
        ) {
            // Linear Progress Indicator
            LinearProgressIndicator(
                progress = { currentStep / 5f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = AccentOrange,
                trackColor = Color(0xFFD6E4F0)
            )

            // Step Indicator Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val stepNames = listOf("Perso", "Profil", "Expérience", "Formation", "Compétences")
                stepNames.forEachIndexed { index, name ->
                    val stepNum = index + 1
                    val isSelected = currentStep == stepNum
                    val isPassed = currentStep > stepNum
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { currentStep = stepNum }
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = when {
                                isSelected -> PrimaryBlue
                                isPassed -> SecondaryBlue
                                else -> Color(0xFFE2E8F0)
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$stepNum",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected || isPassed) Color.White else Color(0xFF1E293B)
                                )
                            }
                        }
                        Text(
                            text = name,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) PrimaryBlue else Color(0xFF475569)
                        )
                    }
                }
            }

            // Step Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                when (currentStep) {
                    1 -> Step1PersonalInfo(
                        cv = cv,
                        selectedModelName = selectedModelName,
                        supportsPhoto = supportsPhoto,
                        isImportingCV = isImportingCV,
                        onImportCV = {
                            importCvLauncher.launch(
                                arrayOf(
                                    "application/pdf",
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                    "application/msword",
                                    "text/plain"
                                )
                            )
                        },
                        onUpdate = { nom, titre, tel, email, adresse, dateN ->
                            viewModel.updatePersonalInfo(nom, titre, tel, email, adresse, dateN)
                        },
                        onUpdateExtras = { viewModel.updateExtras(it) },
                        onPickPhoto = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onClearPhoto = { viewModel.updatePhotoPath("") }
                    )
                    2 -> Step2Profil(
                        profil = cv.profil,
                        onUpdate = { viewModel.updateProfil(it) }
                    )
                    3 -> Step3Experiences(
                        experiencesJson = cv.experiencesJson,
                        onUpdate = { viewModel.updateExperiences(it) }
                    )
                    4 -> Step4Formations(
                        formationsJson = cv.formationsJson,
                        onUpdate = { viewModel.updateFormations(it) }
                    )
                    5 -> Step5Competences(
                        competencesJson = cv.competencesJson,
                        languesJson = cv.languesJson,
                        certificationsJson = cv.certificationsJson,
                        onUpdateCompetences = { viewModel.updateCompetences(it) },
                        onUpdateLangues = { viewModel.updateLangues(it) },
                        onUpdateExtras = { viewModel.updateExtras(it) }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun Step1PersonalInfo(
    cv: com.example.data.CVEntity,
    selectedModelName: String,
    supportsPhoto: Boolean,
    isImportingCV: Boolean,
    onImportCV: () -> Unit,
    onUpdate: (String, String, String, String, String, String) -> Unit,
    onUpdateExtras: (com.example.data.CVExtraData) -> Unit,
    onPickPhoto: () -> Unit,
    onClearPhoto: () -> Unit
) {
    val extras = remember(cv.certificationsJson) { CVJsonHelper.parseExtras(cv.certificationsJson) }
    var showExtraIdentity by remember {
        mutableStateOf(
            extras.sexe.isNotBlank() ||
                extras.etatCivil.isNotBlank() ||
                extras.province.isNotBlank() ||
                extras.nationalite.isNotBlank()
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
            border = BorderStroke(1.dp, SecondaryBlue.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "Remplissage rapide depuis un CV",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                    Text(
                        text = "Importez un CV PDF ou Word (.docx) pour remplir et adapter au modèle « $selectedModelName ».",
                        fontSize = 11.sp,
                        color = Color(0xFF334155),
                        lineHeight = 14.sp
                    )
                }
                Button(
                    onClick = onImportCV,
                    enabled = !isImportingCV,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(9.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("form_import_cv_button")
                ) {
                    if (isImportingCV) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.UploadFile,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PDF / Word", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (supportsPhoto) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.testTag("form_photo_section")
                    ) {
                        Text(
                            text = "Photo de profil",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .size(95.dp)
                                .clip(CircleShape)
                                .border(2.dp, SecondaryBlue, CircleShape)
                                .background(Color(0xFFE2E8F0))
                                .clickable { onPickPhoto() },
                            contentAlignment = Alignment.Center
                        ) {
                            if (cv.photoPath.isNotBlank()) {
                                AsyncImage(
                                    model = cv.photoPath,
                                    contentDescription = "Photo CV",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = "Ajouter photo",
                                        tint = SecondaryBlue,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = "Ajouter",
                                        fontSize = 10.sp,
                                        color = SecondaryBlue,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        if (cv.photoPath.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            androidx.compose.material3.TextButton(onClick = onClearPhoto) {
                                Text("Retirer la photo", fontSize = 11.sp, color = Color(0xFFDC2626))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

            OutlinedTextField(
                value = cv.nom,
                onValueChange = { onUpdate(it, cv.titre, cv.tel, cv.email, cv.adresse, cv.dateNaissance) },
                label = { Text("Nom complet (ex: Arsène KAPEND)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_nom")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = cv.titre,
                onValueChange = { onUpdate(cv.nom, it, cv.tel, cv.email, cv.adresse, cv.dateNaissance) },
                label = { Text("Titre du poste visé") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_titre")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = cv.tel,
                onValueChange = { onUpdate(cv.nom, cv.titre, it, cv.email, cv.adresse, cv.dateNaissance) },
                label = { Text("Téléphone (ex: +243..., +33..., +1...)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_tel")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = cv.email,
                onValueChange = { onUpdate(cv.nom, cv.titre, cv.tel, it, cv.adresse, cv.dateNaissance) },
                label = { Text("Email professionnel") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_email")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = cv.adresse,
                onValueChange = { onUpdate(cv.nom, cv.titre, cv.tel, cv.email, it, cv.dateNaissance) },
                label = { Text("Adresse, Ville & Pays (ex: Kolwezi, Paris, Abidjan...)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_adresse")
            )

            Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = cv.dateNaissance,
                    onValueChange = { onUpdate(cv.nom, cv.titre, cv.tel, cv.email, cv.adresse, it) },
                    label = { Text("Lieu et date de naissance (Optionnel)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_date_naissance")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showExtraIdentity = !showExtraIdentity }
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (showExtraIdentity) "▼ Détails état-civil RDC (Optionnel)" else "▶ Détails état-civil RDC (Optionnel)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SecondaryBlue
                    )
                }

                if (showExtraIdentity) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = extras.sexe,
                            onValueChange = { onUpdateExtras(extras.copy(sexe = it)) },
                            label = { Text("Sexe") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = extras.etatCivil,
                            onValueChange = { onUpdateExtras(extras.copy(etatCivil = it)) },
                            label = { Text("État-civil") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = extras.province,
                            onValueChange = { onUpdateExtras(extras.copy(province = it)) },
                            label = { Text("Province d'origine") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = extras.nationalite,
                            onValueChange = { onUpdateExtras(extras.copy(nationalite = it)) },
                            label = { Text("Nationalité") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Step2Profil(
    profil: String,
    onUpdate: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Résumé professionnel (Optionnel)",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Présentez brièvement votre parcours, vos points forts et votre objectif professionnel.",
                fontSize = 12.sp,
                color = Color(0xFF475569)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = profil,
                onValueChange = onUpdate,
                label = { Text("À propos de moi") },
                placeholder = { Text("Rédigez votre résumé professionnel...") },
                minLines = 5,
                maxLines = 10,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_profil")
            )
        }
    }
}

@Composable
private fun Step3Experiences(
    experiencesJson: String,
    onUpdate: (List<ExperienceItem>) -> Unit
) {
    var items by remember(experiencesJson) {
        mutableStateOf(CVJsonHelper.parseExperiences(experiencesJson))
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Expériences professionnelles",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue
            )

            Button(
                onClick = {
                    val newList = items + ExperienceItem()
                    items = newList
                    onUpdate(newList)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentOrange,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.testTag("btn_add_experience")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Ajouter", fontSize = 12.sp)
            }
        }

        if (items.isEmpty()) {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aucune expérience ajoutée. Cliquez sur 'Ajouter'.",
                        fontSize = 13.sp,
                        color = Color(0xFF475569)
                    )
                }
            }
        }

        items.forEachIndexed { index, item ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Expérience #${index + 1}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = SecondaryBlue
                        )
                        IconButton(
                            onClick = {
                                val newList = items.toMutableList().also { it.removeAt(index) }
                                items = newList
                                onUpdate(newList)
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Supprimer",
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = item.poste,
                        onValueChange = { newPoste ->
                            val updated = item.copy(poste = newPoste)
                            val newList = items.toMutableList().also { it[index] = updated }
                            items = newList
                            onUpdate(newList)
                        },
                        label = { Text("Poste occupé") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = item.entreprise,
                            onValueChange = { newEnt ->
                                val updated = item.copy(entreprise = newEnt)
                                val newList = items.toMutableList().also { it[index] = updated }
                                items = newList
                                onUpdate(newList)
                            },
                            label = { Text("Entreprise") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = item.ville,
                            onValueChange = { newVille ->
                                val updated = item.copy(ville = newVille)
                                val newList = items.toMutableList().also { it[index] = updated }
                                items = newList
                                onUpdate(newList)
                            },
                            label = { Text("Ville (Kolwezi)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = item.dateDebutFin,
                        onValueChange = { newDates ->
                            val updated = item.copy(dateDebutFin = newDates)
                            val newList = items.toMutableList().also { it[index] = updated }
                            items = newList
                            onUpdate(newList)
                        },
                        label = { Text("Période (ex: Jan 2022 - Présent)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = item.description,
                        onValueChange = { newDesc ->
                            val updated = item.copy(description = newDesc)
                            val newList = items.toMutableList().also { it[index] = updated }
                            items = newList
                            onUpdate(newList)
                        },
                        label = { Text("Missions / Résultats (puces séparées par saut de ligne)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun Step4Formations(
    formationsJson: String,
    onUpdate: (List<FormationItem>) -> Unit
) {
    var items by remember(formationsJson) {
        mutableStateOf(CVJsonHelper.parseFormations(formationsJson))
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Formations & Diplômes",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue
            )

            Button(
                onClick = {
                    val newList = items + FormationItem()
                    items = newList
                    onUpdate(newList)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentOrange,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.testTag("btn_add_formation")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Ajouter", fontSize = 12.sp)
            }
        }

        if (items.isEmpty()) {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aucune formation ajoutée. Cliquez sur 'Ajouter'.",
                        fontSize = 13.sp,
                        color = Color(0xFF475569)
                    )
                }
            }
        }

        items.forEachIndexed { index, item ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Diplôme #${index + 1}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = SecondaryBlue
                        )
                        IconButton(
                            onClick = {
                                val newList = items.toMutableList().also { it.removeAt(index) }
                                items = newList
                                onUpdate(newList)
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Supprimer",
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = item.diplome,
                        onValueChange = { newDip ->
                            val updated = item.copy(diplome = newDip)
                            val newList = items.toMutableList().also { it[index] = updated }
                            items = newList
                            onUpdate(newList)
                        },
                        label = { Text("Diplôme obtenu (ex: Licence Informatique)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = item.ecole,
                        onValueChange = { newEc ->
                            val updated = item.copy(ecole = newEc)
                            val newList = items.toMutableList().also { it[index] = updated }
                            items = newList
                            onUpdate(newList)
                        },
                        label = { Text("École ou Université (ex: Univ. de Kolwezi)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = item.annee,
                        onValueChange = { newAn ->
                            val updated = item.copy(annee = newAn)
                            val newList = items.toMutableList().also { it[index] = updated }
                            items = newList
                            onUpdate(newList)
                        },
                        label = { Text("Année (ex: 2019 - 2022)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = item.description,
                        onValueChange = { newDesc ->
                            val updated = item.copy(description = newDesc)
                            val newList = items.toMutableList().also { it[index] = updated }
                            items = newList
                            onUpdate(newList)
                        },
                        label = { Text("Détails / Mention (Optionnel)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step5Competences(
    competencesJson: String,
    languesJson: String,
    certificationsJson: String,
    onUpdateCompetences: (List<String>) -> Unit,
    onUpdateLangues: (List<String>) -> Unit,
    onUpdateExtras: (com.example.data.CVExtraData) -> Unit
) {
    var skills by remember(competencesJson) {
        mutableStateOf(CVJsonHelper.parseStringList(competencesJson, emptyList()))
    }
    var newSkillText by remember { mutableStateOf("") }

    var languages by remember(languesJson) {
        mutableStateOf(CVJsonHelper.parseStringList(languesJson, emptyList()))
    }
    var newLangText by remember { mutableStateOf("") }

    val extras = remember(certificationsJson) { CVJsonHelper.parseExtras(certificationsJson) }
    var newRefText by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Compétences
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Compétences & connaissances",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (skills.isEmpty()) {
                    Text(
                        text = "Aucune compétence ajoutée pour le moment.",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        skills.forEach { skill ->
                            InputChip(
                                selected = true,
                                onClick = {},
                                label = { Text(skill, fontSize = 11.sp) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Supprimer",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable {
                                                val newList = skills - skill
                                                skills = newList
                                                onUpdateCompetences(newList)
                                            }
                                    )
                                },
                                colors = InputChipDefaults.inputChipColors(
                                    selectedContainerColor = Color(0xFFE0EDF8),
                                    selectedLabelColor = PrimaryBlue
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newSkillText,
                        onValueChange = { newSkillText = it },
                        label = { Text("Nouvelle compétence") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (newSkillText.isNotBlank()) {
                                val newList = skills + newSkillText.trim()
                                skills = newList
                                onUpdateCompetences(newList)
                                newSkillText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Ajouter")
                    }
                }
            }
        }

        // Langues
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Langues parlées",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (languages.isEmpty()) {
                    Text(
                        text = "Aucune langue ajoutée pour le moment.",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        languages.forEach { lang ->
                            InputChip(
                                selected = true,
                                onClick = {},
                                label = { Text(lang, fontSize = 11.sp) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Supprimer",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable {
                                                val newList = languages - lang
                                                languages = newList
                                                onUpdateLangues(newList)
                                            }
                                    )
                                },
                                colors = InputChipDefaults.inputChipColors(
                                    selectedContainerColor = Color(0xFFF1F5F9),
                                    selectedLabelColor = PrimaryBlue
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newLangText,
                        onValueChange = { newLangText = it },
                        label = { Text("Ex: Français, Swahili, Anglais...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (newLangText.isNotBlank()) {
                                val newList = languages + newLangText.trim()
                                languages = newList
                                onUpdateLangues(newList)
                                newLangText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentOrange,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Ajouter")
                    }
                }
            }
        }

        // Personnes de références (Optionnel - utile pour modèle CV Congolais)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Personnes de références (Optionnel)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(6.dp))

                if (extras.references.isEmpty()) {
                    Text(
                        text = "Aucune référence ajoutée (nom, fonction et téléphone).",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        extras.references.forEachIndexed { idx, ref ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = ref,
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF1E293B),
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                IconButton(
                                    onClick = {
                                        val nextRefs = extras.references.toMutableList().also { it.removeAt(idx) }
                                        onUpdateExtras(extras.copy(references = nextRefs))
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Supprimer",
                                        tint = Color(0xFFDC2626),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newRefText,
                        onValueChange = { newRefText = it },
                        label = { Text("Nom, poste & téléphone") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (newRefText.isNotBlank()) {
                                val nextRefs = extras.references + newRefText.trim()
                                onUpdateExtras(extras.copy(references = nextRefs))
                                newRefText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Ajouter")
                    }
                }
            }
        }
    }
}
