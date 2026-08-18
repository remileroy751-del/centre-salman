package com.salmanalfarissy.centre.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanalfarissy.centre.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterChoiceScreen(
    onRetour: () -> Unit,
    onChoisirParent: () -> Unit,
    onChoisirEtudiant: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Créer un compte") },
                navigationIcon = {
                    IconButton(onClick = onRetour) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                "Qui s'inscrit ?",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DeepGreen
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Choisissez le type de compte adapté à votre situation.",
                fontSize = 13.sp,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(24.dp))

            OptionInscriptionCard(
                icone = Icons.Default.Face,
                titre = "Je suis un parent / tuteur",
                description = "Inscrivez un ou plusieurs enfants (de la crèche au lycée, ou même à l'université) et suivez leur évolution : cours, évaluations, notes et bulletins.",
                couleur = DeepGreen,
                onClick = onChoisirParent
            )

            Spacer(modifier = Modifier.height(16.dp))

            OptionInscriptionCard(
                icone = Icons.Default.School,
                titre = "Je suis étudiant à l'université",
                description = "Inscrivez-vous vous-même, choisissez votre filière et votre université. Vous êtes votre propre tuteur.",
                couleur = NavyBlue,
                onClick = onChoisirEtudiant
            )
        }
    }
}

@Composable
private fun OptionInscriptionCard(
    icone: androidx.compose.ui.graphics.vector.ImageVector,
    titre: String,
    description: String,
    couleur: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CreamDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(couleur, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icone, contentDescription = null, tint = Cream)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(titre, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                Spacer(modifier = Modifier.height(4.dp))
                Text(description, fontSize = 12.5.sp, color = MutedText, lineHeight = 17.sp)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = couleur, modifier = Modifier.size(16.dp))
        }
    }
}
