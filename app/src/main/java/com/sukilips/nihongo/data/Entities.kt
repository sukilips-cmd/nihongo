package com.sukilips.nihongo.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/** 統一的學習項目類型，SRS 引擎只認這個。 */
enum class ItemType { KANA, VOCAB, GRAMMAR, KANJI, PHRASE, QUESTION }

@Serializable
@Entity(tableName = "kana")
data class Kana(
    @PrimaryKey val id: String,
    val char: String,
    val romaji: String,
    val script: String,      // hira / kata
    val group: String,       // seion / dakuon / handakuon / youon
    val row: String,         // a, ka, sa ...
    val mnemonic: String = "",
    val order: Int = 0,
)

@Serializable
@Entity(tableName = "vocab")
data class Vocab(
    @PrimaryKey val id: String,
    val word: String,
    val reading: String,
    val meaningZh: String,
    val pos: String = "",
    val exampleJa: String = "",
    val exampleZh: String = "",
    val tags: List<String> = emptyList(),
    val level: Int = 5,
)

@Serializable
@Entity(tableName = "grammar")
data class Grammar(
    @PrimaryKey val id: String,
    val pattern: String,
    val meaningZh: String,
    val explanationZh: String,
    val exampleJa: String,
    val exampleZh: String,
    val level: Int = 5,
    val order: Int = 0,
)

@Serializable
@Entity(tableName = "kanji")
data class Kanji(
    @PrimaryKey val id: String,
    val char: String,
    val onyomi: String,
    val kunyomi: String,
    val meaningZh: String,
    val strokes: Int,
    val exampleWords: List<String> = emptyList(),
    val level: Int = 5,
)

@Serializable
@Entity(tableName = "phrase")
data class Phrase(
    @PrimaryKey val id: String,
    val scene: String,       // airport / train / hotel / konbini / restaurant / direction / shopping / emergency
    val ja: String,
    val reading: String,
    val zh: String,
    val skill: String = "speak", // speak / listen
    val note: String = "",
    val order: Int = 0,
)

@Serializable
@Entity(tableName = "question")
data class Question(
    @PrimaryKey val id: String,
    val section: String,     // moji / bunpou / dokkai / choukai
    val stem: String,
    val options: List<String>,
    val answerIdx: Int,
    val explanationZh: String = "",
)

@Entity(tableName = "review_state", primaryKeys = ["itemType", "itemId"])
data class ReviewState(
    val itemType: ItemType,
    val itemId: String,
    val easeFactor: Double = 2.5,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val dueAt: Long = 0L,
    val lastReviewedAt: Long = 0L,
    val lapses: Int = 0,
)

@Entity(tableName = "session_log")
data class SessionLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemType: ItemType,
    val startedAt: Long,
    val durationSec: Int,
    val reviewed: Int,
    val correct: Int,
)

@Entity(tableName = "mistake")
data class Mistake(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemType: ItemType,
    val itemId: String,
    val occurredAt: Long,
    val resolved: Boolean = false,
)

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1,
    val xp: Int = 0,
    val streak: Int = 0,
    val lastStudyDay: String = "",   // yyyy-MM-dd
    val totalReviews: Int = 0,
)
