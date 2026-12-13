package com.g6hacksprint.chamaliteraria.ui

import java.time.LocalDate

private val MonthAbbreviations =
    listOf("jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez")

/** Data curta no estilo do design system, por exemplo "20 dez". */
fun LocalDate.shortLabel(): String = "$dayOfMonth ${MonthAbbreviations[monthValue - 1]}"

/** "1 página" / "55 páginas", para concordar o plural. */
fun pagesLabel(count: Int): String = if (count == 1) "1 pág" else "$count págs"
/** "1 dia seguido" / "3 dias seguidos". */
fun daysLabel(count: Int): String = if (count == 1) "1 dia seguido" else "$count dias seguidos"
