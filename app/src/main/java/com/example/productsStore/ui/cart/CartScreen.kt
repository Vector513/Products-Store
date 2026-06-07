package com.example.productsStore.ui.cart

import android.Manifest
import android.os.Build
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.productsStore.ProductsApplication
import com.example.productsStore.R
import com.example.productsStore.domain.model.CartItem
import com.example.productsStore.ui.notifications.isNotificationPermissionGranted
import com.example.productsStore.ui.theme.ProductsStoreTheme

private val ContentPadding = 16.dp
private val ItemSpacing = 8.dp
private val ThumbnailSize = 64.dp
private const val TitleMaxLines = 2

@Composable
fun CartRoute(
    onNavigateToDetail: (productId: Long) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: CartViewModel = viewModel {
        ProductsApplication.appComponent.cartViewModel()
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.dispatch(CartEvent.Ui.NotificationPermissionResultReceived(granted))
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.dispatch(
            CartEvent.Ui.NotificationPermissionRechecked(context.isNotificationPermissionGranted()),
        )
    }

    LaunchedEffect(viewModel) {
        viewModel.news.collect { news ->
            when (news) {
                is CartNews.OpenProductDetail -> onNavigateToDetail(news.productId)
                CartNews.RequestNotificationPermission ->
                    requestNotificationPermission(permissionLauncher, viewModel::dispatch)
            }
        }
    }

    CartScreen(
        state = state,
        onEvent = viewModel::dispatch,
        onBackClick = onBackClick,
        modifier = modifier,
    )
}

private fun requestNotificationPermission(
    permissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    onEvent: (CartEvent.Ui) -> Unit,
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else {
        onEvent(CartEvent.Ui.NotificationPermissionResultReceived(granted = true))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    state: CartState,
    onEvent: (CartEvent.Ui) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val undoProgress = remember { Animatable(1f) }
    LaunchedEffect(state.undoable) {
        if (!state.undoable) return@LaunchedEffect
        undoProgress.snapTo(state.undoStartProgress)
        undoProgress.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = state.undoRemainingMillis, easing = LinearEasing),
        )
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.cart_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cart_back),
                        )
                    }
                },
                actions = {
                    if (state.visibleItems.isNotEmpty()) {
                        FilterChip(
                            selected = state.reminderEnabled,
                            onClick = {
                                onEvent(CartEvent.Ui.ReminderToggled(!state.reminderEnabled))
                            },
                            label = { Text(stringResource(R.string.cart_reminder_label)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (state.reminderEnabled) {
                                        Icons.Filled.Notifications
                                    } else {
                                        Icons.Outlined.NotificationsNone
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                                )
                            },
                            modifier = Modifier
                                .padding(end = ContentPadding)
                                .testTag(CartTestTags.REMINDER_TOGGLE),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            when {
                state.undoable -> UndoClearBlock(
                    progress = { undoProgress.value },
                    onUndo = { onEvent(CartEvent.Ui.UndoClearClicked) },
                    modifier = Modifier.navigationBarsPadding(),
                )

                state.visibleItems.isNotEmpty() -> Box(modifier = Modifier.navigationBarsPadding()) {
                    Button(
                        onClick = { onEvent(CartEvent.Ui.ClearCartClicked) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(ContentPadding),
                    ) {
                        Text(text = stringResource(R.string.cart_clear))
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
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            state.visibleItems.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.cart_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            else -> {
                LazyColumn(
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
                        items = state.visibleItems,
                        key = { it.productId },
                    ) { item ->
                        CartItemCard(
                            item = item,
                            onClick = { onEvent(CartEvent.Ui.ProductClicked(item.productId)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UndoClearBlock(
    progress: () -> Float,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
    ) {
        Column {
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.padding(start = ContentPadding, end = ItemSpacing),
                horizontalArrangement = Arrangement.spacedBy(ItemSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.cart_cleared),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = onUndo,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.inversePrimary,
                    ),
                ) {
                    Text(text = stringResource(R.string.cart_undo))
                }
            }
        }
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag(CartTestTags.ITEM),
    ) {
        Row(
            modifier = Modifier.padding(ContentPadding),
            horizontalArrangement = Arrangement.spacedBy(ContentPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (item.thumbnail.isNotBlank()) {
                AsyncImage(
                    model = item.thumbnail,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(ThumbnailSize)
                        .clip(MaterialTheme.shapes.small)
                        .testTag(CartTestTags.ITEM_IMAGE),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = TitleMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.cart_quantity, item.quantity),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = stringResource(R.string.product_price, item.price),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
    }
}

private val previewItems = listOf(
    CartItem(productId = 1, title = "Essence Mascara Lash Princess", price = 9.99, thumbnail = "", quantity = 2),
    CartItem(productId = 2, title = "Eyeshadow Palette with Mirror", price = 19.99, thumbnail = "", quantity = 1),
)

@Preview(showBackground = true, name = "Cart — Filled")
@Composable
private fun CartScreenFilledPreview() {
    ProductsStoreTheme {
        CartScreen(
            state = CartState(items = previewItems, isLoading = false),
            onEvent = {},
            onBackClick = {},
        )
    }
}

@Preview(showBackground = true, name = "Undo Clear Block")
@Composable
private fun UndoClearBlockPreview() {
    ProductsStoreTheme {
        UndoClearBlock(progress = { 0.6f }, onUndo = {})
    }
}

@Preview(showBackground = true, name = "Cart — Empty")
@Composable
private fun CartScreenEmptyPreview() {
    ProductsStoreTheme {
        CartScreen(
            state = CartState(items = emptyList(), isLoading = false),
            onEvent = {},
            onBackClick = {},
        )
    }
}
