package com.example.productexplorer.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity): Long

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteEntity): Int

    @Query("SELECT id FROM favorites")
    fun getFavoriteIds(): Flow<List<Int>>
    
    @Query("DELETE FROM favorites WHERE id = :productId")
    suspend fun deleteFavoriteById(productId: Int): Int
}
