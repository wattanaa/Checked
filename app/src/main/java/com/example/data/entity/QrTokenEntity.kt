package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "qr_tokens")
data class QrTokenEntity(
    @PrimaryKey val id: String,
    val token: String,
    val eventId: String,
    val kioskId: String,
    val nonce: String,
    val issuedAt: Long,
    val expireAt: Long,
    val isUsed: Boolean = false
)
