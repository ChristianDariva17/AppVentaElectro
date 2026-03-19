package com.example.proyectologin.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.proyectologin.model.Product

@Dao
interface ProductDao {

    @Query("SELECT * FROM products WHERE isActive = 1")
    fun getActiveProducts(): LiveData<List<Product>>

    @Query("SELECT * FROM products")
    fun getAllProducts(): LiveData<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Update
    suspend fun updateProduct(product: Product)

    @Query("UPDATE products SET stock = stock - :quantity WHERE id = :id AND stock >= :quantity")
    suspend fun reduceStock(id: Int, quantity: Int): Int

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Int): Product?


    @Query("UPDATE products SET isActive = 0 WHERE id = :id")
    suspend fun softDeleteProduct(id: Int)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun hardDeleteProduct(id: Int)
}


