package com.salmanalfarissy.centre.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Évaluation hebdomadaire (1h, questions à choix multiple) liée à un cours. */
@Entity(tableName = "evaluations")
data class Evaluation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val coursId: Long,
    val titre: String,
    val dureeMinutes: Int = 60
)

@Entity(tableName = "questions_qcm")
data class QuestionQCM(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val evaluationId: Long,
    val enonce: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val bonneReponse: String // "A", "B", "C" ou "D"
)

/** Résultat d'un apprenant à une évaluation (note sur 20). */
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val apprenantId: Long,
    val evaluationId: Long,
    val coursTitre: String,
    val score: Float,       // sur 20
    val date: Long = System.currentTimeMillis()
)
