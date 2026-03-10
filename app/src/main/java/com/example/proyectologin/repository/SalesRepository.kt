package com.example.proyectologin.repository

import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.model.Product
import com.example.proyectologin.model.Sale
import com.example.proyectologin.model.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SalesRepository(private val db: AppDatabase) {

    // ── USUARIOS ──────────────────────────────
    suspend fun registerUser(user: User): Long =
        db.userDao().insertUser(user)

    suspend fun isEmailExists(email: String): Boolean =
        db.userDao().isEmailExists(email) > 0

    suspend fun isUsernameExists(username: String): Boolean =
        db.userDao().isUsernameExists(username) > 0

    suspend fun checkUser(username: String, password: String): Boolean =
        db.userDao().checkUser(username, password) > 0

    // ── PRODUCTOS ─────────────────────────────
    suspend fun getAllProducts(): List<Product> =
        db.productDao().getAllProducts()

    suspend fun updateStock(productId: Int, quantity: Int) =
        db.productDao().updateStock(productId, quantity)

    // ── VENTAS ────────────────────────────────
    suspend fun saveSale(username: String, total: Double, detail: String): Long {
        val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val sale = Sale(username = username, total = total, date = date, detail = detail)
        return db.saleDao().insertSale(sale)
    }

    suspend fun getSalesByUser(username: String): List<Sale> =
        db.saleDao().getSalesByUser(username)
}
