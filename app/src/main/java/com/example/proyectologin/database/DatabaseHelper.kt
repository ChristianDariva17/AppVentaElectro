package com.example.proyectologin.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.proyectologin.model.Product
import com.example.proyectologin.model.Sale
import com.example.proyectologin.model.User

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 4
        private const val DATABASE_NAME = "SalesApp.db"

        // Tabla usuarios
        private const val TABLE_USERS = "users"
        private const val COL_ID = "id"
        private const val COL_FULL_NAME = "full_name"
        private const val COL_EMAIL = "email"
        private const val COL_USERNAME = "username"
        private const val COL_PASSWORD = "password"

        fun hashPassword(password: String): String {
            val bytes = java.security.MessageDigest
                .getInstance("SHA-256")
                .digest(password.toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }

        private const val TABLE_PRODUCTS = "products"
        private const val COL_PROD_ID = "prod_id"
        private const val COL_PROD_NAME = "prod_name"
        private const val COL_PROD_PRICE = "prod_price"
        private const val COL_PROD_STOCK = "prod_stock"
        private const val COL_PROD_IMAGE = "prod_image"


        private const val TABLE_SALES = "sales"
        private const val COL_SALE_ID = "sale_id"
        private const val COL_SALE_USERNAME = "sale_username"
        private const val COL_SALE_TOTAL = "sale_total"
        private const val COL_SALE_DATE = "sale_date"
        private const val COL_SALE_DETAIL = "sale_detail"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = ("CREATE TABLE $TABLE_USERS ("
                + "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "$COL_FULL_NAME TEXT,"
                + "$COL_EMAIL TEXT UNIQUE,"
                + "$COL_USERNAME TEXT UNIQUE,"
                + "$COL_PASSWORD TEXT)")
        db.execSQL(createTable)

        val createProducts = ("CREATE TABLE $TABLE_PRODUCTS ("
                + "$COL_PROD_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "$COL_PROD_NAME TEXT,"
                + "$COL_PROD_PRICE REAL,"
                + "$COL_PROD_STOCK INTEGER,"
                + "$COL_PROD_IMAGE TEXT)")
        db.execSQL(createProducts)

        // ← NUEVO: Insertar productos de ejemplo
        insertSampleProducts(db)

        val createSales = ("CREATE TABLE $TABLE_SALES ("
                + "$COL_SALE_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "$COL_SALE_USERNAME TEXT,"
                + "$COL_SALE_TOTAL REAL,"
                + "$COL_SALE_DATE TEXT,"
                + "$COL_SALE_DETAIL TEXT)")
        db.execSQL(createSales)

    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SALES")
        onCreate(db)
    }


    // Registrar una venta
    fun saveSale(username: String, total: Double, detail: String): Long {
        val db = this.writableDatabase
        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
        val currentDate = sdf.format(java.util.Date())
        val values = ContentValues().apply {
            put(COL_SALE_USERNAME, username)
            put(COL_SALE_TOTAL, total)
            put(COL_SALE_DATE, currentDate)
            put(COL_SALE_DETAIL, detail)
        }
        val result = db.insert(TABLE_SALES, null, values)
        db.close()
        return result
    }


    // ← NUEVO: Productos de ejemplo
    private fun insertSampleProducts(db: SQLiteDatabase) {
        val products = listOf(
            Triple("Laptop HP 15\"", 2999.99, 10),
            Triple("Mouse Inalámbrico", 49.90, 50),
            Triple("Teclado Mecánico", 189.90, 30),
            Triple("Monitor 24\"", 799.00, 15),
            Triple("Audífonos Bluetooth", 129.90, 25),
            Triple("Webcam Full HD", 99.90, 20)
        )
        products.forEach { (name, price, stock) ->
            val values = ContentValues().apply {
                put(COL_PROD_NAME, name)
                put(COL_PROD_PRICE, price)
                put(COL_PROD_STOCK, stock)
            }
            db.insert(TABLE_PRODUCTS, null, values)
        }
    }

    // ← NUEVO: Obtener todos los productos
    fun getAllProducts(): List<Product> {
        val productList = mutableListOf<Product>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PRODUCTS", null)
        if (cursor.moveToFirst()) {
            do {
                val product = Product(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PROD_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_NAME)),
                    price = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PROD_PRICE)),
                    stock = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PROD_STOCK))
                )
                productList.add(product)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return productList
    }

    // ← NUEVO: Reducir stock al finalizar compra
    fun updateStock(productId: Int, quantity: Int) {
        val db = this.writableDatabase
        db.execSQL("UPDATE $TABLE_PRODUCTS SET $COL_PROD_STOCK = $COL_PROD_STOCK - $quantity WHERE $COL_PROD_ID = $productId")
        db.close()
    }

    // Obtener historial de ventas de un usuario
    fun getSalesByUser(username: String): List<Sale> {
        val saleList = mutableListOf<Sale>()
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_SALES,
            null,
            "$COL_SALE_USERNAME = ?",
            arrayOf(username),
            null, null,
            "$COL_SALE_ID DESC"  // Las más recientes primero
        )
        if (cursor.moveToFirst()) {
            do {
                val sale = Sale(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SALE_ID)),
                    username = cursor.getString(cursor.getColumnIndexOrThrow(COL_SALE_USERNAME)),
                    total = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SALE_TOTAL)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COL_SALE_DATE)),
                    detail = cursor.getString(cursor.getColumnIndexOrThrow(COL_SALE_DETAIL))
                )
                saleList.add(sale)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return saleList
    }


    // Insertar usuario
    fun addUser(user: User): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_FULL_NAME, user.fullName)
            put(COL_EMAIL, user.email)
            put(COL_USERNAME, user.username)
            put(COL_PASSWORD, user.password)
        }
        val result = db.insert(TABLE_USERS, null, values)
        db.close()
        return result // Retorna -1 si falla, >0 si fue exitoso
    }

    // Verificar si el email ya existe
    fun isEmailExists(email: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_USERS, arrayOf(COL_ID),
            "$COL_EMAIL = ?", arrayOf(email), null, null, null)
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    // Verificar si el username ya existe
    fun isUsernameExists(username: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_USERS, arrayOf(COL_ID),
            "$COL_USERNAME = ?", arrayOf(username), null, null, null)
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    // Verificar credenciales para Login
    fun checkUser(username: String, password: String): Boolean {
        val hashedPassword = hashPassword(password)
        val db = this.readableDatabase
        val cursor = db.query(TABLE_USERS, arrayOf(COL_ID),
            "$COL_USERNAME = ? AND $COL_PASSWORD = ?",
            arrayOf(username, hashedPassword), null, null, null)
        val valid = cursor.count > 0
        cursor.close()
        db.close()
        return valid
    }
}