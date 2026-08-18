package com.salmanalfarissy.centre.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanalfarissy.centre.data.Repository
import com.salmanalfarissy.centre.data.entity.Apprenant
import com.salmanalfarissy.centre.data.entity.Niveaux
import com.salmanalfarissy.centre.data.entity.TypeCompte
import com.salmanalfarissy.centre.data.entity.Utilisateur
import com.salmanalfarissy.centre.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    repository: Repository,
    utilisateurId: Long,
    onOuvrirApprenant: (Long) -> Unit,
    onAjouterEnfant: () -> Unit,
    onProfil: () -> Unit,
    onDeconnexion: () -> Unit
) {
    var utilisateur by remember { mutableStateOf<Utilisateur?>(null) }
    val apprenants by remember(utilisateurId) { repository.observerApprenants(utilisateurId) }
        .collectAsState(initial = emptyList())

    LaunchedEffect(utilisateurId) {
        utilisateur = repository.trouverUtilisateur(utilisateurId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Bienvenue,", fontSize = 12.sp, color = MutedText)
                        Text(utilisateur?.nomComplet ?: "…", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(onClick = onProfil) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profil", tint = DeepGreen)
                    }
                    IconButton(onClick = onDeconnexion) {
                        Icon(Icons.Default.Logout, contentDescription = "Déconnexion", tint = MutedText)
                    }
                }
            )
        },
        floatingActionButton = {
            if (utilisateur?.typeCompte == TypeCompte.PARENT) {
                ExtendedFloatingActionButton(
                    onClick = onAjouterEnfant,
                    containerColor = Gold,
                    contentColor = InkText,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Ajouter un enfant") }
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {

            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DeepGreen,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Badge, contentDescription = null, tint = Gold)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Code de compte", fontSize = 11.sp, color = Cream.copy(alpha = 0.8f))
                        Text(utilisateur?.codeCompte ?: "…", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Cream)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                if (utilisateur?.typeCompte == TypeCompte.PARENT) "Mes enfants" else "Mon espace",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = InkText
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (apprenants.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.School, contentDescription = null, tint = MutedText, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Aucun apprenant inscrit pour le moment.", color = MutedText, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(apprenants) { apprenant ->
                        CarteApprenant(apprenant = apprenant, onClick = { onOuvrirApprenant(apprenant.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun CarteApprenant(apprenant: Apprenant, onClick: () -> Unit) {
    val niveauLibelle = Niveaux.liste.find { it.code == apprenant.niveauCode }?.libelle ?: apprenant.niveauCode
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CreamDark),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).background(NavyBlue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(apprenant.nomComplet.take(1).uppercase(), color = Cream, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(apprenant.nomComplet, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(niveauLibelle, fontSize = 12.5.sp, color = MutedText)
                if (apprenant.filiere != null) {
                    Text(apprenant.filiere, fontSize = 11.sp, color = Gold)
                }
            }
            Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = MutedText, modifier = Modifier.size(14.dp))
        }
    }
}
