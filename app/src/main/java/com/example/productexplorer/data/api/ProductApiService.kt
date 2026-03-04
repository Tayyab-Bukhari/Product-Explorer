package com.example.productexplorer.data.api

import com.example.productexplorer.data.model.ProductDTO
import retrofit2.Response
import retrofit2.http.GET

import retrofit2.http.Query

interface ProductApiService {
    @GET("products")
    suspend fun getProducts(
        @Query("offset") offset: Int,
        @Query("limit") limit: Int
    ): Response<List<ProductDTO>>
}
