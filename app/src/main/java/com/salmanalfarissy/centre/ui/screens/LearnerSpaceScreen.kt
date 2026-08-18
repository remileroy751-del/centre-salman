package com.salmanalfarissy.centre.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanalfarissy.centre.data.Repository
import com.salmanalfarissy.centre.data.entity.Apprenant
import com.salmanalfarissy.centre.data.entity.Niveaux
import com.salmanalfarissy.centre.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnerSpaceScreen(
    repository: Repository,
    apprenantId: Long,
    onRetour: () -> Unit,
    onCours: () -> Unit,
    onNotes: () -> Unit,
    onPaiements: () -> Unit
) {
    var apprenant by remember { mutableStateOf<Apprenant?>(null) }
    LaunchedEffect(apprenantId) {
        apprenant = repository.trouverApprenant(apprenantId)
    }
    val niveauLibelle = Niveaux.liste.find { it.code == apprenant?.niveauCode }?.libelle ?: ""

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(apprenant?.nomComplet ?: "Espace apprenant") },
                navigationIcon = {
                    IconButton(onClick = onRetour) { Icon(Icons.Default.ArrowBack, contentDescription = "Retour") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)) {

            Surface(shape = RoundedCornerShape(16.dp), color = DeepGreen, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(niveauLibelle, fontSize = 13.sp, color = Cream.copy(alpha = 0.85f))
                    apprenant?.filiere?.let {
                        Text(it, fontSize = 12.sp, color = Gold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Badge, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Code : ${apprenant?.codeAcces ?: ""}", fontSize = 13.sp, color = Cream, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Que souhaitez-vous consulter ?", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkText)
            Spacer(modifier = Modifier.height(14.dp))

            TuileMenu(Icons.Default.MenuBook, "Mes cours", "Consulter les cours du niveau", DeepGreen, onCours)
            Spacer(modifier = Modifier.height(12.dp))
            TuileMenu(Icons.Default.Grade, "Notes & Bulletin", "Résultats des évaluations", NavyBlue, onNotes)
            Spacer(modifier = Modifier.height(12.dp))
            TuileMenu(Icons.Default.Payments, "Paiements", "Frais d'inscription & scolarité", GoldDark, onPaiements)
        }
    }
}

@Composable
private fun TuileMenu(icone: ImageVector, titre: String, sousTitre: String, couleur: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = CreamDark,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(46.dp).background(couleur, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(icone, contentDescription = null, tint = Cream)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(titre, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(sousTitre, fontSize = 12.sp, color = MutedText)
            }
            Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = MutedText, modifier = Modifier.size(14.dp))
        }
    }
}
