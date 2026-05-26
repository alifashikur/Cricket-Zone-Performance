package com.cricketzone.performance.data.repository

import com.cricketzone.performance.data.model.Ground
import com.cricketzone.performance.util.Col
import com.cricketzone.performance.util.FirebaseHelper
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class GroundRepository {
    private val col = FirebaseHelper.db.collection(Col.GROUNDS)

    fun getAll(): Flow<List<Ground>> = callbackFlow {
        val l = col.addSnapshotListener { s, e ->
            if (e != null) {
                android.util.Log.e("GroundRepo", "Error listening to grounds", e)
                return@addSnapshotListener
            }
            s?.let { trySend(it.toObjects(Ground::class.java)) }
        }
        awaitClose { l.remove() }
    }

    fun getByCountry(c: String): Flow<List<Ground>> = callbackFlow {
        val l = col.whereEqualTo("country", c).addSnapshotListener { s, _ ->
            s?.let { trySend(it.toObjects(Ground::class.java)) }
        }
        awaitClose { l.remove() }
    }

    suspend fun add(g: Ground): Result<Unit> = try {
        val ref = col.document()
        col.document(ref.id).set(g.copy(id = ref.id)).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun update(g: Ground) = try {
        col.document(g.id).set(g).await()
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
