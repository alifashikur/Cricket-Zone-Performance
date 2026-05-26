package com.cricketzone.performance.data.repository

import com.cricketzone.performance.data.model.Player
import com.cricketzone.performance.util.Col
import com.cricketzone.performance.util.FirebaseHelper
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class PlayerRepository {
    private val col = FirebaseHelper.db.collection(Col.PLAYERS)

    fun getAll(): Flow<List<Player>> = callbackFlow {
        val l = col.addSnapshotListener { s, e ->
            if (e != null) {
                android.util.Log.e("PlayerRepo", "Error listening to players", e)
                return@addSnapshotListener
            }
            s?.let { 
                val list = it.toObjects(Player::class.java)
                android.util.Log.d("PlayerRepo", "Fetched ${list.size} players")
                trySend(list) 
            }
        }
        awaitClose { l.remove() }
    }

    fun getByCountry(c: String): Flow<List<Player>> = callbackFlow {
        val l = col.whereEqualTo("country", c).addSnapshotListener { s, _ ->
            s?.let { trySend(it.toObjects(Player::class.java)) }
        }
        awaitClose { l.remove() }
    }

    suspend fun add(p: Player): Result<Unit> = try {
        val ref = col.document()
        col.document(ref.id).set(p.copy(id = ref.id)).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun update(p: Player) = try {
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
