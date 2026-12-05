package com.g6hacksprint.chamaliteraria.domain

import com.g6hacksprint.chamaliteraria.data.Book
import com.g6hacksprint.chamaliteraria.data.ReadingLog
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Mínimo de páginas lidas em um dia para manter a chama acesa. */
const val MIN_PAGES_FOR_FLAME = 5

/** Regras de negócio puras (sem Android), fáceis de testar. */
object ReadingStats {

    /** Total de páginas lidas por dia (epochDay), somando todos os livros. */
    fun pagesByDay(logs: List<ReadingLog>): Map<Long, Int> =
        logs.groupBy { it.epochDay }.mapValues { (_, dayLogs) -> dayLogs.sumOf { it.pages } }

    /** Dias que mantiveram a chama acesa (leitura mínima atingida). */
    fun flameDays(logs: List<ReadingLog>): Set<Long> =
        pagesByDay(logs).filterValues { it >= MIN_PAGES_FOR_FLAME }.keys

    /**
     * Dias seguidos com a chama acesa. Se hoje ainda não bateu o mínimo, a sequência
     * continua valendo a partir de ontem, para não zerar antes de o dia acabar.
     */
    fun streak(logs: List<ReadingLog>, today: LocalDate): Int {
        val days = flameDays(logs)
        var cursor = today.toEpochDay()
        if (cursor !in days) cursor -= 1
        var count = 0
        while (cursor in days) {
            count++
            cursor -= 1
        }
        return count
    }

    fun isFlameOn(logs: List<ReadingLog>, today: LocalDate): Boolean =
        today.toEpochDay() in flameDays(logs)

    /** Páginas lidas desde o domingo da semana atual até hoje. */
    fun pagesThisWeek(logs: List<ReadingLog>, today: LocalDate): Int {
        val sunday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)).toEpochDay()
        return logs.filter { it.epochDay in sunday..today.toEpochDay() }.sumOf { it.pages }
    }

    /** Dias de leitura que faltam: páginas restantes divididas pela meta diária, arredondado para cima. */
    fun daysToFinish(remainingPages: Int, dailyGoal: Int): Int {
        if (remainingPages <= 0) return 0
        val goal = dailyGoal.coerceAtLeast(1)
        return (remainingPages + goal - 1) / goal
    }

    /** Data prevista de término, ou null se o livro já foi concluído. */
    fun finishDate(book: Book, today: LocalDate): LocalDate? =
        if (book.isFinished || book.remainingPages == 0) null
        else today.plusDays(daysToFinish(book.remainingPages, book.dailyGoal).toLong())

    /** Previsão simulando que o leitor parou em [page]. */
    fun finishDateAtPage(totalPages: Int, page: Int, dailyGoal: Int, today: LocalDate): LocalDate =
        today.plusDays(daysToFinish((totalPages - page).coerceAtLeast(0), dailyGoal).toLong())
}