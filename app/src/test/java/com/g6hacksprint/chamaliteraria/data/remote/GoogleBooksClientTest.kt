package com.g6hacksprint.chamaliteraria.data.remote

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.UnknownHostException

class GoogleBooksClientTest {

    private val sample = """
        {"items":[
          {"id":"a1","volumeInfo":{"title":"Dom Casmurro","authors":["Machado de Assis","Outro"],
            "pageCount":256,"imageLinks":{"thumbnail":"http://books.google.com/capa.jpg"}}},
          {"id":"b2","volumeInfo":{"title":"Livro sem páginas"}},
          {"id":"c3","volumeInfo":{"authors":["Sem título"]}}
        ]}
    """.trimIndent()

    private fun search(query: String, load: (String) -> String) =
        runBlocking { GoogleBooksClient(load).search(query) }

    @Test
    fun parseia_titulo_autores_paginas_e_capa_https() {
        val results = GoogleBooksClient.parseVolumes(sample)
        assertEquals(2, results.size)
        assertEquals("Dom Casmurro", results[0].title)
        assertEquals("Machado de Assis, Outro", results[0].author)
        assertEquals(256, results[0].totalPages)
        assertEquals("https://books.google.com/capa.jpg", results[0].coverUrl)
    }

    @Test
    fun pageCount_ausente_vira_null_e_autor_padrao() {
        val book = GoogleBooksClient.parseVolumes(sample)[1]
        assertNull(book.totalPages)
        assertEquals("Autor desconhecido", book.author)
        assertNull(book.coverUrl)
    }

    @Test
    fun usa_smallThumbnail_e_tira_a_dobra_da_capa() {
        val json = """{"items":[{"id":"x","volumeInfo":{"title":"T",
            "imageLinks":{"smallThumbnail":"http://books.google.com/c?id=1&edge=curl&zoom=5"}}}]}"""
        assertEquals("https://books.google.com/c?id=1&zoom=5", GoogleBooksClient.parseVolumes(json)[0].coverUrl)
    }

    @Test
    fun resposta_sem_items_e_vazia() {
        assertTrue(GoogleBooksClient.parseVolumes("""{"totalItems":0}""").isEmpty())
    }

    @Test
    fun busca_em_branco_nao_chama_a_rede() {
        var chamou = false
        val out = search("   ") { chamou = true; "" }
        assertEquals(SearchOutcome.Empty, out)
        assertTrue(!chamou)
    }

    @Test
    fun sucesso_devolve_resultados() {
        val out = search("dom") { sample }
        assertTrue(out is SearchOutcome.Success)
        assertEquals(2, (out as SearchOutcome.Success).results.size)
    }

    @Test
    fun sem_resultados_devolve_empty() {
        assertEquals(SearchOutcome.Empty, search("zzz") { """{"totalItems":0}""" })
    }

    @Test
    fun sem_internet_devolve_noconnection() {
        assertEquals(SearchOutcome.NoConnection, search("dom") { throw UnknownHostException("sem rede") })
    }

    @Test
    fun http_429_devolve_mensagem_de_limite() {
        val out = search("dom") { throw HttpStatusException(429) }
        assertTrue(out is SearchOutcome.Failure && out.message.contains("limite de uso"))
    }

    @Test
    fun json_invalido_devolve_failure() {
        assertTrue(search("dom") { "isto nao e json" } is SearchOutcome.Failure)
    }

    @Test
    fun url_codifica_a_consulta() {
        val url = GoogleBooksClient.buildUrl("a viagem & cia", 20)
        assertTrue(url.contains("q=a+viagem+%26+cia"))
        assertTrue(url.contains("maxResults=20"))
    }
}
