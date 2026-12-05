package com.g6hacksprint.chamaliteraria.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.chamaliteraria.ui.theme.Azul
import com.example.chamaliteraria.ui.theme.Branco
import com.example.chamaliteraria.ui.theme.ChamaLiterariaTheme
import com.example.chamaliteraria.ui.theme.CinzaTexto
import com.example.chamaliteraria.ui.theme.Creme
import com.example.chamaliteraria.ui.theme.CremeEscuro
import com.example.chamaliteraria.ui.theme.MarromClaro
import com.example.chamaliteraria.ui.theme.MarromEscuro
import com.example.chamaliteraria.ui.theme.RosaClaro
import com.example.chamaliteraria.ui.theme.Terracota
import com.g6hacksprint.chamaliteraria.ui.theme.*

@Composable
fun PesquisaScreen() {

    var pesquisa by remember { mutableStateOf("") }
    var categoriaSelecionada by remember {
        mutableStateOf("Todos")
    }

    val categorias = listOf(
        "Todos",
        "Romance",
        "Fantasia",
        "Ficção",
        "Suspense",
        "Terror"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Creme)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // Cabeçalho
        Text(
            text = "Chama Literária",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = MarromEscuro
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Encontre sua próxima leitura.",
            fontSize = 15.sp,
            color = MarromClaro
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Título da pesquisa
        Text(
            text = "Pesquisar livros",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = MarromEscuro
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Campo de pesquisa
        OutlinedTextField(
            value = pesquisa,
            onValueChange = { pesquisa = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Digite o título ou autor...")
            },
            trailingIcon = {
                Text(
                    text = "🔎",
                    fontSize = 20.sp
                )
            },
            shape = RoundedCornerShape(18.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Terracota,
                unfocusedBorderColor = CremeEscuro,
                focusedContainerColor = Branco,
                unfocusedContainerColor = Branco
            )
        )

        Spacer(modifier = Modifier.height(26.dp))

        // Categorias
        Text(
            text = "Categorias",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = MarromEscuro
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.horizontalScroll(
                rememberScrollState()
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categorias.forEach { categoria ->

                FilterChip(
                    selected = categoriaSelecionada == categoria,
                    onClick = {
                        categoriaSelecionada = categoria
                    },
                    label = {
                        Text(categoria)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Terracota,
                        selectedLabelColor = Branco,
                        containerColor = RosaClaro,
                        labelColor = MarromEscuro
                    ),
                    border = null
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Sugestões
        Text(
            text = "Sugestões para você",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = MarromEscuro
        )

        Spacer(modifier = Modifier.height(14.dp))

        LivroCard(
            titulo = "Dom Casmurro",
            autor = "Machado de Assis",
            paginas = "256 páginas",
            categoria = "Literatura brasileira"
        )

        Spacer(modifier = Modifier.height(12.dp))

        LivroCard(
            titulo = "A Metamorfose",
            autor = "Franz Kafka",
            paginas = "100 páginas",
            categoria = "Ficção"
        )

        Spacer(modifier = Modifier.height(12.dp))

        LivroCard(
            titulo = "O Pequeno Príncipe",
            autor = "Antoine de Saint-Exupéry",
            paginas = "96 páginas",
            categoria = "Fantasia"
        )
    }
}

// Componente visual reutilizável de livro
@Composable
fun LivroCard(
    titulo: String,
    autor: String,
    paginas: String,
    categoria: String
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Branco
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Espaço reservado para a capa
            Box(
                modifier = Modifier
                    .size(width = 65.dp, height = 90.dp)
                    .background(
                        RosaClaro,
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "📖",
                    fontSize = 28.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = titulo,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MarromEscuro
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = autor,
                    fontSize = 13.sp,
                    color = MarromClaro
                )

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = categoria,
                    fontSize = 12.sp,
                    color = Azul
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = paginas,
                    fontSize = 12.sp,
                    color = CinzaTexto
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PesquisaScreenPreview() {
    ChamaLiterariaTheme {
        PesquisaScreen()
    }
}