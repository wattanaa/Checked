package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "checkins")
data class CheckInEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val studentName: String,
    val eventId: String,
    val eventName: String,
    val checkinTime: Long,
    val device: String,
    val ipAddress: String,
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val verificationMethod: String = "QR_ROTATING", // QR_ROTATING, MANUAL_ADMIN, OFFLINE_SYNC
    val status: String = "SUCCESS", // SUCCESS, LATE, FLAGGED
    val isSynced: Boolean = true
)
