package com.cricketzone.performance.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cricketzone.performance.data.model.UserProfile
import com.cricketzone.performance.data.repository.UserRepository
import com.cricketzone.performance.util.AuthManager
import com.cricketzone.performance.util.Role
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class AdminViewModel : ViewModel() {
    private val repo = UserRepository()
    val users = MutableStateFlow<List<UserProfile>>(emptyList())
    private var loadJob: Job? = null

    fun load() {
        loadJob?.cancel()
        if (AuthManager.role == Role.ADMIN) {
            loadJob = viewModelScope.launch {
                repo.getAll().collect {
                    users.value = it
                }
            }
        } else {
            users.value = emptyList()
        }
    }

    fun update(p: UserProfile) = viewModelScope.launch {
        repo.update(p)
    }

    fun delete(uid: String) = viewModelScope.launch {
        repo.delete(uid)
    }
}
