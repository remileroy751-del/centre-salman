package com.salmanalfarissy.centre

import android.app.Application
import com.salmanalfarissy.centre.data.AppDatabase
import com.salmanalfarissy.centre.data.PreferencesManager
import com.salmanalfarissy.centre.data.Repository

class SalmanApp : Application() {
    lateinit var repository: Repository
        private set
    lateinit var preferences: PreferencesManager
        private set

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.obtenir(this)
        repository = Repository(db)
        preferences = PreferencesManager(this)
    }
}
