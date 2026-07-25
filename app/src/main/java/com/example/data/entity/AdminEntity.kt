package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "admins")
data class AdminEntity(
    @PrimaryKey val id: String,
    val username: String,
    val passwordHash: String,
    val role: String, // SUPER_ADMIN, ADMIN, STAFF
    val fullname: String
)
