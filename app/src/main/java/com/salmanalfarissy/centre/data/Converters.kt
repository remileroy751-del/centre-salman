package com.salmanalfarissy.centre.data

import androidx.room.TypeConverter
import com.salmanalfarissy.centre.data.entity.StatutPaiement
import com.salmanalfarissy.centre.data.entity.TypeCompte
import com.salmanalfarissy.centre.data.entity.TypeFrais

class Converters {
    @TypeConverter
    fun depuisTypeCompte(valeur: TypeCompte): String = valeur.name
    @TypeConverter
    fun versTypeCompte(valeur: String): TypeCompte = TypeCompte.valueOf(valeur)

    @TypeConverter
    fun depuisTypeFrais(valeur: TypeFrais): String = valeur.name
    @TypeConverter
    fun versTypeFrais(valeur: String): TypeFrais = TypeFrais.valueOf(valeur)

    @TypeConverter
    fun depuisStatutPaiement(valeur: StatutPaiement): String = valeur.name
    @TypeConverter
    fun versStatutPaiement(valeur: String): StatutPaiement = StatutPaiement.valueOf(valeur)
}
