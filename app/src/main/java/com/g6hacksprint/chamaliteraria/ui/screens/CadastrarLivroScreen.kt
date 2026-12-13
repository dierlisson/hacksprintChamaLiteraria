package com.g6hacksprint.chamaliteraria.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g6hacksprint.chamaliteraria.domain.validateNewBook
import com.g6hacksprint.chamaliteraria.ui.components.BackButton
import com.g6hacksprint.chamaliteraria.ui.theme.ChamaLiterariaTheme

/** Cadastro manual de livro: título, autor, total de páginas e meta diária. Funciona offline. */
@Composable
fun CadastrarLivroScreen(
    onSave: (title: String, author: String, totalPages: Int, dailyGoal: Int) -> Unit,
    onBack: () -> Unit,
    initialTitle: String = "",
    initialAuthor: String = "",
    initialPages: Int? = null
) {
    var title by rememberSaveable { mutableStateOf(initialTitle) }
    var author by rememberSaveable { mutableStateOf(initialAuthor) }
    var totalPages by rememberSaveable { mutableStateOf(initialPages?.toString() ?: "") }
    // Livro escolhido na busca: título já vem preenchido.
    val fromSearch = initialTitle.isNotEmpty()
    var dailyGoal by rememberSaveable { mutableStateOf("10") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    fun submit() {
        val pages = totalPages.toIntOrNull()
        val goal = dailyGoal.toIntOrNull()
        val message = validateNewBook(title, pages, goal)
        if (message != null) {
            error = message
        } else {
            onSave(title.trim(), author.trim(), pages!!, goal!!)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.navigationBarsPadding(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Button(
                    onClick = ::submit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cadastrar livro", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BackButton(onClick = onBack)
                Text(
                    text = "Novo livro",
                    modifier = Modifier.padding(start = 16.dp),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            BookField(
                value = title,
                onValueChange = { title = it; error = null },
                label = "Título"
            )
            BookField(
                value = author,
                onValueChange = { author = it; error = null },
                label = "Autor (opcional)"
            )
            BookField(
                value = totalPages,
                onValueChange = { if (it.length <= 5 && it.all(Char::isDigit)) { totalPages = it; error = null } },
                label = "Total de páginas",
                numeric = true
            )
            if (fromSearch) {
                Text(
                    text = if (initialPages == null) {
                        "O Google Books não informou o total de páginas. Confira no seu livro e preencha."
                    } else {
                        "Dados do Google Books. Confira se o total de páginas é o da sua edição."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (initialPages == null) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            BookField(
                value = dailyGoal,
                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) { dailyGoal = it; error = null } },
                label = "Meta diária (páginas por dia)",
                numeric = true
            )

            if (error != null) {
                Text(
                    text = error!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun BookField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    numeric: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun CadastrarLivroPreview() {
    ChamaLiterariaTheme { CadastrarLivroScreen(onSave = { _, _, _, _ -> }, onBack = {}) }
}