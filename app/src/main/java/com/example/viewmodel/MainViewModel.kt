package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CheckInRepository
import com.example.data.entity.AdminEntity
import com.example.data.entity.EventEntity
import com.example.data.entity.StudentEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppMode {
    KIOSK,         // Event Room Front Door Display Mode
    PARTICIPANT,   // Mobile Student Scanning Mode
    ADMIN          // Live Dashboard & Management Mode
}

data class ToastMessage(
    val message: String,
    val isError: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val repository = CheckInRepository(AppDatabase.getDatabase(application))

    private val _currentMode = MutableStateFlow(AppMode.PARTICIPANT)
    val currentMode: StateFlow<AppMode> = _currentMode.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _currentStudent = MutableStateFlow<StudentEntity?>(null)
    val currentStudent: StateFlow<StudentEntity?> = _currentStudent.asStateFlow()

    private val _currentAdmin = MutableStateFlow<AdminEntity?>(null)
    val currentAdmin: StateFlow<AdminEntity?> = _currentAdmin.asStateFlow()

    private val _toastEvent = MutableSharedFlow<ToastMessage>()
    val toastEvent: SharedFlow<ToastMessage> = _toastEvent.asSharedFlow()

    val activeEvent: StateFlow<EventEntity?> = repository.activeEvent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun setAppMode(mode: AppMode) {
        _currentMode.value = mode
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setCurrentStudent(student: StudentEntity?) {
        _currentStudent.value = student
    }

    fun setCurrentAdmin(admin: AdminEntity?) {
        _currentAdmin.value = admin
    }

    fun logoutStudent() {
        _currentStudent.value = null
    }

    fun logoutAdmin() {
        _currentAdmin.value = null
    }

    fun showToast(message: String, isError: Boolean = false) {
        viewModelScope.launch {
            _toastEvent.emit(ToastMessage(message, isError))
        }
    }
}
