package com.example.proyectologin.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val price: Double,
    val stock: Int,
    var imageUrl: String = "",
    var isActive: Boolean = true,
    @Ignore var quantity: Int = 0
) : Parcelable {
    // Constructor secundario necesario por el @Ignore
    constructor(id: Int, name: String, price: Double, stock: Int) :
            this(id, name, price, stock, "")
}
