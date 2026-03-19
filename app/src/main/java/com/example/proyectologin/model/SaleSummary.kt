package com.example.proyectologin.model

import androidx.room.ColumnInfo

data class SaleSummary(
    @ColumnInfo(name = "date")        val date: String,
    @ColumnInfo(name = "totalAmount") val totalAmount: Double,
    @ColumnInfo(name = "saleCount")   val saleCount: Int
)
