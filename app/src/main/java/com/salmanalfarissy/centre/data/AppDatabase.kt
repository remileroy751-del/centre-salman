package com.salmanalfarissy.centre.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.salmanalfarissy.centre.data.dao.*
import com.salmanalfarissy.centre.data.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Utilisateur::class,
        Apprenant::class,
        Cours::class,
        Evaluation::class,
        QuestionQCM::class,
        Note::class,
        Paiement::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun utilisateurDao(): UtilisateurDao
    abstract fun apprenantDao(): ApprenantDao
    abstract fun coursDao(): CoursDao
    abstract fun evaluationDao(): EvaluationDao
    abstract fun noteDao(): NoteDao
    abstract fun paiementDao(): PaiementDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun obtenir(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "salman_al_farissy.db"
                ).addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            INSTANCE?.let { peuplerDonneesDemo(it) }
                        }
                    }
                }).build().also { INSTANCE = it }
            }

        /** Insère quelques cours et évaluations d'exemple pour illustrer le parcours pédagogique. */
        private suspend fun peuplerDonneesDemo(db: AppDatabase) {
            val coursDao = db.coursDao()
            val evalDao = db.evaluationDao()

            if (coursDao.compter() > 0) return

            val coursDemo = listOf(
                Cours(niveauCode = "TLE", titre = "Mémorisation du Coran – Sourate Al-Baqara (1)", matiere = "Études Coraniques", description = "Introduction et mémorisation des 10 premiers versets."),
                Cours(niveauCode = "TLE", titre = "Compréhension du Coran – Tafsir", matiere = "Sciences Islamiques", description = "Explication et contexte de révélation."),
                Cours(niveauCode = "CM2", titre = "Lecture et Tajwid", matiere = "Études Coraniques", description = "Règles de lecture appliquées."),
                Cours(niveauCode = "6EME", titre = "Grammaire Arabe – Les bases", matiere = "Langue Arabe", description = "Introduction à la conjugaison."),
                Cours(niveauCode = "L1", titre = "Fiqh – Les piliers de l'Islam", matiere = "Sciences Islamiques", description = "Approfondissement des cinq piliers.")
            )
            val idsCours = coursDemo.map { coursDao.inserer(it) }

            idsCours.forEachIndexed { index, coursId ->
                val evalId = evalDao.inserer(
                    Evaluation(coursId = coursId, titre = "Évaluation hebdomadaire n°1", dureeMinutes = 60)
                )
                evalDao.insererQuestions(
                    listOf(
                        QuestionQCM(
                            evaluationId = evalId,
                            enonce = "Quel est le premier pilier de l'Islam ?",
                            optionA = "La Chahada", optionB = "La Zakat", optionC = "Le Hajj", optionD = "Le Jeûne",
                            bonneReponse = "A"
                        ),
                        QuestionQCM(
                            evaluationId = evalId,
                            enonce = "Combien de fois par jour un musulman prie-t-il ?",
                            optionA = "3", optionB = "5", optionC = "7", optionD = "2",
                            bonneReponse = "B"
                        ),
                        QuestionQCM(
                            evaluationId = evalId,
                            enonce = "Que signifie le mot 'Tajwid' ?",
                            optionA = "Jeûne", optionB = "Aumône", optionC = "Art de la récitation du Coran", optionD = "Pèlerinage",
                            bonneReponse = "C"
                        )
                    )
                )
            }
        }
    }
}
