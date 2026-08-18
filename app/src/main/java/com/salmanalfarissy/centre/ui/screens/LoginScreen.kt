package com.salmanalfarissy.centre.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanalfarissy.centre.data.Repository
import com.salmanalfarissy.centre.ui.theme.DeepGreen
import com.salmanalfarissy.centre.ui.theme.ErrorRed
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    repository: Repository,
    onRetour: () -> Unit,
    onConnexionReussie: (Long) -> Unit,
    onAllerInscription: () -> Unit
) {
    var identifiant by remember { mutableStateOf("") }
    var motDePasse by remember { mutableStateOf("") }
    var motDePasseVisible by remember { mutableStateOf(false) }
    var erreur by remember { mutableStateOf<String?>(null) }
    var chargement by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Connexion") },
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
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Text(
                "Connectez-vous à votre espace",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DeepGreen
            )
            Text(
                "Utilisez votre email/téléphone ou votre code d'accès personnel.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(28.dp))

            OutlinedTextField(
                value = identifiant,
                onValueChange = { identifiant = it; erreur = null },
                label = { Text("Email, téléphone ou code d'accès") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = motDePasse,
                onValueChange = { motDePasse = it; erreur = null },
                label = { Text("Mot de passe") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { motDePasseVisible = !motDePasseVisible }) {
                        Icon(
                            if (motDePasseVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null
                        )
                    }
                },
                visualTransformation = if (motDePasseVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            if (erreur != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(erreur ?: "", color = ErrorRed, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(26.dp))

            Button(
                onClick = {
                    if (identifiant.isBlank() || motDePasse.isBlank()) {
                        erreur = "Veuillez remplir tous les champs."
                        return@Button
                    }
                    chargement = true
                    scope.launch {
                        val resultat = repository.connecter(identifiant, motDePasse)
                        chargement = false
                        resultat.onSuccess { utilisateur ->
                            onConnexionReussie(utilisateur.id)
                        }.onFailure {
                            erreur = it.message ?: "Erreur de connexion."
                        }
                    }
                },
                enabled = !chargement,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (chargement) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                } else {
                    Text("Se connecter", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Pas encore de compte ? ", fontSize = 13.sp)
                Text(
                    "S'inscrire",
                    fontSize = 13.sp,
                    color = DeepGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onAllerInscription)
                )
            }
        }
    }
}
