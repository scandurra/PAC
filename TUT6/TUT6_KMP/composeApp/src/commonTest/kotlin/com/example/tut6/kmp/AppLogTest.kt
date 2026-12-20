package com.example.tut6.kmp

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

/** Il log comune, provato senza piattaforma: un LogSink che raccoglie i messaggi in una lista. */
class AppLogTest {

    private class Entry(val level: LogLevel, val tag: String, val message: String, val error: Throwable?)

    private val entries = mutableListOf<Entry>()

    @BeforeTest
    fun collectMessages() {
        AppLog.minLevel = LogLevel.DEBUG
        AppLog.sink = LogSink { level, tag, message, error -> entries += Entry(level, tag, message, error) }
    }

    @AfterTest
    fun restore() {
        AppLog.sink = PlatformLogSink
        AppLog.minLevel = LogLevel.DEBUG
    }

    @Test
    fun theTagHasTheAppPrefixAndTheComponent() {
        AppLog.i("Permissions", "richiesta")

        val entry = entries.single()
        assertEquals("TUT6KMP.Permissions", entry.tag)
        assertEquals(LogLevel.INFO, entry.level)
        assertEquals("richiesta", entry.message)
    }

    @Test
    fun messagesBelowTheMinimumLevelAreDropped() {
        AppLog.minLevel = LogLevel.INFO

        AppLog.d("App", "dettaglio")
        AppLog.i("App", "evento")
        AppLog.e("App", "errore")

        assertEquals(listOf(LogLevel.INFO, LogLevel.ERROR), entries.map { it.level })
    }

    @Test
    fun anErrorTravelsWithTheMessage() {
        val problem = IllegalStateException("boom")

        AppLog.e("App", "fallito", problem)

        assertSame(problem, entries.single().error)
    }
}
