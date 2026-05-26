package com.cricketzone.performance.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cricketzone.performance.data.model.UserProfile
import com.cricketzone.performance.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object PendingApproval : AuthState()
    data class Success(val p: UserProfile) : AuthState()
    data class Error(val msg: String) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val repo = AuthRepository()
    val state = MutableStateFlow<AuthState>(AuthState.Idle)

    fun signIn(email: String, pass: String) = viewModelScope.launch {
        state.value = AuthState.Loading
        repo.signIn(email, pass).fold(
            onSuccess = { state.value = AuthState.Success(it) },
            onFailure = { 
                if (it.message == "PENDING_APPROVAL") {
                    state.value = AuthState.PendingApproval
                } else {
                    state.value = AuthState.Error(it.message ?: "Error")
                }
            }
        )
    }

    fun signUp(email: String, pass: String, name: String, role: String, country: String) = viewModelScope.launch {
        state.value = AuthState.Loading
        repo.signUp(email, pass, name, role, country).fold(
            onSuccess = { state.value = AuthState.Success(it) },
            onFailure = { state.value = AuthState.Error(it.message ?: "Error") }
        )
    }

    fun signOut() {
        repo.signOut()
        state.value = AuthState.Idle
    }

    fun restore() = viewModelScope.launch {
        val p = repo.restoreSession()
        if (p != null) {
            state.value = AuthState.Success(p)
        }
    }

    fun resetState() {
        state.value = AuthState.Idle
    }
}
