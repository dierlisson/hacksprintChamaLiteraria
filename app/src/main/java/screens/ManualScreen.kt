
package com.g6hacksprint.chamaliteraria.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
fun ManualScreen() {

    var modoRegistro by remember {
        mutableStateOf("Li páginas")
    }

    var paginas by remember {
        mutableStateOf("10")
    }

    val totalPaginas = 96
    val paginasAtuais = 45

    val quantidade = paginas.toIntOrNull() ?: 0

    val progresso = if (modoRegistro == "Li páginas") {
        (paginasAtuais + quantidade).coerceIn(0, totalPaginas)
    } else {
        quantidade.coerceIn(0, totalPaginas)
    }

    val percentual = progresso.toFloat() / totalPaginas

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

            Text(
                text = "Registrar leitura",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MarromEscuro
            )
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Livro selecionado
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Branco
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "LIVRO SELECIONADO",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MarromClaro
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "O Pequeno Príncipe",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MarromEscuro
                )

                Text(
                    text = "Antoine de Saint-Exupéry",
                    fontSize = 14.sp,
                    color = MarromClaro
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "Progresso atual",
                        fontSize = 13.sp,
                        color = MarromEscuro
                    )

                    Text(
                        text = "$paginasAtuais / $totalPaginas páginas",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Azul
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = {
                        paginasAtuais.toFloat() / totalPaginas
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = Azul,
                    trackColor = RosaClaro
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Modo de registro
        Text(
            text = "Como deseja registrar?",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = MarromEscuro
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            listOf(
                "Li páginas",
                "Parei na página"
            ).forEach { modo ->

                val selecionado = modoRegistro == modo

                Button(
                    onClick = {
                        modoRegistro = modo
                        paginas = "10"
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selecionado) {
                            Terracota
                        } else {
                            RosaClaro
                        },
                        contentColor = if (selecionado) {
                            Branco
                        } else {
                            MarromEscuro
                        }
                    )
                ) {
                    Text(
                        text = modo,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Campo de quantidade
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Branco
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = if (modoRegistro == "Li páginas") {
                        "Quantas páginas você leu?"
                    } else {
                        "Em qual página você parou?"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MarromEscuro
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = paginas,
                    onValueChange = { novoValor ->
                        if (novoValor.length <= 4 &&
                            (novoValor.isEmpty() ||
                                    novoValor.all { it.isDigit() })
                        ) {
                            paginas = novoValor
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    shape = RoundedCornerShape(14.dp),
                    suffix = {
                        Text(
                            text = "páginas",
                            color = MarromClaro
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Terracota,
                        unfocusedBorderColor = CremeEscuro
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Adicionar rapidamente",
                    fontSize = 13.sp,
                    color = MarromClaro
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {

                    listOf(5, 10, 25, 40).forEach { incremento ->

                        OutlinedButton(
                            onClick = {
                                val atual = paginas.toIntOrNull() ?: 0
                                paginas = (atual + incremento).toString()
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(
                                horizontal = 2.dp,
                                vertical = 8.dp
                            ),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Terracota
                            )
                        ) {
                            Text(
                                text = "+$incremento",
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Cartão de progresso
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = RosaClaro
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Seu ritmo de leitura",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MarromEscuro
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Continue assim! Você está avançando " +
                            "na sua jornada literária.",
                    fontSize = 13.sp,
                    color = MarromClaro
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "Novo progresso",
                        fontSize = 13.sp,
                        color = MarromEscuro
                    )

                    Text(
                        text = "${(percentual * 100).toInt()}%",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Azul
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { percentual },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = Azul,
                    trackColor = Branco
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$progresso de $totalPaginas páginas",
                    fontSize = 12.sp,
                    color = MarromClaro
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Botão salvar
        Button(
            onClick = {
                // Ação visual demonstrativa.
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Terracota
            )
        ) {

            Text(
                text = "Salvar progresso",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Branco
            )
        }

        Spacer(modifier = Modifier.height(15.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun ManualScreenPreview() {
    ChamaLiterariaTheme {
        ManualScreen()
    }
}