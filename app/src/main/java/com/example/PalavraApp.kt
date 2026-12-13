package com.example

import android.app.Application
import com.example.data.db.BibleDatabase
import com.example.data.prefs.UserPreferences
import com.example.data.repository.BibleRepository

class PalavraApp : Application() {
  val database: BibleDatabase by lazy { BibleDatabase.getInstance(this) }
  val repository: BibleRepository by lazy { BibleRepository(database.bibleDao()) }
  val preferences: UserPreferences by lazy { UserPreferences(this) }
}
