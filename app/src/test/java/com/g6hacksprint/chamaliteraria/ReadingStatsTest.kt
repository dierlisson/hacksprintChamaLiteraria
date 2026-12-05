package com.g6hacksprint.chamaliteraria

import com.g6hacksprint.chamaliteraria.data.Book
import com.g6hacksprint.chamaliteraria.data.ReadingLog
import com.g6hacksprint.chamaliteraria.domain.ReadingStats
import com.g6hacksprint.chamaliteraria.domain.validateNewBook
import com.g6hacksprint.chamaliteraria.domain.validateNewPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReadingStatsTest {
    // 3 dez 2026 é quinta-feira.
    private val today = LocalDate.of(2026, 12, 3)

    private fun log(day: LocalDate, pages: Int, bookId: Long = 1) =
        ReadingLog(bookId = bookId, epochDay = day.toEpochDay(), pages = pages, pageAfter = pages)

    @Test
    fun streak_countsConsecutiveDaysWithMinimumPages() {
        val logs = listOf(log(today, 25), log(today.minusDays(1), 12), log(today.minusDays(2), 5))
        assertEquals(3, ReadingStats.streak(logs, today))
    }

    @Test
    fun streak_ignoresDaysBelowMinimum() {
        val logs = listOf(log(today, 25), log(today.minusDays(1), 4), log(today.minusDays(2), 30))
        assertEquals(1, ReadingStats.streak(logs, today))
    }

    @Test
    fun streak_sumsPagesFromDifferentBooksInTheSameDay() {
        // Três páginas de um romance e duas de contos já acendem a chama.
        val logs = listOf(log(today, 3, bookId = 1), log(today, 2, bookId = 2))
        assertEquals(1, ReadingStats.streak(logs, today))
        assertTrue(ReadingStats.isFlameOn(logs, today))
    }

    @Test
    fun streak_keepsYesterdayStreakWhileTodayHasNoReading() {
        val logs = listOf(log(today.minusDays(1), 10), log(today.minusDays(2), 10))
        assertEquals(2, ReadingStats.streak(logs, today))
        assertFalse(ReadingStats.isFlameOn(logs, today))
    }

    @Test
    fun streak_isZeroAfterAMissedDay() {
        val logs = listOf(log(today.minusDays(2), 10))
        assertEquals(0, ReadingStats.streak(logs, today))
    }

    @Test
    fun pagesThisWeek_startsOnSunday() {
        val sunday = LocalDate.of(2026, 11, 29)
        val logs = listOf(log(sunday.minusDays(1), 99), log(sunday, 10), log(today, 25))
        assertEquals(35, ReadingStats.pagesThisWeek(logs, today))
    }

    @Test
    fun daysToFinish_roundsUp() {
        assertEquals(6, ReadingStats.daysToFinish(55, 10))
        assertEquals(0, ReadingStats.daysToFinish(0, 10))
        assertEquals(1, ReadingStats.daysToFinish(1, 10))
    }

    @Test
    fun finishDate_usesRemainingPagesAndGoal() {
        val book = Book(title = "A Metamorfose", author = "Franz Kafka", totalPages = 100, currentPage = 45, dailyGoal = 10)
        assertEquals(today.plusDays(6), ReadingStats.finishDate(book, today))
    }

    @Test
    fun finishDate_isNullForFinishedBook() {
        val book = Book(title = "X", author = "Y", totalPages = 96, currentPage = 96, finishedEpochDay = 1)
        assertNull(ReadingStats.finishDate(book, today))
    }

    @Test
    fun validateNewBook_acceptsValidData() {
        assertNull(validateNewBook("Dom Casmurro", 256, 5))
    }

    @Test
    fun validateNewBook_rejectsInvalidData() {
        assertNotNull(validateNewBook("  ", 256, 5))
        assertNotNull(validateNewBook("Livro", null, 5))
        assertNotNull(validateNewBook("Livro", 0, 5))
        assertNotNull(validateNewBook("Livro", 100, 0))
        assertNotNull(validateNewBook("Livro", 100, 101))
    }

    @Test
    fun validateNewPage_rejectsBackwardsAndBeyondTotal() {
        assertNull(validateNewPage(45, 20, 100))
        assertNotNull(validateNewPage(20, 20, 100))
        assertNotNull(validateNewPage(10, 20, 100))
        assertNotNull(validateNewPage(101, 20, 100))
    }
}