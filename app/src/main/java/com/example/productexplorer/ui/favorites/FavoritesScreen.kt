package com.example.productexplorer.ui.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.productexplorer.data.repository.ProductStore
import com.example.productexplorer.ui.dashboard.DashboardUiState
import com.example.productexplorer.ui.dashboard.DashboardViewModel
import com.example.productexplorer.ui.dashboard.components.ProductItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(viewModel: DashboardViewModel, onProductClick: (Int) -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    val favorites by ProductStore.favorites.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Favorites") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )
        Box(modifier = Modifier.fillMaxSize()) {
            val favoriteProducts = ProductStore.favoriteProducts.collectAsState().value
            
            if (favoriteProducts.isEmpty()) {
                Text(
                    text = "No favorite products yet.",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(favoriteProducts) { product ->
                        ProductItem(
                            product = product, onProductClick = onProductClick,
                            snackbarHostState = snackbarHostState
                        )
                    }
                }
            }
        }
    }
}
