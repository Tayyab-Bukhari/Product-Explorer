package com.example.productexplorer.ui.cart

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.productexplorer.data.model.ProductDTO
import com.example.productexplorer.data.repository.ProductStore
import com.example.productexplorer.ui.dashboard.DashboardUiState
import com.example.productexplorer.ui.dashboard.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(viewModel: DashboardViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val cartItems by ProductStore.cart.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Shopping Cart") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )
        Box(modifier = Modifier.fillMaxSize()) {
            when (val state = uiState) {
                is DashboardUiState.Success -> {
                    val cartProducts = state.products.filter { cartItems.containsKey(it.id) }
                    if (cartProducts.isEmpty()) {
                        Text(
                            text = "Your cart is empty.",
                            modifier = Modifier.align(Alignment.Center),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(8.dp)
                            ) {
                                items(cartProducts) { product ->
                                    CartItem(product = product, quantity = cartItems[product.id] ?: 0)
                                }
                            }
                            
                            val totalPrice = cartProducts.sumOf { it.price * (cartItems[it.id] ?: 0) }
                            
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                tonalElevation = 8.dp,
                                shadowElevation = 8.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Total Price:",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "$${String.format("%.2f", totalPrice)}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
                is DashboardUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                else -> {
                    Text(
                        text = "Something went wrong.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
fun CartItem(product: ProductDTO, quantity: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = product.title, style = MaterialTheme.typography.titleMedium)
                Text(text = "$${product.price} x $quantity", style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = { ProductStore.removeFromCart(product.id) }) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
