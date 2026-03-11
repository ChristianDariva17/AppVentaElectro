package com.example.proyectologin.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.proyectologin.database.dao.CartDao
import com.example.proyectologin.database.dao.ProductDao
import com.example.proyectologin.database.dao.SaleDao
import com.example.proyectologin.database.dao.UserDao
import com.example.proyectologin.model.Product
import com.example.proyectologin.model.Sale
import com.example.proyectologin.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.proyectologin.model.CartItem

@Database(
    entities = [User::class, Product::class, Sale::class, CartItem::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun saleDao(): SaleDao
    abstract fun cartDao(): CartDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "proyectologin_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {   // ← AGREGA ESTO
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Se ejecuta solo la primera vez que se crea la BD
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    prepopulateProducts(database.productDao())
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        // Productos iniciales
        private suspend fun prepopulateProducts(productDao: ProductDao) {
            val products = listOf(
                Product(name = "Laptop HP 15\"",      price = 2999.99, stock = 10),
                Product(name = "Mouse Inalámbrico",   price = 49.90,   stock = 50),
                Product(name = "Teclado Mecánico",    price = 189.90,  stock = 30),
                Product(name = "Monitor 24\"",         price = 799.00,  stock = 15),
                Product(name = "Auriculares Bluetooth", price = 129.90, stock = 25),
                Product(name = "Webcam HD",            price = 89.90,   stock = 20)
            )
            products.forEach { productDao.insertProduct(it) }
        }
    }
}
