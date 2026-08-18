package com.salmanalfarissy.centre.data.dao

import androidx.room.*
import com.salmanalfarissy.centre.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CoursDao {
    @Insert
    suspend fun inserer(cours: Cours): Long

    @Insert
    suspend fun insererTout(cours: List<Cours>)

    @Query("SELECT * FROM cours WHERE niveauCode = :niveauCode")
    fun observerParNiveau(niveauCode: String): Flow<List<Cours>>

    @Query("SELECT COUNT(*) FROM cours")
    suspend fun compter(): Int
}

@Dao
interface EvaluationDao {
    @Insert
    suspend fun inserer(evaluation: Evaluation): Long

    @Insert
    suspend fun insererTout(evaluations: List<Evaluation>)

    @Query("SELECT * FROM evaluations WHERE coursId = :coursId")
    fun observerParCours(coursId: Long): Flow<List<Evaluation>>

    @Insert
    suspend fun insererQuestions(questions: List<QuestionQCM>)

    @Query("SELECT * FROM questions_qcm WHERE evaluationId = :evaluationId")
    suspend fun questionsPour(evaluationId: Long): List<QuestionQCM>

    @Query("SELECT * FROM evaluations WHERE id = :id")
    suspend fun trouverParId(id: Long): Evaluation?
}

@Dao
interface NoteDao {
    @Insert
    suspend fun inserer(note: Note)

    @Query("SELECT * FROM notes WHERE apprenantId = :apprenantId ORDER BY date DESC")
    fun observerParApprenant(apprenantId: Long): Flow<List<Note>>
}

@Dao
interface PaiementDao {
    @Insert
    suspend fun inserer(paiement: Paiement): Long

    @Update
    suspend fun mettreAJour(paiement: Paiement)

    @Query("SELECT * FROM paiements WHERE apprenantId = :apprenantId ORDER BY date DESC")
    fun observerParApprenant(apprenantId: Long): Flow<List<Paiement>>
}
