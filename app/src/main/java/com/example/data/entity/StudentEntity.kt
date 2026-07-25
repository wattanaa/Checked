package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: String, // uuid or student_id
    val studentId: String,
    val fullname: String,
    val email: String = "",
    val department: String = "Computer Science",
    val status: String = "ACTIVE",
    val createdAt: Long = System.currentTimeMillis()
)
