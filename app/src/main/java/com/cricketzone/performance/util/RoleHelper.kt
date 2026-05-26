package com.cricketzone.performance.util

object RoleHelper {
    fun canEdit(recordCountry: String): Boolean = when(AuthManager.role) {
        Role.ADMIN       -> true
        Role.CONTRIBUTOR -> AuthManager.country.equals(recordCountry, ignoreCase = true)
        else             -> false
    }
    
    fun canAdd(): Boolean = AuthManager.role != Role.VIEWER
    
    fun isViewer(): Boolean = AuthManager.role == Role.VIEWER
    
    fun isAdmin(): Boolean = AuthManager.role == Role.ADMIN
}
