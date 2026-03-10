package com.example.proyectologin.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.proyectologin.database.dao.ProductDao
import com.example.proyectologin.database.dao.SaleDao
import com.example.proyectologin.database.dao.UserDao
import com.example.proyectologin.model.Product
import com.example.proyectologin.model.Sale
import com.example.proyectologin.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [User::class, Product::class, Sale::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun saleDao(): SaleDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "SalesApp.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    // Inserta productos de ejemplo la primera vez
    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateProducts(database.productDao())
                }
            }
        }

        suspend fun populateProducts(productDao: ProductDao) {
            val products = listOf(
                Product(name = "Laptop HP 15\"", price = 2999.99, stock = 10),
                Product(name = "Mouse Inalámbrico", price = 49.90, stock = 50),
                Product(name = "Teclado Mecánico", price = 189.90, stock = 30),
                Product(name = "Monitor 24\"", price = 799.00, stock = 15),
                Product(name = "Audífonos Bluetooth", price = 129.90, stock = 25),
                Product(name = "Webcam Full HD", price = 99.90, stock = 20)
            )
            productDao.insertAllProducts(products)
        }
    }
}
