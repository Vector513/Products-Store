package com.example.productsStore.ui.productlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.productsStore.R
import com.example.productsStore.domain.model.Product
import com.example.productsStore.ui.theme.ProductsStoreTheme

private val CardPadding = 16.dp
private val CardContentSpacing = 4.dp
private const val TitleMaxLines = 2

@Composable
internal fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(CardPadding),
            horizontalArrangement = Arrangement.spacedBy(CardPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(CardContentSpacing),
            ) {
                Text(
                    text = product.brand ?: stringResource(R.string.product_id, product.id),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (product.brand != null) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                )
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = TitleMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = stringResource(R.string.product_price, product.price),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
    }
}

@Preview(showBackground = true, name = "Product Card")
@Composable
private fun ProductCardPreview() {
    ProductsStoreTheme {
        ProductCard(
            product = Product(id = 1, title = "Essence Mascara Lash Princess", price = 9.99, brand = "Essence"),
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true, name = "Product Card — no brand")
@Composable
private fun ProductCardNoBrandPreview() {
    ProductsStoreTheme {
        ProductCard(
            product = Product(id = 42, title = "Powder Canister", price = 14.99, brand = null),
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
