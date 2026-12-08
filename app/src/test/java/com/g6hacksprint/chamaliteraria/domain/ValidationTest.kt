package com.g6hacksprint.chamaliteraria.domain

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidationTest {
    @Test
    fun validateNewBook_rejectsEmptyTitle() {
        assertNotNull(validateNewBook("", 120, 10))
        assertNotNull(validateNewBook("   ", 120, 10))
    }

    @Test
    fun validateNewBook_rejectsZeroPages() {
        assertNotNull(validateNewBook("Livro", 0, 1))
    }

    @Test
    fun validateNewBook_rejectsMoreThanTenThousandPages() {
        assertNotNull(validateNewBook("Livro", 10001, 10))
        assertNull(validateNewBook("Livro", 10000, 10))
    }

    @Test
    fun validateNewBook_rejectsDailyGoalGreaterThanTotalPages() {
        assertNotNull(validateNewBook("Livro", 100, 101))
    }

    @Test
    fun validateNewPage_rejectsNegativePage() {
        assertNotNull(validateNewPage(-1, 0, 100))
    }
}

