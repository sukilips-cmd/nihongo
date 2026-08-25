package com.sukilips.nihongo.data

import com.sukilips.nihongo.core.srs.Sm2
import java.time.LocalDate

/** 通用學習卡：所有內容型別都轉成這個給練習畫面用 */
data class StudyCard(
    val type: ItemType,
    val id: String,
    val front: String,       // 題面
    val back: String,        // 答案
    val hint: String = "",   // 讀音 / 補充
    val speak: String = "",  // 交給 TTS 念的文字
)

fun Kana.toCard() = StudyCard(ItemType.KANA, id, char, romaji, mnemonic, char)
fun Vocab.toCard() = StudyCard(ItemType.VOCAB, id, word, meaningZh, reading, reading)
fun Grammar.toCard() = StudyCard(ItemType.GRAMMAR, id, pattern, meaningZh, exampleJa, exampleJa)
fun Kanji.toCard() = StudyCard(ItemType.KANJI, id, char, meaningZh, "音:$onyomi 訓:$kunyomi", kunyomi.substringBefore("、"))
fun Phrase.toCard() = StudyCard(ItemType.PHRASE, id, zh, ja, reading, ja)

class Repository(private val db: AppDatabase) {
    val content get() = db.content()
    val progress get() = db.progress()

    suspend fun cardsFor(type: ItemType): List<StudyCard> = when (type) {
        ItemType.KANA -> content.kanaList().map { it.toCard() }
        ItemType.VOCAB -> content.vocabList().map { it.toCard() }
        ItemType.GRAMMAR -> content.grammarList().map { it.toCard() }
        ItemType.KANJI -> content.kanjiList().map { it.toCard() }
        ItemType.PHRASE -> content.phraseList().map { it.toCard() }
        ItemType.QUESTION -> emptyList()
    }

    /** 建立今日練習佇列：先到期的，再補新的，最多 limit 張 */
    suspend fun buildQueue(type: ItemType, limit: Int, now: Long = System.currentTimeMillis()): List<StudyCard> {
        val all = cardsFor(type)
        val states = all.associate { it.id to progress.review(type, it.id) }
        val due = all.filter { states[it.id]?.let { s -> s.dueAt <= now } == true }
        val fresh = all.filter { states[it.id] == null }
        return (due + fresh).take(limit)
    }

    suspend fun answer(card: StudyCard, quality: Int, now: Long = System.currentTimeMillis()) {
        val prev = progress.review(card.type, card.id) ?: ReviewState(card.type, card.id)
        progress.upsertReview(Sm2.review(prev, quality, now))
        if (quality < 3) progress.insertMistake(Mistake(itemType = card.type, itemId = card.id, occurredAt = now))
        else progress.resolveMistake(card.type, card.id)
        bumpStats(quality)
    }

    private suspend fun bumpStats(quality: Int) {
        val s = progress.statsOnce() ?: UserStats()
        val today = LocalDate.now().toString()
        val yesterday = LocalDate.now().minusDays(1).toString()
        val streak = when (s.lastStudyDay) {
            today -> s.streak
            yesterday -> s.streak + 1
            else -> 1
        }
        progress.upsertStats(
            s.copy(
                xp = s.xp + if (quality >= 3) 10 else 2,
                streak = streak,
                lastStudyDay = today,
                totalReviews = s.totalReviews + 1,
            )
        )
    }

    suspend fun logSession(type: ItemType, startedAt: Long, reviewed: Int, correct: Int) {
        val dur = ((System.currentTimeMillis() - startedAt) / 1000).toInt()
        progress.insertSession(SessionLog(itemType = type, startedAt = startedAt, durationSec = dur, reviewed = reviewed, correct = correct))
    }
}
