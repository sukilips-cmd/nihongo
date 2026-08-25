package com.sukilips.nihongo.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertKana(items: List<Kana>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertVocab(items: List<Vocab>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertGrammar(items: List<Grammar>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertKanji(items: List<Kanji>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertPhrase(items: List<Phrase>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertQuestion(items: List<Question>)

    @Query("SELECT * FROM kana ORDER BY `order`") fun kana(): Flow<List<Kana>>
    @Query("SELECT * FROM kana ORDER BY `order`") suspend fun kanaList(): List<Kana>
    @Query("SELECT * FROM kana WHERE id = :id") suspend fun kanaById(id: String): Kana?

    @Query("SELECT * FROM vocab ORDER BY id") fun vocab(): Flow<List<Vocab>>
    @Query("SELECT * FROM vocab ORDER BY id") suspend fun vocabList(): List<Vocab>
    @Query("SELECT * FROM vocab WHERE id = :id") suspend fun vocabById(id: String): Vocab?

    @Query("SELECT * FROM grammar ORDER BY `order`") fun grammar(): Flow<List<Grammar>>
    @Query("SELECT * FROM grammar ORDER BY `order`") suspend fun grammarList(): List<Grammar>
    @Query("SELECT * FROM grammar WHERE id = :id") suspend fun grammarById(id: String): Grammar?

    @Query("SELECT * FROM kanji ORDER BY id") fun kanji(): Flow<List<Kanji>>
    @Query("SELECT * FROM kanji ORDER BY id") suspend fun kanjiList(): List<Kanji>
    @Query("SELECT * FROM kanji WHERE id = :id") suspend fun kanjiById(id: String): Kanji?

    @Query("SELECT * FROM phrase ORDER BY scene, `order`") fun phrases(): Flow<List<Phrase>>
    @Query("SELECT * FROM phrase ORDER BY scene, `order`") suspend fun phraseList(): List<Phrase>
    @Query("SELECT * FROM phrase WHERE id = :id") suspend fun phraseById(id: String): Phrase?

    @Query("SELECT * FROM question ORDER BY section, id") fun questions(): Flow<List<Question>>
    @Query("SELECT * FROM question ORDER BY section, id") suspend fun questionList(): List<Question>

    @Query("SELECT COUNT(*) FROM kana") suspend fun kanaCount(): Int
}

@Dao
interface ProgressDao {
    @Upsert suspend fun upsertReview(state: ReviewState)
    @Query("SELECT * FROM review_state WHERE itemType = :type AND itemId = :id")
    suspend fun review(type: ItemType, id: String): ReviewState?
    @Query("SELECT * FROM review_state WHERE itemType = :type") fun reviewsOf(type: ItemType): Flow<List<ReviewState>>
    @Query("SELECT * FROM review_state") fun allReviews(): Flow<List<ReviewState>>
    @Query("SELECT COUNT(*) FROM review_state WHERE dueAt <= :now") fun dueCount(now: Long): Flow<Int>
    @Query("SELECT COUNT(*) FROM review_state WHERE itemType = :type AND repetitions >= 3") fun masteredCount(type: ItemType): Flow<Int>
    @Query("SELECT COUNT(*) FROM review_state WHERE itemType = :type") fun startedCount(type: ItemType): Flow<Int>

    @Insert suspend fun insertSession(log: SessionLog)
    @Query("SELECT * FROM session_log ORDER BY startedAt DESC LIMIT 30") fun recentSessions(): Flow<List<SessionLog>>

    @Insert suspend fun insertMistake(m: Mistake)
    @Query("SELECT * FROM mistake WHERE resolved = 0 ORDER BY occurredAt DESC") fun openMistakes(): Flow<List<Mistake>>
    @Query("UPDATE mistake SET resolved = 1 WHERE itemType = :type AND itemId = :id") suspend fun resolveMistake(type: ItemType, id: String)

    @Upsert suspend fun upsertStats(stats: UserStats)
    @Query("SELECT * FROM user_stats WHERE id = 1") fun stats(): Flow<UserStats?>
    @Query("SELECT * FROM user_stats WHERE id = 1") suspend fun statsOnce(): UserStats?
}
