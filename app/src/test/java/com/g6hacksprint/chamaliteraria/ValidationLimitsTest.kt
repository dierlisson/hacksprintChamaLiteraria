package com.g6hacksprint.chamaliteraria

import com.g6hacksprint.chamaliteraria.domain.validateNewBook
import com.g6hacksprint.chamaliteraria.domain.validateNewPage
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Valores exatamente nos limites do cadastro e do registro de leitura. */
class ValidationLimitsTest {

    @Test
    fun totalDePaginas_limites() {
        assertNull(validateNewBook("Livro", 1, 1))
        assertNull(validateNewBook("Livro", 10_000, 10))
        assertNotNull(validateNewBook("Livro", 10_001, 10))
        assertNotNull(validateNewBook("Livro", -1, 1))
    }

    @Test
    fun metaDiaria_limites() {
        assertNull(validateNewBook("Livro", 100, 100))
        assertNotNull(validateNewBook("Livro", 100, null))
        assertNotNull(validateNewBook("Livro", 100, -5))
    }

    @Test
    fun novaPagina_limites() {
        assertNull(validateNewPage(1, 0, 100))
        assertNull(validateNewPage(100, 99, 100))
        assertNotNull(validateNewPage(0, 0, 100))
        assertNotNull(validateNewPage(-1, 0, 100))
        assertNotNull(validateNewPage(101, 100, 100))
    }
}
