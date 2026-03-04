package com.example.productexplorer.ui.dashboard

import com.example.productexplorer.data.model.ProductDTO

sealed class DashboardUiState {
    object Loading : DashboardUiState()
    data class Success(val products: List<ProductDTO>) : DashboardUiState()
    data class Error(val message: String) : DashboardUiState()
}
