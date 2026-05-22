package com.example.productsStore.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.productsStore.navigation.ProductsNavGraph
import com.example.productsStore.ui.theme.ProductsStoreTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProductsStoreTheme {
                ProductsNavGraph()
            }
        }
    }
}
