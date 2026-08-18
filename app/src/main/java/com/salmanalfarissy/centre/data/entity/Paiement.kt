package com.salmanalfarissy.centre.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TypeFrais { INSCRIPTION, SCOLARITE }
enum class StatutPaiement { EN_ATTENTE, PAYE, ECHOUE }

@Entity(tableName = "paiements")
data class Paiement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val apprenantId: Long,
    val type: TypeFrais,
    val montant: Double,
    val devise: String = "XOF", // FCFA par défaut, modifiable dans les paramètres
    val statut: StatutPaiement = StatutPaiement.EN_ATTENTE,
    val date: Long = System.currentTimeMillis(),
    val moyenPaiement: String? = null // Mobile Money, Carte, Virement...
)
