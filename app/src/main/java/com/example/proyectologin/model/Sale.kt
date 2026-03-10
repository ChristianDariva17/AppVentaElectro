package com.example.proyectologin.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val total: Double,
    val date: String,
    val detail: String
)
