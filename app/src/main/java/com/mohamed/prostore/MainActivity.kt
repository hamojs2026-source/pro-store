package com.mohamed.prostore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mohamed.prostore.ui.ProStoreApp
import com.mohamed.prostore.ui.theme.ProStoreTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProStoreTheme {
                ProStoreApp()
            }
        }
    }
}
