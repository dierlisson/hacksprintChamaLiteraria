package com.g6hacksprint.chamaliteraria.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.security.MessageDigest
import com.g6hacksprint.chamaliteraria.BuildConfig
import com.g6hacksprint.chamaliteraria.data.remote.GoogleBooksClient
import com.g6hacksprint.chamaliteraria.data.remote.SearchOutcome
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Guarda a busca para ela continuar na tela ao voltar do cadastro ou girar o aparelho. */
class SearchViewModel(application: Application) : AndroidViewModel(application) {
    private val client = GoogleBooksClient(
        apiKey = BuildConfig.BOOKS_API_KEY,
        headers = androidAppHeaders(application)
    )
    private var job: Job? = null

    var query by mutableStateOf("")
    var searchedQuery by mutableStateOf("")
        private set
    var outcome by mutableStateOf<SearchOutcome?>(null)
        private set
    var loading by mutableStateOf(false)
        private set

    fun search() {
        val text = query.trim()
        if (text.isEmpty()) return
        job?.cancel()
        searchedQuery = text
        outcome = null
        loading = true
        job = viewModelScope.launch {
            outcome = client.search(text)
            loading = false
        }
    }

    fun clear() {
        job?.cancel()
        query = ""
        searchedQuery = ""
        outcome = null
        loading = false
    }
}

/**
 * Cabeçalhos que o Google usa para validar uma chave restrita a apps Android:
 * o nome do pacote e o SHA-1 do certificado que assinou o APK instalado.
 */
@Suppress("DEPRECATION")
private fun androidAppHeaders(app: Application): Map<String, String> {
    val pkg = app.packageName
    val signature = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            app.packageManager
                .getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES)
                .signingInfo?.apkContentsSigners?.firstOrNull()
        } else {
            app.packageManager
                .getPackageInfo(pkg, PackageManager.GET_SIGNATURES)
                .signatures?.firstOrNull()
        }
    } catch (e: PackageManager.NameNotFoundException) {
        null
    } ?: return mapOf("X-Android-Package" to pkg)
    val sha1 = MessageDigest.getInstance("SHA-1").digest(signature.toByteArray())
        .joinToString("") { "%02X".format(it) }
    return mapOf("X-Android-Package" to pkg, "X-Android-Cert" to sha1)
}
