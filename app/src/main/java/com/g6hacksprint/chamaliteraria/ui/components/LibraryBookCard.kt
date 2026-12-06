package com.g6hacksprint.chamaliteraria.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.g6hacksprint.chamaliteraria.data.Book
import com.g6hacksprint.chamaliteraria.domain.ReadingStats
import com.g6hacksprint.chamaliteraria.ui.shortLabel
import java.time.LocalDate
import java.time.LocalDate as Date

/**
 * Cartão principal de livro da biblioteca.
 * Exibe à esquerda um destaque visual (quadradinho) com a primeira letra do título
 * em maiúsculo seguido das informações do livro,
 * barra de progresso, status de leitura ("Concluído" ou previsão) e meta/data final.
 */

@Composable
fun LibraryBookCard(
    book: Book,
    today: Date,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val finished = book.isFinished
    val forecast = ReadingStats.finishDate(book, today)
    val progress = book.currentPage.toFloat() / book.totalPages.coerceAtLeast(1)
    val initial = book.title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    PaperCard(
        modifier = modifier,
        onClick = if (finished) null else onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 56.dp, height = 78.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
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
                    progress = progress,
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
                        text = if (finished) {
                            "Finalizado em ${LocalDate.ofEpochDay(book.finishedEpochDay!!).shortLabel()}"
                        } else {
                            "Meta: ${book.dailyGoal} págs/dia"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}