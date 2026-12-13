package com.g6hacksprint.chamaliteraria.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.g6hacksprint.chamaliteraria.ui.theme.ChamaLiterariaTheme
import com.g6hacksprint.chamaliteraria.ui.theme.FlameAmber
import com.g6hacksprint.chamaliteraria.domain.MIN_PAGES_FOR_FLAME
import com.g6hacksprint.chamaliteraria.domain.ReadingStats
import com.g6hacksprint.chamaliteraria.domain.validateNewPage
import com.g6hacksprint.chamaliteraria.ui.shortLabel
import com.g6hacksprint.chamaliteraria.ui.daysLabel
import java.time.LocalDate

private enum class RegisterMode(val label: String, val fieldLabel: String) {
    PAGES_READ("Li páginas", "Quantas páginas você leu hoje?"),
    STOPPED_AT("Parei na página", "Em qual página você parou?")
}

/**
 * Tela "Registrar leitura". [startPage] é a página atual do livro; [onSave] recebe a nova página.
 * [errorMessage] mostra um erro de validação devolvido ao salvar.
 */
@Composable
fun ManualScreen(
    bookTitle: String,
    totalPages: Int,
    startPage: Int,
    dailyGoal: Int,
    currentStreak: Int,
    flameAlreadyOnToday: Boolean,
    errorMessage: String?,
    onSave: (newPage: Int) -> Unit,
    onBack: () -> Unit,
    today: LocalDate = LocalDate.now()
) {
    var mode by rememberSaveable { mutableStateOf(RegisterMode.PAGES_READ) }
    var input by rememberSaveable { mutableStateOf("") }

    val quantity = input.toIntOrNull() ?: 0
    val typedPage = when (mode) {
        RegisterMode.PAGES_READ -> startPage + quantity
        RegisterMode.STOPPED_AT -> quantity
    }
    val inputError = if (input.isEmpty()) null else validateNewPage(typedPage, startPage, totalPages)
    // Com valor inválido, o cartão de impacto continua mostrando a situação atual.
    val newPage = if (input.isEmpty() || inputError != null) startPage else typedPage
    val pagesReadToday = (newPage - startPage).coerceAtLeast(0)
    val percent = newPage * 100 / totalPages
    val keepsFlame = flameAlreadyOnToday || pagesReadToday >= MIN_PAGES_FOR_FLAME
    val newForecast = ReadingStats.finishDateAtPage(totalPages, newPage, dailyGoal, today)
    val oldForecast = ReadingStats.finishDateAtPage(totalPages, startPage, dailyGoal, today)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.navigationBarsPadding(),
                tonalElevation = 0.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Button(
                    onClick = { onSave(newPage) },
                    enabled = pagesReadToday > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Salvar progresso", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(44.dp)
                            .semantics { contentDescription = "Voltar" }
                    ) {
                        Text("←", style = MaterialTheme.typography.titleLarge)
                    }
                }
                Column(modifier = Modifier.padding(start = 16.dp)) {
                    Text(
                        text = "Registrar leitura",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$bookTitle · Pág. $startPage de $totalPages",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Como você prefere registrar?",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ModeSelector(
                selected = mode,
                onSelect = {
                    mode = it
                    input = ""
                }
            )

            ElevatedSection {
                Text(
                    text = mode.fieldLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = { value ->
                        if (value.length <= 4 && value.all { it.isDigit() }) input = value
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.headlineLarge,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Mínimo de $MIN_PAGES_FOR_FLAME páginas para manter a chama acesa.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val shownError = inputError ?: errorMessage
                if (shownError != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = shownError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (mode == RegisterMode.PAGES_READ) {
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 10, 25, 40).forEach { step ->
                            QuickAddChip(
                                text = "+$step págs",
                                highlighted = quantity == step,
                                onClick = { input = (quantity + step).coerceAtMost(9999).toString() }
                            )
                        }
                    }
                }
            }

            ElevatedSection {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Impacto no seu ritmo",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = "Atualizado",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ImpactTile(
                        modifier = Modifier.weight(1f),
                        label = "Novo progresso",
                        value = "$newPage de $totalPages",
                        valueIsSecondary = false,
                        detail = "$percent% concluído"
                    )
                    ImpactTile(
                        modifier = Modifier.weight(1f),
                        label = "Previsão",
                        value = newForecast.shortLabel(),
                        valueIsSecondary = true,
                        detail = "Antes: ${oldForecast.shortLabel()}"
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (keepsFlame) FlameAmber else MaterialTheme.colorScheme.outline)
                    )
                    Text(
                        text = if (keepsFlame) {
                            if (flameAlreadyOnToday) "Sua chama segue em ${daysLabel(currentStreak)}!"
                            else "Sua chama chega a ${daysLabel(currentStreak + 1)}!"
                        } else {
                            "Leia pelo menos $MIN_PAGES_FOR_FLAME páginas para manter a chama."
                        },
                        modifier = Modifier.padding(start = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeSelector(selected: RegisterMode, onSelect: (RegisterMode) -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            RegisterMode.entries.forEach { option ->
                val isSelected = option == selected
                Surface(
                    onClick = { onSelect(option) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.surfaceContainerLowest
                    else MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Text(
                        text = option.label,
                        modifier = Modifier.padding(vertical = 12.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAddChip(text: String, highlighted: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (highlighted) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (highlighted) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ImpactTile(
    label: String,
    value: String,
    valueIsSecondary: Boolean,
    detail: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = if (valueIsSecondary) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ElevatedSection(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) { content() }
    }
}

@Preview(showBackground = true)
@Composable
fun ManualScreenPreview() {
    ChamaLiterariaTheme {
        ManualScreen(
            bookTitle = "A Metamorfose",
            totalPages = 100,
            startPage = 20,
            dailyGoal = 10,
            currentStreak = 2,
            flameAlreadyOnToday = false,
            errorMessage = null,
            onSave = {},
            onBack = {}
        )
    }
}
