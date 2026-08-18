package com.salmanalfarissy.centre.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "salman_al_farissy_prefs")

class PreferencesManager(private val context: Context) {

    companion object {
        val PREMIERE_OUVERTURE = booleanPreferencesKey("premiere_ouverture")
        val UTILISATEUR_ID = longPreferencesKey("utilisateur_id")
        val APPRENANT_ACTIF_ID = longPreferencesKey("apprenant_actif_id")
        val DEVISE = stringPreferencesKey("devise")
    }

    val estPremiereOuverture: Flow<Boolean> = context.dataStore.data.map { it[PREMIERE_OUVERTURE] ?: true }

    suspend fun marquerOuvertureFaite() {
        context.dataStore.edit { it[PREMIERE_OUVERTURE] = false }
    }

    val utilisateurIdConnecte: Flow<Long?> = context.dataStore.data.map { it[UTILISATEUR_ID] }

    suspend fun connecter(utilisateurId: Long) {
        context.dataStore.edit { it[UTILISATEUR_ID] = utilisateurId }
    }

    suspend fun deconnecter() {
        context.dataStore.edit {
            it.remove(UTILISATEUR_ID)
            it.remove(APPRENANT_ACTIF_ID)
        }
    }

    suspend fun estConnecte(): Boolean = context.dataStore.data.first()[UTILISATEUR_ID] != null

    val devise: Flow<String> = context.dataStore.data.map { it[DEVISE] ?: "XOF" }

    suspend fun definirDevise(code: String) {
        context.dataStore.edit { it[DEVISE] = code }
    }
}
