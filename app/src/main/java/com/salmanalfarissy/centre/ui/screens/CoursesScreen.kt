package com.salmanalfarissy.centre.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanalfarissy.centre.data.Repository
import com.salmanalfarissy.centre.data.entity.Apprenant
import com.salmanalfarissy.centre.data.entity.Cours
import com.salmanalfarissy.centre.data.entity.Evaluation
import com.salmanalfarissy.centre.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoursesScreen(
    repository: Repository,
    apprenantId: Long,
    onRetour: () -> Unit,
    onOuvrirEvaluation: (evaluationId: Long, coursTitre: String) -> Unit
) {
    var apprenant by remember { mutableStateOf<Apprenant?>(null) }
    LaunchedEffect(apprenantId) { apprenant = repository.trouverApprenant(apprenantId) }

    val coursFlow = remember(apprenant?.niveauCode) {
        val niveau = apprenant?.niveauCode
        if (niveau != null) repository.observerCoursParNiveau(niveau) else kotlinx.coroutines.flow.flowOf(emptyList())
    }
    val cours by coursFlow.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mes cours") },
                navigationIcon = { IconButton(onClick = onRetour) { Icon(Icons.Default.ArrowBack, contentDescription = "Retour") } }
            )
        }
    ) { padding ->
        if (apprenant == null) return@Scaffold
        if (cours.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.School, contentDescription = null, tint = MutedText, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Aucun cours disponible pour ce niveau pour le moment.", color = MutedText, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cours) { c ->
                    CarteCours(cours = c, repository = repository, onOuvrirEvaluation = onOuvrirEvaluation)
                }
            }
        }
    }
}

@Composable
private fun CarteCours(cours: Cours, repository: Repository, onOuvrirEvaluation: (Long, String) -> Unit) {
    var deplie by remember { mutableStateOf(false) }
    val evaluations by remember(cours.id) { repository.observerEvaluations(cours.id) }.collectAsState(initial = emptyList())

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CreamDark),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { deplie = !deplie },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(42.dp).background(DeepGreen, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = Cream, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(cours.titre, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("${cours.matiere} • ${cours.dureeMinutes} min", fontSize = 11.5.sp, color = MutedText)
                }
            }

            if (deplie) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(cours.description, fontSize = 12.5.sp, color = MutedText, lineHeight = 17.sp)
                if (evaluations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Évaluations disponibles :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = NavyBlue)
                    evaluations.forEach { evalItem: Evaluation ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            onClick = { onOuvrirEvaluation(evalItem.id, cours.titre) },
                            shape = RoundedCornerShape(10.dp),
                            color = Cream,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Assignment, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(evalItem.titre, fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                                Text("${evalItem.dureeMinutes} min", fontSize = 11.sp, color = MutedText)
                            }
                        }
                    }
                }
            }
        }
    }
}
