package com.example.productsStore.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.productsStore.ui.productdetail.ProductDetailScreen
import com.example.productsStore.ui.productdetail.ProductDetailUiState
import com.example.productsStore.ui.productlist.ProductsListScreen
import com.example.productsStore.ui.productlist.ProductsListUiState

private const val ROUTE_PRODUCTS_LIST = "products_list"
private const val ROUTE_PRODUCT_DETAIL = "product_detail/{productId}"
private const val ARG_PRODUCT_ID = "productId"

private fun productDetailRoute(productId: Long) = "product_detail/$productId"

@Composable
fun ProductsNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = ROUTE_PRODUCTS_LIST,
        modifier = modifier,
    ) {
        composable(route = ROUTE_PRODUCTS_LIST) {
            ProductsListScreen(
                uiState = ProductsListUiState(),
                onProductClick = { productId ->
                    navController.navigate(productDetailRoute(productId))
                },
                onLoadMore = {},
            )
        }

        composable(
            route = ROUTE_PRODUCT_DETAIL,
            arguments = listOf(
                navArgument(ARG_PRODUCT_ID) { type = NavType.LongType }
            ),
        ) {
            ProductDetailScreen(
                uiState = ProductDetailUiState.Loading,
                onBackClick = { navController.popBackStack() },
            )
        }
    }
}
