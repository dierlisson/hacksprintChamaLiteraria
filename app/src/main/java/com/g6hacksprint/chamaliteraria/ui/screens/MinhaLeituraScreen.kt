package com.g6hacksprint.chamaliteraria.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g6hacksprint.chamaliteraria.data.Book
import com.g6hacksprint.chamaliteraria.data.ReadingLog
import com.g6hacksprint.chamaliteraria.domain.ReadingStats
import com.g6hacksprint.chamaliteraria.ui.components.BookProgressBar
import com.g6hacksprint.chamaliteraria.ui.components.PaperCard
import com.g6hacksprint.chamaliteraria.ui.components.Pill
import com.g6hacksprint.chamaliteraria.ui.components.StreakSummaryCard
import com.g6hacksprint.chamaliteraria.ui.pagesLabel
import com.g6hacksprint.chamaliteraria.ui.shortLabel
import com.g6hacksprint.chamaliteraria.ui.theme.ChamaLiterariaTheme
import java.time.LocalDate
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp

/** Tela inicial: chama do dia, livro em leitura e o restante da estante. */
@Composable
fun MinhaLeituraScreen(
    books: List<Book>,
    logs: List<ReadingLog>,
    onRegister: (bookId: Long) -> Unit,
    onNewBook: () -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now()
) {
    // A lista chega ordenada pela última alteração: o primeiro não concluído é o "Lendo agora".
    val inProgress = books.filter { !it.isFinished }
    val readingNow = inProgress.firstOrNull()
    val shelf = inProgress.drop(1)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        StreakSummaryCard(
            streakDays = ReadingStats.streak(logs, today),
            pagesThisWeek = ReadingStats.pagesThisWeek(logs, today),
            flameOn = ReadingStats.isFlameOn(logs, today)
        )

        if (readingNow == null) {
            EmptyReadingCard(hasBooks = books.isNotEmpty(), onNewBook = onNewBook)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lendo agora",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Meta: ${readingNow.dailyGoal} págs/dia",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ReadingNowCard(
                    book = readingNow,
                    forecast = ReadingStats.finishDate(readingNow, today),
                    onRegister = { onRegister(readingNow.id) }
                )
            }
        }

        if (shelf.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Na sua estante",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (shelf.size == 1) "1 livro" else "${shelf.size} livros",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                shelf.forEach { book -> ShelfBookCard(book, onClick = { onRegister(book.id) }) }
            }
        }
    }
}

@Composable
private fun ReadingNowCard(book: Book, forecast: LocalDate?, onRegister: () -> Unit) {
    PaperCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                /** Inicial do livro em leitura atual em formato de capinha.*/
                BookInitialBadge(title = book.title, width = 44.dp, height = 62.dp)
                Spacer(modifier = Modifier.width(12.dp))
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
                Pill("${book.percent}%")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "${book.currentPage} de ${book.totalPages} páginas",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Faltam ${pagesLabel(book.remainingPages)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            BookProgressBar(progress = book.currentPage.toFloat() / book.totalPages.coerceAtLeast(1))
            if (forecast != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Previsão de término",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = forecast.shortLabel(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
            Button(
                onClick = onRegister,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Registrar leitura", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun ShelfBookCard(book: Book, onClick: () -> Unit) {
    PaperCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            /** Versão menor em formato de capinha para não esticar o card da estante.*/
            BookInitialBadge(title = book.title, width = 36.dp, height = 50.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${book.author.ifBlank { "Autor não informado" }} · ${book.currentPage} de ${book.totalPages} págs",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${book.percent}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
// Retângulo vertical com a inicial do título para lembrar uma capa de livro.
@Composable
private fun BookInitialBadge(
    title: String,
    width: Dp,
    height: Dp
) {
    val initial = title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun EmptyReadingCard(hasBooks: Boolean, onNewBook: () -> Unit) {
    PaperCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = if (hasBooks) "Parabéns, você concluiu todos os seus livros!" else "Sua Estante Está Vazia!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (hasBooks) "Cadastre o próximo livro para manter a chama acesa e dar sequência ao seu progresso."
                else "Hora de acender sua primeira chama! Cadastre um livro e defina sua meta diária para acompanhar o seu progresso.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onNewBook,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cadastrar livro", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MinhaLeituraPreview() {
    val today = LocalDate.of(2026, 12, 3)
    val books = listOf(
        Book(id = 1, title = "A Metamorfose", author = "Franz Kafka", totalPages = 100, currentPage = 45),
        Book(id = 2, title = "Dom Casmurro", author = "Machado de Assis", totalPages = 256, currentPage = 120, dailyGoal = 5)
    )
    val logs = listOf(ReadingLog(id = 1, bookId = 1, epochDay = today.toEpochDay(), pages = 25, pageAfter = 45))
    ChamaLiterariaTheme {
        MinhaLeituraScreen(books = books, logs = logs, onRegister = {}, onNewBook = {}, today = today)
    }
}