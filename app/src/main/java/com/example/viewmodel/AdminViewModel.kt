package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CheckInRepository
import com.example.data.entity.AdminEntity
import com.example.data.entity.AuditLogEntity
import com.example.data.entity.CheckInEntity
import com.example.data.entity.EventEntity
import com.example.data.entity.StudentEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CheckInRepository(AppDatabase.getDatabase(application))

    private val _adminLoginState = MutableStateFlow<AdminEntity?>(null)
    val adminLoginState: StateFlow<AdminEntity?> = _adminLoginState.asStateFlow()

    private val _adminLoginError = MutableStateFlow<String?>(null)
    val adminLoginError: StateFlow<String?> = _adminLoginError.asStateFlow()

    private val _studentSearchQuery = MutableStateFlow("")
    val studentSearchQuery: StateFlow<String> = _studentSearchQuery.asStateFlow()

    val allStudents: StateFlow<List<StudentEntity>> = _studentSearchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) repository.allStudents
            else repository.studentDao.searchStudents(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEvents: StateFlow<List<EventEntity>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeEvent: StateFlow<EventEntity?> = repository.activeEvent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allCheckIns: StateFlow<List<CheckInEntity>> = repository.allCheckIns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = repository.auditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun loginAdmin(username: String, pass: String) {
        viewModelScope.launch {
            _adminLoginError.value = null
            val admin = repository.verifyAdminLogin(username, pass)
            if (admin != null) {
                _adminLoginState.value = admin
            } else {
                _adminLoginError.value = "Invalid Admin Username or Password!"
            }
        }
    }

    fun logout() {
        _adminLoginState.value = null
    }

    fun updateStudentSearchQuery(query: String) {
        _studentSearchQuery.value = query
    }

    fun createEvent(name: String, description: String, location: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val event = EventEntity(
                id = "EVT-${UUID.randomUUID().toString().take(6).uppercase()}",
                name = name,
                description = description,
                startTime = now,
                endTime = now + (4 * 60 * 60 * 1000),
                status = "ACTIVE",
                locationName = location
            )
            repository.eventDao.deactivateAllEvents()
            repository.eventDao.insertEvent(event)
        }
    }

    fun activateEvent(eventId: String) {
        viewModelScope.launch {
            repository.eventDao.deactivateAllEvents()
            repository.eventDao.setEventStatus(eventId, "ACTIVE")
        }
    }

    fun deleteEvent(event: EventEntity) {
        viewModelScope.launch {
            repository.eventDao.deleteEvent(event)
        }
    }

    fun manualCheckIn(studentId: String, eventId: String) {
        val admin = _adminLoginState.value ?: return
        viewModelScope.launch {
            repository.manualCheckIn(studentId, eventId, admin.username)
        }
    }

    fun undoCheckIn(checkInId: String) {
        val admin = _adminLoginState.value ?: return
        viewModelScope.launch {
            repository.undoCheckIn(checkInId, admin.username)
        }
    }

    fun importStudents(textData: String, onComplete: (Int) -> Unit) {
        viewModelScope.launch {
            val count = repository.importStudentsFromText(textData)
            onComplete(count)
        }
    }

    fun deleteStudent(studentId: String) {
        viewModelScope.launch {
            repository.studentDao.deleteStudentById(studentId)
        }
    }

    fun generateExportCsv(eventId: String?): String {
        val checkins = allCheckIns.value.filter { eventId == null || it.eventId == eventId }
        val sb = StringBuilder()
        sb.append("Checkin_ID,Student_ID,Student_Name,Event_Name,Checkin_Time,Device,IP_Address,Status\n")
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
        for (c in checkins) {
            sb.append("${c.id},${c.studentId},\"${c.studentName}\",\"${c.eventName}\",${sdf.format(java.util.Date(c.checkinTime))},${c.device},${c.ipAddress},${c.status}\n")
        }
        return sb.toString()
    }
}
