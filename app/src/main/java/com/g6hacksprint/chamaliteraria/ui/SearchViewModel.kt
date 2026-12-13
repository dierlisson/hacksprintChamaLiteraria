package com.g6hacksprint.chamaliteraria.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.g6hacksprint.chamaliteraria.BuildConfig
import com.g6hacksprint.chamaliteraria.data.remote.GoogleBooksClient
import com.g6hacksprint.chamaliteraria.data.remote.SearchOutcome
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Guarda a busca para ela continuar na tela ao voltar do cadastro ou girar o aparelho. */
class SearchViewModel : ViewModel() {
    private val client = GoogleBooksClient(apiKey = BuildConfig.BOOKS_API_KEY)
    private var job: Job? = null

    var query by mutableStateOf("")
    var searchedQuery by mutableStateOf("")
        private set
    var outcome by mutableStateOf<SearchOutcome?>(null)
        private set
    var loading by mutableStateOf(false)
        private set

    fun search() {
        val text = query.trim()
        if (text.isEmpty()) return
        job?.cancel()
        searchedQuery = text
        outcome = null
        loading = true
        job = viewModelScope.launch {
            outcome = client.search(text)
            loading = false
        }
    }

    fun clear() {
        job?.cancel()
        query = ""
        searchedQuery = ""
        outcome = null
        loading = false
    }
}
