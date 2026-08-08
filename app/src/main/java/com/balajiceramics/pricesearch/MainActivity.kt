package com.balajiceramics.pricesearch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.balajiceramics.pricesearch.ui.MainScreen
import com.balajiceramics.pricesearch.ui.theme.BalajiCeramicsPriceListTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BalajiCeramicsPriceListTheme {
                val repository = (application as PriceApplication).repository
                MainScreen(repository = repository)
            }
        }
    }
}
