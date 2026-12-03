package com.example.petradar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.petradar.core.TokenStore
import com.example.petradar.nav.AppNav
import com.example.petradar.ui.theme.PetRadarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TokenStore.init(this)          // trebuie facut inainte sa folosim token-ul
        enableEdgeToEdge()
        setContent {
            PetRadarTheme {
                AppNav()
            }
        }
    }
}