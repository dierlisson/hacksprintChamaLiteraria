package com.g6hacksprint.chamaliteraria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.g6hacksprint.chamaliteraria.ui.ChamaLiterariaRoot
import com.g6hacksprint.chamaliteraria.ui.LibraryViewModel
import com.g6hacksprint.chamaliteraria.ui.SplashIntro
import com.g6hacksprint.chamaliteraria.ui.theme.ChamaLiterariaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // A splash do sistema fica animando até a tela principal estar montada por baixo.
        var contentReady = false
        installSplashScreen().setKeepOnScreenCondition { !contentReady }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChamaLiterariaTheme {
                // Salvo no estado para a abertura não repetir ao girar a tela.
                var showSplash by rememberSaveable { mutableStateOf(true) }
                val viewModel: LibraryViewModel = viewModel()
                val books by viewModel.books.collectAsState()
                val loaded = books != null
                SideEffect { if (loaded) contentReady = true }
                Box {
                    ChamaLiterariaRoot(viewModel)
                    if (loaded) {
                        AnimatedVisibility(visible = showSplash, exit = fadeOut(tween(350))) {
                            SplashIntro(onFinished = { showSplash = false })
                        }
                    }
                }
            }
        }
    }
}