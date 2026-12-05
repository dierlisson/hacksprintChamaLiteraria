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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g6hacksprint.chamaliteraria.ui.theme.ChamaLiterariaTheme

@Composable
fun PesquisaScreen() {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Todos") }

    val books = filterBooks(SampleBooks, query, category)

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

        CategoryPills(
            categories = BookCategories,
            selected = category,
            onSelect = { category = it }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Sugestões para você",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (books.size == 1) "1 livro" else "${books.size} livros",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (books.isEmpty()) {
            Text(
                text = "Nenhum livro encontrado. Tente outro título ou autor.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        books.forEach { book ->
            LivroCard(
                titulo = book.title,
                autor = book.author,
                paginas = "${book.pages} págs",
                categoria = book.category
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PesquisaScreenPreview() {
    ChamaLiterariaTheme { PesquisaScreen() }
}
