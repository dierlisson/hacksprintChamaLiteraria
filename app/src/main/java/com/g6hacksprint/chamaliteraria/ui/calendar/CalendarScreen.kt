package com.g6hacksprint.chamaliteraria.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

// Cores do calendário
private val CalendarRed = Color(0xFFA8321B)
private val CalendarCream = Color(0xFFFFF5F0)
private val CalendarBrown = Color(0xFF30170F)
private val CalendarPeach = Color(0xFFF4E2D9)
private val CalendarBlue = Color(0xFF176084)

@Composable
fun CalendarScreen() {

    var currentMonth by remember {
        mutableStateOf(YearMonth.of(2026, 12))
    }

    val today = LocalDate.now()

    val emptyDays = currentMonth.atDay(1).dayOfWeek.value - 1

    val totalCells = emptyDays + currentMonth.lengthOfMonth()

    val weekRows = (totalCells + 6) / 7

    val days =
        List<CalendarDay?>(emptyDays) { null } + (1..currentMonth.lengthOfMonth()).map { day ->
            CalendarDay(
                day = day,
                isRead = day in listOf(1, 2, 3, 5, 6),
                isFlameOn = day in listOf(1, 2, 3),
                isEstimatedFinish = day == 25
            )
        }

    val readingStreak = calculateReadingStreak(
        days = days.filterNotNull(),
        today = today.dayOfMonth
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CalendarCream)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    currentMonth = currentMonth.minusMonths(1)
                }
            ) {
                Text("❮", color = CalendarRed)
            }

            Text(
                text = "${
                    currentMonth.month.getDisplayName(
                        TextStyle.FULL,
                        Locale.forLanguageTag("pt-BR")
                    )
                } ${currentMonth.year}",
                color = CalendarBrown,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            TextButton(
                onClick = {
                    currentMonth = currentMonth.plusMonths(1)
                }
            ) {
                Text("❯", color = CalendarRed)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("SEG", "TER", "QUA", "QUI", "SEX", "SÁB", "DOM")
                .forEach { weekDay ->
                    Text(
                        text = weekDay,
                        color = CalendarRed,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier
                .fillMaxWidth()
                .height((weekRows * 62).dp)
        ) {
            items(days) { day ->

                if (day != null) {

                    val isToday = day.day == today.dayOfMonth &&
                            currentMonth.monthValue == today.monthValue &&
                            currentMonth.year == today.year
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(45.dp)
                            .background(
                                color = CalendarPeach,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .border(
                                width = if (isToday) 2.dp else 0.dp,
                                color = if (isToday) CalendarRed else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                    ) {
                        Text(
                            text = day.day.toString(),
                            color = CalendarBrown
                        )

                        if (day.isFlameOn) {
                            Text("🔥")
                        } else if (day.isRead) {
                            Text("📖")
                        } else if (day.isEstimatedFinish) {
                            Text("🏁")
                        }
                    }
                }
            }
        }
        CalendarLegend()
        Text(
            text = if (readingStreak == 1) {
                "🔥1 dia consecutivo"
            }else{
                "🔥$readingStreak dias consecutivos"
            },
            color = CalendarBrown,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
fun CalendarLegend() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Text("📖 Lido", color = CalendarBrown)
        Text("🔥 Chama", color = CalendarRed)
        Text("🏁 Previsão", color = CalendarBlue)
    }
}

@Preview(showBackground = true)
@Composable
fun CalendarScreenPreview() {
    CalendarScreen()
}

