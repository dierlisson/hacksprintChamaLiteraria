package com.g6hacksprint.chamaliteraria.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g6hacksprint.chamaliteraria.data.remote.BookSearchResult
import com.g6hacksprint.chamaliteraria.ui.components.BackButton
import com.g6hacksprint.chamaliteraria.data.remote.SearchOutcome
import com.g6hacksprint.chamaliteraria.ui.theme.ChamaLiterariaTheme

@Composable
fun PesquisaScreen(
    query: String = "",
    searchedQuery: String = "",
    outcome: SearchOutcome? = null,
    loading: Boolean = false,
    onQueryChange: (String) -> Unit = {},
    onSearch: () -> Unit = {},
    onSelectBook: (BookSearchResult) -> Unit = {},
    onManualRegister: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current

    fun search() {
        focusManager.clearFocus()
        onSearch()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BackButton(onClick = onBack)
            Text(
                text = "Novo livro",
                modifier = Modifier.padding(start = 16.dp),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        BookSearchField(value = query, onValueChange = onQueryChange, onSearch = ::search)
        Button(
            onClick = ::search,
            enabled = query.isNotBlank() && !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Buscar no Google Books")
        }
        OutlinedButton(onClick = onManualRegister, modifier = Modifier.fillMaxWidth()) {
            Text("Cadastrar manualmente")
        }

        if (loading) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator()
                Text("  Buscando livros...", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else when (val result = outcome) {
            null -> Text(
                "Pesquise por título ou autor para encontrar livros.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SearchOutcome.Empty -> Text(
                "Nenhum livro encontrado para \"$searchedQuery\". Confira a grafia, tente outro título " +
                    "ou autor, ou toque em \"Cadastrar manualmente\".",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SearchOutcome.NoConnection -> Text(
                "Sem internet. Cadastre o livro manualmente.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            is SearchOutcome.Failure -> Text(
                result.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            is SearchOutcome.Success -> {
                Text(
                    text = if (result.results.size == 1) "1 livro encontrado" else "${result.results.size} livros encontrados",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                result.results.forEach { book ->
                    LivroCard(
                        titulo = book.title,
                        autor = book.author,
                        paginas = book.totalPages?.let { "$it págs" } ?: "Total de páginas não informado",
                        categoria = "Google Books",
                        onClick = { onSelectBook(book) },
                        capa = book.coverUrl
                    )
                }
            }
        }

    }
}

@Preview(showBackground = true)
@Composable
fun PesquisaScreenPreview() {
    ChamaLiterariaTheme { PesquisaScreen() }
}

