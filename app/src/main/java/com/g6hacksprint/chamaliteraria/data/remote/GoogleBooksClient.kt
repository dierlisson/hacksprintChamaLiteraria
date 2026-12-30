package com.g6hacksprint.chamaliteraria.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Um livro encontrado na busca do Google Books. [totalPages] é null quando a API não informa. */
data class BookSearchResult(
    val id: String,
    val title: String,
    val author: String,
    val totalPages: Int?,
    val coverUrl: String?
)

/** Resultado de uma busca, já traduzido para os estados que a tela precisa mostrar. */
sealed interface SearchOutcome {
    data class Success(val results: List<BookSearchResult>) : SearchOutcome

    /** Busca vazia ou sem nenhum livro encontrado. */
    data object Empty : SearchOutcome

    /** Sem internet ou servidor inacessível. O cadastro manual continua funcionando. */
    data object NoConnection : SearchOutcome

    /** Falha da API (limite de uso, resposta inválida etc.). [message] é amigável para o usuário. */
    data class Failure(val message: String) : SearchOutcome
}

/** Falha HTTP com código de status; usada só entre [GoogleBooksClient.search] e o carregador. */
class HttpStatusException(val code: Int) : IOException("HTTP $code")

/**
 * Cliente da API pública do Google Books (não exige chave para consultas básicas).
 *
 * [load] recebe a URL e devolve o corpo da resposta; nos testes é trocado por um falso.
 */
class GoogleBooksClient(
    private val load: ((String) -> String)? = null,
    private val apiKey: String = "",
    private val headers: Map<String, String> = emptyMap()
) {

    suspend fun search(query: String, maxResults: Int = 20): SearchOutcome {
        val text = query.trim()
        if (text.isEmpty()) return SearchOutcome.Empty
        return try {
            val body = withContext(Dispatchers.IO) {
                val url = buildUrl(text, maxResults, apiKey)
                load?.invoke(url) ?: httpGet(url, headers)
            }
            val results = parseVolumes(body)
            if (results.isEmpty()) SearchOutcome.Empty else SearchOutcome.Success(results)
        } catch (e: HttpStatusException) {
            SearchOutcome.Failure(
                if (e.code == 429) "A busca atingiu o limite de uso. Tente mais tarde ou cadastre manualmente."
                else "A busca está indisponível agora. Tente novamente ou cadastre manualmente."
            )
        } catch (e: IOException) {
            SearchOutcome.NoConnection
        } catch (e: JSONException) {
            SearchOutcome.Failure("Não foi possível ler a resposta da busca. Cadastre o livro manualmente.")
        }
    }

    companion object {
        private const val BASE = "https://www.googleapis.com/books/v1/volumes"

        fun buildUrl(query: String, maxResults: Int, apiKey: String = ""): String {
            val q = URLEncoder.encode(query, "UTF-8")
            return "$BASE?q=$q&maxResults=$maxResults&printType=books" +
                "&fields=items(id,volumeInfo(title,authors,pageCount,imageLinks(thumbnail,smallThumbnail)))" +
                if (apiKey.isBlank()) "" else "&key=${URLEncoder.encode(apiKey, "UTF-8")}"
        }

        /** Converte a resposta JSON em resultados, ignorando itens sem título. */
        fun parseVolumes(json: String): List<BookSearchResult> {
            val items = JSONObject(json).optJSONArray("items") ?: return emptyList()
            val results = ArrayList<BookSearchResult>()
            for (i in 0 until items.length()) {
                val item = items.optJSONObject(i) ?: continue
                val info = item.optJSONObject("volumeInfo") ?: continue
                val title = info.optString("title").trim()
                if (title.isEmpty()) continue
                val authors = info.optJSONArray("authors")
                val author = if (authors == null || authors.length() == 0) {
                    "Autor desconhecido"
                } else {
                    (0 until authors.length()).joinToString(", ") { authors.optString(it) }
                }
                val pages = info.optInt("pageCount", 0).takeIf { it > 0 }
                val images = info.optJSONObject("imageLinks")
                val cover = images?.optString("thumbnail")?.ifBlank { images.optString("smallThumbnail") }
                    ?.takeIf { it.isNotBlank() }
                    ?.replace("http://", "https://")
                    // Sem o efeito de página dobrada que o Google desenha na imagem.
                    ?.replace("&edge=curl", "")
                results += BookSearchResult(
                    id = item.optString("id").ifEmpty { "$title-$i" },
                    title = title,
                    author = author,
                    totalPages = pages,
                    coverUrl = cover
                )
            }
            return results
        }

        private fun httpGet(url: String, headers: Map<String, String>): String {
            val connection = URL(url).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 8_000
                connection.readTimeout = 8_000
                connection.setRequestProperty("Accept", "application/json")
                // Identificam o app para a restrição da chave (pacote + assinatura) no Google Cloud.
                headers.forEach { (name, value) -> connection.setRequestProperty(name, value) }
                val code = connection.responseCode
                if (code !in 200..299) throw HttpStatusException(code)
                return connection.inputStream.bufferedReader().use { it.readText() }
            } finally {
                connection.disconnect()
            }
        }
    }
}
