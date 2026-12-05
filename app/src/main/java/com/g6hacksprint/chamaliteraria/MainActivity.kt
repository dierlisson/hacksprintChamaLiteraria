package com.g6hacksprint.chamaliteraria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.g6hacksprint.chamaliteraria.ui.ChamaLiterariaRoot
import com.g6hacksprint.chamaliteraria.ui.theme.ChamaLiterariaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChamaLiterariaTheme {
                ChamaLiterariaRoot()
            }
        }
    }
}