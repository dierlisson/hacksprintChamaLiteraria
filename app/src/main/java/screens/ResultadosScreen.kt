
package com.g6hacksprint.chamaliteraria.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.chamaliteraria.ui.theme.Creme
import com.example.chamaliteraria.ui.theme.CremeEscuro
import com.example.chamaliteraria.ui.theme.MarromClaro
import com.example.chamaliteraria.ui.theme.MarromEscuro
import com.example.chamaliteraria.ui.theme.RosaClaro
import com.example.chamaliteraria.ui.theme.Terracota
import com.g6hacksprint.chamaliteraria.ui.theme.*

@Composable
fun ResultadosScreen() {

    var pesquisa by remember {
        mutableStateOf("Livros")
    }

    var filtroSelecionado by remember {
        mutableStateOf("Todos")
    }

    val filtros = listOf(
        "Todos",
        "Romance",
        "Fantasia",
        "Ficção"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Creme)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // Cabeçalho
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "‹",
                fontSize = 36.sp,
                color = MarromEscuro
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Resultados da pesquisa",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = MarromEscuro
                )

                Text(
                    text = "Chama Literária",
                    fontSize = 13.sp,
                    color = MarromClaro
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Campo de pesquisa
        OutlinedTextField(
            value = pesquisa,
            onValueChange = { pesquisa = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Pesquisar livros...")
            },
            trailingIcon = {
                Text(
                    text = "🔎",
                    fontSize = 20.sp
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Terracota,
                unfocusedBorderColor = CremeEscuro,
                focusedContainerColor = Branco,
                unfocusedContainerColor = Branco
            )
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Quantidade de resultados
        Text(
            text = "Livros encontrados",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MarromEscuro
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "12 livros encontrados",
            fontSize = 14.sp,
            color = MarromClaro
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Filtros
        Text(
            text = "Categorias",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = MarromEscuro
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filtros.forEach { filtro ->

                FilterChip(
                    selected = filtroSelecionado == filtro,
                    onClick = {
                        filtroSelecionado = filtro
                    },
                    label = {
                        Text(filtro)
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

        Spacer(modifier = Modifier.height(22.dp))

        // Ordenação
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Resultados",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MarromEscuro
            )

            Text(
                text = "Mais relevantes ↓",
                fontSize = 13.sp,
                color = Azul
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        // Lista de livros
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

        Spacer(modifier = Modifier.height(12.dp))

        LivroCard(
            titulo = "Orgulho e Preconceito",
            autor = "Jane Austen",
            paginas = "424 páginas",
            categoria = "Romance"
        )

        Spacer(modifier = Modifier.height(12.dp))

        LivroCard(
            titulo = "1984",
            autor = "George Orwell",
            paginas = "328 páginas",
            categoria = "Ficção"
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun ResultadosScreenPreview() {
    ChamaLiterariaTheme {
        ResultadosScreen()
    }
}
