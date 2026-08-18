package com.salmanalfarissy.centre.data.entity

enum class CycleScolaire(val libelle: String) {
    CRECHE("Crèche / Maternelle"),
    PRIMAIRE("Primaire"),
    SECONDAIRE("Secondaire (Collège & Lycée)"),
    UNIVERSITE("Université")
}

data class Niveau(val code: String, val libelle: String, val cycle: CycleScolaire)

object Niveaux {
    val liste: List<Niveau> = listOf(
        // Crèche / Maternelle
        Niveau("PS", "Petite section", CycleScolaire.CRECHE),
        Niveau("MS", "Moyenne section", CycleScolaire.CRECHE),
        Niveau("GS", "Grande section", CycleScolaire.CRECHE),

        // Primaire
        Niveau("CP1", "CP1 (11e)", CycleScolaire.PRIMAIRE),
        Niveau("CP2", "CP2 (10e)", CycleScolaire.PRIMAIRE),
        Niveau("CE1", "CE1 (9e)", CycleScolaire.PRIMAIRE),
        Niveau("CE2", "CE2 (8e)", CycleScolaire.PRIMAIRE),
        Niveau("CM1", "CM1 (7e)", CycleScolaire.PRIMAIRE),
        Niveau("CM2", "CM2 (6e / entrée en 6ème)", CycleScolaire.PRIMAIRE),

        // Secondaire - Collège
        Niveau("6EME", "6ème", CycleScolaire.SECONDAIRE),
        Niveau("5EME", "5ème", CycleScolaire.SECONDAIRE),
        Niveau("4EME", "4ème", CycleScolaire.SECONDAIRE),
        Niveau("3EME", "3ème", CycleScolaire.SECONDAIRE),
        // Secondaire - Lycée
        Niveau("2NDE", "2nde", CycleScolaire.SECONDAIRE),
        Niveau("1ERE", "1ère", CycleScolaire.SECONDAIRE),
        Niveau("TLE", "Terminale (Bac)", CycleScolaire.SECONDAIRE),

        // Université
        Niveau("L1", "Licence 1", CycleScolaire.UNIVERSITE),
        Niveau("L2", "Licence 2", CycleScolaire.UNIVERSITE),
        Niveau("L3", "Licence 3", CycleScolaire.UNIVERSITE),
        Niveau("M1", "Master 1", CycleScolaire.UNIVERSITE),
        Niveau("M2", "Master 2", CycleScolaire.UNIVERSITE)
    )

    fun parCycle(cycle: CycleScolaire) = liste.filter { it.cycle == cycle }
}

object Filieres {
    val liste: List<String> = listOf(
        "Études Coraniques & Mémorisation du Coran",
        "Sciences Islamiques (Fiqh, Aqîda, Hadith)",
        "Langue Arabe",
        "Sciences (Mathématiques, Physique, SVT)",
        "Lettres & Sciences Humaines",
        "Informatique & Numérique",
        "Économie & Gestion",
        "Droit"
    )
}
