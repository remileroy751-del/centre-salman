package com.salmanalfarissy.centre.data.dao

import androidx.room.*
import com.salmanalfarissy.centre.data.entity.Utilisateur
import kotlinx.coroutines.flow.Flow

@Dao
interface UtilisateurDao {
    @Insert
    suspend fun inserer(utilisateur: Utilisateur): Long

    @Query("SELECT * FROM utilisateurs WHERE email = :email OR telephone = :email LIMIT 1")
    suspend fun trouverParIdentifiant(email: String): Utilisateur?

    @Query("SELECT * FROM utilisateurs WHERE id = :id")
    suspend fun trouverParId(id: Long): Utilisateur?

    @Query("SELECT COUNT(*) FROM utilisateurs WHERE email = :email OR telephone = :telephone")
    suspend fun existeDeja(email: String, telephone: String): Int

    @Query("SELECT * FROM utilisateurs WHERE id = :id")
    fun observer(id: Long): Flow<Utilisateur?>
}
