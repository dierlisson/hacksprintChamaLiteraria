package com.g6hacksprint.chamaliteraria.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g6hacksprint.chamaliteraria.data.remote.BookSearchResult
import com.g6hacksprint.chamaliteraria.data.remote.GoogleBooksClient
import com.g6hacksprint.chamaliteraria.data.remote.SearchOutcome
import com.g6hacksprint.chamaliteraria.ui.theme.ChamaLiterariaTheme
import kotlinx.coroutines.launch

@Composable
fun PesquisaScreen(
    onSelectBook: (BookSearchResult) -> Unit = {},
    onManualRegister: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    var outcome by remember { mutableStateOf<SearchOutcome?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val client = remember { GoogleBooksClient() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Pesquisar livros",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        BookSearchField(value = query, onValueChange = { query = it })
        Button(
            onClick = {
                scope.launch {
                    loading = true
                    outcome = null
                    outcome = client.search(query)
                    loading = false
                }
            },
            enabled = query.isNotBlank() && !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Buscar no Google Books")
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
                "Nenhum livro encontrado. Tente outro título ou autor.",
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
                        onClick = { onSelectBook(book) }
                    )
                }
            }
        }

        Button(onClick = onManualRegister, modifier = Modifier.fillMaxWidth()) {
            Text("Cadastrar manualmente")
        }
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Voltar")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PesquisaScreenPreview() {
    ChamaLiterariaTheme { PesquisaScreen() }
}

