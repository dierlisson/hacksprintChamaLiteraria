package com.g6hacksprint.chamaliteraria

import com.g6hacksprint.chamaliteraria.data.Book
import com.g6hacksprint.chamaliteraria.data.ReadingLog
import com.g6hacksprint.chamaliteraria.domain.ReadingStats
import com.g6hacksprint.chamaliteraria.ui.calendar.buildMonthDays
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** Datas do calendário: grade do mês e virada de mês e de ano. */
class CalendarDatesTest {

    private fun log(day: LocalDate, pages: Int) =
        ReadingLog(bookId = 1, epochDay = day.toEpochDay(), pages = pages, pageAfter = pages)

    private fun grid(month: YearMonth, forecast: LocalDate? = null) =
        buildMonthDays(month, emptySet(), emptySet(), forecast)

    @Test
    fun dezembro2026_comecaNaTerca() {
        val days = grid(YearMonth.of(2026, 12))
        assertEquals(2, days.takeWhile { it == null }.size)
        assertEquals(31, days.filterNotNull().size)
    }

    @Test
    fun mesQueComecaNoDomingo_naoTemEspacos() {
        assertEquals(1, grid(YearMonth.of(2026, 11)).first()?.day)
    }

    @Test
    fun fevereiro_respeitaAnoBissexto() {
        assertEquals(28, grid(YearMonth.of(2027, 2)).filterNotNull().size)
        assertEquals(29, grid(YearMonth.of(2028, 2)).filterNotNull().size)
    }

    @Test
    fun marcasNaoVazamParaOutroMes() {
        val dec31 = LocalDate.of(2026, 12, 31)
        val read = setOf(dec31.toEpochDay())
        val december = buildMonthDays(YearMonth.of(2026, 12), read, read, null).filterNotNull()
        val january = buildMonthDays(YearMonth.of(2027, 1), read, read, null).filterNotNull()
        assertEquals(listOf(31), december.filter { it.isFlameOn }.map { it.day })
        assertTrue(january.none { it.isRead || it.isFlameOn })
    }

    @Test
    fun previsaoNoAnoSeguinte_apareceEmJaneiro() {
        val book = Book(title = "X", author = "Y", totalPages = 100, currentPage = 45, dailyGoal = 10)
        val forecast = ReadingStats.finishDate(book, LocalDate.of(2026, 12, 28))
        assertEquals(LocalDate.of(2027, 1, 3), forecast)
        val january = grid(YearMonth.of(2027, 1), forecast).filterNotNull()
        assertEquals(listOf(3), january.filter { it.isEstimatedFinish }.map { it.day })
    }

    @Test
    fun sequencia_atravessaViradaDeAno() {
        val today = LocalDate.of(2027, 1, 1)
        val logs = listOf(log(today, 10), log(today.minusDays(1), 5), log(today.minusDays(2), 7))
        assertEquals(3, ReadingStats.streak(logs, today))
    }

    @Test
    fun paginasDaSemana_atravessamViradaDeAno() {
        // 27 dez 2026 é domingo; 1º jan 2027 é sexta da mesma semana.
        val logs = listOf(
            log(LocalDate.of(2026, 12, 26), 99),
            log(LocalDate.of(2026, 12, 27), 10),
            log(LocalDate.of(2027, 1, 1), 5)
        )
        assertEquals(15, ReadingStats.pagesThisWeek(logs, LocalDate.of(2027, 1, 1)))
    }
}
