package com.salmanalfarissy.centre.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanalfarissy.centre.data.Repository
import com.salmanalfarissy.centre.data.entity.Note
import com.salmanalfarissy.centre.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(repository: Repository, apprenantId: Long, onRetour: () -> Unit) {
    val notes by remember(apprenantId) { repository.observerNotes(apprenantId) }.collectAsState(initial = emptyList())
    val moyenne = if (notes.isNotEmpty()) notes.map { it.score }.average().toFloat() else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notes & Bulletin") },
                navigationIcon = { IconButton(onClick = onRetour) { Icon(Icons.Default.ArrowBack, contentDescription = "Retour") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp, vertical = 12.dp)) {

            Surface(shape = RoundedCornerShape(16.dp), color = NavyBlue, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(56.dp).background(Gold, CircleShape), contentAlignment = Alignment.Center) {
                        Text("%.1f".format(moyenne), fontWeight = FontWeight.Bold, color = InkText)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text("Moyenne générale", fontSize = 12.sp, color = Cream.copy(alpha = 0.85f))
                        Text("${notes.size} évaluation(s) passée(s)", fontSize = 13.sp, color = Cream, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (notes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Aucune évaluation passée pour le moment.", color = MutedText, fontSize = 13.sp)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(notes) { note: Note ->
                        CarteNote(note)
                    }
                }
            }
        }
    }
}

@Composable
private fun CarteNote(note: Note) {
    val format = remember { SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE) }
    val couleur = when {
        note.score >= 14 -> SuccessGreen
        note.score >= 10 -> Gold
        else -> ErrorRed
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CreamDark),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Grade, contentDescription = null, tint = couleur)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(note.coursTitre, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                Text(format.format(Date(note.date)), fontSize = 11.sp, color = MutedText)
            }
            Text("%.1f/20".format(note.score), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = couleur)
        }
    }
}
