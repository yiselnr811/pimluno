package com.pimluno.app.domain.progress

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UsageTest {
    @Test fun epochDay_respectsTimezoneOffset() {
        assertEquals(0, DayClock.epochDay(0L, 0))
        assertEquals(0, DayClock.epochDay(86_399_999L, 0))
        assertEquals(1, DayClock.epochDay(86_400_000L, 0))
        assertEquals(-1, DayClock.epochDay(3_600_000L, -10_800_000)) // 1 h UTC con huso -3 h = dia anterior
    }

    @Test fun weekday_matchesCalendar() {
        assertEquals(4, DayClock.weekday(0)) // jueves
        assertEquals(6, DayClock.weekday(19_000))
        assertEquals(DayClock.weekday(10), DayClock.weekday(17))
    }

    @Test fun sessionSeconds_areClamped() {
        assertEquals(90, SessionClock.seconds(0L, 90_000L))
        assertEquals(0, SessionClock.seconds(5_000L, 1_000L))
        assertEquals(SessionClock.MAX_SEGMENT_SECONDS, SessionClock.seconds(0L, 10 * 3_600_000L))
    }

    @Test fun add_accumulatesAndIgnoresNonPositive() {
        var log = UsageLog()
        log = log.add(100, 60).add(100, 30).add(100, 0).add(100, -5)
        assertEquals(90, log.seconds[100])
    }

    @Test fun add_keepsOnlyTheLast14Days() {
        val log = UsageLog().add(100, 60).add(110, 60).add(120, 60)
        assertFalse(log.seconds.containsKey(100))
        assertTrue(log.seconds.containsKey(110))
        assertTrue(log.seconds.containsKey(120))
        assertTrue(log.seconds.keys.all { it >= 120 - (UsageLog.KEEP_DAYS - 1) })
    }

    @Test fun minutes_roundToNearest() {
        val log = UsageLog(mapOf(1 to 29, 2 to 30, 3 to 90))
        assertEquals(0, log.minutes(1))
        assertEquals(1, log.minutes(2))
        assertEquals(2, log.minutes(3))
    }

    @Test fun summary_isOrientativeOnly() {
        val log = UsageLog(mapOf(100 to 600, 103 to 1200, 106 to 120))
        val s = log.summary(106)
        assertEquals(2, s.todayMinutes)
        assertEquals(3, s.daysActive)
        assertEquals(7, s.last7Minutes.size)
        assertEquals(10, s.last7Minutes[0]) // dia 100 = hace 6 dias, el mas antiguo primero
        assertEquals((((600 + 1200 + 120) / 3) + 30) / 60, s.avgActiveMinutes)
        assertFalse(s.suggestBreak)
    }

    @Test fun summary_suggestsBreakOnlyAsAHint() {
        val s = UsageLog(mapOf(50 to UsageLog.BREAK_SUGGESTION_MINUTES * 60)).summary(50)
        assertTrue(s.suggestBreak)
        assertEquals(0, UsageLog().summary(50).avgActiveMinutes)
    }

    @Test fun codec_roundTrip_andToleratesCorruption() {
        val log = UsageLog(mapOf(10 to 120, 11 to 45))
        assertEquals(log, UsageCodec.decode(UsageCodec.encode(log)))
        assertEquals(UsageLog(), UsageCodec.decode(null))
        assertEquals(UsageLog(mapOf(7 to 5)), UsageCodec.decode("x;7=5;8=-3;9=a;10"))
    }
}
