package com.sukilips.nihongo

import android.app.Application
import com.sukilips.nihongo.core.settings.SettingsStore
import com.sukilips.nihongo.core.tts.TtsManager
import com.sukilips.nihongo.data.AppDatabase
import com.sukilips.nihongo.data.Repository
import com.sukilips.nihongo.data.SeedImporter

class NihongoApp : Application() {
    val db by lazy { AppDatabase.get(this) }
    val repo by lazy { Repository(db) }
    val seed by lazy { SeedImporter(this, db) }
    val settings by lazy { SettingsStore(this) }
    val tts by lazy { TtsManager(this) }
}
