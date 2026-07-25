package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CheckInRepository
import com.example.data.entity.CheckInEntity
import com.example.data.entity.EventEntity
import com.example.security.QrTokenPayload
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class KioskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CheckInRepository(AppDatabase.getDatabase(application))

    private val _selectedEvent = MutableStateFlow<EventEntity?>(null)
    val selectedEvent: StateFlow<EventEntity?> = _selectedEvent.asStateFlow()

    private val _activeTokenPayload = MutableStateFlow<QrTokenPayload?>(null)
    val activeTokenPayload: StateFlow<QrTokenPayload?> = _activeTokenPayload.asStateFlow()

    private val _secondsRemaining = MutableStateFlow(60)
    val secondsRemaining: StateFlow<Int> = _secondsRemaining.asStateFlow()

    private var timerJob: Job? = null

    val activeEventFlow: StateFlow<EventEntity?> = repository.activeEvent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allEventsFlow: StateFlow<List<EventEntity>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val eventCheckIns: StateFlow<List<CheckInEntity>> = _selectedEvent
        .flatMapLatest { event ->
            if (event != null) repository.checkInDao.getCheckInsForEvent(event.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            activeEventFlow.collect { event ->
                if (_selectedEvent.value == null && event != null) {
                    selectEvent(event)
                }
            }
        }
    }

    fun selectEvent(event: EventEntity) {
        _selectedEvent.value = event
        startRotationLoop()
    }

    fun startRotationLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val currentEvt = _selectedEvent.value ?: activeEventFlow.value
                if (currentEvt != null) {
                    // Generate brand-new 60-second token
                    val newToken = repository.generateNewRotatingToken(currentEvt.id, "KIOSK-MAIN-01")
                    _activeTokenPayload.value = newToken
                    _secondsRemaining.value = 60

                    // Countdown loop from 60 down to 0
                    for (sec in 60 downTo 1) {
                        _secondsRemaining.value = sec
                        delay(1000L)
                    }
                } else {
                    delay(2000L)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
