package com.g6hacksprint.chamaliteraria.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.g6hacksprint.chamaliteraria.ChamaLiterariaApp
import com.g6hacksprint.chamaliteraria.data.Book
import com.g6hacksprint.chamaliteraria.data.ReadingLog
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Estado da biblioteca e dos registros de leitura, lido do banco local (Room). */
class LibraryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as ChamaLiterariaApp).repository

    /** null enquanto o banco ainda está carregando. */
    val books: StateFlow<List<Book>?> =
        repository.books.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val logs: StateFlow<List<ReadingLog>> =
        repository.logs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addBook(
        title: String,
        author: String,
        totalPages: Int,
        dailyGoal: Int,
        coverUrl: String?,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            repository.addBook(title, author, totalPages, dailyGoal, coverUrl)
            onDone()
        }
    }

    /** [onResult] recebe a mensagem de erro, ou null se salvou. */
    fun registerReading(bookId: Long, newPage: Int, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            onResult(repository.registerReading(bookId, newPage, LocalDate.now()))
        }
    }
}