package com.sukilips.nihongo

import com.sukilips.nihongo.core.srs.Sm2
import com.sukilips.nihongo.data.ItemType
import com.sukilips.nihongo.data.ReviewState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Sm2Test {
    private val now = 1_000_000L
    private fun fresh() = ReviewState(ItemType.KANA, "x")

    @Test fun firstCorrectReviewSchedulesOneDay() {
        val s = Sm2.review(fresh(), 4, now)
        assertEquals(1, s.repetitions)
        assertEquals(1, s.intervalDays)
        assertEquals(now + Sm2.DAY_MS, s.dueAt)
    }

    @Test fun secondCorrectReviewSchedulesSixDays() {
        val s1 = Sm2.review(fresh(), 4, now)
        val s2 = Sm2.review(s1, 4, now + Sm2.DAY_MS)
        assertEquals(2, s2.repetitions)
        assertEquals(6, s2.intervalDays)
    }

    @Test fun thirdReviewMultipliesByEase() {
        var s = fresh()
        repeat(3) { s = Sm2.review(s, 4, now) }
        assertEquals(3, s.repetitions)
        assertTrue(s.intervalDays >= 14)
    }

    @Test fun failureResetsAndRelearnsSoon() {
        var s = fresh()
        repeat(3) { s = Sm2.review(s, 4, now) }
        val failed = Sm2.review(s, 1, now)
        assertEquals(0, failed.repetitions)
        assertEquals(0, failed.intervalDays)
        assertEquals(1, failed.lapses)
        assertEquals(now + Sm2.RELEARN_MS, failed.dueAt)
    }

    @Test fun easeNeverBelowFloor() {
        var s = fresh()
        repeat(20) { s = Sm2.review(s, 0, now) }
        assertTrue(s.easeFactor >= 1.3)
    }

    @Test fun easyAnswersRaiseEase() {
        val s = Sm2.review(fresh(), 5, now)
        assertTrue(s.easeFactor > 2.5)
    }

    @Test fun masteryLevels() {
        assertEquals(0.1f, Sm2.mastery(fresh()))
        assertEquals(1f, Sm2.mastery(fresh().copy(repetitions = 5)))
    }
}
