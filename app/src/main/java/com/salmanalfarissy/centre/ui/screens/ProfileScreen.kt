package com.salmanalfarissy.centre.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanalfarissy.centre.data.Repository
import com.salmanalfarissy.centre.data.entity.TypeCompte
import com.salmanalfarissy.centre.data.entity.Utilisateur
import com.salmanalfarissy.centre.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(repository: Repository, utilisateurId: Long, onRetour: () -> Unit, onDeconnexion: () -> Unit) {
    var utilisateur by remember { mutableStateOf<Utilisateur?>(null) }
    LaunchedEffect(utilisateurId) { utilisateur = repository.trouverUtilisateur(utilisateurId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mon profil") },
                navigationIcon = { IconButton(onClick = onRetour) { Icon(Icons.Default.ArrowBack, contentDescription = "Retour") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.size(84.dp).background(DeepGreen, CircleShape), contentAlignment = Alignment.Center) {
                Text(
                    utilisateur?.nomComplet?.take(1)?.uppercase() ?: "?",
                    fontSize = 32.sp,
                    color = Cream,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(utilisateur?.nomComplet ?: "", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(
                if (utilisateur?.typeCompte == TypeCompte.PARENT) "Compte Parent / Tuteur" else "Compte Étudiant Université",
                fontSize = 12.5.sp,
                color = Gold
            )

            Spacer(modifier = Modifier.height(28.dp))

            LigneInfo(Icons.Default.Email, "Email", utilisateur?.email ?: "")
            Spacer(modifier = Modifier.height(10.dp))
            LigneInfo(Icons.Default.Phone, "Téléphone", utilisateur?.telephone ?: "")
            Spacer(modifier = Modifier.height(10.dp))
            LigneInfo(Icons.Default.Badge, "Code de compte", utilisateur?.codeCompte ?: "")

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = onDeconnexion,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
            ) {
                Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Se déconnecter")
            }
        }
    }
}

@Composable
private fun LigneInfo(icone: androidx.compose.ui.graphics.vector.ImageVector, label: String, valeur: String) {
    Surface(shape = RoundedCornerShape(12.dp), color = CreamDark, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icone, contentDescription = null, tint = DeepGreen, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(label, fontSize = 11.sp, color = MutedText)
                Text(valeur, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}
