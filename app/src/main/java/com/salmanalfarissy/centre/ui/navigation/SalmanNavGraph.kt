package com.salmanalfarissy.centre.ui.navigation

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.salmanalfarissy.centre.SalmanApp
import com.salmanalfarissy.centre.ui.screens.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun SalmanNavGraph() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val app = context.applicationContext as SalmanApp
    val repository = app.repository
    val preferences = app.preferences
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    // La première étape est toujours le splash (logo affiché 5 secondes)
    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(onTermine = {
                scope.launch {
                    val premiereOuverture = preferences.estPremiereOuverture.first()
                    val connecte = preferences.estConnecte()
                    val prochaine = when {
                        connecte -> {
                            val utilisateurId = preferences.utilisateurIdConnecte.first()
                            if (utilisateurId != null) Routes.DASHBOARD else Routes.ONBOARDING
                        }
                        premiereOuverture -> Routes.ONBOARDING
                        else -> Routes.LOGIN
                    }
                    if (prochaine == Routes.DASHBOARD) {
                        val utilisateurId = preferences.utilisateurIdConnecte.first()
                        navController.navigate("dashboard_avec_id/$utilisateurId") {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    } else {
                        preferences.marquerOuvertureFaite()
                        navController.navigate(prochaine) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                }
            })
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onSeConnecter = { navController.navigate(Routes.LOGIN) },
                onSInscrire = { navController.navigate(Routes.REGISTER_CHOICE) }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                repository = repository,
                onRetour = { navController.popBackStack() },
                onConnexionReussie = { utilisateurId ->
                    scope.launch {
                        preferences.connecter(utilisateurId)
                        navController.navigate("dashboard_avec_id/$utilisateurId") {
                            popUpTo(0)
                        }
                    }
                },
                onAllerInscription = { navController.navigate(Routes.REGISTER_CHOICE) }
            )
        }

        composable(Routes.REGISTER_CHOICE) {
            RegisterChoiceScreen(
                onRetour = { navController.popBackStack() },
                onChoisirParent = { navController.navigate(Routes.REGISTER_PARENT) },
                onChoisirEtudiant = { navController.navigate(Routes.REGISTER_STUDENT) }
            )
        }

        composable(Routes.REGISTER_PARENT) {
            ParentRegisterScreen(
                repository = repository,
                onRetour = { navController.popBackStack() },
                onInscriptionReussie = { tuteurId ->
                    scope.launch { preferences.connecter(tuteurId) }
                    navController.navigate(Routes.addChild(tuteurId))
                }
            )
        }

        composable(Routes.REGISTER_STUDENT) {
            StudentRegisterScreen(
                repository = repository,
                onRetour = { navController.popBackStack() },
                onInscriptionReussie = { apprenantId ->
                    scope.launch {
                        val apprenant = repository.trouverApprenant(apprenantId)
                        if (apprenant != null) {
                            preferences.connecter(apprenant.tuteurId)
                            navController.navigate("dashboard_avec_id/${apprenant.tuteurId}") { popUpTo(0) }
                        }
                    }
                }
            )
        }

        composable(
            route = Routes.ADD_CHILD,
            arguments = listOf(navArgument("tuteurId") { type = NavType.LongType })
        ) { backStackEntry ->
            val tuteurId = backStackEntry.arguments?.getLong("tuteurId") ?: 0L
            AddChildScreen(
                repository = repository,
                tuteurId = tuteurId,
                onRetour = { navController.popBackStack() },
                onEnfantAjoute = { /* reste sur l'écran pour ajouter un autre enfant */ },
                onTerminerEtAllerTableauDeBord = {
                    navController.navigate("dashboard_avec_id/$tuteurId") { popUpTo(0) }
                }
            )
        }

        composable(
            route = "dashboard_avec_id/{utilisateurId}",
            arguments = listOf(navArgument("utilisateurId") { type = NavType.LongType })
        ) { backStackEntry ->
            val utilisateurId = backStackEntry.arguments?.getLong("utilisateurId") ?: 0L
            DashboardScreen(
                repository = repository,
                utilisateurId = utilisateurId,
                onOuvrirApprenant = { apprenantId -> navController.navigate(Routes.learnerSpace(apprenantId)) },
                onAjouterEnfant = { navController.navigate(Routes.addChild(utilisateurId)) },
                onProfil = { navController.navigate("profile_avec_id/$utilisateurId") },
                onDeconnexion = {
                    scope.launch {
                        preferences.deconnecter()
                        navController.navigate(Routes.LOGIN) { popUpTo(0) }
                    }
                }
            )
        }

        composable(
            route = "profile_avec_id/{utilisateurId}",
            arguments = listOf(navArgument("utilisateurId") { type = NavType.LongType })
        ) { backStackEntry ->
            val utilisateurId = backStackEntry.arguments?.getLong("utilisateurId") ?: 0L
            ProfileScreen(
                repository = repository,
                utilisateurId = utilisateurId,
                onRetour = { navController.popBackStack() },
                onDeconnexion = {
                    scope.launch {
                        preferences.deconnecter()
                        navController.navigate(Routes.LOGIN) { popUpTo(0) }
                    }
                }
            )
        }

        composable(
            route = Routes.LEARNER_SPACE,
            arguments = listOf(navArgument("apprenantId") { type = NavType.LongType })
        ) { backStackEntry ->
            val apprenantId = backStackEntry.arguments?.getLong("apprenantId") ?: 0L
            LearnerSpaceScreen(
                repository = repository,
                apprenantId = apprenantId,
                onRetour = { navController.popBackStack() },
                onCours = { navController.navigate(Routes.courses(apprenantId)) },
                onNotes = { navController.navigate(Routes.notes(apprenantId)) },
                onPaiements = { navController.navigate(Routes.payments(apprenantId)) }
            )
        }

        composable(
            route = Routes.COURSES,
            arguments = listOf(navArgument("apprenantId") { type = NavType.LongType })
        ) { backStackEntry ->
            val apprenantId = backStackEntry.arguments?.getLong("apprenantId") ?: 0L
            CoursesScreen(
                repository = repository,
                apprenantId = apprenantId,
                onRetour = { navController.popBackStack() },
                onOuvrirEvaluation = { evaluationId, coursTitre ->
                    navController.navigate(Routes.evaluation(apprenantId, evaluationId, coursTitre))
                }
            )
        }

        composable(
            route = Routes.EVALUATION,
            arguments = listOf(
                navArgument("apprenantId") { type = NavType.LongType },
                navArgument("evaluationId") { type = NavType.LongType },
                navArgument("coursTitre") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val apprenantId = backStackEntry.arguments?.getLong("apprenantId") ?: 0L
            val evaluationId = backStackEntry.arguments?.getLong("evaluationId") ?: 0L
            val coursTitreEncode = backStackEntry.arguments?.getString("coursTitre") ?: ""
            val coursTitre = java.net.URLDecoder.decode(coursTitreEncode, "UTF-8")
            EvaluationScreen(
                repository = repository,
                apprenantId = apprenantId,
                evaluationId = evaluationId,
                coursTitre = coursTitre,
                onTerminer = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.NOTES,
            arguments = listOf(navArgument("apprenantId") { type = NavType.LongType })
        ) { backStackEntry ->
            val apprenantId = backStackEntry.arguments?.getLong("apprenantId") ?: 0L
            NotesScreen(repository = repository, apprenantId = apprenantId, onRetour = { navController.popBackStack() })
        }

        composable(
            route = Routes.PAYMENTS,
            arguments = listOf(navArgument("apprenantId") { type = NavType.LongType })
        ) { backStackEntry ->
            val apprenantId = backStackEntry.arguments?.getLong("apprenantId") ?: 0L
            PaymentsScreen(repository = repository, apprenantId = apprenantId, onRetour = { navController.popBackStack() })
        }
    }
}

