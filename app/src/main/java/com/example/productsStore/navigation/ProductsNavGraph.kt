package com.example.productsStore.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.productsStore.ui.cart.CartRoute
import com.example.productsStore.ui.productdetail.ProductDetailRoute
import com.example.productsStore.ui.productlist.ProductsListRoute

private const val ROUTE_PRODUCTS_LIST = "products_list"
private const val ROUTE_PRODUCT_DETAIL = "product_detail/{productId}"
private const val ROUTE_CART = "cart"
private const val ARG_PRODUCT_ID = "productId"

const val PRODUCT_DETAIL_URI = "productsstore://product"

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
            ProductsListRoute(
                onNavigateToDetail = { productId -> navController.navigate(productDetailRoute(productId)) },
                onNavigateToCart = { navController.navigate(ROUTE_CART) },
            )
        }

        composable(
            route = ROUTE_PRODUCT_DETAIL,
            arguments = listOf(
                navArgument(ARG_PRODUCT_ID) { type = NavType.LongType },
            ),
            deepLinks = listOf(
                navDeepLink { uriPattern = "$PRODUCT_DETAIL_URI/{$ARG_PRODUCT_ID}" },
            ),
        ) { backStackEntry ->
            val productId = requireNotNull(backStackEntry.arguments).getLong(ARG_PRODUCT_ID)
            ProductDetailRoute(
                productId = productId,
                onBackClick = { navController.popBackStack() },
            )
        }

        composable(route = ROUTE_CART) {
            CartRoute(
                onNavigateToDetail = { productId -> navController.navigate(productDetailRoute(productId)) },
                onBackClick = { navController.popBackStack() },
            )
        }
    }
}
