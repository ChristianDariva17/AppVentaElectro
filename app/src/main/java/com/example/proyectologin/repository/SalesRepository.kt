package com.example.proyectologin.repository

import androidx.lifecycle.LiveData
import com.example.proyectologin.database.AppDatabase
import com.example.proyectologin.model.CartItem
import com.example.proyectologin.model.Product
import com.example.proyectologin.model.Sale
import com.example.proyectologin.model.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow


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
    fun getActiveProducts(): LiveData<List<Product>> =
        db.productDao().getActiveProducts()

    fun getAllProducts(): LiveData<List<Product>> =
        db.productDao().getAllProducts()

    suspend fun updateProductStock(productId: Int, quantity: Int) {
        val product = db.productDao().getProductById(productId)
        if (product != null) {
            db.productDao().updateProduct(product.copy(stock = product.stock - quantity))
        }
    }


    // ── VENTAS ────────────────────────────────
    suspend fun saveSale(username: String, total: Double, detail: String): Long {
        val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val sale = Sale(username = username, total = total, date = date, detail = detail)
        return db.saleDao().insertSale(sale)
    }

    suspend fun getSalesByUser(username: String): List<Sale> =
        db.saleDao().getSalesByUser(username)

    // ── PERFIL ────────────────────────────────
    suspend fun getUserByUsername(username: String): User? =
        db.userDao().getUserByUsername(username)

    suspend fun updateProfile(username: String, fullName: String, email: String) =
        db.userDao().updateProfile(username, fullName, email)

    suspend fun updatePassword(username: String, newPassword: String) =
        db.userDao().updatePassword(username, newPassword)


    // ── CARRITO ───────────────────────────────
    fun getAllCartItems(): Flow<List<CartItem>>  = db.cartDao().getAllCartItems()
    fun getTotalItemCount(): Flow<Int?>          = db.cartDao().getTotalItemCount()
    fun getTotalPrice(): Flow<Double?>           = db.cartDao().getTotalPrice()


    suspend fun addToCart(product: Product, quantity: Int = 1) {
        val existing = db.cartDao().getCartItemByProductId(product.id)
        if (existing != null) {
            // Si ya existe, solo aumenta la cantidad
            db.cartDao().updateCartItem(existing.copy(quantity = existing.quantity + quantity))
        } else {
            // Si no existe, inserta nuevo
            db.cartDao().insertCartItem(
                CartItem(
                    productId   = product.id,
                    productName = product.name,
                    price       = product.price,
                    quantity    = quantity
                )
            )
        }
    }

    suspend fun removeFromCart(cartItem: CartItem) = db.cartDao().deleteCartItem(cartItem)

    suspend fun updateCartItemQuantity(cartItem: CartItem, newQuantity: Int) {
        if (newQuantity <= 0) {
            db.cartDao().deleteCartItem(cartItem)
        } else {
            db.cartDao().updateCartItem(cartItem.copy(quantity = newQuantity))
        }
    }

    suspend fun clearCart() = db.cartDao().clearCart()
}

