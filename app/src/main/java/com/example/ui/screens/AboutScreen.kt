package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.BuildConfig
import com.example.R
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

    fun openSmartStockInfo() {
        Toast.makeText(
            context,
            "SmartStock v1.1 : L'application de gestion de stock et caisse pour commerçants congolais.",
            Toast.LENGTH_LONG
        ).show()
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
            // Photo officielle Arsène KAPEND
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .clip(CircleShape)
                    .border(3.5.dp, AccentOrange, CircleShape)
                    .background(Color(0xFFD6E4F0)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_arsene_kapend),
                    contentDescription = "Photo officielle Arsène KAPEND",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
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
                    text = "Informaticien & Développeur d'Apps • Kolwezi, RDC & International",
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
                        text = "Biographie & Vision",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Je suis Arsène KAPEND, informaticien et développeur d'applications basé à Kolwezi (RDC). Créateur de SmartStock v1.1 (l'application de gestion de caisse et stock qui équipe les commerçants) et de CV Pro.\n\nMa mission est de concevoir des solutions technologiques de pointe, 100% hors-ligne, rapides et accessibles pour les candidats, étudiants et professionnels de RDC, d'Afrique et du monde entier.\n\nCV Pro permet à chacun de créer un CV aux normes internationales et une lettre de motivation percutante directement depuis son smartphone, sans dépendre d'une connexion internet ni d'un cybercafé.",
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
                        text = "Coordonnées directes & Réseaux",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )

                    AboutContactRow(Icons.Default.Phone, "+243 977 811 446 (Airtel Money & WhatsApp International)")
                    AboutContactRow(Icons.Default.LocationOn, "Kolwezi, Lualaba, RDC • Disponible à l'International")
                    AboutContactRow(Icons.Default.Email, "arsene.kapend@email.cd")
                    AboutContactRow(Icons.Default.Inventory, "SmartStock v1.1 — Gérez. Vendez. Grandissez.")
                    AboutContactRow(Icons.Default.Public, "Applications 100% Hors-Ligne pour le Monde")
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
                    onClick = { openSmartStockInfo() },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("btn_about_smartstock")
                ) {
                    Icon(imageVector = Icons.Default.Inventory, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Voir SmartStock", color = PrimaryBlue, fontWeight = FontWeight.Bold)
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
                                            "La vérification GitHub sera active dans l'APK compilé via GitHub Actions.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                    UpdateCheckResult.OfflineOrError -> {
                                        Toast.makeText(
                                            context,
                                            "Hors-ligne ou aucune release GitHub disponible pour le moment.",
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
                        Text("Vérification sur GitHub...", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(imageVector = Icons.Default.SystemUpdate, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Vérifier les mises à jour (GitHub)", color = PrimaryBlue, fontWeight = FontWeight.Bold)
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
                        text = "Une nouvelle version de CV Pro est publiée sur GitHub. Installez-la par-dessus votre version actuelle pour conserver tous vos CV et votre abonnement.",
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
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.releaseUrl))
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
                    Text("Ouvrir GitHub", fontWeight = FontWeight.Bold)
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
