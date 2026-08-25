package com.sukilips.nihongo.core.srs

import com.sukilips.nihongo.data.ReviewState

/**
 * SM-2 間隔重複演算法（Anki 同源）。
 * quality: 0=完全忘記 1=錯 2=勉強想起(困難) 3=正確 4=容易 5=完全記得
 * 答錯(<3) 會重置 repetitions 並在同日再次出現。
 */
object Sm2 {
    const val DAY_MS = 24L * 60 * 60 * 1000
    const val RELEARN_MS = 10L * 60 * 1000   // 答錯後 10 分鐘再出現

    fun review(state: ReviewState, quality: Int, now: Long): ReviewState {
        val q = quality.coerceIn(0, 5)
        var ef = state.easeFactor + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
        if (ef < 1.3) ef = 1.3

        return if (q < 3) {
            state.copy(
                easeFactor = ef,
                repetitions = 0,
                intervalDays = 0,
                dueAt = now + RELEARN_MS,
                lastReviewedAt = now,
                lapses = state.lapses + 1,
            )
        } else {
            val reps = state.repetitions + 1
            val interval = when (reps) {
                1 -> 1
                2 -> 6
                else -> Math.round(state.intervalDays * ef).toInt().coerceAtLeast(1)
            }
            state.copy(
                easeFactor = ef,
                repetitions = reps,
                intervalDays = interval,
                dueAt = now + interval * DAY_MS,
                lastReviewedAt = now,
            )
        }
    }

    /** 掌握度 0..1，供儀表板用 */
    fun mastery(state: ReviewState): Float = when {
        state.repetitions >= 5 -> 1f
        state.repetitions >= 3 -> 0.75f
        state.repetitions >= 1 -> 0.4f
        else -> 0.1f
    }
}
