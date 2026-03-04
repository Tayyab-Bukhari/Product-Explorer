package com.example.productexplorer.data.repository

import com.example.productexplorer.data.api.ProductApiService
import com.example.productexplorer.data.model.ProductDTO
import com.example.productexplorer.data.util.NetworkResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface ProductRepository {
    fun getProducts(offset: Int, limit: Int): Flow<NetworkResult<List<ProductDTO>>>
}

class ProductRepositoryImpl(private val apiService: ProductApiService) : ProductRepository {
    override fun getProducts(offset: Int, limit: Int): Flow<NetworkResult<List<ProductDTO>>> = flow {
        emit(NetworkResult.Loading())
        try {
            val response = apiService.getProducts(offset, limit)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    emit(NetworkResult.Success(body))
                } else {
                    emit(NetworkResult.Error("Empty response body"))
                }
            } else {
                emit(NetworkResult.Error("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(NetworkResult.Error(e.localizedMessage ?: "Unknown error occurred"))
        }
    }
}
