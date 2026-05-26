package com.cricketzone.performance.data.repository

import com.cricketzone.performance.data.model.Performance
import com.cricketzone.performance.util.Col
import com.cricketzone.performance.util.FirebaseHelper
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class PerformanceRepository {
    private val col = FirebaseHelper.db.collection(Col.PERF)

    fun getAll(): Flow<List<Performance>> = callbackFlow {
        val l = col.addSnapshotListener { s, e ->
            if (e != null) {
                android.util.Log.e("PerfRepo", "Error listening to perfs", e)
                return@addSnapshotListener
            }
            s?.let { trySend(it.toObjects(Performance::class.java)) }
        }
        awaitClose { l.remove() }
    }

    fun getByPlayer(pid: String): Flow<List<Performance>> = callbackFlow {
        val l = col.whereEqualTo("playerId", pid).addSnapshotListener { s, _ ->
            s?.let { trySend(it.toObjects(Performance::class.java)) }
        }
        awaitClose { l.remove() }
    }

    suspend fun add(p: Performance) = try {
        val r = col.document()
        col.document(r.id).set(p.copy(id = r.id)).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun update(p: Performance) = try {
        col.document(p.id).set(p).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun delete(id: String) = try {
        col.document(id).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
