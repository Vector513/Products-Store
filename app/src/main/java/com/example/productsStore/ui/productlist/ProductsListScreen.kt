package com.example.productsStore.ui.productlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.productsStore.ProductsApplication
import com.example.productsStore.R
import com.example.productsStore.domain.model.Product
import com.example.productsStore.ui.theme.ProductsStoreTheme

private val ContentPadding = 16.dp
private val ItemSpacing = 8.dp
private val ErrorIconSize = 48.dp
private val BadgeEndPadding = 12.dp
private const val CardHeightDp = 100
private const val BadgeMaxCount = 99

@Composable
fun ProductsListRoute(
    onNavigateToDetail: (productId: Long) -> Unit,
    onNavigateToCart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerHeight = LocalWindowInfo.current.containerSize.height
    val screenHeightDp = with(LocalDensity.current) { containerHeight.toDp().value.toInt() }
    val pageSize = (screenHeightDp / CardHeightDp) * 2

    val viewModel: ProductsListViewModel = viewModel {
        ProductsApplication.appComponent.productsListViewModelFactory().create(pageSize)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.news.collect { news ->
            when (news) {
                is ProductsListNews.OpenProductDetail -> onNavigateToDetail(news.productId)
                ProductsListNews.OpenCart -> onNavigateToCart()
            }
        }
    }

    ProductsListScreen(
        state = state,
        onEvent = viewModel::dispatch,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsListScreen(
    state: ProductsListState,
    onEvent: (ProductsListEvent.Ui) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val listState = rememberLazyListState()

    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                ?: return@derivedStateOf false
            lastVisible >= listState.layoutInfo.totalItemsCount - state.loadMoreThreshold
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            onEvent(ProductsListEvent.Ui.LoadMore)
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.products_list_title)) },
                actions = {
                    BadgedBox(
                        badge = {
                            if (state.cartItemCount > 0) {
                                Badge {
                                    Text(
                                        text = if (state.cartItemCount > BadgeMaxCount) {
                                            stringResource(R.string.cart_badge_overflow, BadgeMaxCount)
                                        } else {
                                            state.cartItemCount.toString()
                                        },
                                    )
                                }
                            }
                        },
                        modifier = Modifier.padding(end = BadgeEndPadding),
                    ) {
                        IconButton(onClick = { onEvent(ProductsListEvent.Ui.CartClicked) }) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingCart,
                                contentDescription = stringResource(R.string.products_list_open_cart),
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        when {
            state.isInitialLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            state.initialErrorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(ErrorIconSize),
                            tint = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            text = state.initialErrorMessage,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Button(onClick = { onEvent(ProductsListEvent.Ui.Retry) }) {
                            Text(text = stringResource(R.string.error_retry))
                        }
                    }
                }
            }

            else -> {
                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onEvent(ProductsListEvent.Ui.Refresh) },
                ) {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(
                            start = ContentPadding,
                            end = ContentPadding,
                            top = innerPadding.calculateTopPadding() + ItemSpacing,
                            bottom = innerPadding.calculateBottomPadding() + ItemSpacing,
                        ),
                        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(
                            items = state.products,
                            key = { it.id },
                        ) { product ->
                            ProductCard(
                                product = product,
                                onClick = { onEvent(ProductsListEvent.Ui.ProductClicked(product.id)) },
                            )
                        }

                        if (state.isLoadingMore) {
                            item(key = "loading_more") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = ContentPadding),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val previewProducts = listOf(
    Product(id = 1, title = "Essence Mascara Lash Princess", price = 9.99, brand = "Essence"),
    Product(id = 2, title = "Eyeshadow Palette with Mirror", price = 19.99, brand = "Glamour Beauty"),
    Product(id = 3, title = "Powder Canister", price = 14.99, brand = null),
    Product(id = 4, title = "Red Nail Polish", price = 8.99, brand = "Nail Couture"),
    Product(id = 5, title = "Calvin Klein CK One", price = 49.99, brand = "Calvin Klein"),
)

@Preview(showBackground = true, name = "Products List — Loaded")
@Composable
private fun ProductsListScreenPreview() {
    ProductsStoreTheme {
        ProductsListScreen(
            state = ProductsListState(products = previewProducts, cartItemCount = 3),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true, name = "Products List — Initial Loading")
@Composable
private fun ProductsListScreenLoadingPreview() {
    ProductsStoreTheme {
        ProductsListScreen(
            state = ProductsListState(isInitialLoading = true),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true, name = "Products List — Loading More")
@Composable
private fun ProductsListScreenLoadingMorePreview() {
    ProductsStoreTheme {
        ProductsListScreen(
            state = ProductsListState(products = previewProducts, isLoadingMore = true),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true, name = "Products List — Error")
@Composable
private fun ProductsListScreenErrorPreview() {
    ProductsStoreTheme {
        ProductsListScreen(
            state = ProductsListState(
                initialErrorMessage = "Failed to load products. Check your connection.",
            ),
            onEvent = {},
        )
    }
}
