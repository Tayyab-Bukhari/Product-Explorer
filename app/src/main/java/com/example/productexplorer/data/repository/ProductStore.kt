package com.example.productexplorer.data.repository

import com.example.productexplorer.data.local.FavoriteDao
import com.example.productexplorer.data.local.toProductDTO
import com.example.productexplorer.data.local.toFavoriteEntity
import com.example.productexplorer.data.model.ProductDTO
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

object ProductStore {
    private var favoriteDao: FavoriteDao? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val _favorites = MutableStateFlow<Set<Int>>(emptySet())
    val favorites: StateFlow<Set<Int>> = _favorites.asStateFlow()

    private val _favoriteProducts = MutableStateFlow<List<ProductDTO>>(emptyList())
    val favoriteProducts: StateFlow<List<ProductDTO>> = _favoriteProducts.asStateFlow()

    private val _cart = MutableStateFlow<Map<Int, Int>>(emptyMap()) // ProductId to Quantity
    val cart: StateFlow<Map<Int, Int>> = _cart.asStateFlow()

    fun initialize(dao: FavoriteDao) {
        favoriteDao = dao
        scope.launch {
            dao.getAllFavorites().collect { entities ->
                _favoriteProducts.value = entities.map { it.toProductDTO() }
                _favorites.value = entities.map { it.id }.toSet()
            }
        }
    }

    fun toggleFavorite(product: ProductDTO) {
        val dao = favoriteDao ?: return
        scope.launch {
            if (_favorites.value.contains(product.id)) {
                dao.deleteFavoriteById(product.id)
            } else {
                dao.insertFavorite(product.toFavoriteEntity())
            }
        }
    }

    fun addToCart(productId: Int) {
        _cart.update { current ->
            val count = current.getOrDefault(productId, 0)
            current + (productId to count + 1)
        }
    }

    fun removeFromCart(productId: Int) {
        _cart.update { current ->
            current - productId
        }
    }
}
