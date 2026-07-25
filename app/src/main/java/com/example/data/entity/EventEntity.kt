package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val startTime: Long,
    val endTime: Long,
    val status: String = "ACTIVE", // ACTIVE, UPCOMING, COMPLETED
    val locationName: String = "Main Auditorium Room 101",
    val lat: Double = 13.8188,
    val lng: Double = 100.5143,
    val allowedRadiusMeters: Double = 500.0, // 500m geofence
    val isGpsRequired: Boolean = false,
    val isWifiRequired: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
