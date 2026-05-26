package com.cricketzone.performance.util

import com.cricketzone.performance.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object AuthManager {
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile = _userProfile.asStateFlow()

    var profile: UserProfile?
        get() = _userProfile.value
        set(value) {
            _userProfile.value = value
        }

    val isLoggedIn: Boolean get() = _userProfile.value != null
    val role: String get() = _userProfile.value?.role ?: Role.VIEWER
    val country: String get() = _userProfile.value?.assignedCountry ?: ""

    fun clear() {
        _userProfile.value = null
    }
}
