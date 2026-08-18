package com.salmanalfarissy.centre.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cours")
data class Cours(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val niveauCode: String,
    val titre: String,
    val matiere: String,
    val description: String,
    val dureeMinutes: Int = 45
)
