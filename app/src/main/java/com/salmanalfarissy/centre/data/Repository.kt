package com.salmanalfarissy.centre.data

import com.salmanalfarissy.centre.data.entity.*
import kotlinx.coroutines.flow.Flow

class Repository(private val db: AppDatabase) {

    // ---------- Comptes ----------
    suspend fun creerCompte(
        nomComplet: String,
        telephone: String,
        email: String,
        motDePasse: String,
        typeCompte: TypeCompte
    ): Result<Long> {
        val existe = db.utilisateurDao().existeDeja(email, telephone)
        if (existe > 0) return Result.failure(IllegalStateException("Un compte existe déjà avec cet email ou ce numéro."))

        val sel = PasswordHasher.genererSel()
        val hash = PasswordHasher.hacher(motDePasse, sel)
        val code = PasswordHasher.genererCodeAcces()

        val id = db.utilisateurDao().inserer(
            Utilisateur(
                nomComplet = nomComplet,
                telephone = telephone,
                email = email,
                motDePasseHash = hash,
                sel = sel,
                typeCompte = typeCompte,
                codeCompte = code
            )
        )
        return Result.success(id)
    }

    suspend fun connecter(identifiant: String, motDePasse: String): Result<Utilisateur> {
        val utilisateur = db.utilisateurDao().trouverParIdentifiant(identifiant.trim())
            ?: return Result.failure(IllegalStateException("Aucun compte trouvé avec cet identifiant."))
        val ok = PasswordHasher.verifier(motDePasse, utilisateur.sel, utilisateur.motDePasseHash)
        return if (ok) Result.success(utilisateur)
        else Result.failure(IllegalStateException("Mot de passe incorrect."))
    }

    suspend fun trouverUtilisateur(id: Long) = db.utilisateurDao().trouverParId(id)

    // ---------- Apprenants ----------
    suspend fun ajouterApprenant(
        tuteurId: Long,
        nomComplet: String,
        dateNaissance: String,
        niveauCode: String,
        filiere: String? = null,
        universite: String? = null,
        estAutonome: Boolean = false
    ): Long {
        val code = PasswordHasher.genererCodeAcces()
        return db.apprenantDao().inserer(
            Apprenant(
                tuteurId = tuteurId,
                nomComplet = nomComplet,
                dateNaissance = dateNaissance,
                niveauCode = niveauCode,
                filiere = filiere,
                universiteChoisie = universite,
                codeAcces = code,
                estAutonome = estAutonome
            )
        )
    }

    fun observerApprenants(tuteurId: Long): Flow<List<Apprenant>> = db.apprenantDao().observerParTuteur(tuteurId)
    fun observerApprenant(id: Long): Flow<Apprenant?> = db.apprenantDao().observerParId(id)
    suspend fun trouverApprenant(id: Long) = db.apprenantDao().trouverParId(id)

    // ---------- Cours / Évaluations / Notes ----------
    fun observerCoursParNiveau(niveauCode: String): Flow<List<Cours>> = db.coursDao().observerParNiveau(niveauCode)
    fun observerEvaluations(coursId: Long): Flow<List<Evaluation>> = db.evaluationDao().observerParCours(coursId)
    suspend fun questionsPour(evaluationId: Long) = db.evaluationDao().questionsPour(evaluationId)

    suspend fun soumettreEvaluation(
        apprenantId: Long,
        evaluationId: Long,
        coursTitre: String,
        reponses: Map<Long, String>
    ): Float {
        val questions = db.evaluationDao().questionsPour(evaluationId)
        val bonnes = questions.count { reponses[it.id] == it.bonneReponse }
        val score = if (questions.isNotEmpty()) (bonnes.toFloat() / questions.size) * 20f else 0f
        db.noteDao().inserer(
            Note(apprenantId = apprenantId, evaluationId = evaluationId, coursTitre = coursTitre, score = score)
        )
        return score
    }

    fun observerNotes(apprenantId: Long): Flow<List<Note>> = db.noteDao().observerParApprenant(apprenantId)

    // ---------- Paiements ----------
    suspend fun creerPaiement(apprenantId: Long, type: TypeFrais, montant: Double, devise: String): Long =
        db.paiementDao().inserer(Paiement(apprenantId = apprenantId, type = type, montant = montant, devise = devise))

    suspend fun marquerPaye(paiement: Paiement, moyen: String) =
        db.paiementDao().mettreAJour(paiement.copy(statut = StatutPaiement.PAYE, moyenPaiement = moyen))

    fun observerPaiements(apprenantId: Long): Flow<List<Paiement>> = db.paiementDao().observerParApprenant(apprenantId)
}
