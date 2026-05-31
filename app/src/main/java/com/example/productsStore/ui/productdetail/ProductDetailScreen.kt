package com.example.productsStore.ui.productdetail

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.productsStore.ProductsApplication
import com.example.productsStore.R
import com.example.productsStore.domain.model.ProductDetail
import com.example.productsStore.ui.theme.ProductsStoreTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

private val ContentPadding = 16.dp
private val SectionSpacing = 16.dp
private val ChipSpacing = 8.dp
private val ErrorIconSize = 48.dp
private val ImageHeight = 240.dp

@Composable
fun ProductDetailRoute(
    productId: Long,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val factory = ProductsApplication.appComponent.productDetailViewModelFactory()
    val viewModel: ProductDetailViewModel = viewModel(key = productId.toString()) {
        factory.create(productId)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()

    ProductDetailScreen(
        state = state,
        news = viewModel.news,
        onEvent = viewModel::dispatch,
        onBackClick = onBackClick,
        modifier = modifier,
    )
}

@SuppressLint("LocalContextGetResourceValueCall")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    state: ProductDetailState,
    news: Flow<ProductDetailNews>,
    onEvent: (ProductDetailEvent.Ui) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(news, context) {
        news.collect { event ->
            when (event) {
                ProductDetailNews.AddedToCart ->
                    snackbarHostState.showSnackbar(context.getString(R.string.product_detail_added_to_cart))
            }
        }
    }

    val topBarTitle = state.product?.title.orEmpty()

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { onEvent(ProductDetailEvent.Ui.Refresh) },
        modifier = modifier.fillMaxSize(),
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                LargeTopAppBar(
                    title = {
                        Text(
                            text = topBarTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.product_detail_back),
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                )
            },
            bottomBar = {
                if (state.product != null) {
                    Box(modifier = Modifier.navigationBarsPadding()) {
                        Button(
                            onClick = { onEvent(ProductDetailEvent.Ui.AddToCart) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(ContentPadding),
                        ) {
                            Text(text = stringResource(R.string.product_detail_add_to_cart))
                        }
                    }
                }
            },
        ) { innerPadding ->
            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.errorMessage != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(ChipSpacing),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                modifier = Modifier.size(ErrorIconSize),
                                tint = MaterialTheme.colorScheme.error,
                            )
                            Text(
                                text = state.errorMessage,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Button(onClick = { onEvent(ProductDetailEvent.Ui.Retry) }) {
                                Text(text = stringResource(R.string.error_retry))
                            }
                        }
                    }
                }

                state.product != null -> {
                    ProductDetailContent(
                        product = state.product,
                        isStale = state.isStale,
                        contentPadding = innerPadding,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductDetailContent(
    product: ProductDetail,
    isStale: Boolean,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(
                top = contentPadding.calculateTopPadding() + ContentPadding,
                bottom = contentPadding.calculateBottomPadding() + ContentPadding,
                start = ContentPadding,
                end = ContentPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(SectionSpacing),
    ) {
        if (isStale) {
            StaleDataBanner()
        }

        if (product.thumbnail.isNotBlank()) {
            AsyncImage(
                model = product.thumbnail,
                contentDescription = product.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ImageHeight)
                    .testTag(ProductDetailTestTags.IMAGE),
            )
        }

        Text(
            text = stringResource(R.string.product_price, product.price),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.tertiary,
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(ChipSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AvailabilityChip(status = product.availabilityStatus)
            RatingBadge(rating = product.rating)
        }

        HorizontalDivider()

        DetailSection(title = stringResource(R.string.product_detail_section_description)) {
            Text(
                text = product.description,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            DetailSection(
                title = stringResource(R.string.product_detail_section_details),
                modifier = Modifier.padding(ContentPadding),
            ) {
                DetailRow(
                    label = stringResource(R.string.product_detail_label_weight),
                    value = stringResource(R.string.product_detail_weight, product.weight),
                )
                DetailRow(
                    label = stringResource(R.string.product_detail_label_warranty),
                    value = product.warrantyInformation,
                )
            }
        }
    }
}

@Composable
private fun StaleDataBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.errorContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(ChipSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onErrorContainer,
            )
            Text(
                text = stringResource(R.string.product_detail_stale),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(ChipSpacing),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content()
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ChipSpacing),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun AvailabilityChip(
    status: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun RatingBadge(
    rating: Double,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = stringResource(R.string.product_detail_rating, rating),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

private val previewProduct = ProductDetail(
    id = 1,
    title = "Essence Mascara Lash Princess",
    description = "The Essence Mascara Lash Princess is a popular mascara known for its volumizing and lengthening effects. Achieve dramatic lashes with this long-lasting and cruelty-free formula.",
    rating = 4.94,
    price = 9.99,
    weight = 2.0,
    availabilityStatus = "In Stock",
    warrantyInformation = "1 month warranty",
    thumbnail = "",
)

@Preview(showBackground = true, name = "Stale Data Banner")
@Composable
private fun StaleDataBannerPreview() {
    ProductsStoreTheme {
        StaleDataBanner()
    }
}

@Preview(showBackground = true, name = "Product Detail — Success")
@Composable
private fun ProductDetailScreenSuccessPreview() {
    ProductsStoreTheme {
        ProductDetailScreen(
            state = ProductDetailState(
                productId = 1,
                isLoading = false,
                product = previewProduct,
            ),
            news = emptyFlow(),
            onEvent = {},
            onBackClick = {},
        )
    }
}

@Preview(showBackground = true, name = "Product Detail — Stale")
@Composable
private fun ProductDetailScreenStalePreview() {
    ProductsStoreTheme {
        ProductDetailScreen(
            state = ProductDetailState(
                productId = 1,
                isLoading = false,
                product = previewProduct,
                isStale = true,
            ),
            news = emptyFlow(),
            onEvent = {},
            onBackClick = {},
        )
    }
}

@Preview(showBackground = true, name = "Product Detail — Loading")
@Composable
private fun ProductDetailScreenLoadingPreview() {
    ProductsStoreTheme {
        ProductDetailScreen(
            state = ProductDetailState(productId = 1, isLoading = true),
            news = emptyFlow(),
            onEvent = {},
            onBackClick = {},
        )
    }
}

@Preview(showBackground = true, name = "Product Detail — Error")
@Composable
private fun ProductDetailScreenErrorPreview() {
    ProductsStoreTheme {
        ProductDetailScreen(
            state = ProductDetailState(
                productId = 1,
                isLoading = false,
                errorMessage = "Product not found",
            ),
            news = emptyFlow(),
            onEvent = {},
            onBackClick = {},
        )
    }
}
