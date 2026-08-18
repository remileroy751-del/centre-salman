package com.salmanalfarissy.centre.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TypeCompte {
    PARENT,              // inscrit et suit un ou plusieurs enfants
    ETUDIANT_UNIVERSITE  // s'inscrit lui-même (uniquement niveau université)
}

/**
 * Compte "principal" : soit un parent (tuteur), soit un étudiant d'université
 * qui s'est inscrit lui-même et est son propre tuteur.
 */
@Entity(tableName = "utilisateurs")
data class Utilisateur(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nomComplet: String,
    val telephone: String,
    val email: String,
    val motDePasseHash: String,
    val sel: String,
    val typeCompte: TypeCompte,
    val codeCompte: String,        // code unique de connexion (partagé avec les enfants rattachés)
    val dateInscription: Long = System.currentTimeMillis()
)
