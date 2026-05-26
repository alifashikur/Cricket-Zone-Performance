package com.cricketzone.performance.data.repository

import com.cricketzone.performance.data.model.UserProfile
import com.cricketzone.performance.util.Col
import com.cricketzone.performance.util.FirebaseHelper
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class UserRepository {
    private val col = FirebaseHelper.db.collection(Col.USERS)

    fun getAll(): Flow<List<UserProfile>> = callbackFlow {
        val l = col.addSnapshotListener { s, _ ->
            s?.let { trySend(it.toObjects(UserProfile::class.java)) }
        }
        awaitClose { l.remove() }
    }

    suspend fun update(p: UserProfile) = try {
        col.document(p.uid).set(p).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun delete(uid: String) = try {
        col.document(uid).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
