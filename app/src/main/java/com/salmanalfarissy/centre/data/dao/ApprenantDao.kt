package com.salmanalfarissy.centre.data.dao

import androidx.room.*
import com.salmanalfarissy.centre.data.entity.Apprenant
import kotlinx.coroutines.flow.Flow

@Dao
interface ApprenantDao {
    @Insert
    suspend fun inserer(apprenant: Apprenant): Long

    @Query("SELECT * FROM apprenants WHERE tuteurId = :tuteurId")
    fun observerParTuteur(tuteurId: Long): Flow<List<Apprenant>>

    @Query("SELECT * FROM apprenants WHERE codeAcces = :code LIMIT 1")
    suspend fun trouverParCode(code: String): Apprenant?

    @Query("SELECT * FROM apprenants WHERE id = :id")
    suspend fun trouverParId(id: Long): Apprenant?

    @Query("SELECT * FROM apprenants WHERE id = :id")
    fun observerParId(id: Long): Flow<Apprenant?>
}
