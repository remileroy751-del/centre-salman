package com.salmanalfarissy.centre.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanalfarissy.centre.data.entity.CycleScolaire
import com.salmanalfarissy.centre.data.entity.Filieres
import com.salmanalfarissy.centre.data.entity.Niveau
import com.salmanalfarissy.centre.ui.theme.*

@Composable
fun FlowDeCycles(selectionne: CycleScolaire?, onSelection: (CycleScolaire) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(CycleScolaire.values().toList()) { cycle ->
            val actif = cycle == selectionne
            FilterChip(
                selected = actif,
                onClick = { onSelection(cycle) },
                label = { Text(cycle.libelle, fontSize = 12.5.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = DeepGreen,
                    selectedLabelColor = Cream
                )
            )
        }
    }
}

@Composable
fun SelecteurNiveau(niveaux: List<Niveau>, selectionne: String?, onSelection: (String) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.heightIn(max = 260.dp)
    ) {
        items(niveaux) { niveau ->
            val actif = niveau.code == selectionne
            Surface(
                onClick = { onSelection(niveau.code) },
                shape = RoundedCornerShape(10.dp),
                color = if (actif) Gold else CreamDark,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    niveau.libelle,
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                    fontSize = 12.sp,
                    fontWeight = if (actif) FontWeight.Bold else FontWeight.Normal,
                    color = if (actif) InkText else MutedText
                )
            }
        }
    }
}

@Composable
fun SelecteurFiliere(selectionnee: String?, onSelection: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Filieres.liste.forEach { filiere ->
            val actif = filiere == selectionnee
            Surface(
                onClick = { onSelection(filiere) },
                shape = RoundedCornerShape(10.dp),
                color = if (actif) NavyBlue else CreamDark,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (actif) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Cream, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(filiere, fontSize = 13.sp, color = if (actif) Cream else InkText)
                }
            }
        }
    }
}

@Composable
fun CarteCodeGenere(code: String, onAjouterAutre: () -> Unit, onTerminer: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("Apprenant inscrit avec succès !", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DeepGreen)
        Spacer(modifier = Modifier.height(6.dp))
        Text("Voici le code d'accès personnel. Conservez-le précieusement :", fontSize = 13.sp, color = MutedText)
        Spacer(modifier = Modifier.height(18.dp))
        Surface(shape = RoundedCornerShape(14.dp), color = CreamDark) {
            Row(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(code, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DeepGreen)
                Spacer(modifier = Modifier.width(10.dp))
                Icon(Icons.Default.ContentCopy, contentDescription = "Copier", tint = MutedText, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "Ce code permet à l'enfant (et à vous) de vous connecter pour suivre cours, évaluations et notes.",
            fontSize = 11.5.sp,
            color = MutedText,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(modifier = Modifier.height(28.dp))
        Button(onClick = onAjouterAutre, modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(50.dp), shape = RoundedCornerShape(14.dp)) {
            Text("Ajouter un autre enfant")
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(onClick = onTerminer, modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(50.dp), shape = RoundedCornerShape(14.dp)) {
            Text("Terminer, aller au tableau de bord")
        }
    }
}
