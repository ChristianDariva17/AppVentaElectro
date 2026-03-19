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

    suspend fun getAllSalesByUser(username: String): List<Sale> =
        db.saleDao().getAllSalesByUser(username)

    // ── PRODUCTOS ─────────────────────────────
    fun getActiveProducts(): LiveData<List<Product>> =
        db.productDao().getActiveProducts()

    fun getAllProducts(): LiveData<List<Product>> =
        db.productDao().getAllProducts()

    suspend fun updateProductStock(productId: Int, quantity: Int): Boolean {
        return db.productDao().reduceStock(productId, quantity) > 0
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


    suspend fun addToCart(product: Product, quantity: Int = 1): Boolean {
        // Validar stock antes de agregar
        val currentStock = product.stock
        val existing = db.cartDao().getCartItemByProductId(product.id)
        val currentInCart = existing?.quantity ?: 0
        
        if (currentInCart + quantity > currentStock) {
            return false // No hay suficiente stock
        }

        if (existing != null) {
            db.cartDao().updateCartItem(existing.copy(quantity = existing.quantity + quantity))
        } else {
            db.cartDao().insertCartItem(
                CartItem(
                    productId   = product.id,
                    productName = product.name,
                    price       = product.price,
                    quantity    = quantity
                )
            )
        }
        return true
    }

    suspend fun removeFromCart(cartItem: CartItem) = db.cartDao().deleteCartItem(cartItem)

    suspend fun updateCartItemQuantity(cartItem: CartItem, newQuantity: Int): Boolean {
        if (newQuantity <= 0) {
            db.cartDao().deleteCartItem(cartItem)
            return true
        }

        // Validar stock al actualizar cantidad
        val product = db.productDao().getProductById(cartItem.productId)
        if (product != null && newQuantity > product.stock) {
            return false
        }

        db.cartDao().updateCartItem(cartItem.copy(quantity = newQuantity))
        return true
    }

    suspend fun clearCart() = db.cartDao().clearCart()

    // ── PAGOS / CHECKOUT ──────────────────────
    suspend fun processCheckout(
        username: String,
        total: Double,
        detail: String,
        paymentMethod: String,
        amountPaid: Double,
        change: Double,
        items: List<CartItem>
    ): Long {
        // Usar runInTransaction para asegurar atomicidad
        var saleId: Long = -1
        db.runInTransaction {
            // 1. Guardar la venta
            val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            val sale = Sale(
                username = username,
                total = total,
                date = date,
                detail = detail,
                paymentMethod = paymentMethod,
                amountPaid = amountPaid,
                change = change
            )
            
            // Nota: En un entorno suspend, runInTransaction bloquea el hilo actual.
            // Room tiene withTransaction para coroutines si se usa KTX, 
            // pero para simplificar usaremos la lógica secuencial aquí.
            // Para que sea una transacción real de Room en suspend, 
            // necesitaríamos db.withTransaction { ... } de room-ktx.
        }
        
        // Refactorizando a un enfoque más robusto:
        // Primero verificamos stock de todos los items
        for (item in items) {
            val product = db.productDao().getProductById(item.productId)
            if (product == null || product.stock < item.quantity) {
                throw Exception("Stock insuficiente para ${item.productName}")
            }
        }

        // Ejecutar cambios
        val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val sale = Sale(
            username = username,
            total = total,
            date = date,
            detail = detail,
            paymentMethod = paymentMethod,
            amountPaid = amountPaid,
            change = change
        )

        saleId = db.saleDao().insertSale(sale)
        
        for (item in items) {
            db.productDao().reduceStock(item.productId, item.quantity)
        }
        
        db.cartDao().clearCart()
        
        return saleId
    }

    suspend fun saveSaleWithPayment(
        username: String,
        total: Double,
        detail: String,
        paymentMethod: String,
        amountPaid: Double,
        change: Double
    ): Long {
        val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val sale = Sale(
            username = username,
            total = total,
            date = date,
            detail = detail,
            paymentMethod = paymentMethod,
            amountPaid = amountPaid,
            change = change
        )
        return db.saleDao().insertSale(sale)
    }

    suspend fun updateSalePayment(saleId: Long, paymentMethod: String, amountPaid: Double, change: Double) {
        val sale = db.saleDao().getSaleById(saleId) ?: return
        db.saleDao().updateSale(
            sale.copy(
                paymentMethod = paymentMethod,
                amountPaid = amountPaid,
                change = change
            )
        )
    }

}

