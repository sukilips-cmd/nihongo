package com.sukilips.nihongo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [Kana::class, Vocab::class, Grammar::class, Kanji::class, Phrase::class, Question::class,
        ReviewState::class, SessionLog::class, Mistake::class, UserStats::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun content(): ContentDao
    abstract fun progress(): ProgressDao

    companion object {
        @Volatile private var instance: AppDatabase? = null
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "nihongo.db")
                .fallbackToDestructiveMigration()
                .build().also { instance = it }
        }
    }
}
