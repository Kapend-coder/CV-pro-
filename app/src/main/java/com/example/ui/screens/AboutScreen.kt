package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.BuildConfig
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.SuccessGreen
import com.example.utils.AppUpdateInfo
import com.example.utils.UpdateCheckResult
import com.example.viewmodel.CVViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    navController: NavController,
    viewModel: CVViewModel
) {
    val context = LocalContext.current
    val isCheckingUpdates by viewModel.isCheckingUpdates.collectAsState()
    var availableUpdateDialog by remember { mutableStateOf<AppUpdateInfo?>(null) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.exportBackupToUri(context, uri) { result ->
                result.onSuccess {
                    Toast.makeText(
                        context,
                        "Sauvegarde enregistrée ! Vous pourrez la restaurer à tout moment.",
                        Toast.LENGTH_LONG
                    ).show()
                }.onFailure { err ->
                    Toast.makeText(
                        context,
                        err.localizedMessage ?: "Échec de la sauvegarde.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importBackupFromUri(context, uri) { result ->
                result.onSuccess { res ->
                    val msg = if (res.subscriptionRestored) {
                        "Sauvegarde restaurée : CV, lettre et abonnement actif (${res.remainingDays} j) récupérés !"
                    } else {
                        "Sauvegarde restaurée : CV et lettre récupérés !"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }.onFailure { err ->
                    Toast.makeText(
                        context,
                        err.localizedMessage ?: "Fichier de sauvegarde invalide.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    fun openWhatsApp() {
        try {
            val url = "https://wa.me/243977811446"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "WhatsApp / Airtel Money : +243 977 811 446", Toast.LENGTH_LONG).show()
        }
    }

    fun shareApp() {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(
                Intent.EXTRA_TEXT,
                "Télécharge CV Pro pour créer ton CV et lettre de motivation 100% offline sans connexion internet en RDC ! Contact : +243 977 811 446"
            )
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Partager CV Pro")
        context.startActivity(shareIntent)
    }

    fun openSmartSolutionSite() {
        try {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://smartsolution-jq7ceh5rya-nw.a.run.app")
            )
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "Impossible d'ouvrir le navigateur.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "À propos",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.testTag("about_back_button")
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Badge initiales développeur (sans photo)
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .border(3.dp, AccentOrange, CircleShape)
                    .background(PrimaryBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profil développeur Arsène KAPEND",
                    tint = Color.White,
                    modifier = Modifier.size(56.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Arsène KAPEND",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Informaticien & Développeur • SmartSolution • Kolwezi, RDC",
                    fontSize = 13.sp,
                    color = Color(0xFF475569),
                    textAlign = TextAlign.Center
                )
            }

            // Card Bio
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "À propos du développeur",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Arsène KAPEND est informaticien et développeur d'applications basé à Kolwezi (RDC). À travers SmartSolution et CV Pro, sa mission est de proposer des outils numériques fiables, rapides et utilisables sans connexion internet.\n\nCV Pro permet de rédiger, importer (PDF/Word) et exporter un CV professionnel ainsi qu'une lettre de motivation directement depuis un smartphone.",
                        fontSize = 12.5.sp,
                        color = Color(0xFF334155),
                        lineHeight = 18.sp
                    )
                }
            }

            // Liste contacts
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Coordonnées directes & Site",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )

                    AboutContactRow(Icons.Default.Phone, "+243 977 811 446 (WhatsApp & Support)")
                    AboutContactRow(Icons.Default.Email, "arsenekapendakalend@gmail.com")
                    AboutContactRow(Icons.Default.LocationOn, "Kolwezi, Lualaba, RDC")
                    AboutContactRow(Icons.Default.Public, "smartsolution-jq7ceh5rya-nw.a.run.app")
                }
            }

            // Actions Boutons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { openWhatsApp() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SuccessGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("btn_about_whatsapp")
                ) {
                    Icon(imageVector = Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Contacter sur WhatsApp", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { shareApp() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("btn_about_share")
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Partager CV Pro", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { openSmartSolutionSite() },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("btn_about_website")
                ) {
                    Icon(imageVector = Icons.Default.Public, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ouvrir le site SmartSolution", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        if (!isCheckingUpdates) {
                            viewModel.checkUpdatesManually { result ->
                                when (result) {
                                    is UpdateCheckResult.UpdateAvailable -> {
                                        availableUpdateDialog = result.info
                                    }
                                    UpdateCheckResult.UpToDate -> {
                                        Toast.makeText(
                                            context,
                                            "Vous utilisez déjà la dernière version (v${BuildConfig.VERSION_NAME}).",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                    UpdateCheckResult.NoRepoConfigured -> {
                                        Toast.makeText(
                                            context,
                                            "Les mises à jour automatiques s'activent automatiquement dès la publication.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                    UpdateCheckResult.OfflineOrError -> {
                                        Toast.makeText(
                                            context,
                                            "Hors-ligne ou aucune mise à jour disponible pour le moment.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        }
                    },
                    enabled = !isCheckingUpdates,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("btn_about_check_update")
                ) {
                    if (isCheckingUpdates) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = PrimaryBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Vérification en cours...", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(imageVector = Icons.Default.SystemUpdate, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Vérifier les mises à jour", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Sauvegarde & Restauration (CV + Lettre + Abonnement)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Sauvegarde & Restauration",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                    Text(
                        text = "Sauvegardez vos CV, lettres et votre abonnement actif dans un fichier avant de réinstaller l'APK ou de changer de téléphone.",
                        fontSize = 12.sp,
                        color = Color(0xFF475569),
                        lineHeight = 17.sp
                    )
                    OutlinedButton(
                        onClick = { exportBackupLauncher.launch("CVPro_Sauvegarde.json") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("btn_backup_export")
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sauvegarder mes données", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { importBackupLauncher.launch(arrayOf("*/*")) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("btn_backup_import")
                    ) {
                        Icon(imageVector = Icons.Default.Restore, contentDescription = null, tint = SecondaryBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Restaurer une sauvegarde", color = SecondaryBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Footer
            Text(
                text = "CV Pro v${BuildConfig.VERSION_NAME} - 2026 - 100% Offline - Conçu à Kolwezi pour le monde entier",
                fontSize = 11.sp,
                color = Color(0xFF475569),
                textAlign = TextAlign.Center,
                lineHeight = 15.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    availableUpdateDialog?.let { info ->
        AlertDialog(
            onDismissRequest = { availableUpdateDialog = null },
            title = {
                Text(
                    text = "Mise à jour v${info.latestVersion} disponible",
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Une nouvelle version de CV Pro est disponible. Touchez « Mettre à jour » pour la télécharger automatiquement tout en conservant vos CV et votre abonnement.",
                        fontSize = 13.sp,
                        color = Color(0xFF334155)
                    )
                    if (info.releaseNotes.isNotBlank()) {
                        Text(
                            text = info.releaseNotes.take(280),
                            fontSize = 12.sp,
                            color = Color(0xFF475569)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        availableUpdateDialog = null
                        try {
                            val targetUrl = info.apkDownloadUrl.ifBlank { info.releaseUrl }
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            Toast.makeText(context, "Impossible d'ouvrir le navigateur.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White
                    )
                ) {
                    Text("Mettre à jour", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { availableUpdateDialog = null }) {
                    Text("Plus tard", color = Color(0xFF475569))
                }
            }
        )
    }
}

@Composable
private fun AboutContactRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFFEFF6FF),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SecondaryBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color(0xFF334155),
            lineHeight = 16.sp
        )
    }
}
