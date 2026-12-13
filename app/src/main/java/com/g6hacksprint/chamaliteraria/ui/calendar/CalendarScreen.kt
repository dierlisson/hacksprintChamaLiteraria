package com.g6hacksprint.chamaliteraria.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g6hacksprint.chamaliteraria.data.Book
import com.g6hacksprint.chamaliteraria.data.ReadingLog
import com.g6hacksprint.chamaliteraria.domain.MIN_PAGES_FOR_FLAME
import com.g6hacksprint.chamaliteraria.domain.ReadingStats
import com.g6hacksprint.chamaliteraria.ui.components.PaperCard
import com.g6hacksprint.chamaliteraria.ui.components.Pill
import com.g6hacksprint.chamaliteraria.ui.components.StreakSummaryCard
import com.g6hacksprint.chamaliteraria.ui.pagesLabel
import com.g6hacksprint.chamaliteraria.ui.shortLabel
import com.g6hacksprint.chamaliteraria.ui.theme.ChamaLiterariaTheme
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val PtBr: Locale = Locale.forLanguageTag("pt-BR")

// Semana começando no domingo, como no modelo do Stitch.
private val WeekDayInitials = listOf("D", "S", "T", "Q", "Q", "S", "S")

private const val RECENT_LOGS_SHOWN = 5

/** Calendário mensal com a chama de cada dia, a previsão de término e os registros recentes. */
@Composable
fun CalendarScreen(
    books: List<Book>,
    logs: List<ReadingLog>,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now()
) {
    var monthIndex by rememberSaveable { mutableStateOf(YearMonth.from(today).let { it.year * 12 + it.monthValue - 1 }) }
    val currentMonth = YearMonth.of(monthIndex / 12, monthIndex % 12 + 1)

    val flameDays = ReadingStats.flameDays(logs)
    val readDays = ReadingStats.pagesByDay(logs).keys
    val readingNow = books.firstOrNull { !it.isFinished }
    val forecast = readingNow?.let { ReadingStats.finishDate(it, today) }
    val titles = books.associate { it.id to it.title }

    val days = buildMonthDays(currentMonth, readDays, flameDays, forecast)
    val monthName = currentMonth.month.getDisplayName(TextStyle.FULL, PtBr)
        .replaceFirstChar { it.titlecase(PtBr) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        StreakSummaryCard(
            streakDays = ReadingStats.streak(logs, today),
            pagesThisWeek = ReadingStats.pagesThisWeek(logs, today),
            flameOn = ReadingStats.isFlameOn(logs, today)
        )

        PaperCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { monthIndex -= 1 }) {
                        Text(
                            "‹",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.semantics { contentDescription = "Mês anterior" }
                        )
                    }
                    Text(
                        text = "$monthName ${currentMonth.year}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = { monthIndex += 1 }) {
                        Text(
                            "›",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.semantics { contentDescription = "Próximo mês" }
                        )
                    }
                }
                CalendarLegend()
                Spacer(Modifier.height(8.dp))
                WeekDaysHeader()
                Spacer(Modifier.height(4.dp))
                days.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        week.forEach { day ->
                            DayCell(
                                day = day,
                                isToday = day != null && currentMonth.atDay(day.day) == today,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        // Completa a última semana para manter as colunas alinhadas.
                        repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                    }
                    Spacer(Modifier.height(4.dp))
                }
                if (readingNow != null && forecast != null) {
                    FinishForecastRow(bookTitle = readingNow.title, dateLabel = forecast.shortLabel())
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Registros recentes",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (logs.isEmpty()) {
                Text(
                    text = "Nenhuma leitura registrada ainda. Registre sua primeira leitura para acender a chama.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            logs.take(RECENT_LOGS_SHOWN).forEach { log ->
                RecentReadingCard(
                    whenLabel = whenLabel(LocalDate.ofEpochDay(log.epochDay), today),
                    book = titles[log.bookId] ?: "Livro removido",
                    pages = log.pages
                )
            }
        }
    }
}

private fun whenLabel(date: LocalDate, today: LocalDate): String = when (date) {
    today -> "Hoje • ${date.shortLabel()}"
    today.minusDays(1) -> "Ontem • ${date.shortLabel()}"
    else -> date.shortLabel()
}

/** Explica cada marcação usada nos dias. */
@Composable
private fun CalendarLegend() {
    val colors = MaterialTheme.colorScheme
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        LegendItem("Chama ativa", Modifier.background(colors.primary, CircleShape))
        LegendItem(
            "Menos de $MIN_PAGES_FOR_FLAME págs",
            Modifier.background(colors.primaryContainer.copy(alpha = 0.25f), CircleShape)
        )
        LegendItem("Previsão de término", Modifier.background(colors.secondaryContainer, CircleShape))
        LegendItem("Hoje", Modifier.border(2.dp, colors.secondary, CircleShape))
    }
}

@Composable
private fun LegendItem(label: String, marker: Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(Modifier.size(12.dp).then(marker))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WeekDaysHeader() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        WeekDayInitials.forEach { initial ->
            Text(
                text = initial,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DayCell(day: CalendarDay?, isToday: Boolean, modifier: Modifier = Modifier) {
    if (day == null) {
        Spacer(modifier.aspectRatio(1f))
        return
    }
    val colors = MaterialTheme.colorScheme
    val (background, textColor) = when {
        day.isFlameOn -> colors.primary to colors.onPrimary
        day.isEstimatedFinish -> colors.secondaryContainer to colors.onSecondaryContainer
        day.isRead -> colors.primaryContainer.copy(alpha = 0.25f) to colors.onSurface
        else -> Color.Transparent to colors.onSurfaceVariant
    }
    val description = buildString {
        append("Dia ${day.day}")
        if (day.isFlameOn) append(", chama acesa")
        else if (day.isRead) append(", leitura abaixo do mínimo")
        if (day.isEstimatedFinish) append(", previsão de término")
        if (isToday) append(", hoje")
    }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .then(
                if (isToday) Modifier.border(2.dp, colors.secondary, RoundedCornerShape(12.dp))
                else Modifier
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.day.toString(),
            color = textColor,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
private fun FinishForecastRow(bookTitle: String, dateLabel: String) {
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
                text = "Previsão de término: $bookTitle",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RecentReadingCard(whenLabel: String, book: String, pages: Int) {
    PaperCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = whenLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = book,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Pill(
                text = "+${pagesLabel(pages)}",
                container = MaterialTheme.colorScheme.surfaceContainer,
                content = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CalendarScreenPreview() {
    val today = LocalDate.of(2026, 12, 3)
    val book = Book(id = 1, title = "A Metamorfose", author = "Franz Kafka", totalPages = 100, currentPage = 45)
    val logs = listOf(
        ReadingLog(id = 2, bookId = 1, epochDay = today.toEpochDay(), pages = 25, pageAfter = 45),
        ReadingLog(id = 1, bookId = 1, epochDay = today.minusDays(1).toEpochDay(), pages = 12, pageAfter = 20)
    )
    ChamaLiterariaTheme { CalendarScreen(books = listOf(book), logs = logs, today = today) }
}
