package com.salmanalfarissy.centre.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanalfarissy.centre.data.Repository
import com.salmanalfarissy.centre.data.entity.TypeCompte
import com.salmanalfarissy.centre.ui.theme.DeepGreen
import com.salmanalfarissy.centre.ui.theme.ErrorRed
import com.salmanalfarissy.centre.ui.theme.NavyBlue
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentRegisterScreen(
    repository: Repository,
    onRetour: () -> Unit,
    onInscriptionReussie: (apprenantId: Long) -> Unit
) {
    var nom by remember { mutableStateOf("") }
    var telephone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var motDePasse by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var filiere by remember { mutableStateOf<String?>(null) }
    var universite by remember { mutableStateOf("") }
    var erreur by remember { mutableStateOf<String?>(null) }
    var chargement by remember { mutableStateOf(false) }
    var codeGenere by remember { mutableStateOf<String?>(null) }
    var apprenantIdCree by remember { mutableStateOf<Long?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inscription Étudiant") },
                navigationIcon = { IconButton(onClick = onRetour) { Icon(Icons.Default.ArrowBack, contentDescription = "Retour") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 18.dp)
        ) {
            if (codeGenere != null) {
                CarteCodeGenere(
                    code = codeGenere!!,
                    onAjouterAutre = { apprenantIdCree?.let(onInscriptionReussie) },
                    onTerminer = { apprenantIdCree?.let(onInscriptionReussie) }
                )
                return@Column
            }

            Text("Niveau Université uniquement", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = NavyBlue)
            Text(
                "Seuls les étudiants d'université peuvent s'inscrire eux-mêmes ; ils sont leur propre tuteur.",
                fontSize = 12.5.sp,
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

            Spacer(modifier = Modifier.height(20.dp))
            Text("Filière", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            SelecteurFiliere(selectionnee = filiere, onSelection = { filiere = it })

            Spacer(modifier = Modifier.height(14.dp))
            ChampTexte(universite, { universite = it }, "Université")

            if (erreur != null) {
                Spacer(modifier = Modifier.height(14.dp))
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
                        filiere == null || universite.isBlank() -> erreur = "Veuillez choisir une filière et une université."
                        else -> {
                            chargement = true
                            scope.launch {
                                val resultatCompte = repository.creerCompte(
                                    nomComplet = nom,
                                    telephone = telephone,
                                    email = email,
                                    motDePasse = motDePasse,
                                    typeCompte = TypeCompte.ETUDIANT_UNIVERSITE
                                )
                                resultatCompte.onSuccess { tuteurId ->
                                    val apprenantId = repository.ajouterApprenant(
                                        tuteurId = tuteurId,
                                        nomComplet = nom,
                                        dateNaissance = "-",
                                        niveauCode = "L1",
                                        filiere = filiere,
                                        universite = universite,
                                        estAutonome = true
                                    )
                                    val apprenant = repository.trouverApprenant(apprenantId)
                                    apprenantIdCree = apprenantId
                                    codeGenere = apprenant?.codeAcces
                                }.onFailure { erreur = it.message }
                                chargement = false
                            }
                        }
                    }
                },
                enabled = !chargement,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
            ) {
                if (chargement) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                } else {
                    Text("Créer mon compte", fontSize = 15.sp)
                }
            }
        }
    }
}
