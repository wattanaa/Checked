package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CheckInRepository
import com.example.data.CheckInResult
import com.example.data.entity.CheckInEntity
import com.example.data.entity.StudentEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class ScanUiState {
    object Idle : ScanUiState()
    object Processing : ScanUiState()
    data class Success(val checkIn: CheckInEntity, val message: String) : ScanUiState()
    data class Error(val reason: String, val code: String) : ScanUiState()
}

class StudentViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CheckInRepository(AppDatabase.getDatabase(application))

    private val _studentLoginState = MutableStateFlow<StudentEntity?>(null)
    val studentLoginState: StateFlow<StudentEntity?> = _studentLoginState.asStateFlow()

    private val _scanState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val scanState: StateFlow<ScanUiState> = _scanState.asStateFlow()

    private val _loginErrorMessage = MutableStateFlow<String?>(null)
    val loginErrorMessage: StateFlow<String?> = _loginErrorMessage.asStateFlow()

    val activeEvent = repository.activeEvent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val myCheckIns: StateFlow<List<CheckInEntity>> = _studentLoginState
        .flatMapLatest { student ->
            if (student != null) repository.checkInDao.getAllCheckIns()
                .map { list -> list.filter { it.studentId == student.studentId } }
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun loginStudent(studentId: String, fullname: String) {
        viewModelScope.launch {
            _loginErrorMessage.value = null
            val student = repository.verifyStudentLogin(studentId, fullname)
            if (student != null) {
                _studentLoginState.value = student
            } else {
                _loginErrorMessage.value = "Invalid Student ID or Full Name! Please verify your official student credentials."
            }
        }
    }

    fun processScannedQr(rawQrString: String) {
        val student = _studentLoginState.value ?: return
        if (_scanState.value is ScanUiState.Processing) return

        viewModelScope.launch {
            _scanState.value = ScanUiState.Processing
            val result = repository.processScanCheckIn(
                rawQrContent = rawQrString,
                student = student,
                deviceInfo = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}",
                ipAddress = "192.168.1." + (100..200).random()
            )

            _scanState.value = when (result) {
                is CheckInResult.Success -> ScanUiState.Success(result.checkIn, result.message)
                is CheckInResult.Error -> ScanUiState.Error(result.reason, result.code)
            }
        }
    }

    fun resetScanState() {
        _scanState.value = ScanUiState.Idle
    }

    fun logout() {
        _studentLoginState.value = null
        _scanState.value = ScanUiState.Idle
    }
}
