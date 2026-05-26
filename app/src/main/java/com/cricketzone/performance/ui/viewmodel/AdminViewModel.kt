package com.cricketzone.performance.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cricketzone.performance.data.model.UserProfile
import com.cricketzone.performance.data.repository.UserRepository
import com.cricketzone.performance.util.AuthManager
import com.cricketzone.performance.util.Col
import com.cricketzone.performance.util.FirebaseHelper
import com.cricketzone.performance.util.Role
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class Notification(
    val id: String = "",
    val type: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val fromEmail: String = "",
    val country: String = "",
    val status: String = "unread",
    val createdAt: Long = 0
)

class AdminViewModel : ViewModel() {
    private val repo = UserRepository()
    private val db = FirebaseHelper.db
    
    val users = MutableStateFlow<List<UserProfile>>(emptyList())
    val pendingUsers = MutableStateFlow<List<UserProfile>>(emptyList())
    val notifications = MutableStateFlow<List<Notification>>(emptyList())
    
    private var loadJob: Job? = null

    fun load() {
        loadJob?.cancel()
        if (AuthManager.role == Role.ADMIN) {
            loadJob = viewModelScope.launch {
                launch { repo.getAll().collect { users.value = it } }
                launch { getPendingUsers().collect { pendingUsers.value = it } }
                launch { getNotifications().collect { notifications.value = it } }
            }
        } else {
            users.value = emptyList()
            pendingUsers.value = emptyList()
            notifications.value = emptyList()
        }
    }

    private fun getPendingUsers(): Flow<List<UserProfile>> = callbackFlow {
        val l = db.collection(Col.USERS).whereEqualTo("status", "pending")
            .addSnapshotListener { s, _ ->
                s?.let { trySend(it.toObjects(UserProfile::class.java)) }
            }
        awaitClose { l.remove() }
    }

    private fun getNotifications(): Flow<List<Notification>> = callbackFlow {
        val l = db.collection(Col.NOTIFICATIONS)
            .addSnapshotListener { s, _ ->
                s?.let { trySend(it.toObjects(Notification::class.java).mapIndexed { i, n -> n.copy(id = it.documents[i].id) }) }
            }
        awaitClose { l.remove() }
    }

    fun approveUser(uid: String) = viewModelScope.launch {
        db.collection(Col.USERS).document(uid)
            .update(mapOf("isActive" to true, "status" to "approved")).await()
        
        db.collection(Col.NOTIFICATIONS).whereEqualTo("fromUid", uid).get().await()
            .documents.forEach { it.reference.update("status", "read") }
    }

    fun rejectUser(uid: String) = viewModelScope.launch {
        db.collection(Col.USERS).document(uid).delete().await()
        
        db.collection(Col.NOTIFICATIONS).whereEqualTo("fromUid", uid).get().await()
            .documents.forEach { it.reference.delete() }
    }

    fun update(p: UserProfile) = viewModelScope.launch {
        repo.update(p)
    }

    fun delete(uid: String) = viewModelScope.launch {
        repo.delete(uid)
    }
}
