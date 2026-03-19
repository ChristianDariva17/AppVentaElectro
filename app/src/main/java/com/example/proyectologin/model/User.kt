package com.example.proyectologin.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fullName: String,
    val email: String,
    val username: String,
    val password: String
) {
    val maskedEmail: String
        get() {
            val atIndex = email.indexOf("@")
            if (atIndex <= 1) return email
            val prefix = email.take(1)
            val domain = email.substring(atIndex)
            return "$prefix****$domain"
        }
}
