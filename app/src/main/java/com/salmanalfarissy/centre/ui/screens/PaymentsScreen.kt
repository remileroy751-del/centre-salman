package com.salmanalfarissy.centre.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.salmanalfarissy.centre.data.Repository
import com.salmanalfarissy.centre.data.entity.Paiement
import com.salmanalfarissy.centre.data.entity.StatutPaiement
import com.salmanalfarissy.centre.data.entity.TypeFrais
import com.salmanalfarissy.centre.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen(repository: Repository, apprenantId: Long, onRetour: () -> Unit) {
    val paiements by remember(apprenantId) { repository.observerPaiements(apprenantId) }.collectAsState(initial = emptyList())
    var afficherDialogue by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paiements") },
                navigationIcon = { IconButton(onClick = onRetour) { Icon(Icons.Default.ArrowBack, contentDescription = "Retour") } }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { afficherDialogue = true },
                containerColor = GoldDark,
                contentColor = Cream,
                icon = { Icon(Icons.Default.Payments, contentDescription = null) },
                text = { Text("Nouveau paiement") }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp, vertical = 12.dp)) {
            Text(
                "Frais d'inscription et de scolarité. Choisissez la devise et le moyen de paiement adaptés à votre pays.",
                fontSize = 12.5.sp,
                color = MutedText
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (paiements.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Aucun paiement enregistré.", color = MutedText, fontSize = 13.sp)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
                    items(paiements) { paiement: Paiement ->
                        CartePaiement(paiement) {
                            scope.launch { repository.marquerPaye(paiement, "Mobile Money") }
                        }
                    }
                }
            }
        }

        if (afficherDialogue) {
            DialogueNouveauPaiement(
                onFermer = { afficherDialogue = false },
                onValider = { type, montant, devise ->
                    scope.launch { repository.creerPaiement(apprenantId, type, montant, devise) }
                    afficherDialogue = false
                }
            )
        }
    }
}

@Composable
private fun CartePaiement(paiement: Paiement, onPayer: () -> Unit) {
    val estPaye = paiement.statut == StatutPaiement.PAYE
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CreamDark),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (estPaye) Icons.Default.CheckCircle else Icons.Default.HourglassEmpty,
                contentDescription = null,
                tint = if (estPaye) SuccessGreen else Gold
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (paiement.type == TypeFrais.INSCRIPTION) "Frais d'inscription" else "Frais de scolarité",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "%.0f %s".format(paiement.montant, paiement.devise),
                    fontSize = 12.sp,
                    color = MutedText
                )
            }
            if (!estPaye) {
                Button(
                    onClick = onPayer,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Payer", fontSize = 12.sp)
                }
            } else {
                Text("Payé", color = SuccessGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DialogueNouveauPaiement(
    onFermer: () -> Unit,
    onValider: (TypeFrais, Double, String) -> Unit
) {
    var type by remember { mutableStateOf(TypeFrais.INSCRIPTION) }
    var montant by remember { mutableStateOf("") }
    var devise by remember { mutableStateOf("XOF") }

    Dialog(onDismissRequest = onFermer) {
        Surface(shape = RoundedCornerShape(18.dp), color = Cream) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Nouveau paiement", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = DeepGreen)
                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == TypeFrais.INSCRIPTION,
                        onClick = { type = TypeFrais.INSCRIPTION },
                        label = { Text("Inscription", fontSize = 12.sp) }
                    )
                    FilterChip(
                        selected = type == TypeFrais.SCOLARITE,
                        onClick = { type = TypeFrais.SCOLARITE },
                        label = { Text("Scolarité", fontSize = 12.sp) }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = montant,
                    onValueChange = { montant = it.filter { c -> c.isDigit() } },
                    label = { Text("Montant") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("XOF", "EUR", "USD").forEach { code ->
                        FilterChip(
                            selected = devise == code,
                            onClick = { devise = code },
                            label = { Text(code, fontSize = 12.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onFermer) { Text("Annuler") }
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = {
                            val valeur = montant.toDoubleOrNull() ?: return@Button
                            onValider(type, valeur, devise)
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("Enregistrer") }
                }
            }
        }
    }
}
