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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanalfarissy.centre.data.Repository
import com.salmanalfarissy.centre.data.entity.CycleScolaire
import com.salmanalfarissy.centre.data.entity.Filieres
import com.salmanalfarissy.centre.data.entity.Niveaux
import com.salmanalfarissy.centre.ui.theme.DeepGreen
import com.salmanalfarissy.centre.ui.theme.ErrorRed
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddChildScreen(
    repository: Repository,
    tuteurId: Long,
    onRetour: () -> Unit,
    onEnfantAjoute: () -> Unit,
    onTerminerEtAllerTableauDeBord: () -> Unit
) {
    var nom by remember { mutableStateOf("") }
    var dateNaissance by remember { mutableStateOf("") }
    var cycleSelectionne by remember { mutableStateOf<CycleScolaire?>(null) }
    var niveauCode by remember { mutableStateOf<String?>(null) }
    var filiere by remember { mutableStateOf<String?>(null) }
    var universite by remember { mutableStateOf("") }
    var erreur by remember { mutableStateOf<String?>(null) }
    var chargement by remember { mutableStateOf(false) }
    var codeGenere by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inscrire un enfant") },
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
                .padding(horizontal = 22.dp, vertical = 18.dp)
        ) {
            if (codeGenere != null) {
                CarteCodeGenere(
                    code = codeGenere!!,
                    onAjouterAutre = {
                        codeGenere = null
                        nom = ""; dateNaissance = ""; cycleSelectionne = null; niveauCode = null; filiere = null; universite = ""
                        onEnfantAjoute()
                    },
                    onTerminer = onTerminerEtAllerTableauDeBord
                )
                return@Column
            }

            Text("Informations de l'enfant", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DeepGreen)
            Spacer(modifier = Modifier.height(16.dp))

            ChampTexte(nom, { nom = it }, "Nom complet de l'enfant")
            Spacer(modifier = Modifier.height(14.dp))
            ChampTexte(dateNaissance, { dateNaissance = it }, "Date de naissance (JJ/MM/AAAA)")

            Spacer(modifier = Modifier.height(20.dp))
            Text("Cycle scolaire", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))

            FlowDeCycles(
                selectionne = cycleSelectionne,
                onSelection = { cycleSelectionne = it; niveauCode = null }
            )

            if (cycleSelectionne != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Niveau", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                SelecteurNiveau(
                    niveaux = Niveaux.parCycle(cycleSelectionne!!),
                    selectionne = niveauCode,
                    onSelection = { niveauCode = it }
                )
            }

            if (cycleSelectionne == CycleScolaire.UNIVERSITE) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Filière", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                SelecteurFiliere(selectionnee = filiere, onSelection = { filiere = it })
                Spacer(modifier = Modifier.height(14.dp))
                ChampTexte(universite, { universite = it }, "Université")
            }

            if (erreur != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(erreur ?: "", color = ErrorRed, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(26.dp))

            Button(
                onClick = {
                    when {
                        nom.isBlank() || dateNaissance.isBlank() -> erreur = "Veuillez remplir le nom et la date de naissance."
                        cycleSelectionne == null || niveauCode == null -> erreur = "Veuillez choisir le cycle et le niveau."
                        cycleSelectionne == CycleScolaire.UNIVERSITE && (filiere == null || universite.isBlank()) ->
                            erreur = "Veuillez choisir une filière et indiquer l'université."
                        else -> {
                            chargement = true
                            scope.launch {
                                val id = repository.ajouterApprenant(
                                    tuteurId = tuteurId,
                                    nomComplet = nom,
                                    dateNaissance = dateNaissance,
                                    niveauCode = niveauCode!!,
                                    filiere = filiere,
                                    universite = universite.ifBlank { null }
                                )
                                val apprenant = repository.trouverApprenant(id)
                                chargement = false
                                codeGenere = apprenant?.codeAcces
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
                    Text("Enregistrer l'enfant", fontSize = 15.sp)
                }
            }
        }
    }
}
