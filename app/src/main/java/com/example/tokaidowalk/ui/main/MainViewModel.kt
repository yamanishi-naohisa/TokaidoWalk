package com.example.tokaidowalk.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.example.tokaidowalk.TokaidoApplication
import com.example.tokaidowalk.data.database.UserProgress
import com.example.tokaidowalk.data.database.WalkingSession
import com.example.tokaidowalk.service.PermissionHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class MainUiState(
    val progress: UserProgress? = null,
    val sessions: List<WalkingSession> = emptyList(),
    val hasPermissions: Boolean = false,
    val isLoading: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as TokaidoApplication).repository

    private val _hasPermissions = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(false)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.getProgressLive().asFlow(),
                repository.getAllSessions().asFlow(),
                _hasPermissions,
                _isLoading
            ) { progress, sessions, hasPermissions, isLoading ->
                MainUiState(
                    progress = progress,
                    sessions = sessions,
                    hasPermissions = hasPermissions,
                    isLoading = isLoading
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    init {
        checkPermissions()
    }

    fun checkPermissions() {
        val hasPermissions = PermissionHelper.hasAllPermissions(getApplication())
        _hasPermissions.value = hasPermissions
    }

    fun refresh() {
        checkPermissions()
    }
}

