package com.example.productexplorer.data.model

import com.google.gson.annotations.SerializedName

data class ProductDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("price") val price: Double,
    @SerializedName("description") val description: String,
    @SerializedName("category") val category: CategoryDTO,
    @SerializedName("images") val images: List<String>
)

data class CategoryDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("image") val image: String
)
