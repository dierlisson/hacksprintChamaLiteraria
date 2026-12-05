package com.g6hacksprint.chamaliteraria

import com.g6hacksprint.chamaliteraria.data.Book
import com.g6hacksprint.chamaliteraria.data.ReadingLog
import com.g6hacksprint.chamaliteraria.domain.ReadingStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Previsão de término (D5) e Chama (D6): cenário oficial da demonstração e casos de borda. */
class ForecastAndFlameTest {

    // Demonstração: 14/12/2026, livro de 100 páginas, meta de 10 por dia, 20 páginas já lidas.
    private val demoDay = LocalDate.of(2026, 12, 14)

    private fun log(day: LocalDate, pages: Int, bookId: Long = 1) =
        ReadingLog(bookId = bookId, epochDay = day.toEpochDay(), pages = pages, pageAfter = pages)

    private fun book(total: Int, current: Int, goal: Int, finished: Boolean = false) = Book(
        title = "Livro", author = "Autor", totalPages = total, currentPage = current,
        dailyGoal = goal, finishedEpochDay = if (finished) demoDay.toEpochDay() else null
    )

    // ---- Previsão de término ----

    @Test
    fun cenarioOficial_25PaginasTerminamEm20Dez() {
        // 20 + 25 = 45 páginas (45%), restam 55: 6 dias a partir de hoje.
        val after = book(total = 100, current = 45, goal = 10)
        assertEquals(45, after.percent)
        assertEquals(55, after.remainingPages)
        assertEquals(6, ReadingStats.daysToFinish(after.remainingPages, after.dailyGoal))
        assertEquals(LocalDate.of(2026, 12, 20), ReadingStats.finishDate(after, demoDay))
    }

    @Test
    fun cenarioOficial_3PaginasTerminamEm22Dez() {
        val after = book(total = 100, current = 23, goal = 10)
        assertEquals(LocalDate.of(2026, 12, 22), ReadingStats.finishDate(after, demoDay))
    }

    @Test
    fun finishDateAtPage_bateComOCenarioOficial() {
        assertEquals(LocalDate.of(2026, 12, 20), ReadingStats.finishDateAtPage(100, 45, 10, demoDay))
        assertEquals(LocalDate.of(2026, 12, 22), ReadingStats.finishDateAtPage(100, 23, 10, demoDay))
    }

    @Test
    fun livroConcluido_naoTemPrevisao() {
        assertNull(ReadingStats.finishDate(book(total = 96, current = 96, goal = 10, finished = true), demoDay))
    }

    @Test
    fun metaMaiorQueORestante_terminaEmUmDia() {
        assertEquals(1, ReadingStats.daysToFinish(remainingPages = 7, dailyGoal = 25))
        assertEquals(demoDay.plusDays(1), ReadingStats.finishDate(book(100, 93, 25), demoDay))
    }

    @Test
    fun zeroPaginasRestantes_naoTemDiasNemData() {
        assertEquals(0, ReadingStats.daysToFinish(remainingPages = 0, dailyGoal = 10))
        assertNull(ReadingStats.finishDate(book(total = 100, current = 100, goal = 10), demoDay))
        assertEquals(demoDay, ReadingStats.finishDateAtPage(100, 100, 10, demoDay))
    }

    @Test
    fun metaZeroNaoDividePorZero() {
        assertEquals(5, ReadingStats.daysToFinish(remainingPages = 5, dailyGoal = 0))
    }

    // ---- Chama ----

    @Test
    fun tresMaisDuasPaginasEmLivrosDiferentes_acendemAChama() {
        val logs = listOf(log(demoDay, 3, bookId = 1), log(demoDay, 2, bookId = 2))
        assertTrue(ReadingStats.isFlameOn(logs, demoDay))
        assertEquals(1, ReadingStats.streak(logs, demoDay))
    }

    @Test
    fun virandoOMes_aSequenciaContinua() {
        val today = LocalDate.of(2026, 12, 2)
        val logs = listOf(log(LocalDate.of(2026, 11, 30), 10), log(LocalDate.of(2026, 12, 1), 10), log(today, 10))
        assertEquals(3, ReadingStats.streak(logs, today))
    }

    @Test
    fun virandoOAno_aSequenciaContinua() {
        val today = LocalDate.of(2027, 1, 1)
        val logs = listOf(log(LocalDate.of(2026, 12, 31), 6), log(today, 5))
        assertEquals(2, ReadingStats.streak(logs, today))
    }

    @Test
    fun diaSemLeitura_quebraASequencia() {
        val logs = listOf(log(demoDay, 10), log(demoDay.minusDays(2), 10), log(demoDay.minusDays(3), 10))
        assertEquals(1, ReadingStats.streak(logs, demoDay))
    }

    @Test
    fun variosRegistrosNoMesmoDia_contamUmaVezSo() {
        val logs = listOf(log(demoDay, 5), log(demoDay, 5), log(demoDay.minusDays(1), 5))
        assertEquals(2, ReadingStats.streak(logs, demoDay))
    }

    @Test
    fun listaDeDiasComChama_traDiasQueAtingemOMinimo() {
        val logs = listOf(log(demoDay, 5), log(demoDay.minusDays(1), 4))
        assertEquals(setOf(demoDay.toEpochDay()), ReadingStats.flameDays(logs).toSet())
        assertFalse(ReadingStats.isFlameOn(emptyList(), demoDay))
    }
}
