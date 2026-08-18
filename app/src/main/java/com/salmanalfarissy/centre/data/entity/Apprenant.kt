package com.salmanalfarissy.centre.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Un apprenant est soit :
 *  - un enfant inscrit par un parent (tuteurId = id du parent), niveau crèche → terminale ou université,
 *  - un étudiant d'université inscrit lui-même (tuteurId = son propre Utilisateur.id, estAutonome = true).
 *
 * Chaque apprenant reçoit un "codeAcces" personnel (utilisé aussi par le parent pour le suivre).
 */
@Entity(
    tableName = "apprenants",
    foreignKeys = [
        ForeignKey(
            entity = Utilisateur::class,
            parentColumns = ["id"],
            childColumns = ["tuteurId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Apprenant(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tuteurId: Long,
    val nomComplet: String,
    val dateNaissance: String,       // format JJ/MM/AAAA
    val niveauCode: String,          // référence Niveaux.liste[].code
    val filiere: String? = null,     // uniquement pour l'université
    val universiteChoisie: String? = null,
    val codeAcces: String,           // code de connexion propre à l'apprenant
    val estAutonome: Boolean = false // true si c'est un étudiant d'université inscrit lui-même
)
