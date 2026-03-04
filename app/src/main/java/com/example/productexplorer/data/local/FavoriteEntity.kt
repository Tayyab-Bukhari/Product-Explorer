package com.example.productexplorer.data.local

import androidx.room.*
import com.example.productexplorer.data.model.CategoryDTO
import com.example.productexplorer.data.model.ProductDTO

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    @Embedded(prefix = "category_") val category: CategoryDTO,
    val images: List<String>
)

fun FavoriteEntity.toProductDTO() = ProductDTO(
    id = id,
    title = title,
    price = price,
    description = description,
    category = category,
    images = images
)

fun ProductDTO.toFavoriteEntity() = FavoriteEntity(
    id = id,
    title = title,
    price = price,
    description = description,
    category = category,
    images = images
)
