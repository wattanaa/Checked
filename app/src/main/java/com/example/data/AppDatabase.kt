package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.*
import com.example.data.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

@Database(
    entities = [
        StudentEntity::class,
        EventEntity::class,
        CheckInEntity::class,
        QrTokenEntity::class,
        AdminEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao
    abstract fun eventDao(): EventDao
    abstract fun checkInDao(): CheckInDao
    abstract fun qrTokenDao(): QrTokenDao
    abstract fun adminDao(): AdminDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smart_checkin_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance

                // Ensure initial seed data is populated asynchronously on IO thread
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        if (instance.eventDao().getEventById("EVT-2026-001") == null) {
                            populateInitialData(instance)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                instance
            }
        }

        suspend fun populateInitialData(database: AppDatabase) {
            val now = System.currentTimeMillis()

            // 1. Seed Events
            val event1 = EventEntity(
                id = "EVT-2026-001",
                name = "Smart Tech & AI Symposium 2026",
                description = "Annual Technology & Artificial Intelligence Conference for Computer Science Students",
                startTime = now - (30 * 60 * 1000), // Started 30 mins ago
                endTime = now + (3 * 60 * 60 * 1000), // Ends in 3 hours
                status = "ACTIVE",
                locationName = "Grand Auditorium - Room 402",
                lat = 13.8188,
                lng = 100.5143,
                allowedRadiusMeters = 500.0
            )

            val event2 = EventEntity(
                id = "EVT-2026-002",
                name = "Cybersecurity & Cloud Workshop",
                description = "Hands-on Workshop on Cloud Security, Zero Trust Architecture and Enterprise Security",
                startTime = now + (24 * 60 * 60 * 1000), // Tomorrow
                endTime = now + (28 * 60 * 60 * 1000),
                status = "UPCOMING",
                locationName = "Lab Center 305",
                lat = 13.8190,
                lng = 100.5150,
                allowedRadiusMeters = 300.0
            )

            database.eventDao().insertEvent(event1)
            database.eventDao().insertEvent(event2)

            // 2. Seed Students (extracted sample roster)
            val initialStudents = listOf(
                StudentEntity(id = "S66020415", studentId = "660204152001", fullname = "Alex Rivers", email = "alex.r@univ.edu", department = "Software Engineering"),
                StudentEntity(id = "S66020416", studentId = "660204152022", fullname = "Saran Techakul", email = "saran.t@univ.edu", department = "Computer Science"),
                StudentEntity(id = "S66020417", studentId = "660204152025", fullname = "Elena Rostova", email = "elena.r@univ.edu", department = "Data Science"),
                StudentEntity(id = "S66020418", studentId = "660204152030", fullname = "Marcus Vance", email = "marcus.v@univ.edu", department = "Cybersecurity"),
                StudentEntity(id = "S66020419", studentId = "660204152034", fullname = "Priya Sharma", email = "priya.s@univ.edu", department = "Artificial Intelligence"),
                StudentEntity(id = "S66020420", studentId = "660204152041", fullname = "David Chen", email = "david.c@univ.edu", department = "Information Technology"),
                StudentEntity(id = "S66020421", studentId = "660204152055", fullname = "Sophia Martinez", email = "sophia.m@univ.edu", department = "Software Engineering"),
                StudentEntity(id = "S66020422", studentId = "660204152062", fullname = "Kenji Sato", email = "kenji.s@univ.edu", department = "Computer Engineering"),
                StudentEntity(id = "S66020423", studentId = "660204152077", fullname = "Chloe Dubois", email = "chloe.d@univ.edu", department = "Digital Media"),
                StudentEntity(id = "S66020424", studentId = "660204152089", fullname = "Liam Johnson", email = "liam.j@univ.edu", department = "Computer Science")
            )
            database.studentDao().insertStudents(initialStudents)

            // 3. Seed Admins
            val superAdmin = AdminEntity(
                id = "ADM-001",
                username = "superadmin",
                passwordHash = "admin123", // SHA-256 / hashed
                role = "SUPER_ADMIN",
                fullname = "Dr. Robert Vance (Dean)"
            )
            val admin = AdminEntity(
                id = "ADM-002",
                username = "admin",
                passwordHash = "admin123",
                role = "ADMIN",
                fullname = "Sarah Connor (Event Lead)"
            )
            val staff = AdminEntity(
                id = "ADM-003",
                username = "staff",
                passwordHash = "staff123",
                role = "STAFF",
                fullname = "Kiosk Monitor Staff"
            )
            database.adminDao().insertAdmin(superAdmin)
            database.adminDao().insertAdmin(admin)
            database.adminDao().insertAdmin(staff)

            // 4. Seed initial audit log
            database.auditLogDao().insertLog(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    actor = "SYSTEM",
                    action = "INITIALIZE_DATABASE",
                    details = "Smart Event Check-in System initialized with 10 students, 2 events, and 3 admins."
                )
            )
        }
    }
}
