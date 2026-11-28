package com.example

import android.app.Application
import com.example.data.local.CybertechDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.CybertechRepository

class CybertechApplication : Application() {
    lateinit var repository: CybertechRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = CybertechDatabase.getInstance(this)
        val prefs = UserPreferencesRepository(this)
        repository = CybertechRepository(
            context = this,
            dao = database.cybertechDao(),
            prefs = prefs
        )
    }
}
