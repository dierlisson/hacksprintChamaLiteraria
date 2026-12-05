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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g6hacksprint.chamaliteraria.data.Book
import com.g6hacksprint.chamaliteraria.domain.ReadingStats
import com.g6hacksprint.chamaliteraria.ui.components.BookProgressBar
import com.g6hacksprint.chamaliteraria.ui.components.PaperCard
import com.g6hacksprint.chamaliteraria.ui.components.Pill
import com.g6hacksprint.chamaliteraria.ui.shortLabel
import com.g6hacksprint.chamaliteraria.ui.theme.ChamaLiterariaTheme
import java.time.LocalDate
import java.time.LocalDate as Date

private enum class LibraryFilter { ALL, READING, FINISHED }

/** Lista de livros cadastrados, com busca por título/autor e filtros Todos, Lendo e Concluídos. */
@Composable
fun BibliotecaScreen(
    books: List<Book>,
    onOpenBook: (bookId: Long) -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now()
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(LibraryFilter.ALL.name) }
    val selected = LibraryFilter.valueOf(filter)

    val readingCount = books.count { !it.isFinished }
    val finishedCount = books.count { it.isFinished }
    val labels = mapOf(
        LibraryFilter.ALL to "Todos (${books.size})",
        LibraryFilter.READING to "Lendo ($readingCount)",
        LibraryFilter.FINISHED to "Concluídos ($finishedCount)"
    )

    val visible = books.filter { book ->
        val matchesFilter = when (selected) {
            LibraryFilter.ALL -> true
            LibraryFilter.READING -> !book.isFinished
            LibraryFilter.FINISHED -> book.isFinished
        }
        val text = query.trim()
        matchesFilter && (text.isEmpty() ||
                book.title.contains(text, ignoreCase = true) ||
                book.author.contains(text, ignoreCase = true))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BookSearchField(value = query, onValueChange = { query = it })

        CategoryPills(
            categories = labels.values.toList(),
            selected = labels.getValue(selected),
            onSelect = { label -> filter = labels.entries.first { it.value == label }.key.name }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Sua biblioteca",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (visible.size == 1) "1 livro" else "${visible.size} livros",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (visible.isEmpty()) {
            Text(
                text = if (books.isEmpty()) "Nenhum livro cadastrado ainda. Toque em \"Novo livro\" para começar."
                else "Nenhum livro encontrado com esse filtro.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        visible.forEach { book ->
            LibraryBookCard(book = book, today = today, onClick = { onOpenBook(book.id) })
        }
    }
}

@Composable
private fun LibraryBookCard(book: Book, today: Date, onClick: () -> Unit) {
    val finished = book.isFinished
    val forecast = ReadingStats.finishDate(book, today)
    PaperCard(onClick = if (finished) null else onClick) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = book.author.ifBlank { "Autor não informado" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                when {
                    finished -> Pill(
                        "Concluído",
                        container = MaterialTheme.colorScheme.tertiaryContainer,
                        content = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    forecast != null -> Pill(forecast.shortLabel())
                }
            }
            BookProgressBar(
                progress = book.currentPage.toFloat() / book.totalPages.coerceAtLeast(1),
                color = if (finished) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${book.currentPage} de ${book.totalPages} págs",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (finished) "Finalizado em ${LocalDate.ofEpochDay(book.finishedEpochDay!!).shortLabel()}"
                    else "Meta: ${book.dailyGoal} págs/dia",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BibliotecaPreview() {
    val today = LocalDate.of(2026, 12, 3)
    val books = listOf(
        Book(id = 1, title = "A Metamorfose", author = "Franz Kafka", totalPages = 100, currentPage = 45),
        Book(id = 2, title = "Dom Casmurro", author = "Machado de Assis", totalPages = 256, currentPage = 120, dailyGoal = 5),
        Book(
            id = 3, title = "O Pequeno Príncipe", author = "Antoine de Saint-Exupéry", totalPages = 96,
            currentPage = 96, finishedEpochDay = LocalDate.of(2026, 11, 28).toEpochDay()
        )
    )
    ChamaLiterariaTheme { BibliotecaScreen(books = books, onOpenBook = {}, today = today) }
}