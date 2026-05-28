package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CandyDao {
    @Query("SELECT * FROM candy_items ORDER BY name ASC")
    fun getAllCandies(): Flow<List<CandyItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCandy(candyItem: CandyItem)

    @Update
    suspend fun updateCandy(candyItem: CandyItem)

    @Delete
    suspend fun deleteCandy(candyItem: CandyItem)

    @Query("DELETE FROM candy_items WHERE id = :id")
    suspend fun deleteCandyById(id: Int)

    @Query("SELECT * FROM candy_items WHERE sku = :sku LIMIT 1")
    suspend fun getCandyBySkuDirect(sku: String): CandyItem?

    @Query("SELECT * FROM candy_items WHERE barcode = :barcode LIMIT 1")
    suspend fun getCandyByBarcodeDirect(barcode: String): CandyItem?

    @Query("SELECT COUNT(*) FROM candy_items")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(candies: List<CandyItem>)
}
