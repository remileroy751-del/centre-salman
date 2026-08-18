package com.salmanalfarissy.centre.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanalfarissy.centre.data.Repository
import com.salmanalfarissy.centre.data.entity.QuestionQCM
import com.salmanalfarissy.centre.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvaluationScreen(
    repository: Repository,
    apprenantId: Long,
    evaluationId: Long,
    coursTitre: String,
    onTerminer: () -> Unit
) {
    var questions by remember { mutableStateOf<List<QuestionQCM>>(emptyList()) }
    var reponses by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var scoreObtenu by remember { mutableStateOf<Float?>(null) }
    var chargement by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(evaluationId) {
        questions = repository.questionsPour(evaluationId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(coursTitre, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onTerminer) { Icon(Icons.Default.Close, contentDescription = "Fermer") }
                }
            )
        }
    ) { padding ->
        if (scoreObtenu != null) {
            ResultatEvaluation(score = scoreObtenu!!, totalQuestions = questions.size, onTerminer = onTerminer, modifier = Modifier.padding(padding))
            return@Scaffold
        }

        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(18.dp)) {
            Text(
                "Évaluation hebdomadaire — Répondez à toutes les questions.",
                fontSize = 13.sp,
                color = MutedText
            )
            Spacer(modifier = Modifier.height(14.dp))

            LazyColumnQuestions(questions = questions, reponses = reponses, onReponse = { qId, choix ->
                reponses = reponses.toMutableMap().apply { put(qId, choix) }
            })

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = {
                    chargement = true
                    scope.launch {
                        val score = repository.soumettreEvaluation(apprenantId, evaluationId, coursTitre, reponses)
                        scoreObtenu = score
                        chargement = false
                    }
                },
                enabled = !chargement && reponses.size == questions.size && questions.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (chargement) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                } else {
                    Text("Soumettre mes réponses (${reponses.size}/${questions.size})")
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.LazyColumnQuestions(
    questions: List<QuestionQCM>,
    reponses: Map<Long, String>,
    onReponse: (Long, String) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.weight(1f, fill = true)
    ) {
        itemsIndexed(questions) { index, question ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CreamDark),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Question ${index + 1}", fontSize = 11.sp, color = Gold, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(question.enonce, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(10.dp))
                    listOf("A" to question.optionA, "B" to question.optionB, "C" to question.optionC, "D" to question.optionD)
                        .forEach { (lettre, texte) ->
                            val selectionne = reponses[question.id] == lettre
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onReponse(question.id, lettre) }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (selectionne) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (selectionne) DeepGreen else MutedText,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("$lettre. $texte", fontSize = 13.sp)
                            }
                        }
                }
            }
        }
    }
}

@Composable
private fun ResultatEvaluation(score: Float, totalQuestions: Int, onTerminer: () -> Unit, modifier: Modifier = Modifier) {
    val reussi = score >= 10f
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(110.dp).background(if (reussi) SuccessGreen else ErrorRed, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("%.1f/20".format(score), color = Cream, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            if (reussi) "Bravo, évaluation réussie !" else "Continuez vos efforts !",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DeepGreen
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text("Votre note a été enregistrée dans votre bulletin.", fontSize = 13.sp, color = MutedText)
        Spacer(modifier = Modifier.height(30.dp))
        Button(onClick = onTerminer, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
            Text("Retour aux cours")
        }
    }
}
