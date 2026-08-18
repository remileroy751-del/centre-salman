package com.salmanalfarissy.centre.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanalfarissy.centre.data.Repository
import com.salmanalfarissy.centre.data.entity.TypeCompte
import com.salmanalfarissy.centre.ui.theme.DeepGreen
import com.salmanalfarissy.centre.ui.theme.ErrorRed
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentRegisterScreen(
    repository: Repository,
    onRetour: () -> Unit,
    onInscriptionReussie: (tuteurId: Long) -> Unit
) {
    var nom by remember { mutableStateOf("") }
    var telephone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var motDePasse by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var erreur by remember { mutableStateOf<String?>(null) }
    var chargement by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inscription Parent / Tuteur") },
                navigationIcon = {
                    IconButton(onClick = onRetour) { Icon(Icons.Default.ArrowBack, contentDescription = "Retour") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Text(
                "Vos informations",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DeepGreen
            )
            Text(
                "Ce compte vous permettra d'inscrire et de suivre vos enfants.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            ChampTexte(nom, { nom = it }, "Nom complet")
            Spacer(modifier = Modifier.height(14.dp))
            ChampTexte(telephone, { telephone = it }, "Téléphone", clavier = KeyboardType.Phone)
            Spacer(modifier = Modifier.height(14.dp))
            ChampTexte(email, { email = it }, "Email", clavier = KeyboardType.Email)
            Spacer(modifier = Modifier.height(14.dp))
            ChampTexte(motDePasse, { motDePasse = it }, "Mot de passe", motDePasseChamp = true)
            Spacer(modifier = Modifier.height(14.dp))
            ChampTexte(confirmation, { confirmation = it }, "Confirmer le mot de passe", motDePasseChamp = true)

            if (erreur != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(erreur ?: "", color = ErrorRed, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(26.dp))

            Button(
                onClick = {
                    when {
                        nom.isBlank() || telephone.isBlank() || email.isBlank() || motDePasse.isBlank() ->
                            erreur = "Veuillez remplir tous les champs."
                        motDePasse.length < 6 -> erreur = "Le mot de passe doit contenir au moins 6 caractères."
                        motDePasse != confirmation -> erreur = "Les mots de passe ne correspondent pas."
                        else -> {
                            chargement = true
                            scope.launch {
                                val resultat = repository.creerCompte(
                                    nomComplet = nom,
                                    telephone = telephone,
                                    email = email,
                                    motDePasse = motDePasse,
                                    typeCompte = TypeCompte.PARENT
                                )
                                chargement = false
                                resultat.onSuccess { id -> onInscriptionReussie(id) }
                                    .onFailure { erreur = it.message }
                            }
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
                    Text("Continuer — Ajouter mes enfants", fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
fun ChampTexte(
    valeur: String,
    onChange: (String) -> Unit,
    label: String,
    clavier: KeyboardType = KeyboardType.Text,
    motDePasseChamp: Boolean = false
) {
    OutlinedTextField(
        value = valeur,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = clavier),
        visualTransformation = if (motDePasseChamp) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )
}
