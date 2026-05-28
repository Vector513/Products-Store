package com.example.productsStore.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.productsStore.ProductsApplication
import com.example.productsStore.ui.cart.CartNews
import com.example.productsStore.ui.cart.CartScreen
import com.example.productsStore.ui.cart.CartViewModel
import com.example.productsStore.ui.productdetail.ProductDetailScreen
import com.example.productsStore.ui.productdetail.ProductDetailViewModel
import com.example.productsStore.ui.productlist.ProductsListNews
import com.example.productsStore.ui.productlist.ProductsListScreen
import com.example.productsStore.ui.productlist.ProductsListViewModel

private const val ROUTE_PRODUCTS_LIST = "products_list"
private const val ROUTE_PRODUCT_DETAIL = "product_detail/{productId}"
private const val ROUTE_CART = "cart"
private const val ARG_PRODUCT_ID = "productId"
private const val CARD_HEIGHT_DP = 100

private fun productDetailRoute(productId: Long) = "product_detail/$productId"

@Composable
fun ProductsNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val containerHeight = LocalWindowInfo.current.containerSize.height
    val screenHeightDp = with(LocalDensity.current) { containerHeight.toDp().value.toInt() }
    val pageSize = (screenHeightDp / CARD_HEIGHT_DP) * 2

    NavHost(
        navController = navController,
        startDestination = ROUTE_PRODUCTS_LIST,
        modifier = modifier,
    ) {
        composable(route = ROUTE_PRODUCTS_LIST) {
            val viewModel: ProductsListViewModel = viewModel {
                ProductsApplication.appComponent.productsListViewModelFactory().create(pageSize)
            }
            val state by viewModel.state.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.news.collect { news ->
                    when (news) {
                        is ProductsListNews.OpenProductDetail ->
                            navController.navigate(productDetailRoute(news.productId))

                        ProductsListNews.OpenCart -> navController.navigate(ROUTE_CART)
                    }
                }
            }

            ProductsListScreen(
                state = state,
                onEvent = viewModel::dispatch,
            )
        }

        composable(
            route = ROUTE_PRODUCT_DETAIL,
            arguments = listOf(
                navArgument(ARG_PRODUCT_ID) { type = NavType.LongType },
            ),
        ) { backStackEntry ->
            val productId = requireNotNull(backStackEntry.arguments).getLong(ARG_PRODUCT_ID)
            val factory = ProductsApplication.appComponent.productDetailViewModelFactory()
            val viewModel: ProductDetailViewModel = viewModel(key = productId.toString()) {
                factory.create(productId)
            }
            val state by viewModel.state.collectAsStateWithLifecycle()

            ProductDetailScreen(
                state = state,
                news = viewModel.news,
                onEvent = viewModel::dispatch,
                onBackClick = { navController.popBackStack() },
            )
        }

        composable(route = ROUTE_CART) {
            val viewModel: CartViewModel = viewModel {
                ProductsApplication.appComponent.cartViewModel()
            }
            val state by viewModel.state.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.news.collect { news ->
                    when (news) {
                        is CartNews.OpenProductDetail ->
                            navController.navigate(productDetailRoute(news.productId))
                    }
                }
            }

            CartScreen(
                state = state,
                onEvent = viewModel::dispatch,
                onBackClick = { navController.popBackStack() },
            )
        }
    }
}
