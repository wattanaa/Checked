package com.example.data

import com.example.data.dao.*
import com.example.data.entity.*
import com.example.security.QrTokenPayload
import kotlinx.coroutines.flow.Flow
import java.util.UUID

sealed class CheckInResult {
    data class Success(val checkIn: CheckInEntity, val message: String) : CheckInResult()
    data class Error(val reason: String, val code: String) : CheckInResult()
}

class CheckInRepository(private val db: AppDatabase) {

    val studentDao = db.studentDao()
    val eventDao = db.eventDao()
    val checkInDao = db.checkInDao()
    val qrTokenDao = db.qrTokenDao()
    val adminDao = db.adminDao()
    val auditLogDao = db.auditLogDao()

    val allStudents: Flow<List<StudentEntity>> = studentDao.getAllStudents()
    val allEvents: Flow<List<EventEntity>> = eventDao.getAllEvents()
    val activeEvent: Flow<EventEntity?> = eventDao.getActiveEvent()
    val allCheckIns: Flow<List<CheckInEntity>> = checkInDao.getAllCheckIns()
    val auditLogs: Flow<List<AuditLogEntity>> = auditLogDao.getAllLogs()

    // 1. Verify Student Credentials for Mobile Login
    suspend fun verifyStudentLogin(studentIdInput: String, fullnameInput: String): StudentEntity? {
        val cleanId = studentIdInput.trim()
        val cleanName = fullnameInput.trim()

        val student = studentDao.getStudentById(cleanId)
        return if (student != null && student.fullname.equals(cleanName, ignoreCase = true)) {
            auditLogDao.insertLog(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    actor = student.studentId,
                    action = "STUDENT_LOGIN",
                    details = "Student ${student.fullname} logged in successfully."
                )
            )
            student
        } else {
            auditLogDao.insertLog(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    actor = cleanId.ifEmpty { "UNKNOWN" },
                    action = "FAILED_LOGIN",
                    details = "Failed login attempt for ID: $cleanId, Name: $cleanName"
                )
            )
            null
        }
    }

    // 2. Generate and rotate active QR Token for Kiosk
    suspend fun generateNewRotatingToken(eventId: String, kioskId: String = "KIOSK-01"): QrTokenPayload {
        val payload = QrTokenPayload.generate(eventId = eventId, kioskId = kioskId)
        val entity = QrTokenEntity(
            id = UUID.randomUUID().toString(),
            token = payload.toJsonString(),
            eventId = eventId,
            kioskId = kioskId,
            nonce = payload.nonce,
            issuedAt = payload.issuedAt,
            expireAt = payload.expireAt,
            isUsed = false
        )
        qrTokenDao.insertToken(entity)
        return payload
    }

    // 3. Process Check-in Scan with Anti-cheating verification
    suspend fun processScanCheckIn(
        rawQrContent: String,
        student: StudentEntity,
        deviceInfo: String = "Mobile Phone (Android)",
        ipAddress: String = "192.168.1.110",
        userLat: Double = 0.0,
        userLng: Double = 0.0
    ): CheckInResult {
        val now = System.currentTimeMillis()

        // Step A: Parse QR Token
        val payload = QrTokenPayload.parse(rawQrContent)
            ?: return CheckInResult.Error("Invalid QR Code format. Please scan an official Kiosk QR Code.", "INVALID_FORMAT")

        // Step B: Verify HMAC Signature
        if (!QrTokenPayload.verifySignature(payload)) {
            auditLogDao.insertLog(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    actor = student.studentId,
                    action = "SECURITY_ALERT",
                    details = "Tampered or modified QR signature detected!"
                )
            )
            return CheckInResult.Error("Security Error: Modified or forged QR Code detected!", "MODIFIED_QR")
        }

        // Step C: Verify Expiration (60s Window)
        if (now > payload.expireAt) {
            return CheckInResult.Error("QR Code expired. The QR refreshes every 60s. Please scan the current QR code on the Kiosk display.", "EXPIRED_QR")
        }

        // Step D: Get Target Event
        val event = eventDao.getEventById(payload.eventId)
            ?: return CheckInResult.Error("The scanned event is no longer active.", "EVENT_NOT_FOUND")

        if (event.status != "ACTIVE") {
            return CheckInResult.Error("This event is not currently active for check-in.", "EVENT_INACTIVE")
        }

        // Step E: Check Duplicate Check-in
        val existingCheckIn = checkInDao.getCheckInByStudentAndEvent(student.studentId, event.id)
        if (existingCheckIn != null) {
            return CheckInResult.Error("Student ${student.fullname} has already checked in to this event at ${formatTime(existingCheckIn.checkinTime)}.", "ALREADY_CHECKED_IN")
        }

        // Step F: Verify Student Database Match
        val dbStudent = studentDao.getStudentById(student.studentId)
            ?: return CheckInResult.Error("Student ID not found in official student database.", "STUDENT_NOT_FOUND")

        if (!dbStudent.fullname.equals(student.fullname, ignoreCase = true)) {
            return CheckInResult.Error("Student ID and Full Name mismatch.", "MISMATCH_CREDENTIALS")
        }

        // Step G: Create Check-in Record
        val checkIn = CheckInEntity(
            id = UUID.randomUUID().toString(),
            studentId = student.studentId,
            studentName = student.fullname,
            eventId = event.id,
            eventName = event.name,
            checkinTime = now,
            device = deviceInfo,
            ipAddress = ipAddress,
            lat = userLat,
            lng = userLng,
            verificationMethod = "QR_ROTATING",
            status = if (now > event.startTime + (15 * 60 * 1000)) "LATE" else "SUCCESS",
            isSynced = true
        )

        checkInDao.insertCheckIn(checkIn)
        qrTokenDao.markTokenAsUsed(payload.toJsonString())

        auditLogDao.insertLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                actor = student.studentId,
                action = "CHECKIN_SUCCESS",
                details = "Checked in to ${event.name} via rotating QR token. Status: ${checkIn.status}"
            )
        )

        return CheckInResult.Success(checkIn, "Check-in successful! Welcome to ${event.name}.")
    }

    // 4. Manual Check-in by Admin
    suspend fun manualCheckIn(studentId: String, eventId: String, adminUsername: String): Boolean {
        val student = studentDao.getStudentById(studentId) ?: return false
        val event = eventDao.getEventById(eventId) ?: return false

        val checkIn = CheckInEntity(
            id = UUID.randomUUID().toString(),
            studentId = student.studentId,
            studentName = student.fullname,
            eventId = event.id,
            eventName = event.name,
            checkinTime = System.currentTimeMillis(),
            device = "Admin Manual Check-in ($adminUsername)",
            ipAddress = "127.0.0.1",
            verificationMethod = "MANUAL_ADMIN",
            status = "SUCCESS",
            isSynced = true
        )

        checkInDao.insertCheckIn(checkIn)
        auditLogDao.insertLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                actor = adminUsername,
                action = "MANUAL_CHECKIN",
                details = "Admin $adminUsername manually checked in student ${student.fullname} (${student.studentId})"
            )
        )
        return true
    }

    // 5. Undo Check-in
    suspend fun undoCheckIn(checkInId: String, adminUsername: String) {
        checkInDao.deleteCheckInById(checkInId)
        auditLogDao.insertLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                actor = adminUsername,
                action = "UNDO_CHECKIN",
                details = "Admin $adminUsername removed check-in record ID: $checkInId"
            )
        )
    }

    // 6. Import Students from CSV or Text Roster
    suspend fun importStudentsFromText(textData: String): Int {
        val lines = textData.lines().filter { it.isNotBlank() }
        val importedList = mutableListOf<StudentEntity>()

        for (line in lines) {
            val parts = line.split(",", "\t", ";").map { it.trim() }
            if (parts.size >= 2) {
                val studentId = parts[0]
                val fullname = parts[1]
                if (studentId.contains(Regex("\\d{4,}")) && fullname.length >= 2) {
                    val email = if (parts.size >= 3 && parts[2].contains("@")) parts[2] else "$studentId@univ.edu"
                    val dept = if (parts.size >= 4) parts[3] else "General Science"
                    importedList.add(
                        StudentEntity(
                            id = "S_$studentId",
                            studentId = studentId,
                            fullname = fullname,
                            email = email,
                            department = dept
                        )
                    )
                }
            }
        }

        if (importedList.isNotEmpty()) {
            studentDao.insertStudents(importedList)
            auditLogDao.insertLog(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    actor = "ADMIN",
                    action = "IMPORT_STUDENTS",
                    details = "Imported ${importedList.size} students from document text/file."
                )
            )
        }
        return importedList.size
    }

    // 7. Verify Admin Login
    suspend fun verifyAdminLogin(username: String, passwordInput: String): AdminEntity? {
        val admin = adminDao.getAdminByUsername(username.trim())
        return if (admin != null && admin.passwordHash == passwordInput.trim()) {
            auditLogDao.insertLog(
                AuditLogEntity(
                    id = UUID.randomUUID().toString(),
                    actor = admin.username,
                    action = "ADMIN_LOGIN",
                    details = "Admin ${admin.fullname} logged in with role: ${admin.role}"
                )
            )
            admin
        } else null
    }

    private fun formatTime(millis: Long): String {
        val sdf = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(millis))
    }
}
