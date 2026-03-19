package com.example.proyectologin.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.proyectologin.model.Sale
import com.example.proyectologin.model.SaleSummary

@Dao
interface SaleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: Sale): Long

    @Update
    suspend fun updateSale(sale: Sale)

    @Query("SELECT * FROM sales WHERE id = :saleId")
    suspend fun getSaleById(saleId: Long): Sale?

    @Query("SELECT * FROM sales WHERE username = :username ORDER BY id DESC")
    suspend fun getSalesByUser(username: String): List<Sale>

    @Query("SELECT COUNT(*) FROM sales WHERE username = :username")
    suspend fun getSalesCount(username: String): Int

    @Query("SELECT SUM(total) FROM sales WHERE username = :username")
    suspend fun getTotalSpent(username: String): Double?

    // Total vendido por día (últimos 7 días)
    @Query("""
    SELECT date, 
           SUM(total)  AS totalAmount, 
           COUNT(*)    AS saleCount
    FROM sales
    WHERE username = :username
    GROUP BY date
    ORDER BY date DESC
    LIMIT 7
""")
    suspend fun getSalesSummaryByUser(username: String): List<SaleSummary>

    // Totales
    @Query("SELECT SUM(total) FROM sales WHERE username = :username")
    suspend fun getTotalRevenue(username: String): Double?

    // Total de ventas
    @Query("SELECT COUNT(*) FROM sales WHERE username = :username")
    suspend fun getTotalSalesCount(username: String): Int

    // Obtener todas las ventas de un usuario
    @Query("SELECT * FROM sales WHERE username = :username ORDER BY date DESC")
    suspend fun getAllSalesByUser(username: String): List<Sale>

}
