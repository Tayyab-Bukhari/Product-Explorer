package com.example.productexplorer.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.productexplorer.data.repository.ProductRepository
import com.example.productexplorer.data.util.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.productexplorer.data.model.ProductDTO

class DashboardViewModel(private val repository: ProductRepository) : ViewModel() {

    private val _allProducts = MutableStateFlow<List<ProductDTO>>(emptyList())
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isGridLayout = MutableStateFlow(true)
    val isGridLayout: StateFlow<Boolean> = _isGridLayout.asStateFlow()

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = combine(
        _allProducts,
        _searchQuery
    ) { products, query ->
        val filtered = if (query.isEmpty()) {
            products
        } else {
            products.filter { it.title.contains(query, ignoreCase = true) }
        }
        DashboardUiState.Success(filtered)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState.Loading)

    private var currentOffset = 0
    private val limit = 10
    private var isLastPage = false
    private var isFetching = false

    init {
        fetchProducts()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun toggleLayout() {
        _isGridLayout.value = !_isGridLayout.value
    }

    fun fetchProducts(isRefresh: Boolean = false) {
        if (isFetching) return
        
        if (isRefresh) {
            currentOffset = 0
            isLastPage = false
            _allProducts.value = emptyList()
        }

        if (isLastPage) return

        isFetching = true
        viewModelScope.launch {
            repository.getProducts(currentOffset, limit).collect { result ->
                when (result) {
                    is NetworkResult.Loading -> {
                        if (currentOffset == 0) {
                            _uiState.value = DashboardUiState.Loading
                        }
                    }
                    is NetworkResult.Success -> {
                        val newProducts = result.data ?: emptyList()
                        if (newProducts.size < limit) {
                            isLastPage = true
                        }
                        _allProducts.value = _allProducts.value + newProducts
                        currentOffset += limit
                        isFetching = false
                    }
                    is NetworkResult.Error -> {
                        if (currentOffset == 0) {
                            _uiState.value = DashboardUiState.Error(result.message ?: "An unexpected error occurred")
                        }
                        isFetching = false
                    }
                }
            }
        }
    }

    fun loadMoreProducts() {
        if (!isFetching && !isLastPage && _searchQuery.value.isEmpty()) {
            fetchProducts()
        }
    }
}
