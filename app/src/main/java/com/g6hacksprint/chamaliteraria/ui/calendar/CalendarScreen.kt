package com.g6hacksprint.chamaliteraria.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.g6hacksprint.chamaliteraria.ui.theme.ChamaLiterariaTheme
import com.g6hacksprint.chamaliteraria.ui.theme.FlameAmber
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val PtBr: Locale = Locale.forLanguageTag("pt-BR")

// Semana começando no domingo, como no modelo do Stitch.
private val WeekDayInitials = listOf("D", "S", "T", "Q", "Q", "S", "S")

// Dados de exemplo enquanto o registro de leituras (Room) não está ligado.
private val ReadDaysSample = listOf(1, 2, 3)
private const val EstimatedFinishDaySample = 20
private const val MinPagesPerDay = 5
private const val PagesThisWeekSample = 55

private data class RecentReading(val whenLabel: String, val book: String, val pages: Int)

private val RecentReadingsSample = listOf(
    RecentReading("Hoje • 3 dez", "A Metamorfose", 25),
    RecentReading("Ontem • 2 dez", "A Metamorfose", 12)
)

@Composable
fun CalendarScreen() {
    var currentMonth by remember { mutableStateOf(YearMonth.of(2026, 12)) }
    val today = LocalDate.now()

    // Domingo = 0. DayOfWeek.value vai de 1 (segunda) a 7 (domingo).
    val emptyDays = currentMonth.atDay(1).dayOfWeek.value % 7
    val days: List<CalendarDay?> =
        List(emptyDays) { null } + (1..currentMonth.lengthOfMonth()).map { day ->
            CalendarDay(
                day = day,
                isRead = day in ReadDaysSample,
                isFlameOn = day in ReadDaysSample,
                isEstimatedFinish = day == EstimatedFinishDaySample
            )
        }
    val monthName = currentMonth.month.getDisplayName(TextStyle.FULL, PtBr)
        .replaceFirstChar { it.titlecase(PtBr) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        StreakSummaryCard(streakDays = ReadDaysSample.size)

        CalendarCard(
            title = "$monthName ${currentMonth.year}",
            onPreviousMonth = { currentMonth = currentMonth.minusMonths(1) },
            onNextMonth = { currentMonth = currentMonth.plusMonths(1) }
        ) {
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
            FinishForecastRow(
                bookTitle = "A Metamorfose",
                dateLabel = "$EstimatedFinishDaySample dez"
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Registros recentes",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            RecentReadingsSample.forEach { RecentReadingCard(it) }
        }
    }
}

@Composable
private fun StreakSummaryCard(streakDays: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .semantics { contentDescription = "Chama acesa" },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(FlameAmber)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (streakDays == 1) "1 dia seguido" else "$streakDays dias seguidos",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$PagesThisWeekSample páginas lidas nesta semana",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "Mín. $MinPagesPerDay/dia",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun CalendarCard(
    title: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onPreviousMonth) {
                    Text(
                        "‹",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { contentDescription = "Mês anterior" }
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(onClick = onNextMonth) {
                    Text(
                        "›",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { contentDescription = "Próximo mês" }
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.align(Alignment.End)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Text(
                    text = "Chama ativa",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            content()
        }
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
        day.isFlameOn || day.isRead -> colors.primary to colors.onPrimary
        day.isEstimatedFinish -> colors.secondaryContainer to colors.onSecondaryContainer
        else -> Color.Transparent to colors.onSurfaceVariant
    }
    val description = buildString {
        append("Dia ${day.day}")
        if (day.isFlameOn) append(", chama acesa")
        else if (day.isRead) append(", lido")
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
private fun RecentReadingCard(reading: RecentReading) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = reading.whenLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = reading.book,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Text(
                    text = "+${reading.pages} págs",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CalendarScreenPreview() {
    ChamaLiterariaTheme { CalendarScreen() }
}
