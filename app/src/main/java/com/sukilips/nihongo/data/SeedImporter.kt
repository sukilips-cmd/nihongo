package com.sukilips.nihongo.data

import android.content.Context
import kotlinx.serialization.json.Json

/** 首次啟動時，把 assets/seed/*.json 匯入 Room。之後只增量更新（REPLACE）。 */
class SeedImporter(private val context: Context, private val db: AppDatabase) {
    private val json = Json { ignoreUnknownKeys = true }

    private inline fun <reified T> load(name: String): List<T> =
        context.assets.open("seed/$name").bufferedReader().use { json.decodeFromString(it.readText()) }

    suspend fun importIfNeeded(force: Boolean = false) {
        val dao = db.content()
        if (!force && dao.kanaCount() > 0) return
        dao.insertKana(load("kana.json"))
        dao.insertVocab(load("vocab.json"))
        dao.insertGrammar(load("grammar.json"))
        dao.insertKanji(load("kanji.json"))
        dao.insertPhrase(load("phrases.json"))
        dao.insertQuestion(load("questions.json"))
        if (db.progress().statsOnce() == null) db.progress().upsertStats(UserStats())
    }
}
