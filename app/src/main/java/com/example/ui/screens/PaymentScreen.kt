package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.CVViewModel
import com.example.viewmodel.CodeValidationResult
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    navController: NavController,
    viewModel: CVViewModel
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val isPremium by viewModel.isPremium.collectAsState()
    val isPro by viewModel.isPro.collectAsState()
    val remainingDays by viewModel.remainingDays.collectAsState()
    val expirationDate by viewModel.expirationDate.collectAsState()

    var inputCode by remember { mutableStateOf("") }

    fun openWhatsApp() {
        try {
            val url = "https://wa.me/243977811446?text=Bonjour%20Ars%C3%A8ne,%20je%20souhaite%20activer%20mon%20pack%20CV%20Pro"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Contact Airtel / WhatsApp : +243 977 811 446", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Premium - Débloquer",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.testTag("payment_back_button")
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Statut Actuel Card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        isPro -> Color(0xFFDCFCE7)
                        isPremium -> Color(0xFFDBEAFE)
                        else -> Color(0xFFF1F5F9)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isPro || isPremium) Icons.Default.Verified else Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = if (isPro) SuccessGreen else if (isPremium) SecondaryBlue else Color(0xFF64748B),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        val statusTitle = when {
                            isPro -> "Pack Pro Actif (1 Mois)"
                            isPremium -> "Offre CV Active (1 Mois)"
                            else -> "Statut : Version Gratuite"
                        }
                        Text(
                            text = statusTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = PrimaryBlue
                        )
                        val statusDesc = when {
                            isPro -> "14 Modèles • CV & Lettre Word/PDF sans filigrane • Encore $remainingDays jours (expire le $expirationDate)"
                            isPremium -> "14 Modèles • CV Word/PDF sans filigrane • Encore $remainingDays jours (expire le $expirationDate)"
                            else -> "Export PDF avec filigrane discret • Déblocable pour 1 mois (30 jours)"
                        }
                        Text(
                            text = statusDesc,
                            fontSize = 11.5.sp,
                            color = Color(0xFF334155)
                        )
                    }
                }
            }

            // Offres
            Text(
                text = "Formules d'abonnement (1 Mois / 30 Jours) :",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = PrimaryBlue
            )

            // Card 1 : OFFRE CV (1 MOIS)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isPremium && !isPro) 2.dp else 1.dp,
                        color = if (isPremium && !isPro) SecondaryBlue else Color(0xFFE2E8F0),
                        shape = RoundedCornerShape(14.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PASS CV (1 MOIS)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = PrimaryBlue
                            )
                            Text(
                                text = "Abonnement 30 jours",
                                fontSize = 11.sp,
                                color = Color(0xFF475569)
                            )
                        }
                        Surface(
                            color = Color(0xFFEFF6FF),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "2000 FC / 1 $ USD",
                                color = SecondaryBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val featuresCv = listOf(
                        "Accès complet aux 14 modèles internationaux",
                        "Téléchargement PDF sans filigrane pendant 30 jours",
                        "Téléchargement Word (.docx) CV modifiable",
                        "100% Hors-Ligne (en mode avion sans internet)"
                    )
                    featuresCv.forEach { feat ->
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = SecondaryBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = feat, fontSize = 12.sp, color = Color(0xFF334155))
                        }
                    }
                }
            }

            // Card 2 : PACK COMPLET - 5000 FC (RECOMMANDÉ)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 2.dp,
                        color = if (isPro) SuccessGreen else AccentOrange,
                        shape = RoundedCornerShape(14.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(
                                    text = "PACK PRO (1 MOIS)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = PrimaryBlue
                                )
                                Text(
                                    text = "Abonnement 30 jours",
                                    fontSize = 11.sp,
                                    color = Color(0xFF475569)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = AccentOrange,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "RECOMMANDÉ",
                                    color = Color.White,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Surface(
                            color = Color(0xFFFFF7ED),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "5000 FC / 2.5 $ USD",
                                color = Color(0xFF9A3412),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val featuresPro = listOf(
                        "Tout le contenu du Pass CV",
                        "Accès aux 14 modèles professionnels du monde entier",
                        "Générateur automatique de Lettres de motivation",
                        "Lettres et CV illimités en PDF & Word (.docx)",
                        "Support direct WhatsApp par Arsène Kapend",
                        "100% Hors-Ligne dans le monde entier"
                    )
                    featuresPro.forEach { feat ->
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = AccentOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = feat, fontSize = 12.sp, color = Color(0xFF334155), fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // Instructions de Paiement Airtel Money & International
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Comment payer (RDC & International)?",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryBlue
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val steps = listOf(
                        "1. RDC (Airtel Money) : Envoyez 2000 FC ou 5000 FC au 0977811446 (Arsène KAPEND).",
                        "2. International (Monde) : Contactez sur WhatsApp au +243 977 811 446 pour payer par Mobile Money, Carte, PayPal ou Western Union (1 $ ou 2.5 $ USD).",
                        "3. Envoyez la preuve ou capture de paiement par WhatsApp.",
                        "4. Recevez votre code d'activation 1 mois instantanément.",
                        "5. Entrez le code ci-dessous : votre abonnement démarre immédiatement sans internet !"
                    )
                    steps.forEach { step ->
                        Text(
                            text = step,
                            fontSize = 11.5.sp,
                            color = Color(0xFF334155),
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { openWhatsApp() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SuccessGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("btn_contact_whatsapp")
                    ) {
                        Text("Contacter sur WhatsApp pour obtenir le code", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // Entrée du code d'activation
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Key, contentDescription = null, tint = AccentOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Validation du Code d'activation",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryBlue
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = inputCode,
                        onValueChange = { inputCode = it },
                        label = { Text("Entrez votre code d'activation") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_code_activation")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            viewModel.validateCode(inputCode) { result ->
                                coroutineScope.launch {
                                    when (result) {
                                        is CodeValidationResult.SuccessCV -> {
                                            snackbarHostState.showSnackbar(result.message)
                                            inputCode = ""
                                        }
                                        is CodeValidationResult.SuccessPro -> {
                                            snackbarHostState.showSnackbar(result.message)
                                            inputCode = ""
                                        }
                                        is CodeValidationResult.Error -> {
                                            snackbarHostState.showSnackbar(result.message)
                                        }
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("btn_valider_code")
                    ) {
                        Text("Valider le code", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
