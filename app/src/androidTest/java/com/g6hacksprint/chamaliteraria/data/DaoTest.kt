package com.g6hacksprint.chamaliteraria.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Teste instrumentado dos DAOs com um banco em memória (D8). */
@RunWith(AndroidJUnit4::class)
class DaoTest {
    private lateinit var db: AppDatabase

    @Before
    fun abreBanco() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun fechaBanco() = db.close()

    private fun livro(titulo: String, atualizadoEm: Long = 0) =
        Book(title = titulo, author = "Autor", totalPages = 100, updatedAt = atualizadoEm)

    @Test
    fun insereELeLivroPeloId() = runBlocking {
        val id = db.bookDao().insert(livro("Dom Casmurro"))
        assertEquals("Dom Casmurro", db.bookDao().findById(id)?.title)
        assertNull(db.bookDao().findById(id + 1))
    }

    @Test
    fun listaLivrosDoMaisRecenteParaOMaisAntigo() = runBlocking {
        db.bookDao().insert(livro("Antigo", atualizadoEm = 1))
        db.bookDao().insert(livro("Recente", atualizadoEm = 2))
        assertEquals(listOf("Recente", "Antigo"), db.bookDao().observeAll().first().map { it.title })
    }

    @Test
    fun atualizaOProgressoDoLivro() = runBlocking {
        val id = db.bookDao().insert(livro("A Metamorfose"))
        db.bookDao().update(db.bookDao().findById(id)!!.copy(currentPage = 45))
        assertEquals(45, db.bookDao().findById(id)?.currentPage)
    }

    @Test
    fun guardaRegistrosDeLeituraEmOrdemDecrescenteDeDia() = runBlocking {
        val id = db.bookDao().insert(livro("O Pequeno Príncipe"))
        db.readingLogDao().insert(ReadingLog(bookId = id, epochDay = 10, pages = 10, pageAfter = 10))
        db.readingLogDao().insert(ReadingLog(bookId = id, epochDay = 11, pages = 25, pageAfter = 35))
        assertEquals(listOf(11L, 10L), db.readingLogDao().observeAll().first().map { it.epochDay })
    }
}
