package com.g6hacksprint.chamaliteraria.data

import androidx.room.withTransaction
import com.g6hacksprint.chamaliteraria.domain.validateNewPage
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class LibraryRepository(private val db: AppDatabase) {
    private val bookDao = db.bookDao()
    private val logDao = db.readingLogDao()

    val books: Flow<List<Book>> = bookDao.observeAll()
    val logs: Flow<List<ReadingLog>> = logDao.observeAll()

    suspend fun addBook(
        title: String,
        author: String,
        totalPages: Int,
        dailyGoal: Int,
        coverUrl: String? = null
    ): Long =
        bookDao.insert(
            Book(
                title = title.trim(),
                author = author.trim(),
                totalPages = totalPages,
                dailyGoal = dailyGoal,
                coverUrl = coverUrl,
                updatedAt = System.currentTimeMillis()
            )
        )

    /**
     * Salva uma leitura: cria o registro do dia e atualiza a página atual do livro.
     * Devolve a mensagem de erro, ou null se salvou.
     */
    suspend fun registerReading(bookId: Long, newPage: Int, today: LocalDate): String? =
        db.withTransaction {
            val book = bookDao.findById(bookId) ?: return@withTransaction "Livro não encontrado."
            validateNewPage(newPage, book.currentPage, book.totalPages)?.let { return@withTransaction it }
            logDao.insert(
                ReadingLog(
                    bookId = book.id,
                    epochDay = today.toEpochDay(),
                    pages = newPage - book.currentPage,
                    pageAfter = newPage
                )
            )
            bookDao.update(
                book.copy(
                    currentPage = newPage,
                    updatedAt = System.currentTimeMillis(),
                    finishedEpochDay = if (newPage >= book.totalPages) today.toEpochDay() else null
                )
            )
            null
        }
}