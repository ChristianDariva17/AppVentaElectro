package com.example.proyectologin.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.proyectologin.model.Sale

@Dao
interface SaleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: Sale): Long

    @Query("SELECT * FROM sales WHERE username = :username ORDER BY id DESC")
    suspend fun getSalesByUser(username: String): List<Sale>

    @Query("SELECT COUNT(*) FROM sales WHERE username = :username")
    suspend fun getSalesCount(username: String): Int

    @Query("SELECT SUM(total) FROM sales WHERE username = :username")
    suspend fun getTotalSpent(username: String): Double?
}
