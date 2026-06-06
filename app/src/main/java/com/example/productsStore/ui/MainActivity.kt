package com.example.productsStore.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.util.Consumer
import androidx.navigation.compose.rememberNavController
import com.example.productsStore.navigation.ProductsNavGraph
import com.example.productsStore.ui.network.OfflineBanner
import com.example.productsStore.ui.network.rememberIsOnline
import com.example.productsStore.ui.theme.ProductsStoreTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProductsStoreTheme {
                val navController = rememberNavController()

                DisposableEffect(navController) {
                    val listener = Consumer<Intent> { navController.handleDeepLink(it) }
                    addOnNewIntentListener(listener)
                    onDispose { removeOnNewIntentListener(listener) }
                }

                val isOnline by rememberIsOnline()

                Column(modifier = Modifier.fillMaxSize()) {
                    ProductsNavGraph(
                        navController = navController,
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (isOnline) {
                                    Modifier
                                } else {
                                    Modifier.consumeWindowInsets(WindowInsets.navigationBars)
                                },
                            ),
                    )

                    AnimatedVisibility(
                        visible = !isOnline,
                        enter = expandVertically(),
                        exit = shrinkVertically(),
                    ) {
                        OfflineBanner(modifier = Modifier.navigationBarsPadding())
                    }
                }
            }
        }
    }
}
