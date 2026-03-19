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
    @Ignore var quantity: Int = 1 // Default to 1 for UI convenience
) : Parcelable {
    
    // Room necesita un constructor que pueda usar. 
    // Al usar @Ignore, el constructor primario es suficiente si todos los campos tienen valores por defecto o son manejados.
    
    val formattedPrice: String
        get() = "S/ %.2f".format(price)

    val isOutOfStock: Boolean
        get() = stock <= 0
}
