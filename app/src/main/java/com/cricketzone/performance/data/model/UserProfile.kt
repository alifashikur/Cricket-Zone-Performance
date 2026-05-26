package com.cricketzone.performance.data.model

import androidx.annotation.Keep
import com.cricketzone.performance.util.Role

@Keep
data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val fullName: String = "",
    val role: String = Role.VIEWER,
    val assignedCountry: String = "",
    val isActive: Boolean = true,
    val status: String = "approved"
)
